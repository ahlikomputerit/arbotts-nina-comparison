#!/usr/bin/env python3
"""Synthesize a long chapter in bounded text chunks and stream the WAV to disk."""

from __future__ import annotations

import argparse
import re
import time
from pathlib import Path

import numpy as np
import soundfile as sf

from arbotts import ArboTTS


def _split_long_sentence(sentence: str, max_chars: int) -> list[str]:
    """Split a long sentence on word boundaries, falling back for long tokens."""
    words = sentence.split()
    pieces: list[str] = []
    current = ""
    for word in words:
        if len(word) > max_chars:
            if current:
                pieces.append(current)
                current = ""
            pieces.extend(word[i : i + max_chars] for i in range(0, len(word), max_chars))
            continue
        candidate = f"{current} {word}".strip()
        if current and len(candidate) > max_chars:
            pieces.append(current)
            current = word
        else:
            current = candidate
    if current:
        pieces.append(current)
    return pieces


def chunk_text(text: str, max_chars: int) -> list[str]:
    """Pack sentences into bounded chunks while preserving punctuation."""
    normalized = " ".join(text.split())
    if not normalized:
        return []

    sentences = re.split(r"(?<=[.!?])\s+", normalized)
    chunks: list[str] = []
    current = ""
    for sentence in sentences:
        pieces = (
            [sentence]
            if len(sentence) <= max_chars
            else _split_long_sentence(sentence, max_chars)
        )
        for piece in pieces:
            candidate = f"{current} {piece}".strip()
            if current and len(candidate) > max_chars:
                chunks.append(current)
                current = piece
            else:
                current = candidate
    if current:
        chunks.append(current)
    return chunks


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Buat audio WAV untuk satu bab dengan proses CPU bertahap."
    )
    parser.add_argument("input", type=Path, help="File teks bab ber-encoding UTF-8")
    parser.add_argument("-o", "--output", type=Path, help="Lokasi WAV output")
    parser.add_argument(
        "--tier",
        choices=("nina-int8", "nina", "omar-int8", "omar", "standard", "small"),
        default="nina-int8",
        help="Tier model; default nina-int8 (CPU, bobot model diunduh saat pertama dipakai)",
    )
    parser.add_argument("--lang", choices=("id", "en"), default="id")
    parser.add_argument("--speed", type=float, default=1.0)
    parser.add_argument("--threads", type=int, choices=(1, 2, 3, 4), default=4)
    parser.add_argument("--max-chars", type=int, default=1000)
    parser.add_argument("--pause-ms", type=int, default=250)
    args = parser.parse_args()

    if args.max_chars < 100:
        parser.error("--max-chars harus minimal 100")
    if args.pause_ms < 0:
        parser.error("--pause-ms tidak boleh negatif")

    input_path = args.input.expanduser().resolve()
    if not input_path.is_file():
        parser.error(f"File input tidak ditemukan: {input_path}")
    output_path = (args.output or input_path.with_suffix(".wav")).expanduser().resolve()
    if input_path == output_path:
        parser.error("File output tidak boleh sama dengan file input")

    text = input_path.read_text(encoding="utf-8-sig")
    chunks = chunk_text(text, args.max_chars)
    if not chunks:
        parser.error("File teks kosong")

    output_path.parent.mkdir(parents=True, exist_ok=True)
    print(f"Memuat model {args.tier} dengan {args.threads} thread CPU...")
    tts = ArboTTS(tier=args.tier, num_threads=args.threads)
    pause = np.zeros(round(tts.sampling_rate * args.pause_ms / 1000), dtype=np.float32)
    started = time.perf_counter()
    audio_seconds = 0.0

    # Write each synthesized segment immediately; memory use does not grow with
    # the duration of the whole chapter.
    with sf.SoundFile(
        str(output_path),
        mode="w",
        samplerate=tts.sampling_rate,
        channels=1,
        subtype="PCM_16",
    ) as writer:
        for index, chunk in enumerate(chunks, start=1):
            print(f"Sintesis segmen {index}/{len(chunks)} ({len(chunk)} karakter)...")
            audio, _latency_ms = tts.synthesize(
                chunk,
                lang=args.lang,
                speed=args.speed,
            )
            audio = np.asarray(audio, dtype=np.float32).reshape(-1)
            writer.write(audio)
            audio_seconds += len(audio) / tts.sampling_rate
            if index < len(chunks) and pause.size:
                writer.write(pause)
                audio_seconds += len(pause) / tts.sampling_rate

    elapsed = time.perf_counter() - started
    print(f"Selesai: {output_path}")
    print(f"Durasi audio: {audio_seconds / 60:.2f} menit; waktu proses: {elapsed / 60:.2f} menit")
    print(f"Rate terhadap waktu nyata: {elapsed / max(audio_seconds, 1e-9):.3f}x")


if __name__ == "__main__":
    main()
