"""Run every generated solution against the tests; write results.json next to them."""
import json
import sys
from pathlib import Path

from run import ROOT, run

base = Path(sys.argv[1])
rows = []
for pdir in sorted(p for p in base.iterdir() if p.is_dir()):
    for att in sorted(a for a in pdir.iterdir() if a.is_dir()):
        r = run(pdir.name, att)
        r["attempt"] = att.name
        rows.append(r)
        status = "PASS" if r["compiled"] and r["passed"] == r["total"] else ("NO COMPILE" if not r["compiled"] else "FAIL")
        detail = ", ".join(f["test"] for f in r["failed"]) if r["compiled"] else "; ".join(r["compile_errors"][:2])
        print(f"{pdir.name} {att.name}: {status} {r['passed']}/{r['total']} {detail}", flush=True)
(base / "results.json").write_text(json.dumps(rows, indent=1))
ok = sum(r["compiled"] and r["passed"] == r["total"] for r in rows)
print(f"{ok}/{len(rows)} solutions pass every test")
