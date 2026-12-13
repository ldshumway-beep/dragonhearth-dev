#!/usr/bin/env bash
# Build ServerBot.jar (plain Java 21, no libraries). Needs JDK 21.
set -euo pipefail
cd "$(dirname "$0")"
rm -rf ./build && mkdir -p build
javac --release 21 -encoding UTF-8 -d build $(find src -name '*.java')
jar cfm ServerBot.jar MANIFEST.MF -C build .
echo "built ServerBot.jar"
