# ArboTTS Nina — paket pembanding

Repository ini menyimpan source ArboTTS yang dipakai sebagai referensi pembanding aplikasi Android, beserta input dan output acuan.

## Isi repo

- `source/`: snapshot source project dari commit `5ecad55` repository `ahlikomputerit/arbotts-raspberry-pi`, termasuk helper `source/examples/synthesize_chapter.py`.
- `example/kesiapan-raspberry-pi.txt`: teks input yang digunakan untuk sintesis.
- `example/kesiapan-raspberry-pi-nina.wav`: audio acuan tanpa kompresi lossy (mono PCM 16-bit, 22.050 Hz).
- `example/kesiapan-raspberry-pi-nina.mp3`: salinan MP3 acuan (mono 64 kbps, 22.050 Hz).
- [`README-PERBANDINGAN-ID.md`](README-PERBANDINGAN-ID.md): panduan rinci dan perintah untuk menjalankan ulang sintesis.

## Parameter acuan

Nina INT8 (`nina-int8`, v2.6.0), Bahasa Indonesia, speed `1.0`, empat thread CPU, tanpa GPU; segmen luar maksimal sekitar 1.000 karakter dengan jeda 250 ms. Bobot ONNX tidak disimpan di repo dan diunduh dari rilis resmi saat pertama kali dijalankan.

Untuk membandingkan dengan aplikasi, gunakan teks dan varian Nina INT8 yang sama, atur speed `1.0`, lalu bandingkan WAV dengan WAV. Pipeline segmentasi dan DSP aplikasi Android berbeda, sehingga waveform tidak diharapkan identik.
