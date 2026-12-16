package com.example.engine.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.annotation.RawRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.coroutines.coroutineContext
import kotlin.math.min

data class PlaybackState(
    val activeSourceId: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
)

private data class LoadedWav(
    val sourceId: String,
    val sampleRate: Int,
    val channels: Int,
    val bitsPerSample: Int,
    val pcmBytes: ByteArray,
    val bytesPerFrame: Int,
    val durationMs: Int,
)

class AudioPlayerController(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private var loadedWav: LoadedWav? = null
    private var playJob: Job? = null

    @Volatile
    private var currentByteOffset: Int = 0

    @Volatile
    private var pendingSeekByteOffset: Int = -1

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun clearError() {
        if (_state.value.errorMessage != null) {
            _state.value = _state.value.copy(errorMessage = null)
        }
    }

    fun toggleFile(path: String) {
        val current = _state.value
        if (current.activeSourceId == path && loadedWav != null) {
            if (current.isPlaying) pause() else resume()
            return
        }
        loadAndPlay(sourceId = path) {
            val file = File(path)
            require(file.exists() && file.length() > 44L) {
                "Generated audio file is missing or empty."
            }
            file.readBytes()
        }
    }

    fun toggleRaw(@RawRes rawResId: Int, sourceId: String) {
        val current = _state.value
        if (current.activeSourceId == sourceId && loadedWav != null) {
            if (current.isPlaying) pause() else resume()
            return
        }
        loadAndPlay(sourceId = sourceId) {
            context.resources.openRawResource(rawResId).use { it.readBytes() }
        }
    }

    private fun loadAndPlay(sourceId: String, bytesLoader: () -> ByteArray) {
        val prevJob = playJob
        prevJob?.cancel()
        loadedWav = null
        currentByteOffset = 0
        pendingSeekByteOffset = -1
        _state.value = PlaybackState(activeSourceId = sourceId, isPlaying = false)

        playJob = scope.launch(Dispatchers.IO) {
            prevJob?.join()
            try {
                val rawBytes = bytesLoader()
                val wav = parseWav(sourceId, rawBytes)
                loadedWav = wav
                currentByteOffset = 0
                pendingSeekByteOffset = -1
                streamAudioTrack(wav)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _state.value = PlaybackState(
                    activeSourceId = sourceId,
                    isPlaying = false,
                    errorMessage = "Playback failed: ${e.message ?: "Unable to read audio"}",
                )
            }
        }
    }

    private fun pause() {
        playJob?.cancel()
        playJob = null
        val wav = loadedWav ?: return
        _state.value = _state.value.copy(
            activeSourceId = wav.sourceId,
            isPlaying = false,
            durationMs = wav.durationMs,
            errorMessage = null,
        )
    }

    private fun resume() {
        val wav = loadedWav ?: return
        if (currentByteOffset >= wav.pcmBytes.size) {
            currentByteOffset = 0
        }
        startStreamingFromCurrentOffset(wav)
    }

    fun seekTo(sourceId: String, positionMs: Int) {
        val wav = loadedWav ?: return
        if (wav.sourceId != sourceId) return
        val clampedMs = positionMs.coerceIn(0, wav.durationMs)
        val targetFrame = (clampedMs.toLong() * wav.sampleRate.toLong()) / 1000L
        val alignedByte = (targetFrame.toInt() * wav.bytesPerFrame).coerceIn(0, wav.pcmBytes.size)
        currentByteOffset = alignedByte
        if (_state.value.isPlaying) {
            pendingSeekByteOffset = alignedByte
        }
        _state.value = _state.value.copy(
            positionMs = clampedMs,
            durationMs = wav.durationMs,
        )
    }

    private fun startStreamingFromCurrentOffset(wav: LoadedWav) {
        val prevJob = playJob
        prevJob?.cancel()
        playJob = scope.launch(Dispatchers.IO) {
            prevJob?.join()
            streamAudioTrack(wav)
        }
    }

    private suspend fun streamAudioTrack(wav: LoadedWav) {
        val channelConfig = if (wav.channels == 1) {
            AudioFormat.CHANNEL_OUT_MONO
        } else {
            AudioFormat.CHANNEL_OUT_STEREO
        }
        val encoding = when (wav.bitsPerSample) {
            8 -> AudioFormat.ENCODING_PCM_8BIT
            else -> AudioFormat.ENCODING_PCM_16BIT
        }
        val minBuf = AudioTrack.getMinBufferSize(wav.sampleRate, channelConfig, encoding)
            .coerceAtLeast(4096)
        val bufferSize = maxOf(minBuf * 2, 8192)

        var track: AudioTrack? = null
        try {
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(wav.sampleRate)
                        .setChannelMask(channelConfig)
                        .setEncoding(encoding)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
                audioTrack.release()
                throw IllegalStateException("AudioTrack failed to initialize (${wav.sampleRate} Hz)")
            }

            track = audioTrack
            audioTrack.play()

            _state.value = PlaybackState(
                activeSourceId = wav.sourceId,
                isPlaying = true,
                positionMs = byteOffsetToMs(currentByteOffset, wav),
                durationMs = wav.durationMs,
            )

            var startOffsetForHead = currentByteOffset
            var framesWritten = 0L
            val chunkBytes = (4096 / wav.bytesPerFrame).coerceAtLeast(1) * wav.bytesPerFrame

            while (coroutineContext.isActive && currentByteOffset < wav.pcmBytes.size) {
                val seekTarget = pendingSeekByteOffset
                if (seekTarget >= 0) {
                    pendingSeekByteOffset = -1
                    audioTrack.pause()
                    audioTrack.flush()
                    currentByteOffset = seekTarget
                    startOffsetForHead = seekTarget
                    framesWritten = 0L
                    audioTrack.play()
                }

                val remaining = wav.pcmBytes.size - currentByteOffset
                val toWrite = min(chunkBytes, remaining)
                val written = audioTrack.write(
                    wav.pcmBytes,
                    currentByteOffset,
                    toWrite,
                    AudioTrack.WRITE_BLOCKING,
                )
                if (written < 0) {
                    throw IllegalStateException("AudioTrack write error $written")
                }
                if (written == 0) {
                    delay(10L)
                    continue
                }

                currentByteOffset += written
                framesWritten += (written / wav.bytesPerFrame).toLong()

                val playedFrames = audioTrack.playbackHeadPosition.toLong() and 0xFFFFFFFFL
                val approxBytePos = (startOffsetForHead + (playedFrames * wav.bytesPerFrame).toInt())
                    .coerceIn(0, wav.pcmBytes.size)
                _state.value = PlaybackState(
                    activeSourceId = wav.sourceId,
                    isPlaying = true,
                    positionMs = byteOffsetToMs(approxBytePos, wav),
                    durationMs = wav.durationMs,
                )
            }

            if (coroutineContext.isActive && currentByteOffset >= wav.pcmBytes.size) {
                audioTrack.stop()
                var drainWaitMs = 0
                while (coroutineContext.isActive && drainWaitMs < 1500) {
                    val played = audioTrack.playbackHeadPosition.toLong() and 0xFFFFFFFFL
                    if (played >= framesWritten) break
                    val approxBytePos = (startOffsetForHead + (played * wav.bytesPerFrame).toInt())
                        .coerceIn(0, wav.pcmBytes.size)
                    _state.value = _state.value.copy(
                        positionMs = byteOffsetToMs(approxBytePos, wav),
                    )
                    delay(30L)
                    drainWaitMs += 30
                }
                currentByteOffset = 0
                _state.value = PlaybackState(
                    activeSourceId = wav.sourceId,
                    isPlaying = false,
                    positionMs = 0,
                    durationMs = wav.durationMs,
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            if (coroutineContext.isActive) {
                _state.value = PlaybackState(
                    activeSourceId = wav.sourceId,
                    isPlaying = false,
                    positionMs = 0,
                    durationMs = wav.durationMs,
                    errorMessage = "Audio playback error: ${e.message ?: "Unknown"}",
                )
            }
        } finally {
            track?.runCatching {
                if (playState == AudioTrack.PLAYSTATE_PLAYING) {
                    pause()
                    flush()
                }
                release()
            }
        }
    }

    private fun byteOffsetToMs(byteOffset: Int, wav: LoadedWav): Int {
        if (wav.bytesPerFrame <= 0 || wav.sampleRate <= 0) return 0
        val frames = byteOffset.toLong() / wav.bytesPerFrame.toLong()
        return ((frames * 1000L) / wav.sampleRate.toLong()).toInt().coerceIn(0, wav.durationMs)
    }

    private fun parseWav(sourceId: String, bytes: ByteArray): LoadedWav {
        require(bytes.size >= 44) { "Invalid WAV file (too short: ${bytes.size} bytes)" }
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val riff = String(bytes, 0, 4, Charsets.US_ASCII)
        val wave = String(bytes, 8, 4, Charsets.US_ASCII)
        require(riff == "RIFF" && wave == "WAVE") { "Unsupported audio format (expected RIFF/WAVE)" }

        var channels = 1
        var sampleRate = 22050
        var bitsPerSample = 16
        var dataOffset = -1
        var dataSize = 0

        var offset = 12
        while (offset + 8 <= bytes.size) {
            val chunkId = String(bytes, offset, 4, Charsets.US_ASCII)
            val chunkSize = buf.getInt(offset + 4).coerceAtLeast(0)
            val payloadStart = offset + 8
            if (chunkId == "fmt " && payloadStart + 16 <= bytes.size) {
                channels = buf.getShort(payloadStart + 2).toInt().coerceIn(1, 2)
                sampleRate = buf.getInt(payloadStart + 4).coerceAtLeast(8000)
                bitsPerSample = buf.getShort(payloadStart + 14).toInt().coerceAtLeast(8)
            } else if (chunkId == "data") {
                dataOffset = payloadStart
                dataSize = min(chunkSize, bytes.size - payloadStart)
                break
            }
            offset = payloadStart + chunkSize + (chunkSize and 1)
        }

        require(dataOffset >= 0 && dataSize > 0) { "WAV file contains 0 audio samples." }
        val bytesPerFrame = (channels * (bitsPerSample / 8)).coerceAtLeast(2)
        val alignedSize = (dataSize / bytesPerFrame) * bytesPerFrame
        require(alignedSize > 0) { "WAV file contains no complete audio frames." }

        val pcmBytes = bytes.copyOfRange(dataOffset, dataOffset + alignedSize)
        val totalFrames = alignedSize.toLong() / bytesPerFrame.toLong()
        val durationMs = ((totalFrames * 1000L) / sampleRate.toLong()).toInt().coerceAtLeast(1)

        return LoadedWav(
            sourceId = sourceId,
            sampleRate = sampleRate,
            channels = channels,
            bitsPerSample = bitsPerSample,
            pcmBytes = pcmBytes,
            bytesPerFrame = bytesPerFrame,
            durationMs = durationMs,
        )
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        loadedWav = null
        currentByteOffset = 0
        pendingSeekByteOffset = -1
        _state.value = PlaybackState()
    }
}
