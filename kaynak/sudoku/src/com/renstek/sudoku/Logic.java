package com.renstek.sudoku;

import java.util.ArrayList;

/** İnsan gibi çözer: her adımın adı, nedeni ve dayandığı önceki adımlar bellidir. */
final class Logic {
    static final int ONLY = 0, PLACE = 1, SUM = 2, LOCKED = 3, PAIR = 4, TRIPLE = 5, HIDDEN_PAIR = 6, FISH = 7,
            HIDDEN_TRIPLE = 8, WING = 9;
    private static final int[] RANK = {1, 1, 1, 2, 2, 3, 3, 3, 4, 4};

    static final class Step {
        int tech, unitType = -1, unitNo, digits, cell = -1, digit;
        /** Nedeni gösteren hücreler ve aday silinen hücreler. */
        int[] why, out = new int[0];
        int[] unit = new int[0];
        // Adımın dayandığı eksik adaylar: hücre, maske, hücre, maske…
        final ArrayList needs = new ArrayList();
        boolean used;
    }

    private final Grid g;
    private final int[] cand, base;
    final int[] val;
    private final int[][] by;
    private final ArrayList steps = new ArrayList();
    int rank;

    Logic(Grid g, int[] values) {
        this.g = g;
        val = values.clone();
        cand = candidates(g, values);
        base = cand.clone();
        by = new int[g.cells][g.n];
    }

    static int[] candidates(Grid g, int[] v) {
        int[] c = new int[g.cells];
        for (int i = 0; i < c.length; i++) {
            if (v[i] != 0) continue;
            c[i] = g.full;
            for (int j = 0; j < g.peers[i].length; j++) if (v[g.peers[i][j]] != 0) c[i] &= ~(1 << v[g.peers[i][j]] - 1);
        }
        return c;
    }

    /** Sonuna kadar çözer; 1-4 en zor adımın düzeyi, 5 bu yöntemlerle çözülmüyor. */
    int rate() {
        while (true) {
            Step s = next();
            if (s == null) break;
            apply(s);
        }
        for (int i = 0; i < val.length; i++) if (val[i] == 0) return 5;
        return rank;
    }

    /** İlk sayıya ulaştıran adımlar; gereksizler atılır. Bulunamazsa null. */
    Step[] hint() {
        while (true) {
            Step s = next();
            if (s == null) return null;
            if (s.cell < 0) {
                apply(s);
                continue;
            }
            mark(s);
            ArrayList l = new ArrayList();
            for (int i = 0; i < steps.size(); i++) if (((Step) steps.get(i)).used) l.add(steps.get(i));
            l.add(s);
            return (Step[]) l.toArray(new Step[l.size()]);
        }
    }

    private void mark(Step s) {
        for (int i = 0; i < s.needs.size(); i += 2) {
            int c = ((Integer) s.needs.get(i)).intValue(), m = ((Integer) s.needs.get(i + 1)).intValue() & base[c];
            for (int d = 0; d < g.n; d++) {
                if ((m >> d & 1) == 0 || by[c][d] == 0) continue;
                Step p = (Step) steps.get(by[c][d] - 1);
                if (p.used) continue;
                p.used = true;
                mark(p);
            }
        }
    }

    private void apply(Step s) {
        rank = Math.max(rank, RANK[s.tech]);
        steps.add(s);
        if (s.cell >= 0) {
            val[s.cell] = s.digit;
            cand[s.cell] = 0;
            int bit = 1 << s.digit - 1;
            for (int j = 0; j < g.peers[s.cell].length; j++) cand[g.peers[s.cell][j]] &= ~bit;
            return;
        }
        for (int i = 0; i < s.out.length; i++) {
            int c = s.out[i], m = cand[c] & s.digits;
            for (int d = 0; d < g.n; d++) if ((m >> d & 1) != 0) by[c][d] = steps.size();
            cand[c] &= ~s.digits;
        }
    }

    private Step next() {
        Step s = hiddenSingle();
        if (s == null) s = nakedSingle();
        if (s == null) s = cage();
        if (s == null) s = locked();
        if (s == null) s = naked(2);
        if (s == null) s = naked(3);
        if (s == null) s = hidden(2);
        if (s == null) s = fish(2);
        if (s == null) s = hidden(3);
        if (s == null) s = fish(3);
        if (s == null) s = wing();
        return s;
    }

    private void need(Step s, int cell, int mask) {
        if (val[cell] != 0) return;
        s.needs.add(new Integer(cell));
        s.needs.add(new Integer(mask & ~cand[cell]));
    }

    private Step inUnit(int tech, int u) {
        Step s = new Step();
        s.tech = tech;
        s.unit = g.units[u];
        s.unitType = g.unitType[u];
        s.unitNo = u < g.n ? u + 1 : u < 2 * g.n ? u - g.n + 1 : 0;
        return s;
    }

    private Step hiddenSingle() {
        for (int pass = 0; pass < 2; pass++) for (int u = 0; u < g.units.length; u++) {
            // Kutu içinde aramak göze daha kolay gelir
            if (g.unitType[u] == Grid.BOX != (pass == 0)) continue;
            int once = 0, twice = 0;
            int[] c = g.units[u];
            for (int j = 0; j < c.length; j++) {
                twice |= once & cand[c[j]];
                once |= cand[c[j]];
            }
            int single = once & ~twice;
            if (single == 0) continue;
            int bit = single & -single;
            Step s = inUnit(ONLY, u);
            s.digit = Grid.digit(bit);
            for (int j = 0; j < c.length; j++) if ((cand[c[j]] & bit) != 0) s.cell = c[j];
                else need(s, c[j], bit);
            s.why = blockers(c, s.digit);
            return s;
        }
        return null;
    }

    /** Birimin boş hücrelerine bu sayıyı yasaklayan, tahtada duran sayılar. */
    private int[] blockers(int[] unit, int digit) {
        int[] t = new int[g.cells];
        int k = 0;
        for (int i = 0; i < g.cells; i++) {
            if (val[i] != digit) continue;
            for (int j = 0; j < unit.length; j++) if (val[unit[j]] == 0 && g.sees(i, unit[j])) {
                t[k++] = i;
                break;
            }
        }
        return Grid.head(t, k);
    }

    private Step nakedSingle() {
        for (int i = 0; i < g.cells; i++) {
            if (cand[i] == 0 || (cand[i] & cand[i] - 1) != 0) continue;
            Step s = new Step();
            s.tech = PLACE;
            s.cell = i;
            s.digit = Grid.digit(cand[i]);
            s.why = new int[0];
            need(s, i, g.full);
            return s;
        }
        return null;
    }

    private Step cage() {
        for (int k = 0; k < g.cages.length; k++) {
            int[] c = g.cages[k];
            int used = 0, sum = g.sums[k], open = 0, avail = 0, out = 0;
            for (int j = 0; j < c.length; j++) if (val[c[j]] != 0) {
                used |= 1 << val[c[j]] - 1;
                sum -= val[c[j]];
            } else {
                open++;
                avail |= cand[c[j]];
            }
            if (open == 0) continue;
            int ok = Grid.cageDigits(open, sum, used, avail);
            int[] t = new int[c.length];
            for (int j = 0; j < c.length; j++) if ((cand[c[j]] & ~ok) != 0) t[out++] = c[j];
            if (out == 0) continue;
            Step s = new Step();
            s.tech = SUM;
            s.unitType = Grid.CAGE;
            s.unitNo = g.sums[k];
            s.unit = s.why = c;
            s.digits = avail & ~ok;
            s.out = Grid.head(t, out);
            for (int j = 0; j < c.length; j++) need(s, c[j], g.full);
            return s;
        }
        return null;
    }

    private Step eliminate(Step s, int mask, boolean[] skip, int[] seenByAll) {
        int[] t = new int[g.cells];
        int k = 0;
        for (int i = 0; i < g.cells; i++) {
            if (skip[i] || (cand[i] & mask) == 0) continue;
            boolean all = true;
            for (int j = 0; j < seenByAll.length && all; j++) all = g.sees(i, seenByAll[j]);
            if (all) t[k++] = i;
        }
        if (k == 0) return null;
        s.digits = mask;
        s.out = Grid.head(t, k);
        return s;
    }

    private Step locked() {
        for (int u = 0; u < g.units.length; u++) for (int d = 0; d < g.n; d++) {
            int[] c = g.units[u], t = new int[g.n];
            int k = 0;
            for (int j = 0; j < c.length; j++) if ((cand[c[j]] >> d & 1) != 0) t[k++] = c[j];
            if (k < 2 || k > 4) continue;
            Step s = inUnit(LOCKED, u);
            s.why = Grid.head(t, k);
            boolean[] skip = new boolean[g.cells];
            for (int j = 0; j < c.length; j++) skip[c[j]] = true;
            if (eliminate(s, 1 << d, skip, s.why) == null) continue;
            for (int j = 0; j < c.length; j++) need(s, c[j], 1 << d);
            return s;
        }
        return null;
    }

    /** k hücrede toplam k aday: bu sayılar gruptaki diğer hücrelerden silinir. */
    private Step naked(int size) {
        int groups = g.units.length + g.cages.length;
        for (int u = 0; u < groups; u++) {
            boolean isCage = u >= g.units.length;
            int[] c = isCage ? g.cages[u - g.units.length] : g.units[u];
            int[] open = open(c);
            if (open.length <= size) continue;
            int[] pick = start(size);
            do {
                int m = 0;
                for (int j = 0; j < size; j++) m |= cand[open[pick[j]]];
                if (Grid.bits(m) != size) continue;
                int[] w = new int[size];
                boolean[] skip = new boolean[g.cells];
                for (int j = 0; j < size; j++) skip[w[j] = open[pick[j]]] = true;
                Step s = isCage ? new Step() : inUnit(0, u);
                s.tech = size == 2 ? PAIR : TRIPLE;
                if (isCage) {
                    s.unitType = Grid.CAGE;
                    s.unitNo = g.sums[u - g.units.length];
                    s.unit = c;
                }
                s.why = w;
                if (eliminate(s, m, skip, w) == null) continue;
                for (int j = 0; j < size; j++) need(s, w[j], g.full);
                return s;
            } while (advance(pick, open.length));
        }
        return null;
    }

    /** k sayı yalnızca k hücrede: o hücrelerin diğer adayları silinir. */
    private Step hidden(int size) {
        for (int u = 0; u < g.units.length; u++) {
            int[] c = g.units[u];
            int left = 0;
            for (int j = 0; j < c.length; j++) left |= cand[c[j]];
            int[] ds = new int[Grid.bits(left)];
            for (int d = 0, k = 0; d < g.n; d++) if ((left >> d & 1) != 0) ds[k++] = d;
            if (ds.length <= size) continue;
            int[] pick = start(size);
            do {
                int m = 0, k = 0;
                for (int j = 0; j < size; j++) m |= 1 << ds[pick[j]];
                int[] w = new int[c.length], out = new int[c.length];
                int o = 0;
                for (int j = 0; j < c.length; j++) if ((cand[c[j]] & m) != 0) {
                    w[k++] = c[j];
                    if ((cand[c[j]] & ~m) != 0) out[o++] = c[j];
                }
                if (k != size || o == 0) continue;
                Step s = inUnit(size == 2 ? HIDDEN_PAIR : HIDDEN_TRIPLE, u);
                s.why = Grid.head(w, k);
                s.out = Grid.head(out, o);
                s.digits = g.full & ~m;
                for (int j = 0; j < c.length; j++) if (!Grid.has(s.why, c[j])) need(s, c[j], m);
                return s;
            } while (advance(pick, ds.length));
        }
        return null;
    }

    /** X-Wing ve Swordfish. */
    private Step fish(int size) {
        for (int side = 0; side < 2; side++) for (int d = 0; d < g.n; d++) {
            int[] lines = new int[g.n], where = new int[g.n];
            int k = 0;
            for (int a = 0; a < g.n; a++) {
                int m = 0;
                for (int b = 0; b < g.n; b++) if ((cand[side == 0 ? a * g.n + b : b * g.n + a] >> d & 1) != 0) m |= 1 << b;
                int bits = Grid.bits(m);
                if (bits < 2 || bits > size) continue;
                lines[k] = a;
                where[k++] = m;
            }
            if (k < size) continue;
            int[] pick = start(size);
            do {
                int m = 0;
                for (int j = 0; j < size; j++) m |= where[pick[j]];
                if (Grid.bits(m) != size) continue;
                int[] w = new int[g.cells], out = new int[g.cells];
                int wn = 0, on = 0;
                for (int a = 0; a < g.n; a++) {
                    boolean mine = false;
                    for (int j = 0; j < size; j++) if (lines[pick[j]] == a) mine = true;
                    for (int b = 0; b < g.n; b++) {
                        int i = side == 0 ? a * g.n + b : b * g.n + a;
                        if ((m >> b & 1) == 0 || (cand[i] >> d & 1) == 0) continue;
                        if (mine) w[wn++] = i;
                        else out[on++] = i;
                    }
                }
                if (on == 0) continue;
                Step s = new Step();
                s.tech = FISH;
                s.unitType = side == 0 ? Grid.ROW : Grid.COL;
                s.digits = 1 << d;
                s.why = Grid.head(w, wn);
                s.out = Grid.head(out, on);
                for (int j = 0; j < size; j++) for (int b = 0; b < g.n; b++)
                    need(s, side == 0 ? lines[pick[j]] * g.n + b : b * g.n + lines[pick[j]], 1 << d);
                return s;
            } while (advance(pick, k));
        }
        return null;
    }

    /** XY-Wing: ortadaki iki adaylı hücre hangi sayı olursa olsun kollardan biri z olur. */
    private Step wing() {
        for (int p = 0; p < g.cells; p++) {
            if (Grid.bits(cand[p]) != 2) continue;
            int[] near = g.peers[p];
            for (int a = 0; a < near.length; a++) {
                int A = cand[near[a]];
                if (Grid.bits(A) != 2 || Grid.bits(A & cand[p]) != 1) continue;
                int z = A & ~cand[p], other = cand[p] & ~A | z;
                for (int b = a + 1; b < near.length; b++) {
                    if (cand[near[b]] != other) continue;
                    Step s = new Step();
                    s.tech = WING;
                    s.why = new int[]{p, near[a], near[b]};
                    boolean[] skip = new boolean[g.cells];
                    skip[p] = true;
                    if (eliminate(s, z, skip, new int[]{near[a], near[b]}) == null) continue;
                    for (int j = 0; j < 3; j++) need(s, s.why[j], g.full);
                    return s;
                }
            }
        }
        return null;
    }

    private int[] open(int[] c) {
        int[] t = new int[c.length];
        int k = 0;
        for (int j = 0; j < c.length; j++) if (cand[c[j]] != 0) t[k++] = c[j];
        return Grid.head(t, k);
    }

    private static int[] start(int size) {
        int[] p = new int[size];
        for (int i = 0; i < size; i++) p[i] = i;
        return p;
    }

    private static boolean advance(int[] p, int n) {
        int i = p.length - 1;
        while (i >= 0 && p[i] == n - p.length + i) i--;
        if (i < 0) return false;
        p[i]++;
        for (int j = i + 1; j < p.length; j++) p[j] = p[j - 1] + 1;
        return true;
    }
}
