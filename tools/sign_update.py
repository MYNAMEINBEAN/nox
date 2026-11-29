#!/usr/bin/env python3
"""Sign a NOX update manifest (update.json) with the Ed25519 license key.

Usage: ./sign_update.py <version> <jar-url> <sha256> [min_client_version]
Writes update.json into the repo root. Manifest URL the client polls:
https://raw.githubusercontent.com/neuberghero-debug/nox/main/update.json
"""
import base64, json, sys, time, pathlib
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey

ROOT = pathlib.Path(__file__).resolve().parent.parent
KEY = ROOT / "nox-bot" / "keys" / "license_private.pem"

def main():
    ver, url, sha = sys.argv[1], sys.argv[2], sys.argv[3]
    minv = sys.argv[4] if len(sys.argv) > 4 else "0"
    ts = int(time.time())
    canon = f"{ver}|{url}|{sha}|{minv}|{ts}".encode()
    priv = serialization.load_pem_private_key(KEY.read_bytes(), password=None)
    sig = base64.urlsafe_b64encode(priv.sign(canon)).decode()
    manifest = {"version": ver, "url": url, "sha256": sha,
                "min_client_version": minv, "timestamp": ts, "sig": sig}
    (ROOT / "update.json").write_text(json.dumps(manifest, indent=2) + "\n")
    print("update.json written:", manifest)

if __name__ == "__main__":
    main()
