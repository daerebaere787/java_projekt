#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build
javac --release 17 -encoding UTF-8 -d build src/*.java
jar --create --file GuitarEmpire.jar --main-class Main -C build . -C assets guitar -C assets music -C licenses MUSIC.md -C licenses soundfont-source/COPYRIGHT.txt -C licenses soundfont-source/GPL-2.txt
echo 'GuitarEmpire.jar erstellt.'
