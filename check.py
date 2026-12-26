"""HTTP acceptance runner. Resets the disposable local lab before every case."""
import argparse
import json
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.error import HTTPError


def call(domain, action, data):
    url = f"http://127.0.0.1:8765/api/{domain}/{action}/"
    req = Request(url, json.dumps(data).encode(), {"Content-Type": "application/json"})
    try:
        with urlopen(req, timeout=6) as resp:
            return resp.status, json.loads(resp.read() or b"null")
    except HTTPError as exc:
        return exc.code, None


def run(domain, steps):
    if call("fixture", "reset", {})[0] != 204:
        raise RuntimeError("Fixture reset failed")
    for action, body, expected, *payload in steps:
        code, result = call(domain, action, body)
        if code >= 500:
            raise RuntimeError(f"{domain}/{action} returned {code} — inspect server logs")
        if code != expected or (payload and payload[0] != result):
            print(f"  {action} {body}: expected {expected} {payload}, got {code} {result}")
            return False
    return True


parser = argparse.ArgumentParser()
parser.add_argument("domain", nargs="?", default="all")
parser.add_argument("--baseline", action="store_true", help="Verify original practice defects")
args = parser.parse_args()
files = sorted(Path("cases").glob("*.json"))
if args.domain != "all":
    files = [Path("cases") / (args.domain + ".json")]
success = bool(files)
for path in files:
    cases = json.loads(path.read_text())
    failed = []
    for label, steps in cases.items():
        if not run(path.stem, steps):
            failed.append(label)
    print(path.stem, len(cases) - len(failed), "/", len(cases), "failed:", failed)
    success &= (0 < len(failed) < len(cases)) if args.baseline else not failed
raise SystemExit(0 if success else 1)
