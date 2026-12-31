package com.renstek.sudoku;

import java.util.*;

public class GameTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    static String state(Game g) { return Arrays.toString(g.val) + Arrays.toString(g.notes); }
    public static void main(String[] a) {
        for (int k = 0; k < Grid.KINDS; k++) {
            Maker m = new Maker(k, 1, 5); Game g = new Game(m.grid, 1, m.givens, m.solution); Random r = new Random(k);
            List<String> past = new ArrayList<String>(); past.add(state(g));
            for (int i = 0; i < 300; i++) {
                int c = r.nextInt(g.grid.cells), d = 1 + r.nextInt(g.grid.n), what = r.nextInt(4);
                String was = state(g);
                int res = what == 0 ? g.enter(c, d, true, true) : what == 1 ? g.erase(c) : what == 2 && i % 40 == 0 ? (g.fillNotes() ? 1 : 0) : g.enter(c, m.solution[c] % g.grid.n + 1, false, true);
                check(g.fixed(c) ? g.val[c] == m.givens[c] : true, "sabit hücre değişti");
                if (!state(g).equals(was)) past.add(state(g)); else check(res == 0, "değişmeden sonuç");
            }
            Game h = Game.load(g.save()); check(h != null && state(h).equals(state(g)) && h.save().equals(g.save()), "kayıt tutmadı " + k);
            for (Game q : new Game[]{g}) {
                int i = past.size() - 1; while (q.canUndo()) { q.step(true); check(state(q).equals(past.get(--i)), "geri al"); }
                check(i == 0, "geri al eksik"); while (q.canRedo()) { q.step(false); check(state(q).equals(past.get(++i)), "ileri al"); }
                check(i == past.size() - 1, "ileri al eksik");
            }
            g.restart(); int last = 0; for (int c = 0; c < g.grid.cells; c++) if (!g.fixed(c)) last = g.enter(c, m.solution[c], false, true);
            check(last == Game.SOLVED && g.done, "bitmedi");
        }
        for (String s : new String[]{"", "1", "2;0;", "1;0;0;0;0;0;0;0;;1,2;"}) check(Game.load(s) == null, "bozuk kayıt açıldı");
        System.out.println("oyun testleri tamam");
    }
}
