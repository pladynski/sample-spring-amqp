#!/usr/bin/env bash
# Host producer as a Graftcode node on 19380.
# ProducerFacade / ProducerService (counter + SampleMessage) live in THAT process.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
LOGDIR="${LOGDIR:-/tmp/gg-logs}"
mkdir -p "$LOGDIR"

kill_port() {
  local port="$1"
  local pids
  pids="$(ss -tlnp 2>/dev/null | awk -v p=":$port" '$4 ~ p {print}' | grep -oE 'pid=[0-9]+' | cut -d= -f2 | sort -u || true)"
  if [ -n "$pids" ]; then
    echo "killing leftover on port $port: $pids"
    kill -9 $pids 2>/dev/null || true
  fi
}

pkill -f "sample-spring-amqp/.*/.*-graft.jar" 2>/dev/null || true
kill_port 19380
kill_port 19381
sleep 1

assemble_graft_jar() {
  local dir="$ROOT/producer"
  local out="$dir/target/producer-graft.jar"
  mvn -f "$ROOT/pom.xml" -pl producer -am package -DskipTests -q 1>&2
  rm -rf "$dir/target/graft-lib"
  mvn -f "$ROOT/pom.xml" -pl producer -q \
    dependency:copy-dependencies -DoutputDirectory="$dir/target/graft-lib" -DincludeScope=runtime 1>&2
  python3 - "$dir/target/classes" "$dir/target/graft-lib" "$out" <<'PY2'
import os, sys, zipfile
from pathlib import Path
classes, lib, out = sys.argv[1], sys.argv[2], sys.argv[3]
seen = set()
os.makedirs(os.path.dirname(out), exist_ok=True)
with zipfile.ZipFile(out, "w") as dest:
    def add_file(arc, path):
        if arc in seen:
            return
        if arc.startswith("META-INF/") and arc.upper().endswith((".SF", ".DSA", ".RSA")):
            return
        seen.add(arc)
        dest.write(path, arc)
    for p in Path(classes).rglob("*"):
        if p.is_file():
            add_file(str(p.relative_to(classes)).replace("\\", "/"), p)
    for jar in sorted(Path(lib).glob("*.jar")):
        with zipfile.ZipFile(jar) as src:
            for info in src.infolist():
                if info.is_dir():
                    continue
                name = info.filename
                if name in seen:
                    continue
                if name.startswith("META-INF/") and name.upper().endswith((".SF", ".DSA", ".RSA")):
                    continue
                seen.add(name)
                dest.writestr(name, src.read(info))
print("assembled", out, file=sys.stderr)
PY2
  echo "$out"
}

echo "building producer graft jar..."
PRODUCER_JAR="$(assemble_graft_jar)"
echo "producer jar: $PRODUCER_JAR"
test -f "$PRODUCER_JAR"

: > "$LOGDIR/producer.gg.log"

nohup gg --runtime java \
  --modules "$PRODUCER_JAR" \
  --types pl.piomin.samples.amqp.producer.ProducerFacade \
  --port 19380 --httpPort 19381 \
  --GV=0 --GMA=0 --GSMU=0 \
  > "$LOGDIR/producer.gg.log" 2>&1 &
echo "producer gg pid=$!"

wait_ws() {
  local log="$1"
  local label="$2"
  local i
  for i in $(seq 1 90); do
    if grep -a -q "Websocket server is available" "$log" 2>/dev/null; then
      echo "$label ready"
      grep -a "Websocket server is available\|Type enabled" "$log" | tail -8
      return 0
    fi
    if grep -a -q "Error initializing" "$log" 2>/dev/null; then
      echo "$label failed to initialize" >&2
      tail -50 "$log" >&2
      return 1
    fi
    sleep 1
  done
  echo "$label did not become ready" >&2
  tail -50 "$log" >&2
  return 1
}

wait_ws "$LOGDIR/producer.gg.log" producer
