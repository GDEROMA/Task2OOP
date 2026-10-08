#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p test-out
javac -encoding UTF-8 --release 17 -d test-out src/Main.java src/com/cgvsu/bezier/*.java test/com/cgvsu/bezier/*.java
java -Djava.awt.headless=true -cp test-out com.cgvsu.bezier.BezierCurveTest
java -Djava.awt.headless=true -cp test-out com.cgvsu.bezier.CurvePanelTest
