#!/usr/bin/env bash
# Stamps issued_at in endpoints.payload.json, signs it (ECDSA P-256 / SHA-256, DER) and writes endpoints.json.
# The app fetches endpoints.json from main via raw.githubusercontent.com and jsDelivr.
set -euo pipefail

dir="$(cd "$(dirname "$0")" && pwd)"
key="${ENDPOINTS_SIGNING_KEY:-$HOME/.config/anilibria-refresh/endpoints-signing-key.pem}"
key_id="${ENDPOINTS_KEY_ID:-2026-12}"
payload_file="$dir/endpoints.payload.json"
out_file="$dir/endpoints.json"

[ -f "$key" ] || { echo "Signing key not found: $key" >&2; exit 1; }

now="$(date +%s)"
sed -E -i.bak "s/\"issued_at\": *[0-9]+/\"issued_at\": $now/" "$payload_file" && rm -f "$payload_file.bak"

sig="$(mktemp)"
pub="$(mktemp)"
trap 'rm -f "$sig" "$pub"' EXIT

openssl dgst -sha256 -sign "$key" -out "$sig" "$payload_file"
openssl ec -in "$key" -pubout -out "$pub" 2>/dev/null
openssl dgst -sha256 -verify "$pub" -signature "$sig" "$payload_file" >/dev/null

payload_b64="$(base64 < "$payload_file" | tr -d '\n')"
sig_b64="$(base64 < "$sig" | tr -d '\n')"
printf '{\n  "key_id": "%s",\n  "payload": "%s",\n  "signature": "%s"\n}\n' "$key_id" "$payload_b64" "$sig_b64" > "$out_file"

echo "Signed $out_file (key_id=$key_id, issued_at=$now)"
