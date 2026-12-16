# ArboTTS Android Studio

Bilingual (**Indonesian & English**) on-device Text-to-Speech Android application built with **Kotlin**, **Jetpack Compose (Material 3)**, and **ONNX Runtime Android**, ported from `ahlikomputerit/arbotts-nina-comparison` (`arbotts` v2.7).

## Ported Features

- **On-Device ONNX Inference (`OnnxTtsEngine`)**:
  - **Nano / Paradee-8M (`arbo_paradee_8m.onnx`, 8.62 MB, 24 kHz)** bundled offline in `app/src/main/assets/models/`.
  - **Downloadable VITS Tiers (`ModelRepository`)**: Supports **Nina INT8 / FP32 (v2.6.0)**, **Omar INT8 / FP32 (v2.7.0)**, **Standard (v2.0.0)**, and **Small (v2.0.0)** fetched directly from official GitHub Releases.
- **Indonesian & English Linguistic Frontend**:
  - `TextNormalizer`: Expands Indonesian phone numbers, Rupiah currency, version strings, times, ordinals, percentages, decimals, acronyms, tech/business loanwords, and `.id`/`.com` domains, plus English numbers and currency.
  - `IndonesianLexicon` & `Phonemizer`: Resolves Indonesian *e-pepet* (`/ə/`) vs *e-taling* (`/e/`, `/ɛ/`) with morphological affix/clitic stripping and IPA tokenization.
- **DSP Mastering & 7 Studio Voice Personas (`AudioDsp`)**:
  - Native 22.05 kHz chunking (`max_words = 18`), silence trimming, cosine boundary fades, 65 Hz high-pass + 3.5 kHz presence shelf mastering, and 7 calibrated persona DSP recipes (`Arbo`, `Bimo`, `Dimas`, `Danu`, `Arba`, `Sita`, `Maya`).
- **Chapter Synthesis & Nina INT8 Reference Comparison**:
  - Streaming chapter synthesis (`chunkChapterText`, configurable `max_chars` and `pause_ms`, `.txt` file picker, and PCM16 WAV export/sharing).
  - Bundled `kesiapan-raspberry-pi.txt` script and `kesiapan-raspberry-pi-nina.wav` reference baseline (`res/raw/`) for side-by-side playback and duration/RTF comparison.
