#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build
javac --release 17 -encoding UTF-8 -d build src/*.java
jar --create --file GuitarEmpire.jar --main-class Main -C build .
echo 'GuitarEmpire.jar erstellt.'
