package com.renstek.sudoku;

import android.app.Activity;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.KeyEvent;
import renstek.core.Feel;
import renstek.core.Shell;

/** Sudoku'nun bütün ekranları (B Karo tasarımı). */
final class App extends Shell {
    static final String VERSION = "0.2.4";
    private static final int TYPES = 10;
    private static final int LEVELS = 10, DAILY = 11, LOST = 12, MAKING = 13;
    private static final int KIND = 100, LEVEL = 101, DAY = 102, RESUME = 103, CELL = 104, DIGIT = 105, TOOL = 106, RESTART = 107, FILL = 108, HINT_NEXT = 109, AGAIN = 110, STAT = 111;
    private static final int UNDO = 0, REDO = 1, NOTE = 2, HINT = 3, ERASE = 4;
    private static final String[] SLOT = {"oyun.txt", "gunluk0.txt", "gunluk1.txt"};
    private static final int TIMER = 5, BLIND = 6;
    private static final String[] SETTING = {"mode", "dark", "language", "sound", "haptic", "timer", "blind"};
    private static final int[] REWARD = {10, 20, 35, 50, 80};
    // Mağaza: vurgu rengi, tahta biçimi, rakam stili
    private static final int COLOR = 0, SHAPE = 1, DIGITS = 2;
    private static final String[] GOODS = {"accent", "shape", "digits"};
    private static final int[][] PRICE = {{0, 300, 300, 400, 400, 500, 500, 600, 600, 800, 1000, 1500}, {0, 500, 500, 800, 1000, 1500},
            {0, 300, 400, 400, 500, 600, 600, 700, 800, 1000, 1200, 1500}};
    // Renk körü modları: vurgu ve hata rengi, açık ve koyu zeminde. Kırmızı-yeşil ayrımına hiç güvenilmez
    private static final int[][] SAFE = {null, {0xFF0072B2, 0xFF8A5A00, 0xFFF0B429}, {0xFF0072B2, 0xFFA34700, 0xFFFF9A3D}, {0xFF009E8E, 0xFFC4162A, 0xFFFF8C96}, {0xFF7A7A82, 0xFF000000, 0xFFFFFFFF}};
    private static final int TILE = 0, SQUARE = 1, ROUND = 2, CIRCLE = 3, LEAF = 4, LINES = 5;
    private static final int BADGES = 10;

    private final Path del = path("M 9 6 L 20 6 L 20 18 L 9 18 L 3 12 Z M 12 10 L 16 14 M 16 10 L 12 14"), pen = path("M 4 20 L 5 15 L 16 4 L 20 8 L 9 19 Z"),
            form = path("M 4 4 L 10 4 L 10 10 L 4 10 Z M 14 4 L 20 4 L 20 10 L 14 10 Z M 4 14 L 10 14 L 10 20 L 4 20 Z M 14 14 L 20 14 L 20 20 L 14 20 Z"),
            five = path("M 16.500 4 L 9 4 L 8 11.500 C 11 9 17.500 9.500 17.500 15 C 17.500 21.500 9 21.500 7 18");
    private final Path[] kindIcon = {path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 9 3 L 9 21 M 15 3 L 15 21 M 3 9 L 21 9 M 3 15 L 21 15"),
            path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 7 7 L 12 7 L 12 12 L 7 12 Z M 16 7 L 17.500 7 L 17.500 17.500 L 7 17.500 L 7 16 L 16 16 Z"),
            path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 3 3 L 21 21 M 21 3 L 3 21"), path("M 6 6 L 18 6 L 18 18 L 6 18 Z M 12 6 L 12 18 M 6 12 L 18 12"),
            path("M 5 5 L 19 5 L 19 19 L 5 19 Z M 12 5 L 12 19 M 5 9.700 L 19 9.700 M 5 14.300 L 19 14.300"),
            path("M 2 2 L 22 2 L 22 22 L 2 22 Z M 7 2 L 7 22 M 12 2 L 12 22 M 17 2 L 17 22 M 2 8.700 L 22 8.700 M 2 15.300 L 22 15.300"),
            path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 10 3 L 10 8 L 7 8 L 7 14 L 13 14 L 13 21 M 13 14 L 16 14 L 16 9 L 21 9"),
            path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 7 7 L 10.500 7 L 10.500 10.500 L 7 10.500 Z M 13.500 7 L 17 7 L 17 10.500 L 13.500 10.500 Z M 7 13.500 L 10.500 13.500 L 10.500 17 L 7 17 Z M 13.500 13.500 L 17 13.500 L 17 17 L 13.500 17 Z")};

    private int statKind, making;

    private final Game[] slots = new Game[3];
    private int slot;
    private Game game;
    private int kind, sel = -1;
    /** Hücre seçili değilken tuşundan seçilip tahtada vurgulanan sayı; yoksa 0. */
    private int mark;
    private boolean noteMode, dirty;
    private float[] pop = new float[144], glow = new float[144];
    private Logic.Step[] hint;
    private int hintAt, hintCell = -1, hintDigit;
    private boolean hintWrong;
    // Kazanma panelinde gösterilenler
    private int wonCoins, wonBadges;
    private boolean wonBest;

    private int hi, same, err, errBack;
    private final Typeface[] faces = new Typeface[12];
    private Typeface digitFace;

    // Tahtanın bu karedeki yeri
    private float bx, by, cs, gap, half;
    private final Path cages = new Path();
    private String cageKey = "";

    private final Runnable saver = new Runnable() {
        public void run() {
            if (!dirty || game == null) return;
            dirty = false;
            store.later(SLOT[slot], game.save());
        }
    };

    App(Activity a) {
        super(a, "sudoku", VERSION, new int[] {R.raw.dugme, R.raw.rakam, R.raw.not, R.raw.hata, R.raw.tamam, R.raw.bitti}, SETTING,
                new int[] {0, 0, 0, 1, 1, 1, 0}, new int[] {3, 2, -1, 0, 0, 0, 5}, new int[] {3, 2, 2});
        sells(GOODS, PRICE, new Path[] {drop, form, five});
        for (int i = 0; i < 3; i++) slots[i] = Game.load(store.load(SLOT[i]));
        kind = store.num("kind", 0);
        slot = store.num("slot", 0);
        statKind = kind;
        style();
    }

    private String badge(int i) {
        return i > 0 && i < 4 ? t("badgeN", i == 1 ? "10" : i == 2 ? "50" : "100", "") : t("badge" + i);
    }

    private String rule(int k) {
        return k == Grid.CLASSIC ? t("ruleN", "1-9", "3x3") : k == Grid.MINI4 ? t("ruleN", "1-4", "2x2") : k == Grid.MINI6 ? t("ruleN", "1-6", "3x2")
                : k == Grid.BIG ? t("ruleN", "1-12", "4x3") : t("rule" + k);
    }

    // --- görünüm ayarı ---

    protected void style() {
        super.style();
        int[] safe = SAFE[set[BLIND]];
        hi = mix(tile, accent, light ? .15f : .14f);
        same = mix(tile, accent, light ? .4f : .38f);
        err = light ? 0xFFC4162A : 0xFFFF8C96;
        errBack = light ? 0xFFFBD5D9 : 0xFF55242C;
        if (safe != null) {
            err = safe[light ? 1 : 2];
            errBack = mix(tile, err, light ? .22f : .3f);
        }
        digitFace = face(worn[DIGITS]);
    }

    /** Rakam stilleri; ilk kullanıldığında yüklenir. */
    private Typeface face(int i) {
        if (i == 0) return plain;
        if (faces[i] == null) faces[i] = Typeface.createFromAsset(activity.getAssets(), "r" + i + ".ttf");
        return faces[i];
    }

    protected void shown() {
        hint = null;
        hintCell = -1;
    }

    protected void closeSheet() {
        if (sheet == MAKING) making++;
        if (sheet == LOST) show(HOME);
        else super.closeSheet();
    }

    protected boolean modal() {
        return sheet == MAKING;
    }

    /** Oyunu kaydıyla birlikte siler. */
    protected void discard() {
        handler.removeCallbacks(saver);
        dirty = false;
        store.save(SLOT[slot], "");
        slots[slot] = game = null;
        sel = -1;
        show(HOME);
    }

    protected boolean undoStep() {
        if (hintCell < 0) return false;
        endHint();
        return true;
    }

    protected boolean ticking() {
        return game != null && !game.done && !game.lost;
    }

    protected int time() {
        return (int) game.time;
    }

    protected void passed(long ms) {
        game.time += ms;
        dirty = true;
    }

    private void changed() {
        dirty = true;
        handler.removeCallbacks(saver);
        handler.postDelayed(saver, 250);
    }

    protected void save() {
        handler.removeCallbacks(saver);
        if (!dirty || game == null) return;
        dirty = false;
        store.save(SLOT[slot], game.save());
    }

    /** Sürdürülecek oyun: önce son oynanan. */
    private int resumable() {
        for (int k = 0; k < 3; k++) {
            int s = (slot + k) % 3;
            if (slots[s] != null && !slots[s].done && !slots[s].lost) return s;
        }
        return -1;
    }

    private void enterGame(int s, Game g) {
        slot = s;
        slots[s] = game = g;
        kind = g.grid.kind;
        store.put("slot", s);
        store.put("kind", kind);
        statKind = kind;
        sel = -1;
        mark = 0;
        noteMode = false;
        pop = new float[g.grid.cells];
        glow = new float[g.grid.cells];
        cageKey = "";
        stopClock();
        changed();
        show(GAME);
    }

    private void make(final int s, final int k, final int level, final String day) {
        open(MAKING);
        final int token = ++making;
        final long seed = s == 0 ? System.currentTimeMillis() ^ System.identityHashCode(this) : Long.parseLong(day);
        Thread th = new Thread() {
            public void run() {
                final Maker m = new Maker(k, level, seed);
                handler.post(new Runnable() {
                    public void run() {
                        if (token != making) return;
                        Game g = new Game(m.grid, level, m.givens, m.solution);
                        g.day = day;
                        store.add("s" + k + level, 1);
                        enterGame(s, g);
                    }
                });
            }
        };
        th.setPriority(Thread.NORM_PRIORITY - 1);
        th.start();
    }

    // --- oyun hamleleri ---

    private void digit(int d) {
        if (hintCell >= 0) endHint();
        if (sel < 0) {
            mark = mark == d ? 0 : d;
            feel.play(Feel.TICK);
            return;
        }
        if (game.fixed(sel) || game.left(d) <= 0 && game.val[sel] != d && !noteMode) {
            feel.play(Feel.TICK);
            return;
        }
        boolean[] was = new boolean[game.grid.units.length];
        for (int u = 0; u < was.length; u++) was[u] = game.unitDone(u);
        int r = game.enter(sel, d, noteMode, true);
        if (r == Game.NOTHING) return;
        changed();
        if (r == Game.NOTED) {
            feel.play(Feel.NOTE);
            return;
        }
        pop[sel] = 1;
        // Sınırsız seviyede yanlış, sesle de belli edilmez
        if (r == Game.WRONG && game.limited()) {
            feel.play(Feel.ERROR);
            if (game.mistakes >= 3) {
                game.lost = true;
                open(LOST);
            }
            return;
        }
        boolean unit = false;
        for (int u = 0; u < was.length; u++) {
            if (was[u] || !game.unitDone(u)) continue;
            unit = true;
            for (int j = 0; j < game.grid.n; j++) glow[game.grid.units[u][j]] = 1;
        }
        if (r == Game.SOLVED) win();
        else feel.play(game.wrongWhenFull() > 0 ? Feel.ERROR : unit ? Feel.DONE : Feel.PLACE);
    }

    private void win() {
        sync();
        for (int i = 0; i < glow.length; i++) glow[i] = 1.6f;
        feel.play(Feel.WIN);
        int k = game.grid.kind, l = game.level;
        String id = "" + k + l;
        boolean daily = game.day.length() > 0;
        wonCoins = REWARD[l] * (daily ? 2 : 1) / (k == Grid.MINI4 ? 2 : 1);
        int best = store.num("b" + id, 0);
        wonBest = best == 0 || game.time < best;
        if (wonBest) store.put("b" + id, game.time);
        store.add("w" + id, 1);
        store.add("t" + id, game.time);
        if (daily) {
            String last = store.text("lastDay");
            if (!last.equals(game.day) && game.day.equals(today(0))) {
                store.put("streak", last.equals(today(1)) ? store.num("streak", 0) + 1 : 1);
                store.text("lastDay", game.day);
            }
        }
        int all = 0, types = 0;
        for (int a = 0; a < Grid.KINDS; a++) {
            int w = wins(a);
            all += w;
            if (w > 0) types++;
        }
        boolean[] got = {all >= 1, all >= 10, all >= 50, all >= 100, types == Grid.KINDS, game.mistakes == 0, game.hints == 0 && l == 3, l == 4,
                store.num("streak", 0) >= 7, k == Grid.CLASSIC && game.time < 300000};
        int have = store.num("badges", 0);
        wonBadges = 0;
        for (int i = 0; i < BADGES; i++) if (got[i] && (have >> i & 1) == 0) wonBadges |= 1 << i;
        store.put("badges", have | wonBadges);
        wonCoins += 50 * Grid.bits(wonBadges);
        store.add("coins", wonCoins);
        dirty = true;
        save();
        restartClock();
        final Game g = game;
        handler.postDelayed(new Runnable() {
            public void run() {
                if (screen == GAME && game == g && g.done) open(WON);
            }
        }, 1100);
    }

    private int wins(int k) {
        int w = 0;
        for (int l = 0; l < Grid.levels(k); l++) w += store.num("w" + k + l, 0);
        return w;
    }

    private void tool(int i) {
        if (game.done || game.lost) return;
        if (hintCell >= 0) endHint();
        if (i == NOTE) {
            noteMode = !noteMode;
            feel.play(Feel.TICK);
        } else if (i == HINT) hint();
        else if (i == ERASE) {
            if (sel < 0 || game.erase(sel) == Game.NOTHING) return;
            feel.play(Feel.NOTE);
            changed();
        } else {
            int c = game.step(i == UNDO);
            if (c < 0) return;
            sel = c;
            feel.play(Feel.NOTE);
            changed();
        }
    }

    private void hint() {
        feel.play(Feel.TICK);
        hintAt = 0;
        hint = null;
        hintWrong = false;
        for (int i = 0; i < game.val.length && !hintWrong; i++) if (game.wrong(i)) {
            hintWrong = true;
            hintCell = i;
        }
        if (!hintWrong) {
            hint = new Logic(game.grid, game.val).hint();
            if (hint != null) {
                hintCell = hint[hint.length - 1].cell;
                hintDigit = hint[hint.length - 1].digit;
            } else {
                int[] c = Logic.candidates(game.grid, game.val);
                int least = 99;
                for (int i = 0; i < c.length; i++) if (game.val[i] == 0 && Grid.bits(c[i]) < least) {
                    least = Grid.bits(c[i]);
                    hintCell = i;
                }
                hintDigit = game.solution[hintCell];
            }
        }
        sel = hint == null || hint.length == 1 ? hintCell : -1;
        game.hints++;
        slide = 0;
        changed();
    }

    private void hintNext() {
        if (hint != null && hintAt < hint.length - 1) {
            hintAt++;
            if (hintAt == hint.length - 1) sel = hintCell;
            feel.play(Feel.TICK);
            return;
        }
        int c = hintCell, d = hintDigit;
        boolean wrong = hintWrong;
        endHint();
        sel = c;
        if (wrong) {
            game.erase(c);
            feel.play(Feel.NOTE);
            changed();
        } else {
            noteMode = false;
            digit(d);
        }
    }

    private void endHint() {
        hint = null;
        hintCell = -1;
        hintWrong = false;
    }

    private String hintText() {
        if (hintWrong) return t("hWrong");
        if (hint == null) return t("hNone", "" + hintDigit, "");
        Logic.Step s = hint[hintAt];
        StringBuffer d = new StringBuffer();
        if (s.cell >= 0) d.append(s.digit);
        else for (int i = 0; i < game.grid.n; i++) if ((s.digits >> i & 1) != 0) d.append(d.length() > 0 ? ", " : "").append(i + 1);
        String u = "";
        if (s.unitType >= 0) u = t(s.unitType == Grid.BOX && game.grid.kind == Grid.JIGSAW ? "unit6" : "unit" + s.unitType, "" + s.unitNo, "");
        // Gizli ikili ve üçlüde sayılar değil kaç tane oldukları yazılır; çıplak ikili ve üçlü aynı metni kullanır
        if (s.tech == 6 || s.tech == 8) return t("h6", s.tech == 6 ? "2" : "3", u);
        return t("h" + (s.tech == 5 ? 4 : s.tech), d.toString(), u);
    }

    // --- dokunma ---

    protected boolean silent(int id) {
        return super.silent(id) || id == CELL || id == DIGIT || id == TOOL || id == HINT_NEXT;
    }

    protected void action(int id, int a) {
        switch (id) {
            case KIND:
                kind = a;
                store.put("kind", a);
                show(HOME);
                open(LEVELS);
                break;
            case LEVEL: make(0, kind, a, ""); break;
            case DAY: {
                Game g = slots[a + 1];
                String d = today(0);
                if (g != null && g.day.equals(d)) enterGame(a + 1, g);
                else make(a + 1, a == 0 ? Grid.CLASSIC : Grid.KILLER, 1, d);
                break;
            }
            case RESUME: enterGame(a, slots[a]); break;
            case CELL:
                if (hintCell >= 0) break;
                // Seçili hücreye yeniden dokununca seçim kalkar
                sel = sel == a ? -1 : a;
                mark = 0;
                break;
            case DIGIT: digit(a); break;
            case TOOL: tool(a); break;
            case HINT_NEXT:
                if (a == 0) endHint();
                else hintNext();
                break;
            case RESTART:
                endHint();
                game.restart();
                sel = -1;
                mark = 0;
                changed();
                closeAfterRestart();
                break;
            case FILL:
                closeSheet();
                if (game.fillNotes()) changed();
                break;
            case AGAIN:
                show(HOME);
                open(LEVELS);
                break;
            case STAT: statKind = a; break;
        }
    }

    private void closeAfterRestart() {
        sheet = NONE;
        stopClock();
        restartClock();
    }

    protected boolean key(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_BACK) return goBack();
        if (screen != GAME || sheet != NONE || game == null || hintCell >= 0) return false;
        int n = game.grid.n, dx = 0, dy = 0;
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_LEFT: dx = -1; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: dx = 1; break;
            case KeyEvent.KEYCODE_DPAD_UP: dy = -1; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: dy = 1; break;
            case KeyEvent.KEYCODE_DEL: tool(ERASE); return true;
            case KeyEvent.KEYCODE_N: tool(NOTE); return true;
            case KeyEvent.KEYCODE_Z: tool(UNDO); return true;
            case KeyEvent.KEYCODE_Y: tool(REDO); return true;
            case KeyEvent.KEYCODE_H: tool(HINT); return true;
            default:
                int d = code - KeyEvent.KEYCODE_0;
                if (d < 1 || d > Math.min(9, n)) return false;
                digit(d);
                return true;
        }
        if (keys) {
            // Düğmelerdeyken yukarı çıkınca tahtaya dön
            if (focusId == CELL) keys = false;
            else return false;
        }
        if (sel < 0) {
            sel = n / 2 * n + n / 2;
            return true;
        }
        int x = sel % n + dx, y = sel / n + dy;
        if (x < 0 || x >= n || y < 0 || y >= n) {
            // Tahtadan düğmelere geç
            focusId = CELL;
            focusArg = sel;
            keys = true;
            return false;
        }
        sel = y * n + x;
        return true;
    }

    // --- çizim: ortak parçalar ---

    protected void drawScreen(int s) {
        if (s == HOME) home();
        else if (s == TYPES) types();
        else if (s == GAME) play();
        else if (s == STATS) stats();
        else how();
    }

    protected void tools() {
        if (game == null) return;
        slot(1, 6, undo, game.canUndo(), false, TOOL, UNDO);
        slot(2, 6, redo, game.canRedo(), false, TOOL, REDO);
        slot(3, 6, pen, true, noteMode, TOOL, NOTE);
        slot(4, 6, bulb, true, false, TOOL, HINT);
        slot(5, 6, dots, true, false, SHEET, MENU);
    }

    private float r(float v) {
        int s = worn[1];
        return s == SQUARE || s == LINES ? 3 * dp : s == ROUND || s == CIRCLE ? v * 1.5f : v;
    }

    private String kindName(int k) {
        return t("kind" + k);
    }

    // --- ana ekran ---

    private void home() {
        float w = x1 - x0, h = y1 - y0;
        boolean wide = w > h * 1.05f;
        float cw = Math.min(420 * dp, (wide ? w / 2 : w) - 40 * dp);
        float cx = wide ? x0 + w * .75f : x0 + w / 2, l = cx - cw / 2, r = cx + cw / 2;
        int res = resumable();
        float bh = Math.min(58 * dp, h * .1f + 14 * dp), step = bh + 10 * dp;
        float bottom = y1, top = bottom - (wide ? Math.max(12 * dp, (h - step * 3) / 2) : 20 * dp) - step * (res >= 0 ? 3 : 2) + 10 * dp;
        float ax = wide ? x0 + w * .27f : cx, ah = wide ? h : top - y0, s = Math.min(56 * dp, ah / 5.2f), g = s * .11f;
        float ay = y0 + (ah - s * 3 - g * 2 - s * 1.35f) / 2;
        String art = "534672198";
        boolean lines = worn[1] == LINES;
        if (lines) sheet(ax - s * 1.5f - g, ay, s * 3 + g * 2, tile, mix(tile, ink, .3f), ink, dp);
        for (int i = 0; i < 9; i++) {
            float x = ax - s * 1.5f - g + i % 3 * (s + g), y = ay + i / 3 * (s + g);
            if (!lines) shape(worn[1] == TILE ? ROUND : worn[1], x, y, s, i == 4 ? accent : tile, 0);
            number(art.substring(i, i + 1), x + s / 2, y + s / 2, s * .5f, i == 4 ? onAccent : ink, worn[2] == 0 ? title : digitFace, s * .62f);
        }
        String name = t("name");
        // Space Grotesk yalnızca Latin harfleri içerir
        text(name, ax, ay + s * 4.05f, s * .86f, ink, CENTER, name.equals("Sudoku") ? title : bold, wide ? w / 2 - 40 * dp : cw);
        button(l, top, r, top + bh, t("play"), null, SHEET, LEVELS, true);
        if (res >= 0) button(l, top + step, r, top + step + bh, t("resume"), clock(slots[res].time), RESUME, res, false);
        float y = top + step * (res >= 0 ? 2 : 1);
        int n = 0;
        for (int i = 1; i < 3; i++) if (slots[i] != null && slots[i].done && slots[i].day.equals(today(0))) n++;
        button(l, y, r, y + bh, t("daily"), n + "/2", SHEET, DAILY, false);
    }

    private void types() {
        float l = column(520), rr = x0 + x1 - l, y = page(60 * dp);
        for (int k = 0; k < Grid.KINDS; k++) {
            float b = y + 72 * dp;
            box(l, y, rr, b, 16 * dp, pressed(KIND, k) ? mix(tile, ink, .1f) : tile);
            if (k == kind) frame(l, y, rr, b, 16 * dp, 2.5f * dp, accent);
            icon(kindIcon[k], l + 38 * dp, y + 36 * dp, 42 * dp, k == kind ? mine : ink);
            text(kindName(k), l + 76 * dp, y + 26 * dp, 19 * dp, k == kind ? mine : ink, LEFT, normal, rr - l - 96 * dp);
            text(t("sub" + k), l + 76 * dp, y + 50 * dp, 15 * dp, muted, LEFT, normal, rr - l - 96 * dp);
            hit(l, y, rr, b, KIND, k, false);
            y = b + 8 * dp;
        }
        endPage(y, t("types"));
    }

    // --- oyun ekranı ---

    private void play() {
        if (game == null) return;
        if (hintCell >= 0 && sheet == NONE) slide = run(slide, .22f);
        float w = x1 - x0, h = y1 - y0;
        Grid g = game.grid;
        int cols = g.n == 9 && h < 430 * dp && w < h * 1.3f ? 10 : g.n == 9 || g.n == 4 ? 5 : 7, rows = (g.n + cols) / cols;
        // İki yerleşimden tahtayı daha büyük gösteren seçilir; yanda tuşlara en az 220 dp kalır
        float tall = Math.min(w - 16 * dp, h - (80 + rows * 44) * dp), beside = Math.min(h - 24 * dp, Math.min(w * .56f, w - 260 * dp));
        boolean wide = beside > tall, small = !wide && h < 540 * dp;
        float top = (small ? 40 : 52) * dp, info = small ? 20 * dp : 30 * dp, board, cl, cr, ct;
        if (wide) {
            board = beside;
            bx = x0 + (w - board - 24 * dp - Math.min(460 * dp, w - board - 56 * dp)) / 2;
            by = y0 + (h - board) / 2;
            cl = bx + board + 24 * dp;
            cr = cl + Math.min(460 * dp, w - board - 56 * dp);
            ct = y0 + top + info;
        } else {
            float need = (small ? Math.max(104, rows * 44) : Math.max(150, 12 + rows * 56)) * dp;
            board = Math.min(Math.min(w - (small ? 16 : 32) * dp, h - top - info - need - 16 * dp), 760 * dp);
            bx = x0 + (w - board) / 2;
            by = y0 + top + info;
            float cw = Math.min(Math.max(board, Math.min(w - 32 * dp, 320 * dp)), 560 * dp);
            cl = x0 + (w - cw) / 2;
            cr = cl + cw;
            ct = by + board + 12 * dp;
        }
        // Üst satır
        mirror(wide ? (cl + cr) / 2 : (x0 + x1) / 2);
        text(kindName(g.kind) + ", " + t("level" + game.level), (wide ? cl : bx) + 2 * dp, y0 + top / 2 + (small ? 0 : 4 * dp), 20 * dp, ink, LEFT, bold, (wide ? cr - cl : board) - 4 * dp);
        float iy = y0 + top + info / 2 - 2 * dp, il = wide ? cl : bx, ir = wide ? cr : bx + board;
        String s = "";
        if (g.cageOf != null && sel >= 0) {
            int c = g.cageOf[sel];
            s = t("cage", "" + g.sums[c], "" + game.cageLeft(c));
        }
        // Tahta dolup çözülmediyse kaç yanlış olduğu yazılır, yerleri gösterilmez
        int bad = game.limited() ? 0 : game.wrongWhenFull();
        String miss = game.limited() ? t("mistakes", game.mistakes + "/3", "") : bad > 0 ? t("mistakes", "" + bad, "") : "";
        if (miss.length() > 0) s = s.length() > 0 ? s + " · " + miss : miss;
        text(s, il + 2 * dp, iy, 15 * dp, muted, LEFT, normal, (ir - il) - 64 * dp);
        if (set[TIMER] == 1) {
            sync();
            text(clock(game.time), ir - 2 * dp, iy, 15 * dp, muted, RIGHT, normal, 0);
        }
        unmirror();
        board(board);
        // Araçlar ve tuşlar; ipucu açıkken yerini kart alır
        float bottom = y1 - 12 * dp;
        if (hintCell >= 0) {
            mirror((cl + cr) / 2);
            hintCard(cl, ct, cr, bottom);
            unmirror();
            return;
        }
        float gapK = small ? 5 * dp : 8 * dp, room = bottom - ct;
        float kh = Math.min((room - gapK * (rows - 1)) / rows, 72 * dp), kw = (cr - cl - gapK * (cols - 1)) / cols;
        float ky = ct + Math.max(0, (room - kh * rows - gapK * (rows - 1)) * .5f);
        for (int i = 0; i <= g.n; i++) {
            float l = cl + i % cols * (kw + gapK), t = ky + i / cols * (kh + gapK);
            boolean erase = i == g.n, used2 = !erase && game.left(i + 1) <= 0;
            int id = erase ? TOOL : DIGIT, arg = erase ? ERASE : i + 1;
            int c = !erase && sel < 0 && i + 1 == mark ? same : used2 ? mix(bg, tile, .35f) : tile;
            box(l, t, l + kw, t + kh, r(12 * dp), pressed(id, arg) ? mix(c, accent, .45f) : c);
            if (erase) icon(del, l + kw / 2, t + kh / 2, 26 * dp, ink);
            else {
                number("" + (i + 1), l + kw / 2, t + kh / 2, Math.min(28 * dp, kh * .6f), used2 && c != same ? mix(bg, muted, .5f) : ink, digitFace, kw - 10 * dp);
                if (noteMode && !used2 && !small) icon(pen, l + kw - 11 * dp, t + 11 * dp, 11 * dp, mine);
            }
            hit(l - gapK / 2, t - gapK / 2, l + kw + gapK / 2, t + kh + gapK / 2, id, arg, true);
        }
    }

    private void hintCard(float l, float t, float r, float b) {
        String s = hintText();
        boolean last = hint == null || hintAt == hint.length - 1;
        // Küçük ekranda yer yazıya kalsın
        boolean tight = b - t < 180 * dp;
        float size = 17 * dp, pad = (tight ? 11 : 18) * dp, bh = (tight ? 38 : 50) * dp, th;
        do {
            th = paragraph(s, 0, 0, r - l - pad * 2, size, 0, false);
            size -= dp;
        } while (th + bh + pad * 2.6f > b - t && size > 10 * dp);
        size += dp;
        float h = th + bh + pad * 2.6f, y = t + Math.max(0, (b - t - h) * .35f) + (1 - ease(slide)) * 20 * dp;
        box(l, y, r, y + h, 16 * dp, tile);
        paragraph(s, l + pad, y + pad, r - l - pad * 2, size, ink, true);
        float by = y + h - pad * .8f - bh, mid = l + (r - l) * .4f;
        text(t("close"), (l + mid) / 2, by + bh / 2, 17 * dp, muted, CENTER, normal, mid - l - 16 * dp);
        hit(l, by, mid, by + bh, HINT_NEXT, 0, false);
        String go = hintWrong ? t("del") : last ? t("put") : t("next") + "  " + (hintAt + 1) + "/" + hint.length;
        box(mid, by, r - pad * .8f, by + bh, 14 * dp, accent);
        text(go, (mid + r - pad * .8f) / 2, by + bh / 2, 17 * dp, onAccent, CENTER, bold, r - mid - 36 * dp);
        hit(mid, by, r, by + bh, HINT_NEXT, 1, false);
    }

    private final Path leaf = new Path();

    /** Çizgi biçiminin küçük örneği: tek parça zemin, üçe üç çizgi, ortası dolu. */
    private void sheet(float l, float t, float s, int back, int thin, int thick, float w) {
        float c = s / 3;
        box(l, t, l + s, t + s, 0, back);
        box(l + c, t + c, l + 2 * c, t + 2 * c, 0, accent);
        paint.setColor(thin);
        for (int i = 1; i < 3; i++) {
            canvas.drawRect(l + i * c - w / 2, t, l + i * c + w / 2, t + s, paint);
            canvas.drawRect(l, t + i * c - w / 2, l + s, t + i * c + w / 2, paint);
        }
        frame(l - w, t - w, l + s + w, t + s + w, 0, 2 * w, thick);
    }

    /** Çizgi biçiminde hücre araları ince, kutu araları ve dış kenar kalındır. */
    private void rules(Grid g, float size) {
        boolean jig = g.kind == Grid.JIGSAW;
        for (int pass = 0; pass < 2; pass++) {
            float w = (pass == 0 ? .5f : 1) * dp;
            paint.setColor(pass == 0 ? mix(tile, ink, .3f) : ink);
            for (int i = 0; i <= g.n; i++) {
                boolean edge = i == 0 || i == g.n;
                float p = i * cs;
                if ((edge || !jig && i % g.boxW == 0) == (pass == 1)) canvas.drawRect(bx + p - w, by - w, bx + p + w, by + size + w, paint);
                if ((edge || !jig && i % g.boxH == 0) == (pass == 1)) canvas.drawRect(bx - w, by + p - w, bx + size + w, by + p + w, paint);
            }
        }
    }

    private boolean framed(int i, Logic.Step step) {
        return i == sel && hintCell < 0 || step != null && i == step.cell || hintCell == i && hint == null;
    }

    /** Bir hücreyi seçilen tahta biçiminde doldurur; width > 0 ise yalnızca çerçevesini çizer. */
    private void shape(int kind, float l, float t, float s, int color, float width) {
        if (kind != LEAF) {
            float rad = kind == TILE ? s * .16f : kind == ROUND ? s * .32f : kind == CIRCLE ? s * .5f : kind == SQUARE ? s * .03f : 0;
            if (width > 0) frame(l, t, l + s, t + s, rad, width, color);
            else box(l, t, l + s, t + s, rad, color);
            return;
        }
        float in = width / 2, a = s * .84f, k = s * .08f;
        l += in;
        t += in;
        s -= width;
        leaf.reset();
        leaf.moveTo(l, t + a / 2);
        rect.set(l, t, l + a, t + a);
        leaf.arcTo(rect, 180, 90);
        leaf.lineTo(l + s - k, t);
        leaf.quadTo(l + s, t, l + s, t + k);
        leaf.lineTo(l + s, t + s - a / 2);
        rect.set(l + s - a, t + s - a, l + s, t + s);
        leaf.arcTo(rect, 0, 90);
        leaf.lineTo(l + k, t + s);
        leaf.quadTo(l, t + s, l, t + s - k);
        leaf.close();
        paint.setColor(color);
        if (width > 0) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(width);
        }
        canvas.drawPath(leaf, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private float left(int col) {
        return bx + col * cs + (game.grid.kind == Grid.JIGSAW ? 0 : col / game.grid.boxW * gap);
    }

    private float top(int row) {
        return by + row * cs + (game.grid.kind == Grid.JIGSAW ? 0 : row / game.grid.boxH * gap);
    }

    private void board(float size) {
        Grid g = game.grid;
        int n = g.n;
        boolean jig = g.kind == Grid.JIGSAW, blind = set[BLIND] > 0;
        boolean lines = worn[1] == LINES;
        half = lines ? 0 : dp;
        gap = jig || lines ? 0 : 3.5f * dp;
        // Yatayda ve dikeyde kutu sayısı farklı olabilir; büyük olana göre ölç
        int gaps = Math.max(n / g.boxW, n / g.boxH) - 1;
        cs = (size - gap * gaps) / n;
        Logic.Step step = hint == null ? null : hint[hintAt];
        int look = look();
        float cell = cs - 2 * half;
        for (int i = 0; i < g.cells; i++) {
            int x = i % n, y = i / n, v = game.val[i];
            float l = left(x) + half, t = top(y) + half, rr = l + cs - 2 * half, b = t + cs - 2 * half;
            int c = g.shaded[i] ? mix(tile, ink, light ? .13f : .17f) : tile;
            if (jig && g.region[i] % 2 == 1) c = mix(tile, ink, .035f);
            boolean lit = false;
            if (step != null) {
                if (Grid.has(step.why, i) || i == step.cell) c = same;
                else if (Grid.has(step.out, i)) c = errBack;
                else if (Grid.has(step.unit, i)) c = mix(c, hi, .85f);
            } else if (hintCell >= 0) {
                if (i == hintCell) c = same;
            } else if (look != 0 && v == look) {
                c = same;
                lit = true;
            } else if (sel >= 0 && near(g, i)) c = g.shaded[i] ? mix(c, accent, .15f) : hi;
            if (glow[i] > 0) {
                // Parlama seçili hücreden dalga gibi yayılır
                float far = sel < 0 ? 0 : (Math.abs(sel % n - x) + Math.abs(sel / n - y)) * .035f;
                float k = Math.max(0, Math.min(1, (glow[i] - 1) * 4 + 1 - far > 1 ? 0 : glow[i]));
                c = mix(c, accent, .75f * (float) Math.sin(Math.PI * Math.min(1, k)));
                glow[i] = Math.max(0, glow[i] - dt * 1.7f);
                more();
            }
            shape(worn[1], l, t, cell, c, 0);
            if (!lines && framed(i, step))
                shape(worn[1], l, t, cell, blind ? ink : accent, Math.max(2 * dp, cs * .06f));
            else if (blind && lit) shape(worn[1], l, t, cell, ink, 1.5f * dp);
            float mx = (l + rr) / 2, my = (t + b) / 2;
            if (v != 0) {
                float z = cs * .58f;
                if (pop[i] > 0) {
                    pop[i] = Math.max(0, pop[i] - dt / .16f);
                    z *= 1 + .35f * (float) Math.sin(Math.PI * pop[i]);
                    more();
                }
                number("" + v, mx, my + (g.cageOf != null ? cs * .05f : 0), z, game.fixed(i) ? ink : mine, digitFace, cs * (v > 9 ? .72f : .62f));
                if (blind && !game.fixed(i)) box(mx - cs * .16f, b - cs * .13f, mx + cs * .16f, b - cs * .08f, 0, mine);
            } else notes(i, l, t, rr, b, step);
            hit(left(x), top(y), left(x) + cs, top(y) + cs, CELL, i, true);
        }
        if (lines) rules(g, size);
        if (jig) borders(g);
        // Seçim çerçevesi çizgilerin altında kalmasın
        if (lines) for (int i = 0; i < g.cells; i++) if (framed(i, step)) shape(LINES, left(i % n) - dp / 2, top(i / n) - dp / 2, cs + dp, blind ? ink : accent, Math.max(2.5f * dp, cs * .07f));
        if (g.cageOf != null) cageLines(g);
    }

    /** Tahtada vurgulanan sayı. */
    private int look() {
        return hintCell >= 0 ? 0 : sel >= 0 ? game.val[sel] : mark;
    }

    private boolean near(Grid g, int i) {
        return i == sel || Grid.has(g.peers[sel], i);
    }

    private void notes(int i, float l, float t, float r, float b, Logic.Step step) {
        int m = game.notes[i], n = game.grid.n;
        // İpucunda silinen ya da dayanılan adaylar not alınmamış olsa da görünür
        if (step != null && step.cell < 0 && (Grid.has(step.out, i) || Grid.has(step.why, i) && step.unitType != Grid.CAGE)) {
            int c = Logic.candidates(game.grid, game.val)[i];
            if (m == 0) m = c & (Grid.has(step.out, i) ? step.digits : game.grid.full);
        }
        if (m == 0) return;
        int cols = n == 4 ? 2 : n == 12 ? 4 : 3, rows = n / cols;
        if (game.grid.cageOf != null) {
            t += cs * .2f;
            l += cs * .05f;
            r -= cs * .05f;
        }
        float w = (r - l) / cols, h = (b - t) / rows, z = Math.min(w * 1.05f, h * .98f);
        int look = look();
        for (int d = 0; d < n; d++) {
            if ((m >> d & 1) == 0) continue;
            boolean cut = step != null && step.cell < 0 && Grid.has(step.out, i) && (step.digits >> d & 1) != 0;
            text("" + (d + 1), l + w * (d % cols + .5f), t + h * (d / cols + .5f), z, cut ? err : d + 1 == look ? ink : muted, CENTER, d + 1 == look ? bold : normal, w);
        }
    }

    private void borders(Grid g) {
        paint.setColor(ink);
        float w = 1.05f * dp;
        for (int i = 0; i < 81; i++) {
            int x = i % 9, y = i / 9;
            float l = left(x), t = top(y);
            if (x == 0 || g.region[i - 1] != g.region[i]) canvas.drawRect(l - w, t - w, l + w, t + cs + w, paint);
            if (y == 0 || g.region[i - 9] != g.region[i]) canvas.drawRect(l - w, t - w, l + cs + w, t + w, paint);
            if (x == 8) canvas.drawRect(l + cs - w, t - w, l + cs + w, t + cs + w, paint);
            if (y == 8) canvas.drawRect(l - w, t + cs - w, l + cs + w, t + cs + w, paint);
        }
    }

    private void cageLines(Grid g) {
        String k = bx + "," + by + "," + cs + "," + gap;
        float in = cs * .09f + half;
        if (!k.equals(cageKey)) {
            cageKey = k;
            cages.reset();
            for (int i = 0; i < 81; i++) {
                int x = i % 9, y = i / 9;
                boolean L = x == 0 || g.cageOf[i - 1] != g.cageOf[i], R = x == 8 || g.cageOf[i + 1] != g.cageOf[i];
                boolean T = y == 0 || g.cageOf[i - 9] != g.cageOf[i], B = y == 8 || g.cageOf[i + 9] != g.cageOf[i];
                float l = left(x), t = top(y), r = l + cs, b = t + cs;
                float l2 = L ? l + in : x == 0 ? l : (l + left(x - 1) + cs) / 2 - in, r2 = R ? r - in : x == 8 ? r : (r + left(x + 1)) / 2 + in;
                float t2 = T ? t + in : y == 0 ? t : (t + top(y - 1) + cs) / 2 - in, b2 = B ? b - in : y == 8 ? b : (b + top(y + 1)) / 2 + in;
                // Köşede kafes dönüyorsa çizgi komşunun iç kenarına kadar uzanır
                if (T) seg(l2, t + in, r2, t + in);
                if (B) seg(l2, b - in, r2, b - in);
                if (L) seg(l + in, t2, l + in, b2);
                if (R) seg(r - in, t2, r - in, b2);
            }
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp);
        paint.setColor(muted);
        paint.setPathEffect(new DashPathEffect(new float[]{3 * dp, 2.5f * dp}, 0));
        canvas.drawPath(cages, paint);
        paint.setPathEffect(null);
        paint.setStyle(Paint.Style.FILL);
        for (int c = 0; c < g.cages.length; c++) {
            int i = g.cages[c][0];
            float x = left(i % 9) + in - dp, y = top(i / 9) + in + cs * .08f, z = cs * .25f;
            String s = "" + g.sums[c];
            float w = width(s, z, bold);
            boolean on = sel >= 0 && g.cageOf[sel] == c;
            box(x, y - z * .55f, x + w + 1.5f * dp, y + z * .55f, 0, i == sel || on ? hi : tile);
            text(s, x, y, z, ink, LEFT, bold, 0);
        }
    }

    private void seg(float a, float b, float c, float d) {
        cages.moveTo(a, b);
        cages.lineTo(c, d);
    }

    // --- paneller ---

    protected float sheetHeight(float full) {
        if (sheet == MAKING) return 140 * dp;
        float extra = extra();
        return extra + rows(lines(), full - extra);
    }

    private int lines() {
        return sheet == LEVELS ? Grid.levels(kind) + 1 : sheet == MENU ? 4 : 2;
    }

    /** Düğmelerin üstündeki yer. */
    private float extra() {
        return (sheet == WON ? 150 + 26 * Grid.bits(wonBadges) : sheet == LOST ? 52 : sheet == LEVELS ? 0 : 44) * dp;
    }

    protected void drawSheet(float l, float y, float r, float h) {
        int rows = lines();
        float extra = extra(), bh = row(rows, y1 - y0 - 60 * dp - extra), step = bh + 10 * dp, c = (l + r) / 2;
        if (sheet == LEVELS) {
            String name = kindName(kind) + (kind == 0 ? " 9x9" : "");
            button(l, y, r, y + bh, name, t("change"), GO, TYPES, false);
            for (int i = 0; i < rows - 1; i++) button(l, y + step * (i + 1), r, y + step * (i + 1) + bh, t("level" + i), "", LEVEL, i, false);
            return;
        }
        if (sheet == MAKING) {
            text(t("making"), c, y + 14 * dp, 18 * dp, ink, CENTER, normal, r - l);
            float z = 26 * dp, ph = SystemClock.uptimeMillis() % 1200 / 1200f;
            for (int i = 0; i < 9; i++) {
                float k = ph * 1.6f - (i % 3 + i / 3) * .15f, f = k > 0 && k < 1 ? (float) Math.sin(Math.PI * k) : 0;
                float x = c - z * 1.5f - 4 * dp + i % 3 * (z + 4 * dp), yy = y + 48 * dp + i / 3 * (z + 4 * dp);
                box(x, yy, x + z, yy + z, r(6 * dp), mix(tile, accent, f));
            }
            more();
            return;
        }
        if (sheet == WON) {
            text(t("won"), c, y + 20 * dp, 30 * dp, ink, CENTER, bold, r - l);
            figures(new String[] {clock(game.time), clock(store.num("b" + game.grid.kind + game.level, 0)), "+" + wonCoins}, new String[] {t("time"), t(wonBest ? "newBest" : "best"), t("coins")},
                    2, wonBest ? 1 : -1, l, y + 74 * dp, r);
            float yy = y + 134 * dp;
            for (int i = 0; i < BADGES; i++) if ((wonBadges >> i & 1) != 0) {
                text(t("badgeWon", badge(i), ""), c, yy, 16 * dp, mine, CENTER, normal, r - l);
                yy += 26 * dp;
            }
            y += extra;
            button(l, y, r, y + bh, t("again"), null, AGAIN, 0, true);
            button(l, y + step, r, y + step + bh, t("home"), null, GO, HOME, false);
            return;
        }
        if (sheet == LOST) {
            text(t("lost"), c, y + 18 * dp, 26 * dp, ink, CENTER, bold, r - l);
            y += extra;
            button(l, y, r, y + bh, t("restart"), null, RESTART, 0, true);
            button(l, y + step, r, y + step + bh, t("home"), null, GO, HOME, false);
            return;
        }
        heading(t(sheet == DAILY ? "daily" : "menu"), l, y, r);
        y += extra;
        if (sheet == DAILY) {
            for (int i = 0; i < 2; i++) {
                Game g = slots[i + 1];
                boolean now = g != null && g.day.equals(today(0));
                boolean over = now && g.done;
                button(l, y + step * i, r, y + step * i + bh, kindName(i), !now ? t("level1") : clock(g.time), over ? SWALLOW : DAY, i, false);
                if (over) icon(check, (l + r) / 2, y + step * i + bh / 2, 24 * dp, mine);
            }
        } else {
            button(l, y, r, y + bh, t("fill"), "", FILL, 0, false);
            button(l, y + step, r, y + step + bh, t("restart"), "", RESTART, 0, false);
            button(l, y + step * 2, r, y + step * 2 + bh, t("how"), "", GO, HOW, false);
            button(l, y + step * 3, r, y + step * 3 + bh, t("delete"), "", SHEET, SURE, false);
        }
    }

    // --- sayfalar ---

    private void stats() {
        float l = column(520), rr = x0 + x1 - l, y = page(60 * dp), w = rr - l;
        int started = 0, won = 0;
        for (int k = 0; k < Grid.KINDS; k++) {
            won += wins(k);
            for (int i = 0; i < Grid.levels(k); i++) started += store.num("s" + k + i, 0);
        }
        String last = store.text("lastDay");
        int streak = last.equals(today(0)) || last.equals(today(1)) ? store.num("streak", 0) : 0;
        box(l, y, rr, y + 84 * dp, 16 * dp, tile);
        figures(new String[] {"" + started, "" + won, "" + streak, "" + store.num("coins", 0)}, new String[] {t("played"), t("solved"), t("streak"), t("coins")}, 3, -1, l, y + 32 * dp, rr);
        y += 96 * dp;
        float iw = w / Grid.KINDS;
        for (int k = 0; k < Grid.KINDS; k++) {
            if (k == statKind) box(l + iw * k + dp, y, l + iw * (k + 1) - dp, y + 44 * dp, 12 * dp, accent);
            icon(kindIcon[k], l + iw * (k + .5f), y + 22 * dp, Math.min(26 * dp, iw * .7f), k == statKind ? onAccent : ink);
            hit(l + iw * k, y, l + iw * (k + 1), y + 44 * dp, STAT, k, false);
        }
        y += 54 * dp;
        int n = Grid.levels(statKind);
        float rh = 44 * dp;
        box(l, y, rr, y + rh * (n + 1), 16 * dp, tile);
        float[] col = {l + 16 * dp, l + w * .52f, l + w * .738f, rr - 16 * dp};
        text(kindName(statKind), col[0], y + rh / 2, 17 * dp, mine, LEFT, bold, w * .26f);
        String[] head = {t("solved"), t("best"), t("average")};
        for (int i = 0; i < 3; i++) text(head[i], col[i + 1], y + rh / 2, 13 * dp, muted, RIGHT, normal, w * .195f);
        for (int i = 0; i < n; i++) {
            float m = y + rh * (i + 1.5f);
            String id = "" + statKind + i;
            int c = store.num("w" + id, 0);
            text(t("level" + i), col[0], m, 17 * dp, ink, LEFT, normal, w * .3f);
            text("" + c, col[1], m, 17 * dp, ink, RIGHT, normal, 0);
            text(c == 0 ? "-" : clock(store.num("b" + id, 0)), col[2], m, 17 * dp, ink, RIGHT, normal, 0);
            text(c == 0 ? "-" : clock(store.num("t" + id, 0) / c), col[3], m, 17 * dp, ink, RIGHT, normal, 0);
        }
        y += rh * (n + 1) + 24 * dp;
        int have = store.num("badges", 0);
        text(t("badges"), l + 4 * dp, y, 20 * dp, ink, LEFT, bold, 0);
        text(Grid.bits(have) + "/" + BADGES, rr - 4 * dp, y, 15 * dp, muted, RIGHT, normal, 0);
        y += 20 * dp;
        box(l, y, rr, y + 46 * dp * BADGES, 16 * dp, tile);
        for (int i = 0; i < BADGES; i++, y += 46 * dp) {
            boolean got = (have >> i & 1) != 0;
            float m = y + 23 * dp;
            box(l + 14 * dp, m - 13 * dp, l + 40 * dp, m + 13 * dp, r(8 * dp), got ? accent : mix(tile, line, .7f));
            if (got) icon(check, l + 27 * dp, m, 18 * dp, onAccent);
            text(badge(i), l + 54 * dp, m, 17 * dp, got ? ink : muted, LEFT, normal, w - 70 * dp);
        }
        endPage(y, t("stats"));
    }

    protected void swatch(int g, int i, float x, float y) {
        float s = 19 * dp;
        if (g == SHAPE && i == LINES) {
            sheet(x - s + 2 * dp, y - s + 2 * dp, 2 * s - 4 * dp, tile, ink, ink, dp);
            return;
        }
        shape(g == SHAPE ? i : TILE, x - s, y - s, 2 * s, g == SHAPE ? accent : bg, 0);
        number("5", x, y, (g == SHAPE ? 20 : 25) * dp, g == SHAPE ? onAccent : ink, g == SHAPE ? digitFace : face(i), 0);
    }

    private static final String SAMPLE = "53.67.9126.2195.48198.4.567";

    /** Denenen görünümle tahtanın bir şeridi: seçili hücre ortada, aynı sayılar vurgulu. */
    protected void sample(float l, float t, float r, float b) {
        int form = look(SHAPE);
        boolean lines = form == LINES;
        Typeface f = face(look(DIGITS));
        box(l, t, r, b, 16 * dp, mix(bg, tile, .5f));
        float gap = lines ? 0 : 5 * dp, c = Math.min((b - t - 20 * dp) / 3, (r - l - 20 * dp - 2 * gap) / 9), x = (l + r - 9 * c - 2 * gap) / 2, y = (t + b - 3 * c) / 2, in = lines ? 0 : c * .04f;
        canvas.save();
        if (rtl) canvas.scale(-1, 1, (l + r) / 2, 0);
        for (int i = 0; i < 27; i++) {
            int col = i % 9, row = i / 9;
            char d = SAMPLE.charAt(i);
            boolean on = i == 13;
            float a = x + col * c + col / 3 * gap, e = y + row * c;
            int back = on ? accent : d == '9' ? mix(tile, accent, light ? .4f : .38f) : row == 1 || col / 3 == 1 ? mix(tile, accent, .15f) : tile;
            shape(form, a + in, e + in, c - 2 * in, back, 0);
            if (d != '.') number("" + d, a + c / 2, e + c / 2, c * .56f, on ? onAccent : ink, f, c * .7f);
        }
        if (lines) for (int pass = 0; pass < 2; pass++) for (int i = 0; i < 10; i++) {
            float w = (pass == 0 ? .5f : 1) * dp;
            paint.setColor(pass == 0 ? mix(tile, ink, .3f) : ink);
            if ((i % 3 == 0) != (pass == 1)) continue;
            canvas.drawRect(x + i * c - w, y - w, x + i * c + w, y + 3 * c + w, paint);
            if (i < 4) canvas.drawRect(x - w, y + i * c - w, x + 9 * c + w, y + i * c + w, paint);
        }
        canvas.restore();
    }

    private void how() {
        float l = column(520), rr = x0 + x1 - l, y = page(60 * dp), w = rr - l - 32 * dp;
        for (int i = -1; i < Grid.KINDS; i++) {
            // Önce nasıl oynandığı, sonra son oynanan tür, sonra diğerleri
            int k = i <= 0 ? kind : i <= kind ? i - 1 : i;
            String s = i < 0 ? t("howText") : rule(k);
            float h = paragraph(s, 0, 0, w, 16 * dp, 0, false) + 58 * dp;
            box(l, y, rr, y + h, 16 * dp, tile);
            float tx = l + 16 * dp;
            if (i >= 0) {
                icon(kindIcon[k], tx + 12 * dp, y + 26 * dp, 26 * dp, mine);
                tx += 36 * dp;
            }
            text(i < 0 ? t("howPlay") : kindName(k), tx, y + 26 * dp, 18 * dp, ink, LEFT, bold, w - 40 * dp);
            paragraph(s, l + 16 * dp, y + 44 * dp, w, 16 * dp, ink, true);
            y += h + 10 * dp;
        }
        endPage(y, t("how"));
    }
}
