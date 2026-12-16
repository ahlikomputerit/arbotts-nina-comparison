# Paket Pembanding ArboTTS Nina

Paket ini disiapkan untuk membandingkan hasil aplikasi Android dengan hasil referensi dari helper Python ArboTTS.

## Isi paket

- `source/`: snapshot lengkap file yang dilacak Git dari repository `ahlikomputerit/arbotts-raspberry-pi`, commit `5ecad55`. Snapshot ini mencakup source ArboTTS dan helper `source/examples/synthesize_chapter.py`; riwayat `.git` tidak disertakan.
- `example/kesiapan-raspberry-pi.txt`: naskah input yang dipakai. Hanya markup Markdown dan URL mentah yang dihilangkan agar tidak dibacakan.
- `example/kesiapan-raspberry-pi-nina.wav`: output acuan WAV, mono, PCM 16-bit, 22.050 Hz, durasi 102,32 detik.
- `example/kesiapan-raspberry-pi-nina.mp3`: salinan MP3 mono, 22.050 Hz, 64 kbps, durasi sekitar 102,37 detik.

## Pengaturan output acuan

- Model: Nina INT8 (`nina-int8`, release ArboTTS v2.6.0)
- Bahasa: Indonesia (`id`)
- Speed: `1.0`
- CPU: empat thread, tanpa GPU
- Pemecahan naskah luar: maksimal sekitar 1.000 karakter per segmen
- Jeda antarsekmen luar: 250 ms
- WAV: mono, 22.050 Hz, PCM 16-bit
- Helper melaporkan waktu proses sekitar 0,07 menit; itu adalah waktu sintesis di sandbox ini, bukan benchmark Raspberry Pi.

Bobot ONNX tidak disertakan di ZIP. Saat dijalankan pertama kali, helper mengunduh bobot dan file konfigurasi dari rilis resmi ke cache lokal ArboTTS; instalasi dan pemakaian setelahnya mengikuti panduan di `source/README-RASPBERRY-PI.md`.

## Menjalankan ulang

Dari direktori `source/`, setelah dependensi proyek dipasang, jalankan:

```bash
python examples/synthesize_chapter.py ../example/kesiapan-raspberry-pi.txt \
  --tier nina-int8 \
  --lang id \
  --threads 4 \
  --max-chars 1000 \
  --pause-ms 250 \
  --speed 1.0 \
  --output ../example/reproduced.wav
```

Untuk membuat MP3 dengan pengaturan yang sama seperti file contoh:

```bash
ffmpeg -hide_banner -loglevel error -y \
  -i ../example/reproduced.wav -vn \
  -c:a libmp3lame -b:a 64k -ac 1 -ar 22050 \
  ../example/reproduced.mp3
```

Untuk perbandingan yang adil dengan aplikasi Android, gunakan teks, varian model **Nina INT8**, speed `1.0`, dan bandingkan **WAV dengan WAV** terlebih dahulu. Jalur DSP dan segmentasi Android berbeda dari jalur Python, jadi walaupun model dan parameter inferensi cocok, waveform tidak dijamin identik.
