# ArboTTS di Raspberry Pi 4 (64-bit)

Panduan ini menyiapkan ArboTTS untuk sintesis teks bahasa Indonesia per bab pada Raspberry Pi 4 menggunakan ONNX Runtime **CPU-only**. Profil awal yang disarankan adalah `nina-int8` (bobot INT8 sekitar 18,4 MB); model diunduh otomatis saat pemakaian pertama dan disimpan di `~/.cache/arbotts/`.

> Catatan kompatibilitas: gunakan Raspberry Pi OS 64-bit (arsitektur `aarch64`) dan Python 3.10 atau lebih baru. Installer memakai paket `onnxruntime` CPU dari proyek, bukan `onnxruntime-gpu`. Skrip bab membatasi inferensi menjadi paling banyak 4 thread dan menulis WAV segmen demi segmen agar audio panjang tidak seluruhnya ditahan di RAM.

## Instalasi

Jalankan perintah berikut pada Raspberry Pi. Repo ini diusulkan bernama `ahlikomputerit/arbotts-raspberry-pi`; jika repo tujuan yang dipilih berbeda, gunakan URL repo tersebut pada perintah clone.

```bash
git clone https://github.com/ahlikomputerit/arbotts-raspberry-pi.git
cd arbotts-raspberry-pi
bash scripts/install_raspberry_pi.sh
source .venv/bin/activate
```

Installer memasang dependensi sistem yang diperlukan (`espeak-ng`, `libsndfile1`, Python venv dan alat build), membuat `.venv`, lalu memasang ArboTTS dan dependensi Python. Untuk repo privat, siapkan autentikasi GitHub pada Pi (misalnya SSH key yang terdaftar di akun Anda) sebelum menjalankan `git clone`; jangan menaruh token akses di URL atau skrip.

Pastikan instalasi berhasil:

```bash
arbotts --help
```

## Membuat audio satu bab

Simpan naskah bab sebagai file UTF-8 di perangkat Pi, misalnya `Bab1.txt`. Tidak perlu memasukkan naskah buku ke repo GitHub. Jalankan:

```bash
python examples/synthesize_chapter.py Bab1.txt \
  --output audio/Bab1.wav \
  --tier nina-int8 \
  --lang id \
  --threads 4
```

Output berupa WAV mono PCM 16-bit pada 22,05 kHz. Secara default, skrip membagi teks menjadi segmen maksimal sekitar 1.000 karakter, mensintesisnya berurutan, lalu langsung menulis hasil ke file. Jeda antarsegmen dapat diatur dengan `--pause-ms 250`; ukuran segmen dapat diubah melalui `--max-chars 1000`. Pemecahan segmen menjaga penggunaan memori lebih konstan, meski jeda dan intonasi antarbagian mungkin sedikit berbeda dari sintesis satu teks pendek.

Jika membutuhkan MP3, konversi WAV setelah sintesis (opsional; instal `ffmpeg` terlebih dahulu dengan `sudo apt install ffmpeg`):

```bash
ffmpeg -i audio/Bab1.wav -codec:a libmp3lame -q:a 3 audio/Bab1.mp3
```

Audio hasil dan teks buku bersifat pribadi. Simpan di luar repository atau pada direktori lokal seperti `chapters/` dan `audio/`; jangan commit atau unggah kecuali memang Anda memiliki hak dan ingin membagikannya.

## Batasan performa dan memori

Pi 4 memiliki empat inti CPU, sehingga konfigurasi `--threads 4` sesuai dengan batas uji sebelumnya. Inferensi memakai provider `CPUExecutionProvider`; tidak diperlukan GPU. Model INT8 kecil dan skrip menulis audio per segmen, tetapi Raspberry Pi OS, cache, dan aplikasi lain tetap memakai RAM. Jangan menganggap “RAM perangkat 4 GB” setara dengan proses uji yang dibatasi cgroup 4 GiB: RAM Pi dibagi dengan sistem operasi.

Uji Bab 1 sebelumnya berhasil pada sandbox CPU dengan batas cgroup 4 GiB dan empat inti yang tersedia. Itu menunjukkan alur kerja masuk akal untuk dicoba pada Pi 4, tetapi bukan benchmark fisik Raspberry Pi 4; kecepatan aktual bergantung pada pendinginan, catu daya, versi OS, dan beban sistem. Untuk pemakaian stabil, jalankan satu bab dalam satu waktu, gunakan tier `nina-int8`, dan pastikan Pi memiliki pendinginan serta catu daya yang memadai.
