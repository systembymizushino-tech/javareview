"""Download the test and benchmark libraries from Maven Central into lib/, verifying each jar's SHA-1."""
import hashlib
import urllib.request
from pathlib import Path

BASE = "https://repo1.maven.org/maven2"
JARS = [
    ("org/junit/platform", "junit-platform-console-standalone", "1.11.3"),   # JUnit 5 (Jupiter) + console launcher
    ("org/openjdk/jmh", "jmh-core", "1.37"),
    ("org/openjdk/jmh", "jmh-generator-annprocess", "1.37"),
    ("net/sf/jopt-simple", "jopt-simple", "5.0.4"),
    ("org/apache/commons", "commons-math3", "3.6.1"),
]
LIB = Path(__file__).resolve().parent.parent / "lib"
LIB.mkdir(exist_ok=True)
for group, artifact, version in JARS:
    name = f"{artifact}-{version}.jar"
    url = f"{BASE}/{group}/{artifact}/{version}/{name}"
    data = urllib.request.urlopen(url, timeout=120).read()
    expected = urllib.request.urlopen(url + ".sha1", timeout=60).read().decode().split()[0]
    actual = hashlib.sha1(data).hexdigest()
    if actual != expected:
        raise SystemExit(f"{name}: checksum mismatch")
    (LIB / name).write_bytes(data)
    print(f"{name}: {len(data)} bytes, sha1 ok")
print("done")
