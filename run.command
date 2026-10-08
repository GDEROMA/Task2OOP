#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 --release 17 -d out src/Main.java src/com/cgvsu/bezier/*.java
java -cp out Main
