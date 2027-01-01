#!/usr/bin/env bash
# Benchmark harness (PRD §2 UPGRADE): times a clean Kotlin compile.
# Usage: scripts/bench-build.sh  → prints elapsed seconds for :app:compileDebugKotlin
set -euo pipefail
cd "$(dirname "$0")/.."
export ANDROID_HOME="${ANDROID_HOME:-/home/kira/android-sdk}"
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
GRADLE="${GRADLE:-$HOME/.gradle/wrapper/dists/gradle-9.1.0-bin/966f9274/gradle-9.1.0/bin/gradle}"
START=$(date +%s)
"$GRADLE" :app:compileDebugKotlin --offline --no-daemon --max-workers=1 --rerun-tasks -q
END=$(date +%s)
echo "clean-kotlin-compile: $((END-START))s"