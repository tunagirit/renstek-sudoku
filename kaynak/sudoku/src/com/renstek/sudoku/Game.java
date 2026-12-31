package com.renstek.sudoku;

import java.util.ArrayList;

/** Oynanan bulmaca: girişler, notlar, geri/ileri alma, kayıt. Ekranı bilmez. */
final class Game {
    static final int NOTHING = 0, PLACED = 1, WRONG = 2, NOTED = 3, ERASED = 4, SOLVED = 5;

    final Grid grid;
    final int level;
    final int[] givens, solution, val, notes;
    /** Günlük bulmacanın günü, serbest oyunda boş. */
    String day = "";
    long time;
    int mistakes, hints;
    boolean done, lost;
    private final ArrayList undo = new ArrayList(), redo = new ArrayList();
    private int[] before;

    Game(Grid grid, int level, int[] givens, int[] solution) {
        this.grid = grid;
        this.level = level;
        this.givens = givens;
        this.solution = solution;
        val = givens.clone();
        notes = new int[grid.cells];
    }

    boolean fixed(int c) {
        return givens[c] != 0;
    }

    boolean wrong(int c) {
        return val[c] != 0 && val[c] != solution[c];
    }

    /** Uzman ve Usta üç hatada biter. */
    boolean limited() {
        return level >= 3;
    }

    /** Tahta doluysa yanlış hücre sayısı, değilse 0. */
    int wrongWhenFull() {
        int n = 0;
        for (int i = 0; i < val.length; i++) {
            if (val[i] == 0) return 0;
            if (wrong(i)) n++;
        }
        return n;
    }

    int left(int digit) {
        int k = grid.n;
        for (int i = 0; i < val.length; i++) if (val[i] == digit) k--;
        return k;
    }

    int cageLeft(int cage) {
        int s = grid.sums[cage];
        for (int j = 0; j < grid.cages[cage].length; j++) s -= val[grid.cages[cage][j]];
        return s;
    }

    private void open() {
        before = new int[grid.cells * 2];
        System.arraycopy(val, 0, before, 0, grid.cells);
        System.arraycopy(notes, 0, before, grid.cells, grid.cells);
    }

    /** Değişen hücreleri tek hamle olarak yazar. */
    private boolean close() {
        int n = 0, size = grid.cells;
        for (int i = 0; i < size; i++) if (before[i] != val[i] || before[size + i] != notes[i]) n++;
        if (n == 0) return false;
        int[] m = new int[n * 5];
        n = 0;
        for (int i = 0; i < size; i++) {
            if (before[i] == val[i] && before[size + i] == notes[i]) continue;
            m[n++] = i;
            m[n++] = before[i];
            m[n++] = before[size + i];
            m[n++] = val[i];
            m[n++] = notes[i];
        }
        undo.add(m);
        if (undo.size() > 500) undo.remove(0);
        redo.clear();
        return true;
    }

    int enter(int c, int digit, boolean note, boolean cleanNotes) {
        if (done || lost || c < 0 || fixed(c)) return NOTHING;
        open();
        int bit = 1 << digit - 1;
        if (note) {
            if (val[c] != 0) return NOTHING;
            notes[c] ^= bit;
            close();
            return NOTED;
        }
        if (val[c] == digit) return NOTHING;
        val[c] = digit;
        notes[c] = 0;
        boolean ok = digit == solution[c];
        // Yanlış sayıda da silinir; yoksa duran notlar hatayı belli eder
        if (cleanNotes) for (int i = 0; i < grid.peers[c].length; i++) notes[grid.peers[c][i]] &= ~bit;
        close();
        if (!ok) {
            mistakes++;
            return WRONG;
        }
        for (int i = 0; i < val.length; i++) if (val[i] != solution[i]) return PLACED;
        done = true;
        return SOLVED;
    }

    int erase(int c) {
        if (done || lost || c < 0 || fixed(c)) return NOTHING;
        open();
        val[c] = 0;
        notes[c] = 0;
        return close() ? ERASED : NOTHING;
    }

    boolean fillNotes() {
        if (done || lost) return false;
        open();
        int[] c = Logic.candidates(grid, val);
        System.arraycopy(c, 0, notes, 0, c.length);
        return close();
    }

    void restart() {
        open();
        for (int i = 0; i < val.length; i++) {
            val[i] = givens[i];
            notes[i] = 0;
        }
        undo.clear();
        redo.clear();
        time = 0;
        mistakes = hints = 0;
        done = lost = false;
    }

    boolean canUndo() {
        return !undo.isEmpty() && !done && !lost;
    }

    boolean canRedo() {
        return !redo.isEmpty() && !done && !lost;
    }

    /** Hamleyi geri ya da ileri alır; değişen ilk hücreyi döndürür, yoksa -1. */
    int step(boolean back) {
        if (back ? !canUndo() : !canRedo()) return -1;
        ArrayList from = back ? undo : redo;
        int[] m = (int[]) from.remove(from.size() - 1);
        for (int i = 0; i < m.length; i += 5) {
            val[m[i]] = m[i + (back ? 1 : 3)];
            notes[m[i]] = m[i + (back ? 2 : 4)];
        }
        (back ? redo : undo).add(m);
        return m[0];
    }

    /** Hücrenin tamamladığı birimler; bitiş parlaması için. */
    boolean unitDone(int u) {
        int[] c = grid.units[u];
        int m = 0;
        // Çözüme bakılmaz; bakılsa parlamaması yanlışı belli ederdi
        for (int i = 0; i < c.length; i++) if (val[c[i]] != 0) m |= 1 << val[c[i]] - 1;
        return m == grid.full;
    }

    String save() {
        StringBuffer b = new StringBuffer("1;");
        b.append(grid.kind).append(';').append(level).append(';').append(time).append(';').append(mistakes).append(';')
                .append(hints).append(';').append(done ? 1 : 0).append(';').append(lost ? 1 : 0).append(';').append(day).append(';');
        write(b, givens);
        write(b, solution);
        write(b, val);
        write(b, notes);
        write(b, grid.region);
        write(b, grid.cageOf);
        write(b, grid.sums);
        for (int k = 0; k < 2; k++) {
            ArrayList l = k == 0 ? undo : redo;
            int from = Math.max(0, l.size() - 200);
            b.append(l.size() - from).append(';');
            for (int i = from; i < l.size(); i++) write(b, (int[]) l.get(i));
        }
        return b.toString();
    }

    private static void write(StringBuffer b, int[] a) {
        if (a != null) for (int i = 0; i < a.length; i++) {
            if (i > 0) b.append(',');
            b.append(a[i]);
        }
        b.append(';');
    }

    /** Bozuk ya da eski kayıtta null döner. */
    static Game load(String s) {
        try {
            In in = new In(s);
            if (!in.next().equals("1")) return null;
            int kind = in.num(), level = in.num();
            long time = Long.parseLong(in.next());
            int mistakes = in.num(), hints = in.num(), done = in.num(), lost = in.num();
            String day = in.next();
            int[] givens = in.list(), solution = in.list(), val = in.list(), notes = in.list(), region = in.list(), cage = in.list(), sums = in.list();
            Game g = new Game(new Grid(kind, region, cage, sums), level, givens, solution);
            int size = g.grid.cells;
            if (givens.length != size || solution.length != size || val.length != size || notes.length != size) return null;
            System.arraycopy(val, 0, g.val, 0, size);
            System.arraycopy(notes, 0, g.notes, 0, size);
            g.time = time;
            g.mistakes = mistakes;
            g.hints = hints;
            g.done = done == 1;
            g.lost = lost == 1 && g.limited();
            // Sınırsız başlanan eski kayıt bir hak daha alır
            if (!g.lost && !g.done && g.limited()) g.mistakes = Math.min(2, mistakes);
            g.day = day;
            for (int k = 0; k < 2; k++) for (int i = in.num(); i > 0; i--) (k == 0 ? g.undo : g.redo).add(in.list());
            return g;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static final class In {
        private final String s;
        private int at;

        In(String s) {
            this.s = s;
        }

        String next() {
            int e = s.indexOf(';', at);
            String r = s.substring(at, e);
            at = e + 1;
            return r;
        }

        int num() {
            return Integer.parseInt(next());
        }

        int[] list() {
            String t = next();
            if (t.length() == 0) return null;
            int n = 1;
            for (int i = 0; i < t.length(); i++) if (t.charAt(i) == ',') n++;
            int[] r = new int[n];
            int from = 0;
            for (int i = 0; i < n; i++) {
                int e = t.indexOf(',', from);
                r[i] = Integer.parseInt(e < 0 ? t.substring(from) : t.substring(from, e));
                from = e + 1;
            }
            return r;
        }
    }
}
