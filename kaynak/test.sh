#!/bin/bash
# Oyun kurallarını bilgisayarda dener: bash kaynak/test.sh [sudoku bulmaca sayısı]
cd "$(dirname "$0")" && J="$HOME/Android/jdk17/bin" && O=../dist/kaynak/test && mkdir -p $O
"$J/javac" -encoding UTF-8 -Xlint:none -nowarn -d $O sudoku/src/com/renstek/sudoku/{Grid,Solver,Logic,Maker,Game}.java sudoku/test/*.java solitaire/src/com/renstek/solitaire/{Board,Solver,Game}.java solitaire/test/*.java mahjong/src/com/renstek/mahjong/{Board,Game}.java mahjong/test/*.java wordboard/src/com/renstek/wordboard/{Words,Game,Board}.java wordboard/test/*.java backgammon/src/com/renstek/backgammon/{Board,Brain,Dice,Game}.java backgammon/test/*.java chess/src/com/renstek/chess/{Board,Brain,Puzzles,Game,Review,Past}.java chess/test/*.java gems/src/com/renstek/gems/{Board,Game}.java gems/test/*.java colorconnect/src/com/renstek/colorconnect/{Maker,Game}.java colorconnect/test/*.java || exit 1
J="$J/java -ea -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp $O"
$J com.renstek.solitaire.GameTest solitaire/assets/desteler.bin & P=$!
$J com.renstek.mahjong.GameTest & M=$!
$J com.renstek.wordboard.GameTest wordboard/assets & W=$!
$J com.renstek.backgammon.GameTest backgammon/assets/beyin.bin & T=$!
$J com.renstek.chess.GameTest chess/assets/bulmaca.bin & C=$!
$J com.renstek.chess.ReviewTest chess/assets/acilis.bin & R=$!
$J com.renstek.gems.GameTest & G=$!
$J com.renstek.colorconnect.GameTest colorconnect/assets/tohumlar.bin & K=$!
$J com.renstek.sudoku.GameTest && $J com.renstek.sudoku.LogicTest ${1:-10} && wait $P && wait $M && wait $W && wait $T && wait $C && wait $R && wait $G && wait $K
