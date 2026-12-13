"""Ask Gemini to solve each problem. Standard library only, so it runs on any machine with Python and internet.
  python tools/generate.py --attempts 3          -> generated/<model>/<problem>/a<n>/<Class>.java"""
import argparse
import json
import os
import re
import time
import urllib.error
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PROMPT = """Solve this Java 21 problem. Return the complete source of the file {file} (package {package}), using only
the JDK. The types listed under "Provided" already exist in the same package; do not redefine them.

{problem}

Provided:
{provided}

Reply with the whole file in one ```java code block."""


def env():
    for f in (ROOT / ".env", ROOT.parent / "fixbench" / ".env", ROOT.parent / "judge-study" / ".env"):
        if f.exists():
            for line in f.read_text(encoding="utf-8-sig").splitlines():
                if "=" in line and not line.lstrip().startswith("#"):
                    k, v = line.split("=", 1)
                    os.environ.setdefault(k.strip(), v.strip().strip('"\''))
    if not os.environ.get("GEMINI_API_KEY"):
        raise SystemExit("Set GEMINI_API_KEY in javareview/.env")
    return os.environ["GEMINI_API_KEY"]


def pick_model(key):
    req = urllib.request.Request("https://generativelanguage.googleapis.com/v1beta/models?pageSize=200",
                                 headers={"x-goog-api-key": key})
    with urllib.request.urlopen(req, timeout=60) as r:
        names = [m["name"].removeprefix("models/") for m in json.load(r).get("models", [])
                 if "generateContent" in m.get("supportedGenerationMethods", [])]
    bad = ("preview", "exp", "image", "tts", "audio", "live", "latest")
    ok = [n for n in names if n.startswith("gemini-") and "flash-lite" in n and not any(b in n for b in bad)]
    ver = lambda n: float((re.match(r"gemini-(\d+(?:\.\d+)?)", n) or [0, 0])[1])
    if not ok:
        raise SystemExit("no Flash-Lite model; set GEMINI_MODEL")
    return max(ok, key=lambda n: (ver(n), -len(n)))


def ask(key, model, prompt, temperature):
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent"
    # Plain text, not JSON mode: in JSON mode the model packed whole files onto one line (so a // comment swallowed
    # the rest) and escape sequences like '\\n' were decoded twice. See reviews/round1.md.
    body = json.dumps({"contents": [{"role": "user", "parts": [{"text": prompt}]}],
                       "generationConfig": {"temperature": temperature}}).encode()
    for attempt in range(9):
        req = urllib.request.Request(url, data=body, method="POST",
                                     headers={"Content-Type": "application/json", "x-goog-api-key": key})
        try:
            with urllib.request.urlopen(req, timeout=300) as r:
                data = json.load(r)
            text = "".join(p.get("text", "") for p in data["candidates"][0]["content"]["parts"])
            m = re.search(r"```(?:java)?\s*\n(.*?)```", text, re.DOTALL)
            return m.group(1) if m else text
        except urllib.error.HTTPError as e:
            detail = e.read().decode()[:300]
            if e.code == 429 and "per day" in detail.lower():
                raise SystemExit(f"daily quota for {model} used up; rerun tomorrow (finished files are kept)")
            if e.code in (429, 500, 503) and attempt < 8:
                time.sleep(min(90, 5 * 2 ** attempt)); continue
            raise SystemExit(f"Gemini error {e.code}: {detail}")
        except (urllib.error.URLError, TimeoutError, ConnectionError, KeyError, IndexError):
            time.sleep(10)
    raise SystemExit("Gemini unreachable")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--attempts", type=int, default=3)
    ap.add_argument("--temperature", type=float, default=0.7)
    ap.add_argument("--tag", default="", help="suffix for the output folder, e.g. r2")
    a = ap.parse_args()
    key = env()
    model = os.environ.get("GEMINI_MODEL") or pick_model(key)
    print("model:", model, flush=True)
    for pdir in sorted(p for p in (ROOT / "problems").iterdir() if p.is_dir()):
        file = next((pdir / "reference").glob("*.java")).name
        package = f"javareview.{pdir.name.lower()}"
        provided = "\n\n".join(f.read_text(encoding="utf-8") for f in sorted(pdir.glob("provided/*.java"))) or "(none)"
        prompt = PROMPT.format(file=file, package=package, problem=(pdir / "problem.md").read_text(encoding="utf-8"),
                               provided=provided)
        for i in range(1, a.attempts + 1):
            out = ROOT / "generated" / (model + (f"-{a.tag}" if a.tag else "")) / pdir.name / f"a{i}" / file
            if out.exists():
                continue
            code = ask(key, model, prompt, a.temperature)
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_text(code, encoding="utf-8")
            print(pdir.name, f"a{i}", "saved", flush=True)
            time.sleep(4)
    print("done", flush=True)


if __name__ == "__main__":
    main()
