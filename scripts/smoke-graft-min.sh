#!/usr/bin/env bash
# From a SEPARATE JVM, call ProducerClient over WS to localhost producer node.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
LISTENER="$ROOT/listener"
LOG="${1:-/workspace/conversions/sample-spring-amqp-test.log}"
export PRODUCER_GRAFT_HOST="${PRODUCER_GRAFT_HOST:-ws://localhost:19380/ws}"

if [ ! -d "$LISTENER/target/classes" ]; then
  mvn -f "$ROOT/pom.xml" -pl listener -am package -DskipTests -q
fi

CP_FILE="$(mktemp)"
mvn -f "$LISTENER/pom.xml" -q -DincludeScope=compile dependency:build-classpath -Dmdep.outputFile="$CP_FILE"
CP="$LISTENER/target/classes:$(cat "$CP_FILE")"
rm -f "$CP_FILE"

mkdir -p /tmp/smoke-amqp-classes
rm -f /tmp/smoke-amqp-classes/*.class
javac -cp "$CP" -d /tmp/smoke-amqp-classes "$ROOT/scripts/SmokeRemote.java"

{
  echo "==== graftcode-min smoke $(date -Is) UTC / $(TZ=Europe/Warsaw date -Is) PT ===="
  echo "caller will be a separate JVM; producer gg must already be up on 19380"
  ss -tlnp 2>/dev/null | awk '/19380|19381/' || true
  echo "--- gg processes (19380) ---"
  ps -eo pid,cmd | awk '/gg --runtime/ && /19380/ && !/awk/'
  echo "--- invoke ---"
  java -cp "/tmp/smoke-amqp-classes:$CP" SmokeRemote
  echo "--- producer node log (pid lines) ---"
  grep -a "producer pid=\|bootstrapping original ProducerService\|sendToTopic\|sendToDirect\|Sending message" \
    /tmp/gg-logs/producer.gg.log | tail -30 || true
} 2>&1 | tee "$LOG"
