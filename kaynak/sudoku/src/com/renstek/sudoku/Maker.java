package com.renstek.sudoku;

import java.util.Random;

/** Tek çözümlü bulmaca üretir. Aynı tohum her cihazda aynı bulmacayı verir. */
final class Maker {
    // Türe ve zorluğa göre bırakılacak en az sayı
    private static final int[][] GIVENS = {
            {42, 34, 29, 26, 22}, {30, 18, 6, 2, 0}, {38, 29, 22, 18, 14}, {8, 6, 4}, {20, 15, 11, 8},
            {90, 76, 66, 60, 54}, {42, 34, 28, 23, 19}, {38, 29, 22, 18, 14}};
    private static final int[] LOW = {1, 1, 2, 3, 4}, HIGH = {1, 2, 3, 4, 5}, TRIES = {12, 12, 24, 40, 50};

    Grid grid;
    int[] givens, solution;
    int rank;

    Maker(int kind, int level, long seed) {
        Random r = new Random(seed * 31 + kind * 7919L + level * 104729L);
        int tries = kind == Grid.MINI4 || kind == Grid.MINI6 ? 1 : kind == Grid.BIG ? Math.min(6, TRIES[level]) : TRIES[level];
        int best = 99;
        for (int t = 0; t < tries && best > 0; t++) {
            Grid g = fill(kind, level, r);
            int[] v = dig(g, r, GIVENS[kind][level]);
            int rate = new Logic(g, v).rate();
            int off = rate < LOW[level] ? LOW[level] - rate : rate > HIGH[level] ? (rate - HIGH[level]) * 2 : 0;
            if (off >= best) continue;
            best = off;
            grid = g;
            givens = v;
            solution = full;
            rank = rate;
        }
    }

    private int[] full;

    private Grid fill(int kind, int level, Random r) {
        while (true) {
            int[] region = Grid.boxes(kind);
            if (kind == Grid.JIGSAW) bend(region, r);
            Grid g = new Grid(kind, region, null, null);
            Solver s = new Solver(g, r);
            if (s.count(new int[g.cells], 1, 400) == 0) continue;
            full = s.first;
            return kind == Grid.KILLER ? cages(region, level, r) : g;
        }
    }

    private int[] dig(Grid g, Random r, int least) {
        int[] v = full.clone(), order = shuffled(g.cells, r);
        Solver s = new Solver(g, null);
        int left = g.cells;
        for (int k = 0; k < order.length && left > least; k++) {
            int c = order[k], old = v[c];
            v[c] = 0;
            if (s.count(v, 2, g.n == 12 ? 300 : 1500) == 1 && !s.gaveUp) left--;
            else v[c] = old;
        }
        return v;
    }

    static int[] shuffled(int n, Random r) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            int j = r.nextInt(i + 1);
            a[i] = a[j];
            a[j] = i;
        }
        return a;
    }

    /** Kutuların sınırından hücre takas ederek düzensiz bölgeler yapar; bölgeler bitişik kalır. */
    private static void bend(int[] region, Random r) {
        for (int done = 0, guard = 0; done < 60 && guard < 20000; guard++) {
            int a = r.nextInt(81), b = r.nextInt(81), ra = region[a], rb = region[b];
            if (ra == rb || !touches(region, a, rb) || !touches(region, b, ra)) continue;
            region[a] = rb;
            region[b] = ra;
            if (joined(region, ra) && joined(region, rb)) done++;
            else {
                region[a] = ra;
                region[b] = rb;
            }
        }
    }

    private static boolean touches(int[] region, int c, int id) {
        int x = c % 9;
        return x > 0 && region[c - 1] == id || x < 8 && region[c + 1] == id || c > 8 && region[c - 9] == id || c < 72 && region[c + 9] == id;
    }

    static boolean joined(int[] region, int id) {
        int[] stack = new int[400];
        boolean[] seen = new boolean[81];
        int top = 0, count = 0;
        for (int i = 0; i < 81 && top == 0; i++) if (region[i] == id) stack[top++] = i;
        while (top > 0) {
            int c = stack[--top];
            if (seen[c]) continue;
            seen[c] = true;
            count++;
            int x = c % 9;
            if (x > 0 && region[c - 1] == id) stack[top++] = c - 1;
            if (x < 8 && region[c + 1] == id) stack[top++] = c + 1;
            if (c > 8 && region[c - 9] == id) stack[top++] = c - 9;
            if (c < 72 && region[c + 9] == id) stack[top++] = c + 9;
        }
        return count == 9;
    }

    private Grid cages(int[] region, int level, Random r) {
        int[] cage = new int[81], sums = new int[81], order = shuffled(81, r);
        for (int i = 0; i < 81; i++) cage[i] = -1;
        int k = 0, most = level < 2 ? 3 : 4;
        for (int o = 0; o < 81; o++) {
            int c = order[o];
            if (cage[c] >= 0) continue;
            int want = 2 + r.nextInt(most - 1), size = 1, used = 1 << full[c];
            cage[c] = k;
            sums[k] = full[c];
            for (int guard = 0; size < want && guard < 12; guard++) {
                // Kafesten rastgele bir komşuya uzan
                int from = r.nextInt(81), tries = 0;
                while (cage[from] != k && tries++ < 81) from = (from + 1) % 81;
                int dir = r.nextInt(4), x = from % 9, to = dir == 0 && x > 0 ? from - 1 : dir == 1 && x < 8 ? from + 1 : dir == 2 && from > 8 ? from - 9 : dir == 3 && from < 72 ? from + 9 : -1;
                if (to < 0 || cage[to] >= 0 || (used >> full[to] & 1) != 0) continue;
                cage[to] = k;
                used |= 1 << full[to];
                sums[k] += full[to];
                size++;
            }
            k++;
        }
        return new Grid(Grid.KILLER, region, cage, Grid.head(sums, k));
    }
}
