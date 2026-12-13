"""The tests are only as good as the bugs they catch: every reference must pass, every mutant must fail."""
import sys
from pathlib import Path

from run import ROOT, run

bad = 0
for pdir in sorted(p for p in (ROOT / "problems").iterdir() if p.is_dir()):
    r = run(pdir.name)
    line = f"{pdir.name}: reference {r['passed']}/{r['total']}"
    if r["passed"] != r["total"] or not r["total"]:
        bad += 1
        line += "  REFERENCE FAILS " + str(r["failed"])
    for m in sorted((pdir / "mutants").glob("*")):
        mr = run(pdir.name, m)
        if mr["compiled"] and mr["passed"] == mr["total"]:
            bad += 1
            line += f"\n    mutant {m.name}: NOT CAUGHT"
        else:
            caught_by = [f["test"] for f in mr["failed"]] or mr.get("compile_errors", ["?"])
            line += f"\n    mutant {m.name}: caught by {', '.join(caught_by)}"
    print(line, flush=True)
sys.exit(1 if bad else 0)
