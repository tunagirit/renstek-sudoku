package com.renstek.sudoku;

/** Bir tablonun biçimi: boyut, bölgeler, ek kurallar, kafesler. Sayıları tutmaz. */
final class Grid {
    static final int CLASSIC = 0, KILLER = 1, DIAGONAL = 2, MINI4 = 3, MINI6 = 4, BIG = 5, JIGSAW = 6, HYPER = 7, KINDS = 8;
    static final int ROW = 0, COL = 1, BOX = 2, DIAG = 3, EXTRA = 4, CAGE = 5;

    final int kind, n, cells, full, boxW, boxH;
    final int[] region;
    /** Hücre → kafes numarası; Killer dışında null. */
    final int[] cageOf;
    final int[] sums;
    final int[][] cages;
    /** Her sayının bir kez bulunduğu gruplar. */
    final int[][] units;
    final int[] unitType;
    final int[][] unitsOf, peers;
    /** Hyper türünde gölgeli, X türünde köşegen hücreler. */
    final boolean[] shaded;

    static int size(int kind) {
        return kind == MINI4 ? 4 : kind == MINI6 ? 6 : kind == BIG ? 12 : 9;
    }

    static int levels(int kind) {
        return kind == MINI4 ? 3 : kind == MINI6 ? 4 : 5;
    }

    static int[] boxes(int kind) {
        int n = size(kind), bw = n == 4 ? 2 : n == 12 ? 4 : 3, bh = n / bw;
        int[] r = new int[n * n];
        for (int i = 0; i < r.length; i++) r[i] = i / n / bh * (n / bw) + i % n / bw;
        return r;
    }

    Grid(int kind, int[] region, int[] cageOf, int[] sums) {
        this.kind = kind;
        n = size(kind);
        cells = n * n;
        full = (1 << n) - 1;
        boxW = n == 4 ? 2 : n == 12 ? 4 : 3;
        boxH = n / boxW;
        this.region = region;
        this.cageOf = cageOf;
        this.sums = sums;
        shaded = new boolean[cells];
        int extra = kind == DIAGONAL ? 2 : kind == HYPER ? 4 : 0;
        units = new int[3 * n + extra][n];
        unitType = new int[units.length];
        int[] at = new int[units.length];
        for (int i = 0; i < cells; i++) {
            int y = i / n, x = i % n;
            put(y, i, at, ROW);
            put(n + x, i, at, COL);
            put(2 * n + region[i], i, at, BOX);
            if (kind == DIAGONAL) {
                if (x == y) put(3 * n, i, at, DIAG);
                if (x + y == n - 1) put(3 * n + 1, i, at, DIAG);
                shaded[i] = x == y || x + y == n - 1;
            }
            if (kind == HYPER && x % 4 != 0 && y % 4 != 0) {
                put(3 * n + y / 4 * 2 + x / 4, i, at, EXTRA);
                shaded[i] = true;
            }
        }
        int cageCount = sums == null ? 0 : sums.length;
        cages = new int[cageCount][];
        for (int k = 0; k < cageCount; k++) {
            int c = 0;
            for (int i = 0; i < cells; i++) if (cageOf[i] == k) c++;
            cages[k] = new int[c];
            c = 0;
            for (int i = 0; i < cells; i++) if (cageOf[i] == k) cages[k][c++] = i;
        }
        unitsOf = new int[cells][];
        peers = new int[cells][];
        int[] tmp = new int[cells];
        for (int i = 0; i < cells; i++) {
            int c = 0;
            for (int u = 0; u < units.length; u++) if (has(units[u], i)) tmp[c++] = u;
            unitsOf[i] = head(tmp, c);
            boolean[] p = new boolean[cells];
            for (int k = 0; k < c; k++) for (int j = 0; j < n; j++) p[units[unitsOf[i][k]][j]] = true;
            if (cageOf != null) for (int j = 0; j < cages[cageOf[i]].length; j++) p[cages[cageOf[i]][j]] = true;
            p[i] = false;
            c = 0;
            for (int j = 0; j < cells; j++) if (p[j]) tmp[c++] = j;
            peers[i] = head(tmp, c);
        }
    }

    private void put(int unit, int cell, int[] at, int type) {
        units[unit][at[unit]++] = cell;
        unitType[unit] = type;
    }

    static boolean has(int[] a, int v) {
        for (int i = 0; i < a.length; i++) if (a[i] == v) return true;
        return false;
    }

    static int[] head(int[] a, int count) {
        int[] r = new int[count];
        System.arraycopy(a, 0, r, 0, count);
        return r;
    }

    boolean sees(int a, int b) {
        return a != b && has(peers[a], b);
    }

    static int bits(int m) {
        int c = 0;
        while (m != 0) {
            m &= m - 1;
            c++;
        }
        return c;
    }

    /** Tek bitlik maskenin sayısı. */
    static int digit(int m) {
        int d = 0;
        while (m != 0) {
            m >>= 1;
            d++;
        }
        return d;
    }

    /** Kafeste kalan hücrelere girebilecek sayıların birleşimi. */
    static int cageDigits(int count, int sum, int banned, int available) {
        int all = 0;
        for (int m = 0; m < 512; m++) {
            if ((m & banned) != 0 || (m & ~available) != 0 || BITS[m] != count || SUM[m] != sum) continue;
            all |= m;
        }
        return all;
    }

    private static final int[] BITS = new int[512], SUM = new int[512];

    static {
        for (int m = 0; m < 512; m++) for (int d = 0; d < 9; d++) if ((m >> d & 1) != 0) {
            BITS[m]++;
            SUM[m] += d + 1;
        }
    }
}
