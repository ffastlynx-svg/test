#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build
rm -rf build/classes
mkdir -p build/classes
javac --release 11 -encoding UTF-8 -d build/classes HousePrices.java DistributedPrices.java
jar --create --file build/app.jar --main-class DistributedPrices -C build/classes .
