"""Compile one problem's provided types + a solution + the tests, run JUnit 5, return per-test results.

  python tools/run.py P01 [solution_dir]     (solution_dir defaults to problems/P01/reference)
  python tools/run.py all                    run every reference solution"""
import json
import shutil
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LIB = ROOT / "lib"
JUNIT = LIB / "junit-platform-console-standalone-1.11.3.jar"


def run(problem, solution_dir=None, timeout=300):
    pdir = ROOT / "problems" / problem
    solution_dir = Path(solution_dir) if solution_dir else pdir / "reference"
    sources = sorted(pdir.glob("provided/*.java")) + sorted(Path(solution_dir).glob("*.java"))
    tests = sorted(pdir.glob("tests/*.java"))
    with tempfile.TemporaryDirectory() as tmp:
        out, rep = Path(tmp) / "classes", Path(tmp) / "reports"
        c = subprocess.run(["javac", "-d", str(out), "-cp", str(JUNIT), "--release", "21", "-Xlint:none",
                            *map(str, sources + tests)], capture_output=True, text=True)
        if c.returncode != 0:
            errors = [l for l in c.stderr.splitlines() if "error:" in l]
            return {"problem": problem, "compiled": False, "compile_errors": errors[:10], "passed": 0, "total": 0,
                    "failed": []}
        try:
            subprocess.run(["java", "-jar", str(JUNIT), "execute", "--class-path", str(out),
                            "--select-package", f"javareview.{problem.lower()}", "--reports-dir", str(rep),
                            "--disable-banner", "--details=none"],
                           capture_output=True, text=True, timeout=timeout)
        except subprocess.TimeoutExpired:
            return {"problem": problem, "compiled": True, "timed_out": True, "passed": 0, "total": 0, "failed": ["<timeout>"]}
        cases = []
        for f in rep.glob("TEST-*.xml"):
            cases += list(ET.parse(f).getroot().iter("testcase"))
        failed = []
        for case in cases:
            bad = case.find("failure") if case.find("failure") is not None else case.find("error")
            if bad is not None:
                msg = (bad.get("message") or bad.get("type") or "").strip().splitlines()
                failed.append({"test": case.get("name").removesuffix("()"), "message": (msg[0] if msg else "")[:200]})
        return {"problem": problem, "compiled": True, "passed": len(cases) - len(failed), "total": len(cases),
                "failed": failed}


if __name__ == "__main__":
    if sys.argv[1] == "all":
        ok = True
        for p in sorted(d.name for d in (ROOT / "problems").iterdir() if d.is_dir()):
            r = run(p)
            ok &= r["passed"] == r["total"] > 0
            print(f"{p}: {r['passed']}/{r['total']}", "" if not r["failed"] else r["failed"], r.get("compile_errors", ""))
        sys.exit(0 if ok else 1)
    print(json.dumps(run(*sys.argv[1:]), indent=1))
