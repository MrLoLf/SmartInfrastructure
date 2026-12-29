#!/usr/bin/env bash
# Build and server-test the root Fabric 1.21.1 tree.
set -euo pipefail
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk}"
./gradlew build --console=plain
mkdir -p run && printf 'eula=true\n' > run/eula.txt
timeout 150 ./gradlew runServer --console=plain > /tmp/si-server-test.log 2>&1 || true
grep -E 'Done \([0-9.]+s\)' run/logs/latest.log | head -1
