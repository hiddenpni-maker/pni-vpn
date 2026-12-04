#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_DIR="$ROOT_DIR/desktop/cores/linux-x64"
ASSETS_OUT="$OUT_DIR/assets"
TMP_DIR="${TMPDIR:-/tmp}/pnifox_linux_cores"

mkdir -p "$OUT_DIR" "$ASSETS_OUT" "$TMP_DIR"

download_if_missing() {
  local url="$1"
  local dest="$2"
  if [ ! -f "$dest" ]; then
    echo "Downloading $url ..."
    curl -fsSL -A "pnifox-build" "$url" -o "$dest"
  fi
}

echo "[1/7] Fetching patterniha/Aether Linux x86_64..."
AETHER_TAG="$(curl -fsSL -A 'pnifox-build' https://api.github.com/repos/patterniha/Aether/releases/latest | grep -oE '"tag_name":\s*"[^"]+"' | head -1 | cut -d'"' -f4 || echo 'v2.4.0')"
AETHER_ASSET_URL="$(curl -fsSL -A 'pnifox-build' "https://api.github.com/repos/patterniha/Aether/releases/tags/${AETHER_TAG}" | grep -oE '"browser_download_url":\s*"[^"]*linux[^"]*x86_64[^"]*"' | head -1 | cut -d'"' -f4 || true)"
if [ -n "$AETHER_ASSET_URL" ]; then
  AETHER_FILE="$TMP_DIR/$(basename "$AETHER_ASSET_URL")"
  download_if_missing "$AETHER_ASSET_URL" "$AETHER_FILE"
  rm -rf "$TMP_DIR/aether_ext" && mkdir -p "$TMP_DIR/aether_ext"
  if [[ "$AETHER_FILE" == *.tar.gz ]] || [[ "$AETHER_FILE" == *.tgz ]]; then
    tar -xzf "$AETHER_FILE" -C "$TMP_DIR/aether_ext"
  else
    unzip -qo "$AETHER_FILE" -d "$TMP_DIR/aether_ext"
  fi
  find "$TMP_DIR/aether_ext" -type f -name "aether" -exec cp -f {} "$OUT_DIR/aether" \;
  find "$TMP_DIR/aether_ext" -type f -name "psiphon-tunnel-core" -exec cp -f {} "$OUT_DIR/psiphon-tunnel-core" \;
  find "$TMP_DIR/aether_ext" -type f -name "lyrebird" -exec cp -f {} "$OUT_DIR/lyrebird" \;
fi

echo "[2/7] Fetching Tor Linux Expert Bundle..."
TOR_VER="$(curl -fsSL https://dist.torproject.org/torbrowser/ | grep -oE 'href="[0-9]+\.[0-9]+\.[0-9]+/"' | tr -d 'href="/' | sort -V | tail -1 || echo '16.0.3')"
TOR_TAR="$TMP_DIR/tor-linux-$TOR_VER.tar.gz"
download_if_missing "https://dist.torproject.org/torbrowser/$TOR_VER/tor-expert-bundle-linux-x86_64-$TOR_VER.tar.gz" "$TOR_TAR" || true
if [ -f "$TOR_TAR" ]; then
  rm -rf "$TMP_DIR/tor_ext" && mkdir -p "$TMP_DIR/tor_ext"
  tar -xzf "$TOR_TAR" -C "$TMP_DIR/tor_ext"
  find "$TMP_DIR/tor_ext" -type f -name "tor" -exec cp -f {} "$OUT_DIR/tor" \;
  find "$TMP_DIR/tor_ext" -type f -name "lyrebird" -exec cp -f {} "$OUT_DIR/lyrebird" \;
fi

echo "[3/7] Fetching XTLS/Xray-core Linux 64-bit..."
XRAY_URL="$(curl -fsSL -A 'pnifox-build' https://api.github.com/repos/XTLS/Xray-core/releases/latest | grep -oE '"browser_download_url":\s*"[^"]*Xray-linux-64\.zip"' | head -1 | cut -d'"' -f4)"
download_if_missing "$XRAY_URL" "$TMP_DIR/xray-linux.zip"
rm -rf "$TMP_DIR/xray_ext" && mkdir -p "$TMP_DIR/xray_ext"
unzip -qo "$TMP_DIR/xray-linux.zip" -d "$TMP_DIR/xray_ext"
cp -f "$TMP_DIR/xray_ext/xray" "$OUT_DIR/xray"

echo "[4/7] Fetching SagerNet/sing-box Linux amd64..."
SB_URL="$(curl -fsSL -A 'pnifox-build' https://api.github.com/repos/SagerNet/sing-box/releases/latest | grep -oE '"browser_download_url":\s*"[^"]*linux-amd64\.tar\.gz"' | head -1 | cut -d'"' -f4)"
download_if_missing "$SB_URL" "$TMP_DIR/singbox-linux.tar.gz"
rm -rf "$TMP_DIR/sb_ext" && mkdir -p "$TMP_DIR/sb_ext"
tar -xzf "$TMP_DIR/singbox-linux.tar.gz" -C "$TMP_DIR/sb_ext"
find "$TMP_DIR/sb_ext" -type f -name "sing-box" -exec cp -f {} "$OUT_DIR/sing-box" \;

echo "[5/7] Fetching MasterHttpRelayVPN-RUST (mhrv-rs)..."
MHR_URL="$(curl -fsSL -A 'pnifox-build' https://api.github.com/repos/therealaleph/MasterHttpRelayVPN-RUST/releases/latest | grep -oE '"browser_download_url":\s*"[^"]*linux[^"]*amd64[^"]*"' | head -1 | cut -d'"' -f4 || true)"
if [ -n "$MHR_URL" ]; then
  MHR_FILE="$TMP_DIR/$(basename "$MHR_URL")"
  download_if_missing "$MHR_URL" "$MHR_FILE"
  rm -rf "$TMP_DIR/mhr_ext" && mkdir -p "$TMP_DIR/mhr_ext"
  if [[ "$MHR_FILE" == *.tar.gz ]] || [[ "$MHR_FILE" == *.tgz ]]; then
    tar -xzf "$MHR_FILE" -C "$TMP_DIR/mhr_ext"
  elif [[ "$MHR_FILE" == *.zip ]]; then
    unzip -qo "$MHR_FILE" -d "$TMP_DIR/mhr_ext"
  else
    cp -f "$MHR_FILE" "$TMP_DIR/mhr_ext/mhrv-rs"
  fi
  find "$TMP_DIR/mhr_ext" -type f -name "mhrv-rs*" -exec cp -f {} "$OUT_DIR/mhrv-rs" \;
fi

if command -v go >/dev/null 2>&1; then
  echo "[6/7] Building dnstt-client & firefox-vpn-core for Linux amd64..."
  if [ ! -d "$TMP_DIR/dnstt" ]; then
    git clone --depth=1 -b plugin https://github.com/Mygod/dnstt.git "$TMP_DIR/dnstt"
  fi
  (cd "$TMP_DIR/dnstt/dnstt-client" && CGO_ENABLED=0 GOOS=linux GOARCH=amd64 go build -trimpath -buildvcs=false -ldflags "-s -w -buildid=" -o "$OUT_DIR/dnstt-client" .)

  if [ ! -d "$TMP_DIR/firefox-vpn" ]; then
    git clone --depth=1 https://github.com/armanlife/arman-vpn-client.git "$TMP_DIR/firefox-vpn"
  fi
  (cd "$TMP_DIR/firefox-vpn/core" && GOTOOLCHAIN=auto CGO_ENABLED=0 GOOS=linux GOARCH=amd64 go build -trimpath -buildvcs=false -ldflags "-s -w -buildid=" -o "$OUT_DIR/firefox-vpn-core" ./cmd/arman-vpn-core)
else
  echo "WARN: Go not installed; skipping dnstt-client and firefox-vpn-core build."
fi

echo "[7/7] Copying shared geo/scanner/MHR assets..."
APP_ASSETS="$ROOT_DIR/app/src/main/assets"
cp -rf "$APP_ASSETS"/geo/* "$ASSETS_OUT"/ 2>/dev/null || true
cp -rf "$APP_ASSETS"/scanner/* "$ASSETS_OUT"/ 2>/dev/null || true
cp -rf "$APP_ASSETS"/mhr/* "$ASSETS_OUT"/ 2>/dev/null || true
cp -rf "$APP_ASSETS"/dns/* "$ASSETS_OUT"/ 2>/dev/null || true
download_if_missing "https://github.com/Chocolate4U/Iran-v2ray-rules/releases/latest/download/geoip.dat" "$ASSETS_OUT/geoip.dat"
download_if_missing "https://github.com/Chocolate4U/Iran-v2ray-rules/releases/latest/download/geosite.dat" "$ASSETS_OUT/geosite.dat"

chmod +x "$OUT_DIR"/* 2>/dev/null || true
echo "Linux x64 cores ready in $OUT_DIR:"
ls -lh "$OUT_DIR"
