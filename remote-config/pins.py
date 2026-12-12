#!/usr/bin/env python3
"""Certificate pins for remote-config/endpoints.payload.json (macOS: reads the system root store).

  ./pins.py           print sha256 SPKI pins of the root CAs we pin
  ./pins.py --check   verify every pinned host's live chain reaches a pinned key

Pins come from the OS root store, never from what a server sends.
"""
import base64, hashlib, json, os, re, subprocess, sys

KEYCHAIN = "/System/Library/Keychains/SystemRootCertificates.keychain"
ROOTS = [
    "ISRG Root X1", "ISRG Root X2",
    "GTS Root R1", "GTS Root R2", "GTS Root R3", "GTS Root R4", "GlobalSign Root CA",
    "SSL.com TLS RSA Root CA 2022", "SSL.com TLS ECC Root CA 2022",
    "SSL.com Root Certification Authority RSA", "SSL.com Root Certification Authority ECC",
]
PEM = re.compile(rb"-----BEGIN CERTIFICATE-----.*?-----END CERTIFICATE-----", re.S)


def run(args, data=None):
    return subprocess.run(args, input=data, capture_output=True).stdout


def pin(pem):
    der = run(["openssl", "pkey", "-pubin", "-outform", "der"], run(["openssl", "x509", "-pubkey", "-noout"], pem + b"\n"))
    return "sha256/" + base64.b64encode(hashlib.sha256(der).digest()).decode()


def subject(pem):
    return run(["openssl", "x509", "-noout", "-subject"], pem + b"\n").decode().strip()


def print_roots():
    for name in ROOTS:
        pems = PEM.findall(run(["security", "find-certificate", "-a", "-c", name, "-p", KEYCHAIN]))
        print(f"{pin(pems[0]) if pems else 'MISSING FROM SYSTEM STORE':<52} {name}")


def check():
    payload = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "endpoints.payload.json")))
    failed = False
    for pin_set in payload["pinning"]["pin_sets"]:
        pins = set(pin_set["pins"])
        for pattern in pin_set["hosts"]:
            host = pattern.replace("*.", "cdn.") if pattern.startswith("*.") else pattern
            served = PEM.findall(run(["openssl", "s_client", "-connect", f"{host}:443", "-servername", host, "-showcerts"], b""))
            # Served chains may omit the anchor, so also test the system root that issued the last one.
            issuer = run(["openssl", "x509", "-noout", "-issuer", "-nameopt", "multiline"], served[-1] + b"\n").decode() if served else ""
            cn = re.search(r"commonName\s*=\s*(.+)", issuer)
            anchors = PEM.findall(run(["security", "find-certificate", "-a", "-c", cn.group(1).strip(), "-p", KEYCHAIN])) if cn else []
            matched = [subject(c) for c in served + anchors if pin(c) in pins]
            failed |= not matched
            print(f"{'OK  ' if matched else 'FAIL'} {host:<24} {matched[0] if matched else 'no pinned key in chain'}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    check() if "--check" in sys.argv else print_roots()
