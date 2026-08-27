#!/usr/bin/env bash
# From a SEPARATE JVM, call ListenerFacade over WS to localhost listener node.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PRODUCER="$ROOT/producer"
LOG="${1:-/workspace/conversions/sample-spring-amqp-test.log}"
export LISTENER_GRAFT_HOST="${LISTENER_GRAFT_HOST:-ws://localhost:19380/ws}"

if [ ! -d "$PRODUCER/target/classes" ]; then
  mvn -f "$ROOT/pom.xml" -pl producer -am package -DskipTests -q
fi

CP_FILE="$(mktemp)"
mvn -f "$PRODUCER/pom.xml" -q -DincludeScope=compile dependency:build-classpath -Dmdep.outputFile="$CP_FILE"
CP="$PRODUCER/target/classes:$(cat "$CP_FILE")"
rm -f "$CP_FILE"

mkdir -p /tmp/smoke-amqp-classes
rm -f /tmp/smoke-amqp-classes/*.class
javac -cp "$CP" -d /tmp/smoke-amqp-classes "$ROOT/scripts/SmokeRemote.java"

{
  echo "==== graftcode-min smoke $(date -Is) UTC / $(TZ=Europe/Warsaw date -Is) PT ===="
  echo "caller will be a separate JVM; listener gg must already be up on 19380"
  ss -tlnp 2>/dev/null | awk '/19380|19381/' || true
  echo "--- gg processes ---"
  ps -eo pid,cmd | awk '/gg --runtime/ && !/awk/'
  echo "--- invoke ---"
  java -cp "/tmp/smoke-amqp-classes:$CP" SmokeRemote
  echo "--- listener node log (pid lines) ---"
  grep -a "listener pid=\|onTopicMessage\|onDirectMessage\|Type enabled\|Websocket" /tmp/gg-logs/listener.gg.log | tail -30 || true
} 2>&1 | tee "$LOG"
