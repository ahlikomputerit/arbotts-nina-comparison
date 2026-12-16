package com.example.engine.audio

import java.io.Closeable
import java.io.File
import java.io.InputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object WavCodec {

    fun writePcm16Mono(file: File, samples: FloatArray, sampleRate: Int) {
        file.parentFile?.mkdirs()
        StreamingWavWriter(file, sampleRate).use { writer ->
            writer.writeSamples(samples)
        }
    }

    fun readWavInfo(inputStream: InputStream, binCount: Int = 64): Pair<Double, List<Float>> {
        val bytes = inputStream.readBytes()
        if (bytes.size < 44) return 0.0 to List(binCount) { 0.08f }
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val channels = buf.getShort(22).toInt().coerceAtLeast(1)
        val sampleRate = buf.getInt(24).coerceAtLeast(1)
        val bitsPerSample = buf.getShort(34).toInt().coerceAtLeast(16)

        // Find 'data' chunk
        var offset = 12
        var dataOffset = 44
        var dataSize = bytes.size - 44
        while (offset + 8 <= bytes.size) {
            val id = String(bytes, offset, 4, Charsets.US_ASCII)
            val chunkSize = buf.getInt(offset + 4)
            if (id == "data") {
                dataOffset = offset + 8
                dataSize = min(chunkSize, bytes.size - dataOffset)
                break
            }
            offset += 8 + chunkSize + (chunkSize and 1)
        }

        val bytesPerSample = bitsPerSample / 8
        val totalFrames = dataSize / (bytesPerSample * channels)
        val durationSec = totalFrames.toDouble() / sampleRate.toDouble()

        val stepFrames = max(1, totalFrames / binCount)
        val bins = MutableList(binCount) { 0f }
        var maxPeak = 1e-5f
        for (b in 0 until binCount) {
            val startFrame = b * stepFrames
            val endFrame = min(totalFrames, startFrame + stepFrames)
            var peak = 0f
            val frameStride = max(1, (endFrame - startFrame) / 128)
            var f = startFrame
            while (f < endFrame) {
                val byteIdx = dataOffset + f * channels * bytesPerSample
                if (byteIdx + 1 < bytes.size) {
                    val sample = buf.getShort(byteIdx).toFloat() / 32768f
                    val a = abs(sample)
                    if (a > peak) peak = a
                }
                f += frameStride
            }
            if (peak > maxPeak) maxPeak = peak
            bins[b] = peak
        }
        val normalized = bins.map { (it / maxPeak).coerceIn(0.06f, 1f) }
        return durationSec to normalized
    }
}

class StreamingWavWriter(
    file: File,
    private val sampleRate: Int,
) : Closeable {
    private val raf = run {
        file.parentFile?.mkdirs()
        RandomAccessFile(file, "rw")
    }
    private var dataBytesWritten: Long = 0

    init {
        raf.setLength(0)
        writeHeader(0)
    }

    private fun writeHeader(dataLength: Long) {
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt((36L + dataLength).toInt())
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16) // PCM fmt chunk size
        header.putShort(1) // PCM format
        header.putShort(1) // Mono
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2) // Byte rate
        header.putShort(2) // Block align
        header.putShort(16) // Bits per sample
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(dataLength.toInt())
        raf.seek(0)
        raf.write(header.array())
    }

    fun writeSamples(samples: FloatArray) {
        if (samples.isEmpty()) return
        val buf = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) {
            val clamped = s.coerceIn(-1f, 1f)
            val pcm = (clamped * 32767f).toInt().toShort()
            buf.putShort(pcm)
        }
        raf.seek(44L + dataBytesWritten)
        raf.write(buf.array())
        dataBytesWritten += samples.size * 2L
    }

    fun writeSilence(durationMs: Int) {
        if (durationMs <= 0) return
        val nSamples = ((sampleRate * durationMs) / 1000.0).toInt()
        if (nSamples > 0) {
            writeSamples(FloatArray(nSamples))
        }
    }

    override fun close() {
        writeHeader(dataBytesWritten)
        raf.close()
    }
}
