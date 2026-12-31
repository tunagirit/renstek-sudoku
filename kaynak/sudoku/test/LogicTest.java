package com.renstek.sudoku;

import java.util.*;

public class LogicTest {
    static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
    public static void main(String[] a) {
        final int each = Integer.parseInt(a[0]);
        List<int[]> jobs = new ArrayList<int[]>();
        for (int k = 0; k < Grid.KINDS; k++) for (int l = 0; l < Grid.levels(k); l++) jobs.add(new int[]{k, l});
        StringBuffer[] out = new StringBuffer[jobs.size()];
        java.util.stream.IntStream.range(0, jobs.size()).parallel().forEach(j -> {
            int k = jobs.get(j)[0], l = jobs.get(j)[1];
            long worst = 0, sum = 0; int[] ranks = new int[6]; int least = 999, most = 0, noHint = 0, hints = 0, longest = 0;
            for (int seed = 0; seed < each; seed++) {
                long t = System.nanoTime(); Maker m = new Maker(k, l, seed); t = (System.nanoTime() - t) / 1000000;
                worst = Math.max(worst, t); sum += t; ranks[m.rank]++;
                int g = 0; for (int v : m.givens) if (v != 0) g++;
                least = Math.min(least, g); most = Math.max(most, g);
                Solver s = new Solver(m.grid, null);
                check(s.count(m.givens, 2, 1000000) == 1 && !s.gaveUp && Arrays.equals(s.first, m.solution), "tek çözüm değil " + k + "," + l + "," + seed);
                for (int[] u : m.grid.units) { int b = 0; for (int c : u) b |= 1 << m.solution[c] - 1; check(b == m.grid.full, "birim bozuk"); }
                for (int c = 0; c < m.grid.cages.length; c++) { int q = 0, b = 0; for (int i : m.grid.cages[c]) { q += m.solution[i]; b |= 1 << m.solution[i]; } check(q == m.grid.sums[c] && Integer.bitCount(b) == m.grid.cages[c].length, "kafes bozuk"); }
                if (seed == 0) { Maker again = new Maker(k, l, seed); check(Arrays.equals(again.givens, m.givens), "tohum tutmadı"); }
                // İpucuyla sonuna kadar oyna; hiçbir adım doğru sayıyı silmemeli
                int[] v = m.givens.clone();
                while (true) {
                    int empty = -1; for (int i = 0; i < v.length; i++) if (v[i] == 0) empty = i;
                    if (empty < 0) break;
                    Logic.Step[] h = new Logic(m.grid, v).hint(); hints++;
                    if (h == null) { noHint++; v[empty] = m.solution[empty]; continue; }
                    longest = Math.max(longest, h.length);
                    for (Logic.Step s2 : h) for (int o : s2.out) check((s2.digits >> m.solution[o] - 1 & 1) == 0, "ipucu doğru adayı sildi, teknik " + s2.tech);
                    Logic.Step e = h[h.length - 1]; check(m.solution[e.cell] == e.digit, "ipucu yanlış"); v[e.cell] = e.digit;
                }
            }
            out[j] = new StringBuffer(String.format("tür %d zorluk %d  ort %4d ms  en çok %5d ms  sayı %d-%d  düzey %s  açıklamasız ipucu %d/%d  en uzun %d", k, l, sum / each, worst, least, most, Arrays.toString(ranks), noHint, hints, longest));
        });
        for (StringBuffer b : out) System.out.println(b);
    }
}
