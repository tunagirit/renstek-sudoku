#!/bin/sh
# Oyun kurallarını bilgisayarda dener: sh kaynak/test.sh [bulmaca sayısı]
cd "$(dirname "$0")" && J="$HOME/Android/jdk17/bin" && O=../dist/kaynak/test && mkdir -p $O
"$J/javac" -encoding UTF-8 -Xlint:none -nowarn -d $O sudoku/src/com/renstek/sudoku/{Grid,Solver,Logic,Maker}.java $(ls sudoku/src/com/renstek/sudoku/Game.java 2>/dev/null) sudoku/test/*.java || exit 1
"$J/java" -Dstdout.encoding=UTF-8 -cp $O com.renstek.sudoku.GameTest && "$J/java" -ea -Dstdout.encoding=UTF-8 -cp $O com.renstek.sudoku.LogicTest ${1:-10}
