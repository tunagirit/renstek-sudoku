package com.renstek.sudoku;

import java.util.Random;

/** Hızlı arama: çözüm sayar ya da rastgele dolu tablo üretir. */
final class Solver {
    private final Grid g;
    private final Random random;
    private int budget, found, limit;
    int[] first;
    /** Arama sınırına takıldıysa sonuç kesin değildir. */
    boolean gaveUp;

    Solver(Grid g, Random random) {
        this.g = g;
        this.random = random;
    }

    int count(int[] givens, int limit, int budget) {
        this.limit = limit;
        this.budget = budget;
        found = 0;
        first = null;
        gaveUp = false;
        int[] c = new int[g.cells];
        for (int i = 0; i < c.length; i++) c[i] = g.full;
        for (int i = 0; i < c.length; i++) if (givens[i] != 0 && !assign(c, i, 1 << givens[i] - 1)) return 0;
        search(c);
        return found;
    }

    private void search(int[] c) {
        if (--budget < 0) {
            gaveUp = true;
            return;
        }
        if (g.cages.length > 0 && !cages(c)) return;
        int best = -1, least = 99, ties = 0;
        for (int i = 0; i < c.length; i++) {
            int b = Grid.bits(c[i]);
            if (b < 2 || b > least) continue;
            if (b < least) {
                least = b;
                best = i;
                ties = 1;
            } else if (random != null && random.nextInt(++ties) == 0) best = i;
        }
        if (best < 0) {
            if (found++ == 0) {
                first = new int[c.length];
                for (int i = 0; i < c.length; i++) first[i] = Grid.digit(c[i]);
            }
            return;
        }
        int start = random == null ? 0 : random.nextInt(g.n);
        for (int k = 0; k < g.n; k++) {
            int bit = 1 << (start + k) % g.n;
            if ((c[best] & bit) == 0) continue;
            int[] next = new int[c.length];
            System.arraycopy(c, 0, next, 0, c.length);
            if (assign(next, best, bit)) search(next);
            if (found >= limit || gaveUp) return;
        }
    }

    private boolean assign(int[] c, int cell, int bit) {
        if ((c[cell] & bit) == 0) return false;
        int others = c[cell] & ~bit;
        if (others == 0) {
            int[] p = g.peers[cell];
            for (int i = 0; i < p.length; i++) if ((c[p[i]] & bit) != 0 && !remove(c, p[i], bit)) return false;
            return true;
        }
        return remove(c, cell, others);
    }

    private boolean remove(int[] c, int cell, int mask) {
        mask &= c[cell];
        if (mask == 0) return true;
        int left = c[cell] &= ~mask;
        if (left == 0) return false;
        if ((left & left - 1) == 0) {
            int[] p = g.peers[cell];
            for (int i = 0; i < p.length; i++) if ((c[p[i]] & left) != 0 && !remove(c, p[i], left)) return false;
        }
        int[] us = g.unitsOf[cell];
        for (int k = 0; k < us.length; k++) {
            int[] u = g.units[us[k]];
            int once = 0, twice = 0;
            for (int j = 0; j < u.length; j++) {
                twice |= once & c[u[j]];
                once |= c[u[j]];
            }
            if ((mask & ~once) != 0) return false;
            int single = mask & once & ~twice;
            if (single == 0) continue;
            for (int j = 0; j < u.length; j++) {
                int s = c[u[j]] & single;
                if (s == 0 || c[u[j]] == s) continue;
                if ((s & s - 1) != 0 || !assign(c, u[j], s)) return false;
            }
        }
        return true;
    }

    private boolean cages(int[] c) {
        boolean again = true;
        while (again) {
            again = false;
            for (int k = 0; k < g.cages.length; k++) {
                int[] cage = g.cages[k];
                int used = 0, sum = g.sums[k], open = 0, avail = 0;
                for (int j = 0; j < cage.length; j++) {
                    int m = c[cage[j]];
                    if ((m & m - 1) == 0) {
                        used |= m;
                        sum -= Grid.digit(m);
                    } else {
                        open++;
                        avail |= m;
                    }
                }
                if (open == 0) {
                    if (sum != 0) return false;
                    continue;
                }
                int ok = Grid.cageDigits(open, sum, used, avail);
                if (ok == 0) return false;
                for (int j = 0; j < cage.length; j++) {
                    int m = c[cage[j]];
                    if ((m & m - 1) == 0 || (m & ~ok) == 0) continue;
                    if (!remove(c, cage[j], m & ~ok)) return false;
                    again = true;
                }
            }
        }
        return true;
    }
}
