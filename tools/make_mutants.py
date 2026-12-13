"""Create known-wrong solutions by applying one classic mistake to a reference solution.
Each mutant must fail at least one test (checked by tools/validate.py)."""
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
M = {
 "P01": {
  "evicts_most_recent": ("LruCache.java", "Node<K, V> lru = tail.prev;", "Node<K, V> lru = head.next;"),
  "get_does_not_refresh": ("LruCache.java", "        if (n == null) return null;\n        moveToFront(n);", "        if (n == null) return null;"),
 },
 "P02": {
  "lock_in_argument_order": ("Bank.java", "locks[Math.min(from, to)], second = locks[Math.max(from, to)]", "locks[from], second = locks[to]"),
  "total_without_locks": ("Bank.java", "            for (; locked < locks.length; locked++) locks[locked].lock();\n", ""),
 },
 "P03": {
  "notify_instead_of_notifyAll": ("BoundedBuffer.java", "        notifyAll();", "        notify();", "all"),
  "if_instead_of_while": ("BoundedBuffer.java", "while (items.size() == capacity) wait();", "if (items.size() == capacity) wait();"),
 },
 "P04": {
  "truncates_refill_each_call": ("TokenBucket.java", "tokens = Math.min(capacity, tokens + elapsed * refillPerNano);",
                                 "tokens = Math.min(capacity, tokens + Math.floor(elapsed * refillPerNano));"),
  "not_synchronized": ("TokenBucket.java", "public synchronized boolean tryAcquire", "public boolean tryAcquire"),
 },
 "P05": {
  "ties_unbroken": ("SalesReport.java", "\n                            .thenComparing(Map.Entry.comparingByKey()))", ")"),
  "keeps_non_positive": ("SalesReport.java", "                    .filter(e -> e.getValue().signum() > 0)\n", ""),
 },
 "P06": {
  "touching_not_merged": ("Intervals.java", "i.start() <= out.get(out.size() - 1).end()", "i.start() < out.get(out.size() - 1).end()"),
  "subtraction_comparator": ("Intervals.java", "sorted.sort(Comparator.comparingInt(Interval::start));", "sorted.sort((a, b) -> a.start() - b.start());"),
 },
 "P07": {
  "unterminated_reports_end_line": ("Csv.java", 'throw new CsvException("unterminated quoted field", quoteStartLine);',
                                    'throw new CsvException("unterminated quoted field", line);'),
  "closes_reader": ("Csv.java", "        return records;\n    }\n}", "        reader.close();\n        return records;\n    }\n}"),
 },
 "P08": {
  "no_snapshot": ("EventBus.java", "synchronized (this) { snapshot = new ArrayList<>(entries); }", "snapshot = entries;"),
  "exact_type_only": ("EventBus.java", "if (!e.type.isInstance(event)) continue;", "if (e.type != event.getClass()) continue;"),
 },
 "P09": {
  "interrupt_flag_lost": ("Retry.java", "                    Thread.currentThread().interrupt();\n", ""),
  "no_suppressed": ("Retry.java", "                    earlier.forEach(e::addSuppressed);\n", ""),
 },
 "P10": {
  "no_shutdown": ("WordCount.java", "        } finally {\n            pool.shutdownNow();\n        }",
                                               "        } finally {\n        }"),
  "merge_drops_counts": ("WordCount.java", "f.get().forEach((w, n) -> total.merge(w, n, Long::sum));",
                          "f.get().forEach((w, n) -> total.merge(w, n, (a, b) -> a));"),
 },
}

for problem, mutants in M.items():
    for name, (file, old, new, *mode) in mutants.items():
        src = (ROOT / "problems" / problem / "reference" / file).read_text()
        assert src.count(old) == 1 or (mode and src.count(old) > 1), (problem, name)
        d = ROOT / "problems" / problem / "mutants" / name
        d.mkdir(parents=True, exist_ok=True)
        (d / file).write_text(src.replace(old, new))
print("mutants written")
