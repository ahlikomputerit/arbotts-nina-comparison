#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ARCH="$(uname -m)"

if [[ "$ARCH" != "aarch64" && "$ARCH" != "arm64" ]]; then
  echo "Peringatan: arsitektur terdeteksi '$ARCH'. Panduan ini ditujukan untuk Raspberry Pi OS 64-bit (aarch64)." >&2
fi

if ! command -v apt-get >/dev/null 2>&1; then
  echo "Error: apt-get tidak ditemukan. Jalankan pada Raspberry Pi OS/Debian 64-bit." >&2
  exit 1
fi

if [[ "${EUID}" -eq 0 ]]; then
  SUDO=()
elif command -v sudo >/dev/null 2>&1; then
  SUDO=(sudo)
else
  echo "Error: perlu sudo/root untuk memasang paket sistem." >&2
  exit 1
fi

"${SUDO[@]}" apt-get update
"${SUDO[@]}" apt-get install -y \
  build-essential \
  espeak-ng \
  git \
  libsndfile1 \
  python3-dev \
  python3-venv

python3 - <<'PY'
import sys
if sys.version_info < (3, 10):
    raise SystemExit(
        f"Diperlukan Python 3.10 atau lebih baru; versi ditemukan: {sys.version.split()[0]}"
    )
print(f"Python {sys.version.split()[0]} siap digunakan.")
PY

cd "$ROOT_DIR"
python3 -m venv .venv
"$ROOT_DIR/.venv/bin/python" -m pip install --upgrade pip setuptools wheel
# pyproject.toml menggunakan onnxruntime (CPU), bukan onnxruntime-gpu.
"$ROOT_DIR/.venv/bin/python" -m pip install -e .

echo
echo "Instalasi selesai. Aktifkan environment dengan:"
echo "  source \"$ROOT_DIR/.venv/bin/activate\""
echo "Uji CLI dengan: arbotts --help"
