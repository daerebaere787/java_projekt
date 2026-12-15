#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
javac --release 17 -encoding UTF-8 -d out src/*.java tests/*.java
for test in GameTest ExpansionTest Version4Test Version5Test Version6Test Version7Test Version8Test Version9Test; do
  java -Djava.awt.headless=true -cp out "$test"
done
