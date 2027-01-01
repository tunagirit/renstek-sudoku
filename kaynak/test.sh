#!/bin/bash
# Oyun kurallarını bilgisayarda dener: bash kaynak/test.sh [sudoku bulmaca sayısı]
cd "$(dirname "$0")" && J="$HOME/Android/jdk17/bin" && O=../dist/kaynak/test && mkdir -p $O
"$J/javac" -encoding UTF-8 -Xlint:none -nowarn -d $O sudoku/src/com/renstek/sudoku/{Grid,Solver,Logic,Maker,Game}.java sudoku/test/*.java solitaire/src/com/renstek/solitaire/{Board,Solver,Game}.java solitaire/test/*.java || exit 1
J="$J/java -ea -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp $O"
$J com.renstek.solitaire.GameTest solitaire/assets/desteler.bin & P=$!
$J com.renstek.sudoku.GameTest && $J com.renstek.sudoku.LogicTest ${1:-10} && wait $P
