#!/usr/bin/env python3
"""Refresh KG Shield SHA-256 indicators from MalwareBazaar metadata only.

This script never downloads malware samples. It stores only SHA-256 hashes and
family labels from MalwareBazaar's recent_detections API response.
"""
import json
import os
import re
import sys
import urllib.parse
import urllib.request
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SIGNATURES = ROOT / "app/src/main/assets/signatures.json"
METADATA = ROOT / "threat-intel-meta.json"
API = "https://mb-api.abuse.ch/api/v1/"
HASH_RE = re.compile(r"^[a-fA-F0-9]{64}$")
MAX_ENTRIES = 10000


def main() -> int:
    auth_key = os.environ.get("MALWAREBAZAAR_AUTH_KEY", "").strip()
    if not auth_key:
        print("MALWAREBAZAAR_AUTH_KEY is not configured; leaving the existing database unchanged.")
        return 0

    body = urllib.parse.urlencode({"query": "recent_detections", "hours": "168"}).encode()
    request = urllib.request.Request(
        API,
        data=body,
        headers={
            "Auth-Key": auth_key,
            "User-Agent": "KG-Shield-ThreatIntel-Updater/1.0",
            "Content-Type": "application/x-www-form-urlencoded",
        },
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        payload = json.loads(response.read().decode("utf-8"))

    if payload.get("query_status") != "ok" or not isinstance(payload.get("data"), list):
        raise RuntimeError("MalwareBazaar returned an unexpected response; database was not changed.")

    entries = {}
    for item in payload["data"]:
        if not isinstance(item, dict):
            continue
        sha256 = str(item.get("sha256_hash", "")).lower()
        if not HASH_RE.fullmatch(sha256):
            continue
        label = str(item.get("signature") or "MalwareBazaar confirmed malware").strip()
        entries[sha256] = label[:120] or "MalwareBazaar confirmed malware"

    if not entries:
        raise RuntimeError("The feed contained no valid SHA-256 detections; database was not changed.")

    # Keep the feed bounded and deterministic. The API returns recent detections.
    bounded = dict(list(entries.items())[:MAX_ENTRIES])
    SIGNATURES.parent.mkdir(parents=True, exist_ok=True)
    SIGNATURES.write_text(json.dumps(bounded, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    metadata = {
        "source": "MalwareBazaar by abuse.ch",
        "sourceUrl": "https://bazaar.abuse.ch/api/",
        "updatedAt": datetime.now(timezone.utc).isoformat(),
        "hashCount": len(bounded),
        "lookbackHours": 168,
        "type": "SHA-256 hashes and family labels only; no samples downloaded",
    }
    METADATA.write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
    print(f"Updated {len(bounded)} SHA-256 indicators from MalwareBazaar.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as exc:
        print(f"Threat-intelligence refresh failed: {exc}", file=sys.stderr)
        raise SystemExit(1)
