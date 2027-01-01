package com.renstek.sudoku;

import android.app.Activity;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.SystemClock;
import android.view.KeyEvent;
import java.util.Calendar;
import java.util.Locale;
import renstek.core.Feel;
import renstek.core.Text;
import renstek.core.Ui;

/** Sudoku'nun bütün ekranları (B Karo tasarımı). */
final class App extends Ui {
    static final String VERSION = "0.2.3";
    // Ekranlar
    private static final int HOME = 0, TYPES = 1, GAME = 2, SETTINGS = 3, STATS = 4, SHOP = 5, HOW = 6, LANGUAGES = 7;
    // Alttan açılan paneller
    private static final int NONE = 0, LEVELS = 1, DAILY = 2, MENU = 3, WON = 4, LOST = 5, PICK = 6, MAKING = 7, SURE = 8, LEAVE = 9;
    // Dokunma kimlikleri
    private static final int GO = 1, SHEET = 2, CLOSE = 3, BACK = 4, KIND = 5, LEVEL = 6, DAY = 7, RESUME = 8, CELL = 9, DIGIT = 10,
            TOOL = 11, RESTART = 12, FILL = 13, ROW = 14, CHOOSE = 15, ITEM = 16, HINT_NEXT = 17, AGAIN = 18, STAT = 20, SWALLOW = 21, TONGUE = 22, DISCARD = 23, LEFT_GAME = 24;
    private static final int UNDO = 0, REDO = 1, NOTE = 2, HINT = 3, ERASE = 4;
    private static final String[] SLOT = {"oyun.txt", "gunluk0.txt", "gunluk1.txt"};
    private static final int MODE = 0, DARK = 1, LANG = 2, SOUND = 3, HAPTIC = 4, TIMER = 5, BLIND = 6;
    private static final String[] SETTING = {"mode", "dark", "language", "sound", "haptic", "timer", "blind"};
    private static final int[] SETTING_DEFAULT = {0, 0, 0, 1, 1, 1, 0}, GROUP = {3, 2, 2};
    /** Listeden seçilen ayarların seçenek sayısı; 0 açma/kapama. */
    private static final int[] OPTIONS = {3, 2, -1, 0, 0, 0, 5};
    private static final int[] REWARD = {10, 20, 35, 50, 80};
    // Mağaza: vurgu rengi, tahta biçimi, rakam stili
    private static final String[] GOODS = {"accent", "shape", "digits"};
    private static final int[][] PRICE = {{0, 300, 300, 400, 400, 500, 500, 600, 600, 800, 1000, 1500}, {0, 500, 500, 800, 1000, 1500},
            {0, 300, 400, 400, 500, 600, 600, 700, 800, 1000, 1200, 1500}};
    private static final int[] ACCENT = {ORANGE, 0xFF2E8FD0, 0xFF3C9A5F, 0xFF8D6BD6, 0xFFE0607E, 0xFFD23B3B, 0xFF14A3A0, 0xFF7FB53C, 0xFFF08BB4, 0xFF4458C7, 0xFFA8714A, 0xFFE3AE27};
    // Renk körü modları: vurgu ve hata rengi, açık ve koyu zeminde. Kırmızı-yeşil ayrımına hiç güvenilmez
    private static final int[][] SAFE = {null, {0xFF0072B2, 0xFF8A5A00, 0xFFF0B429}, {0xFF0072B2, 0xFFA34700, 0xFFFF9A3D}, {0xFF009E8E, 0xFFC4162A, 0xFFFF8C96}, {0xFF7A7A82, 0xFF000000, 0xFFFFFFFF}};
    private static final int TILE = 0, SQUARE = 1, ROUND = 2, CIRCLE = 3, LEAF = 4, LINES = 5;
    private static final int BADGES = 10;

    private final Store store;
    private final Feel feel;
    private boolean ticked;
    private Text text;
    private boolean auto;
    private String locale;
    private final Handler handler = new Handler();
    private final Path back = path("M 15 5 L 8 12 L 15 19"), cross = path("M 6 6 L 18 18 M 18 6 L 6 18"), gear = path("M 4 7 L 13 7 M 19 7 L 20 7 M 4 17 L 5 17 M 11 17 L 20 17 O 16 7 3 O 8 17 3"),
            bars = path("M 5 20 L 5 13 M 12 20 L 12 4 M 19 20 L 19 9"), bag = path("M 5 9 L 19 9 L 18 20 L 6 20 Z M 9 9 L 9 7 C 9 3 15 3 15 7 L 15 9"),
            help = path("M 8.5 9 C 8.5 4.3 15.5 4.3 15.5 9 C 15.5 11.5 12 11.5 12 14 M 12 18.4 L 12 18.6"),
            undo = path("M 9 6 L 4 11 L 9 16 M 4 11 L 14 11 C 21 11 21 21 14 21 L 11 21"), redo = path("M 15 6 L 20 11 L 15 16 M 20 11 L 10 11 C 3 11 3 21 10 21 L 13 21"),
            del = path("M 9 6 L 20 6 L 20 18 L 9 18 L 3 12 Z M 12 10 L 16 14 M 16 10 L 12 14"), pen = path("M 4 20 L 5 15 L 16 4 L 20 8 L 9 19 Z"),
            bulb = path("M 9 17 C 3 13.500 6 5 12 5 C 18 5 21 13.500 15 17 Z M 10 21 L 14 21"), dots = path("M 12 4.800 L 12 5.200 O 12 5 0.600 M 12 11.800 L 12 12.200 O 12 12 0.600 M 12 18.800 L 12 19.200 O 12 19 0.600"),
            check = path("M 5 13 L 10 18 L 19 6");
    private final Path[] kindIcon = {path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 9 3 L 9 21 M 15 3 L 15 21 M 3 9 L 21 9 M 3 15 L 21 15"),
            path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 7 7 L 12 7 L 12 12 L 7 12 Z M 16 7 L 17.500 7 L 17.500 17.500 L 7 17.500 L 7 16 L 16 16 Z"),
            path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 3 3 L 21 21 M 21 3 L 3 21"), path("M 6 6 L 18 6 L 18 18 L 6 18 Z M 12 6 L 12 18 M 6 12 L 18 12"),
            path("M 5 5 L 19 5 L 19 19 L 5 19 Z M 12 5 L 12 19 M 5 9.700 L 19 9.700 M 5 14.300 L 19 14.300"),
            path("M 2 2 L 22 2 L 22 22 L 2 22 Z M 7 2 L 7 22 M 12 2 L 12 22 M 17 2 L 17 22 M 2 8.700 L 22 8.700 M 2 15.300 L 22 15.300"),
            path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 10 3 L 10 8 L 7 8 L 7 14 L 13 14 L 13 21 M 13 14 L 16 14 L 16 9 L 21 9"),
            path("M 3 3 L 21 3 L 21 21 L 3 21 Z M 7 7 L 10.500 7 L 10.500 10.500 L 7 10.500 Z M 13.500 7 L 17 7 L 17 10.500 L 13.500 10.500 Z M 7 13.500 L 10.500 13.500 L 10.500 17 L 7 17 Z M 13.500 13.500 L 17 13.500 L 17 17 L 13.500 17 Z")};

    private int screen = HOME, from = HOME, sheet = NONE, pick, statKind;
    private float enter = 1, slide = 1;
    /** Çubuk yatık telefonda sağda durur. */
    private boolean side;
    private int strip;
    private int making;

    private final Game[] slots = new Game[3];
    private int slot;
    private Game game;
    private int kind, sel = -1;
    /** Hücre seçili değilken tuşundan seçilip tahtada vurgulanan sayı; yoksa 0. */
    private int mark;
    private boolean noteMode, focus, dirty;
    private long clock;
    private float[] pop = new float[144], glow = new float[144];
    private Logic.Step[] hint;
    private int hintAt, hintCell = -1, hintDigit;
    private boolean hintWrong;
    // Kazanma panelinde gösterilenler
    private int wonCoins, wonBadges;
    private boolean wonBest;

    // Ayarlar
    private final int[] set = new int[SETTING.length];
    private final int[] worn = new int[3], owned = new int[3];
    private int accent, onAccent, mine, hi, same, err, errBack;
    private boolean light, wasNight;
    private final Typeface[] faces = new Typeface[12];
    private Typeface digitFace;

    // Tahtanın bu karedeki yeri
    private float bx, by, cs, gap, half;
    private final Path cages = new Path();
    private String cageKey = "";

    private final Runnable tick = new Runnable() {
        public void run() {
            if (!running()) return;
            sync();
            invalidate();
            handler.postDelayed(this, 1000 - game.time % 1000 + 5);
        }
    };
    private final Runnable saver = new Runnable() {
        public void run() {
            if (!dirty || game == null) return;
            dirty = false;
            store.later(SLOT[slot], game.save());
        }
    };

    App(Activity a) {
        super(a);
        store = new Store(a);
        still = BACK;
        mute = SWALLOW;
        speak();
        feel = new Feel(a, new int[] {R.raw.dugme, R.raw.rakam, R.raw.not, R.raw.hata, R.raw.tamam, R.raw.bitti});
        for (int i = 0; i < set.length; i++) set[i] = store.num(SETTING[i], SETTING_DEFAULT[i]);
        for (int i = 0; i < 3; i++) {
            worn[i] = store.num(GOODS[i], 0);
            owned[i] = store.num(GOODS[i] + "Own", 1);
            slots[i] = Game.load(store.load(SLOT[i]));
        }
        kind = store.num("kind", 0);
        slot = store.num("slot", 0);
        statKind = kind;
        style();
    }

    private String t(String k) {
        return text.get(k);
    }

    /** Seçilen dili, seçilmemişse telefonunkini yükler. */
    private void speak() {
        locale = Locale.getDefault().toString();
        int i = Text.find(store.text("lang"));
        auto = i < 0;
        if (auto) i = Text.system();
        if (!readable(i)) i = Text.find("en");
        if (text == null || text.lang != i) text = new Text(activity, i);
        language(i);
    }

    private String badge(int i) {
        return i > 0 && i < 4 ? text.get("badgeN", i == 1 ? "10" : i == 2 ? "50" : "100", "") : t("badge" + i);
    }

    private String rule(int k) {
        return k == Grid.CLASSIC ? text.get("ruleN", "1-9", "3x3") : k == Grid.MINI4 ? text.get("ruleN", "1-4", "2x2") : k == Grid.MINI6 ? text.get("ruleN", "1-6", "3x2")
                : k == Grid.BIG ? text.get("ruleN", "1-12", "4x3") : t("rule" + k);
    }

    // --- görünüm ayarı ---

    private void style() {
        wasNight = night();
        light = set[MODE] == 1 || set[MODE] == 0 && !wasNight;
        int th = light ? 0 : 1 + set[DARK];
        int[] safe = SAFE[set[BLIND]];
        accent = safe != null ? safe[0] : ACCENT[worn[0]];
        onAccent = lum(accent) > 115 ? ON_ORANGE : 0xFFFFFFFF;
        int back = th == 0 ? 0xFFECECEF : th == 1 ? 0xFF1B1C20 : 0xFF000000, tileC = th == 0 ? 0xFFFFFFFF : th == 1 ? 0xFF2B2C33 : 0xFF17171A;
        mine = light ? mix(accent, 0xFF000000, .32f) : mix(accent, 0xFFFFFFFF, .3f);
        hi = mix(tileC, accent, light ? .15f : .14f);
        same = mix(tileC, accent, light ? .4f : .38f);
        err = light ? 0xFFC4162A : 0xFFFF8C96;
        errBack = light ? 0xFFFBD5D9 : 0xFF55242C;
        if (safe != null) {
            err = safe[light ? 1 : 2];
            errBack = mix(tileC, err, light ? .22f : .3f);
        }
        digitFace = face(worn[2]);
        feel.sound = set[SOUND] == 1;
        feel.haptic = set[HAPTIC] == 1;
        strip = th == 0 ? 0xFFDFE0E5 : th == 1 ? 0xFF26272D : 0xFF131316;
        colors(back, tileC, light ? 0xFF1B1B1D : 0xFFF1F1F3, light ? 0xFF66666D : 0xFFA3A3AD, light ? 0xFFD3D3D9 : 0xFF3B3C44, light);
    }

    /** Rakam stilleri; ilk kullanıldığında yüklenir. */
    private Typeface face(int i) {
        if (i == 0) return plain;
        if (faces[i] == null) faces[i] = Typeface.createFromAsset(activity.getAssets(), "r" + i + ".ttf");
        return faces[i];
    }

    void configured() {
        if (!locale.equals(Locale.getDefault().toString())) speak();
        if (night() != wasNight) style();
        invalidate();
    }

    private static int lum(int c) {
        return ((c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255)) / 10;
    }

    // --- akış ---

    private void show(int s) {
        if (s == GAME || screen == GAME) sync();
        from = screen;
        screen = s;
        sheet = NONE;
        enter = 0;
        hint = null;
        hintCell = -1;
        focusId = -1;
        resetScroll();
        restartClock();
    }

    private void open(int s) {
        sync();
        sheet = s;
        slide = 0;
        focusId = -1;
        restartClock();
    }

    private void closeSheet() {
        if (sheet == MAKING) making++;
        if (sheet == WON || sheet == LOST) {
            show(HOME);
            return;
        }
        sheet = NONE;
        focusId = -1;
        restartClock();
    }

    private void leave() {
        save();
        show(HOME);
    }

    /** Oyunu kaydıyla birlikte siler. */
    private void discard() {
        handler.removeCallbacks(saver);
        dirty = false;
        store.save(SLOT[slot], "");
        slots[slot] = game = null;
        sel = -1;
        show(HOME);
    }

    private boolean goBack() {
        if (sheet != NONE) closeSheet();
        else if (hintCell >= 0) endHint();
        else if (screen == HOME) return false;
        else if (screen == GAME) leave();
        else if (screen == LANGUAGES) show(SETTINGS);
        else show(from == GAME && game != null && screen == HOW ? GAME : HOME);
        return true;
    }

    private boolean running() {
        return focus && screen == GAME && sheet == NONE && game != null && !game.done && !game.lost;
    }

    /** Geçen süreyi oyuna ekler. */
    private void sync() {
        long now = SystemClock.uptimeMillis();
        if (clock != 0 && game != null && !game.done) game.time += now - clock;
        clock = clock == 0 ? 0 : now;
    }

    private void restartClock() {
        handler.removeCallbacks(tick);
        invalidate();
        clock = running() ? SystemClock.uptimeMillis() : 0;
        if (clock != 0) handler.postDelayed(tick, 1000 - game.time % 1000 + 5);
    }

    void focused(boolean has) {
        sync();
        focus = has;
        restartClock();
        invalidate();
    }

    void pause() {
        feel.rest();
        sync();
        focus = false;
        restartClock();
        dirty |= game != null;
        save();
    }

    private void changed() {
        dirty = true;
        handler.removeCallbacks(saver);
        handler.postDelayed(saver, 250);
    }

    private void save() {
        handler.removeCallbacks(saver);
        if (!dirty || game == null) return;
        dirty = false;
        store.save(SLOT[slot], game.save());
    }

    private static String today(int back) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, -back);
        return String.valueOf(c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH));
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
        clock = 0;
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
        if (hint == null) return text.get("hNone", "" + hintDigit, "");
        Logic.Step s = hint[hintAt];
        StringBuffer d = new StringBuffer();
        if (s.cell >= 0) d.append(s.digit);
        else for (int i = 0; i < game.grid.n; i++) if ((s.digits >> i & 1) != 0) d.append(d.length() > 0 ? ", " : "").append(i + 1);
        String u = "";
        if (s.unitType >= 0) u = text.get(s.unitType == Grid.BOX && game.grid.kind == Grid.JIGSAW ? "unit6" : "unit" + s.unitType, "" + s.unitNo, "");
        // Gizli ikili ve üçlüde sayılar değil kaç tane oldukları yazılır; çıplak ikili ve üçlü aynı metni kullanır
        if (s.tech == 6 || s.tech == 8) return text.get("h6", s.tech == 6 ? "2" : "3", u);
        return text.get("h" + (s.tech == 5 ? 4 : s.tech), d.toString(), u);
    }

    // --- dokunma ---

    /** Kaymayan ekranlarda düğme sesi parmak kalkınca değil değince gelir. */
    protected void touched(int id, boolean release) {
        feel.wake();
        ticked = release && id != SWALLOW && id != HINT_NEXT;
        if (ticked) feel.play(Feel.TICK);
    }

    protected void click(int id, int a) {
        if (id == SWALLOW) return;
        boolean heard = ticked;
        ticked = false;
        if (!heard && id != CELL && id != DIGIT && id != TOOL && id != HINT_NEXT) feel.play(Feel.TICK);
        switch (id) {
            case GO:
                if (screen == GAME) save();
                show(a);
                break;
            case SHEET: open(a); break;
            case CLOSE: closeSheet(); break;
            case BACK: goBack(); break;
            case LEFT_GAME: leave(); break;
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
            case DISCARD: discard(); break;
            case FILL:
                closeSheet();
                if (game.fillNotes()) changed();
                break;
            case AGAIN:
                show(HOME);
                open(LEVELS);
                break;
            case ROW:
                if (a == LANG) languages();
                else if (OPTIONS[a] != 0) {
                    pick = a;
                    open(PICK);
                } else if (a != HAPTIC || feel.canVibrate) {
                    set[a] ^= 1;
                    store.put(SETTING[a], set[a]);
                    style();
                }
                break;
            case CHOOSE:
                set[pick] = a;
                store.put(SETTING[pick], a);
                closeSheet();
                style();
                break;
            case TONGUE:
                store.text("lang", a < 0 ? "" : Text.LANGS[a][0]);
                speak();
                show(SETTINGS);
                break;
            case ITEM: buy(a >> 8, a & 255); break;
            case STAT: statKind = a; break;
        }
        invalidate();
    }

    private void closeAfterRestart() {
        sheet = NONE;
        clock = 0;
        restartClock();
    }

    private void buy(int g, int i) {
        if ((owned[g] >> i & 1) == 0) {
            int coins = store.num("coins", 0);
            if (coins < PRICE[g][i]) return;
            store.put("coins", coins - PRICE[g][i]);
            owned[g] |= 1 << i;
            store.put(GOODS[g] + "Own", owned[g]);
        }
        worn[g] = i;
        store.put(GOODS[g], i);
        style();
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

    protected void draw() {
        enter = run(enter, .2f);
        if (sheet != NONE || hintCell >= 0) slide = run(slide, .22f);
        float right = x1, bottom = y1;
        side = x1 - x0 > (y1 - y0) * 1.05f && y1 - y0 < 480 * dp;
        if (side) x1 -= 58 * dp;
        else y1 -= 54 * dp;
        canvas.save();
        if (enter < 1) canvas.translate((1 - ease(enter)) * 28 * dp * (screen == HOME != rtl ? -1 : 1), 0);
        if (screen != GAME) mirror((x0 + x1) / 2);
        switch (screen) {
            case HOME: home(); break;
            case TYPES: types(); break;
            case GAME: play(); break;
            case SETTINGS: settings(); break;
            case STATS: stats(); break;
            case SHOP: shop(); break;
            case LANGUAGES: tongues(); break;
            default: how();
        }
        unmirror();
        canvas.restore();
        toolbar(right, bottom);
        x1 = right;
        y1 = bottom;
        if (sheet != NONE) sheet();
        unmirror();
    }

    /** Gezinme çubuğu: altta, yatık telefonda sağda. Geri bir uçta, menü öteki uçta, işler arada. */
    private void toolbar(float right, float bottom) {
        float w = getWidth(), h = getHeight();
        paint.setColor(strip);
        if (side) {
            canvas.drawRect(x1, 0, w, h, paint);
            hit(x1, 0, w, h, SWALLOW, 0, true);
        } else {
            canvas.drawRect(0, y1, w, h, paint);
            hit(0, y1, w, h, SWALLOW, 0, true);
        }
        if (screen == HOME) {
            boolean wide = !side && right - x0 > (y1 - y0) * 1.05f;
            float half = Math.min(420 * dp, (wide ? (right - x0) / 2 : right - x0) - 40 * dp) / 2, c = wide ? x0 + (right - x0) * .75f : (x0 + right) / 2;
            float step = side ? Math.min(60 * dp, (bottom - y0 - 30 * dp) / 4) : Math.min(56 * dp, half / 2.6f);
            Path[] ic = {help, bars, bag, gear};
            int[] go = {HOW, STATS, SHOP, SETTINGS};
            for (int i = 0; i < 4; i++) {
                float x = c + half - 12 * dp - (3 - i) * step;
                if (side) item(ic[i], (x1 + right) / 2, y0 + step * (i + .5f), step, true, false, GO, go[i]);
                else item(ic[i], rtl ? x0 + right - x : x, (y1 + bottom) / 2, step, true, false, GO, go[i]);
            }
            float v = wide ? x0 + 20 * dp : c - half;
            if (side) text("v" + VERSION, (x1 + right) / 2, bottom - 16 * dp, 13 * dp, muted, CENTER, normal, 52 * dp);
            else text("v" + VERSION, rtl ? x0 + right - v : v, (y1 + bottom) / 2, 13 * dp, muted, rtl ? RIGHT : LEFT, normal, 0);
            return;
        }
        float most = Math.min(right - x0, (screen == GAME ? 560 : 544) * dp), edge = (x0 + right - most) / 2, step = Math.min(side ? 60 * dp : 64 * dp, (side ? bottom - y0 : most) / 6);
        int n = screen == GAME ? 6 : 1;
        for (int i = 0; i < n; i++) {
            float k = (side ? bottom - y0 - step : most - step) / 5 * i + step / 2;
            // Sağdan sola dillerde yalnızca geri ile menü yer değiştirir; araçların sırası aynı kalır
            if (!side && rtl && (i == 0 || i == 5)) k = most - k;
            float x = side ? (x1 + right) / 2 : edge + k, y = side ? bottom - k : (y1 + bottom) / 2;
            if (i == 0) {
                mirror(x);
                // Oyunda geri yerine çarpı durur ve çıkmadan önce sorar
                if (screen == GAME) item(cross, x, y, step, true, false, SHEET, LEAVE);
                else item(back, x, y, step, true, false, BACK, 0);
                unmirror();
            } else if (i == 5) item(dots, x, y, step, true, false, SHEET, MENU);
            else item(i == 1 ? undo : i == 2 ? redo : i == 3 ? pen : bulb, x, y, step, i > 2 || (i == 1 ? game.canUndo() : game.canRedo()), i == 3 && noteMode, TOOL, i - 1);
        }
    }

    private void item(Path p, float x, float y, float room, boolean on, boolean lit, int id, int arg) {
        float a = side ? 29 * dp : room / 2, b = side ? room / 2 : 27 * dp;
        int c = !on ? mix(strip, muted, .5f) : lit || pressed(id, arg) ? mine : ink;
        arrow(p, x, y, 26 * dp, c);
        if (lit) box(x - 18 * dp, y + 20 * dp, x + 18 * dp, y + 23 * dp, 1.5f * dp, c);
        if (on) hit(x - a, y - b, x + a, y + b, id, arg, id == TOOL);
    }

    private float r(float v) {
        int s = worn[1];
        return s == SQUARE || s == LINES ? 3 * dp : s == ROUND || s == CIRCLE ? v * 1.5f : v;
    }

    private void button(float l, float t, float rr, float b, String s, String side, int id, int arg, boolean main) {
        // Silme düğmesi her temada kırmızıdır
        boolean danger = id == DISCARD || id == SHEET && arg == SURE;
        int c = danger ? 0xFFD3303A : main ? accent : tile;
        if (pressed(id, arg)) c = mix(c, ink, .12f);
        box(l, t, rr, b, 16 * dp, c);
        int fg = danger ? 0xFFFFFFFF : main ? onAccent : ink;
        float y = (t + b) / 2;
        if (side == null) text(s, (l + rr) / 2, y, (main ? 21 : 19) * dp, fg, CENTER, main ? bold : normal, rr - l - 24 * dp);
        else {
            float w = side.length() == 0 ? 0 : text(side, rr - 20 * dp, y, 15 * dp, main ? onAccent : muted, RIGHT, normal, (rr - l) * .45f);
            text(s, l + 20 * dp, y, 19 * dp, fg, LEFT, normal, rr - l - w - 52 * dp);
        }
        hit(l, t, rr, b, id, arg, false);
    }

    /** Ortalanmış içerik sütunu: sol kenar. */
    private float column(float most) {
        return Math.max(x0 + 20 * dp, (x0 + x1 - most * dp) / 2);
    }

    /** Kaydırılan sayfa başlar; içeriğin ilk y değerini döndürür. */
    private float page() {
        canvas.save();
        canvas.clipRect(-getWidth(), y0 + 60 * dp, 2 * getWidth(), getHeight());
        return y0 + 64 * dp - scroll;
    }

    private void endPage(float bottom, String name) {
        canvas.restore();
        scrollMax = Math.max(0, bottom + scroll - y1 + 16 * dp);
        paint.setColor(bg);
        canvas.drawRect(-getWidth(), 0, 2 * getWidth(), y0 + 60 * dp, paint);
        hit(-getWidth(), 0, 2 * getWidth(), y0 + 60 * dp, SWALLOW, 0, true);
        text(name, column(520) + 4 * dp, y0 + 32 * dp, 22 * dp, ink, LEFT, bold, x1 - x0 - 48 * dp);
    }

    private static String clock(long ms) {
        long s = ms / 1000;
        String m = two(s / 60 % 60) + ":" + two(s % 60);
        return s >= 3600 ? s / 3600 + ":" + m : m;
    }

    private static String two(long v) {
        return v < 10 ? "0" + v : "" + v;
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
        float l = column(520), rr = x0 + x1 - l, y = page();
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
            s = text.get("cage", "" + g.sums[c], "" + game.cageLeft(c));
        }
        // Tahta dolup çözülmediyse kaç yanlış olduğu yazılır, yerleri gösterilmez
        int bad = game.limited() ? 0 : game.wrongWhenFull();
        String miss = game.limited() ? text.get("mistakes", game.mistakes + "/3", "") : bad > 0 ? text.get("mistakes", "" + bad, "") : "";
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

    private void sheet() {
        paint.setColor((int) (120 * ease(slide)) << 24);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        clearHits();
        mirror((x0 + x1) / 2);
        boolean modal = sheet == MAKING;
        hit(-getWidth(), 0, 2 * getWidth(), getHeight(), modal ? SWALLOW : CLOSE, 0, modal);
        float w = Math.min(x1 - x0, 480 * dp), l = x0 + (x1 - x0 - w) / 2, r = l + w, pad = 20 * dp;
        int rows = sheet == LEVELS ? Grid.levels(kind) + 1 : sheet == DAILY ? 2 : sheet == MENU ? 4 : sheet == WON || sheet == SURE || sheet == LEAVE ? 2 : sheet == LOST ? 2 : sheet == PICK ? OPTIONS[pick] : 0;
        float extra = sheet == WON ? (150 + 26 * Grid.bits(wonBadges)) * dp : sheet == LOST ? 52 * dp : sheet == MAKING ? 150 * dp : sheet == LEVELS ? 0 : 44 * dp;
        float full = y1 - y0 - 20 * dp, bh = Math.min(58 * dp, (full - extra - pad * 2) / Math.max(1, rows) - 10 * dp), step = bh + 10 * dp;
        float h = pad * 2 + extra + rows * step - (rows > 0 ? 10 * dp : 0), y = y1 - h + (1 - ease(slide)) * h * .6f;
        box(l, y, r, getHeight() + 40 * dp, 24 * dp, bg);
        hit(l, y, r, getHeight(), SWALLOW, 0, true);
        l += pad;
        r -= pad;
        y += pad;
        float c = (l + r) / 2;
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
            String[] a = {t("time"), t(wonBest ? "newBest" : "best"), t("coins")};
            String[] v = {clock(game.time), clock(store.num("b" + game.grid.kind + game.level, 0)), "+" + wonCoins};
            for (int i = 0; i < 3; i++) {
                float m = l + (r - l) * (i * 2 + 1) / 6;
                float shift = i == 2 ? 13 * dp : 0, tw = text(v[i], m + shift, y + 74 * dp, 25 * dp, i == 1 && wonBest ? mine : ink, CENTER, bold, (r - l) / 3 - 34 * dp);
                if (i == 2) coin(m + shift - tw / 2 - 15 * dp, y + 74 * dp, 24 * dp, ORANGE, ON_ORANGE);
                label(a[i], m, y + 102 * dp, 14 * dp, (r - l) / 3 - 8 * dp);
            }
            float yy = y + 134 * dp;
            for (int i = 0; i < BADGES; i++) if ((wonBadges >> i & 1) != 0) {
                text(text.get("badgeWon", badge(i), ""), c, yy, 16 * dp, mine, CENTER, normal, r - l);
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
        text(t(sheet == DAILY ? "daily" : sheet == MENU ? "menu" : sheet == SURE ? "sure" : sheet == LEAVE ? "leave" : SETTING[pick]), l + 4 * dp, y + 14 * dp, 20 * dp, ink, LEFT, bold, r - l);
        y += extra;
        if (sheet == DAILY) {
            for (int i = 0; i < 2; i++) {
                Game g = slots[i + 1];
                boolean now = g != null && g.day.equals(today(0));
                boolean over = now && g.done;
                button(l, y + step * i, r, y + step * i + bh, kindName(i), !now ? t("level1") : clock(g.time), over ? SWALLOW : DAY, i, false);
                if (over) icon(check, (l + r) / 2, y + step * i + bh / 2, 24 * dp, mine);
            }
        } else if (sheet == MENU) {
            button(l, y, r, y + bh, t("fill"), "", FILL, 0, false);
            button(l, y + step, r, y + step + bh, t("restart"), "", RESTART, 0, false);
            button(l, y + step * 2, r, y + step * 2 + bh, t("how"), "", GO, HOW, false);
            button(l, y + step * 3, r, y + step * 3 + bh, t("delete"), "", SHEET, SURE, false);
        } else if (sheet == LEAVE) {
            button(l, y, r, y + bh, t("home"), null, LEFT_GAME, 0, true);
            button(l, y + step, r, y + step + bh, t("cancel"), null, CLOSE, 0, false);
        } else if (sheet == SURE) {
            // Vazgeç, menüdeki silme düğmesinin yerinde durur; çift dokunuş oyunu silmez
            button(l, y, r, y + bh, t("delete"), null, DISCARD, 0, false);
            button(l, y + step, r, y + step + bh, t("cancel"), null, CLOSE, 0, false);
        } else for (int i = 0; i < rows; i++) {
            float yy = y + step * i;
            button(l, yy, r, yy + bh, t(SETTING[pick] + i), "", CHOOSE, i, false);
            if (i == set[pick]) icon(check, r - 28 * dp, yy + bh / 2, 24 * dp, mine);
        }
    }

    // --- sayfalar ---

    private void settings() {
        float l = column(520), rr = x0 + x1 - l, y = page();
        int i = 0;
        for (int g = 0; g < GROUP.length; g++) {
            float rh = 54 * dp, b = y + rh * GROUP[g];
            box(l, y, rr, b, 16 * dp, tile);
            for (int k = 0; k < GROUP[g]; k++, i++) {
                float m = y + rh * (k + .5f);
                boolean dead = i == HAPTIC && !feel.canVibrate;
                if (k > 0) {
                    paint.setColor(mix(tile, line, .6f));
                    canvas.drawRect(l + 16 * dp, y + rh * k, rr - 16 * dp, y + rh * k + Math.max(1, dp * .7f), paint);
                }
                float side = 62 * dp;
                if (OPTIONS[i] != 0) side = text(i == LANG ? Text.LANGS[text.lang][1] : t(SETTING[i] + set[i]), rr - 16 * dp, m, 17 * dp, muted, RIGHT, normal, (rr - l) * .45f) + 30 * dp;
                else if (dead) side = text(t("noHaptic"), rr - 74 * dp, m, 14 * dp, muted, RIGHT, normal, (rr - l) * .35f) + 90 * dp;
                if (OPTIONS[i] == 0) toggle(rr - 16 * dp, m, set[i] == 1 && !dead, dead);
                text(t(SETTING[i]), l + 16 * dp, m, 17 * dp, dead ? muted : ink, LEFT, normal, rr - l - side - 24 * dp);
                hit(l, y + rh * k, rr, y + rh * (k + 1), ROW, i, false);
            }
            y = b + 10 * dp;
        }
        y = Math.max(y + 20 * dp, y1 - 66 * dp - scroll);
        text("renstek", (l + rr) / 2, y + 12 * dp, 24 * dp, ORANGE, CENTER, title, 0);
        text(t("version") + " " + VERSION, (l + rr) / 2, y + 38 * dp, 13 * dp, muted, CENTER, normal, 0);
        endPage(y + 50 * dp, t("settings"));
    }

    private void languages() {
        show(LANGUAGES);
        shown = new int[Text.LANGS.length + 1];
        shown[0] = -1;
        shownCount = 1;
        int at = 0;
        // Telefonun gösteremediği diller listede yer almaz
        for (int i = 0; i < Text.LANGS.length; i++) if (readable(i)) {
            if (i == text.lang && !auto) at = shownCount;
            shown[shownCount++] = i;
        }
        scroll = scrollMax = Math.max(0, at * 54 * dp - (y1 - y0) / 3);
    }

    private int[] shown;
    private int shownCount;

    private void tongues() {
        float l = column(520), rr = x0 + x1 - l, y = page(), rh = 54 * dp;
        box(l, y, rr, y + rh * shownCount, 16 * dp, tile);
        for (int i = 0; i < shownCount; i++, y += rh) {
            // Klavye odağı ekranın biraz dışına da gidebilsin
            if (y + rh < y0 || y > getHeight() + rh) continue;
            int g = shown[i];
            boolean on = auto ? g < 0 : g == text.lang;
            float m = y + rh / 2;
            if (pressed(TONGUE, g)) box(l, y, rr, y + rh, 16 * dp, mix(tile, ink, .08f));
            if (i > 0) {
                paint.setColor(mix(tile, line, .6f));
                canvas.drawRect(l + 16 * dp, y, rr - 16 * dp, y + Math.max(1, dp * .7f), paint);
            }
            text(g < 0 ? t("mode0") : Text.LANGS[g][1], l + 16 * dp, m, 18 * dp, on ? mine : ink, LEFT, g < 0 ? normal : font(g), rr - l - 70 * dp);
            if (on) icon(check, rr - 28 * dp, m, 24 * dp, mine);
            hit(l, y, rr, y + rh, TONGUE, g, false);
        }
        endPage(y, t("language"));
    }

    private void toggle(float r, float y, boolean on, boolean dead) {
        float w = 46 * dp, h = 26 * dp;
        box(r - w, y - h / 2, r, y + h / 2, h / 2, dead ? line : on ? accent : mix(tile, muted, .75f));
        paint.setColor(dead ? mix(line, tile, .5f) : 0xFFFFFFFF);
        canvas.drawCircle(on ? r - h / 2 : r - w + h / 2, y, h / 2 - 3 * dp, paint);
    }

    /** Ortalanmış küçük başlık; sığmıyorsa ortaya en yakın boşluktan ikiye bölünür. */
    private void label(String s, float x, float y, float size, float most) {
        int cut = -1, mid = s.length() / 2;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == ' ' && (cut < 0 || Math.abs(i - mid) < Math.abs(cut - mid))) cut = i;
        if (cut < 0 || width(s, size, normal) <= most) {
            text(s, x, y, size, muted, CENTER, normal, most);
            return;
        }
        text(s.substring(0, cut), x, y - size * .35f, size, muted, CENTER, normal, most);
        text(s.substring(cut + 1), x, y + size * .85f, size, muted, CENTER, normal, most);
    }

    private void stats() {
        float l = column(520), rr = x0 + x1 - l, y = page(), w = rr - l;
        int started = 0, won = 0;
        for (int k = 0; k < Grid.KINDS; k++) {
            won += wins(k);
            for (int i = 0; i < Grid.levels(k); i++) started += store.num("s" + k + i, 0);
        }
        String last = store.text("lastDay");
        int streak = last.equals(today(0)) || last.equals(today(1)) ? store.num("streak", 0) : 0;
        String[] a = {t("played"), t("solved"), t("streak"), t("coins")}, v = {"" + started, "" + won, "" + streak, "" + store.num("coins", 0)};
        box(l, y, rr, y + 84 * dp, 16 * dp, tile);
        for (int i = 0; i < 4; i++) {
            float m = l + w * (i * 2 + 1) / 8;
            float shift = i == 3 ? 11 * dp : 0, tw = text(v[i], m + shift, y + 32 * dp, 25 * dp, ink, CENTER, bold, w / 4 - 30 * dp);
            if (i == 3) coin(m + shift - tw / 2 - 13 * dp, y + 32 * dp, 21 * dp, ORANGE, ON_ORANGE);
            label(a[i], m, y + 60 * dp, 13 * dp, w / 4 - 8 * dp);
        }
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

    private void shop() {
        float l = column(520), rr = x0 + x1 - l, y = page(), w = rr - l;
        int coins = store.num("coins", 0);
        box(l, y, rr, y + 64 * dp, 16 * dp, tile);
        coin(l + 38 * dp, y + 32 * dp, 42 * dp, ORANGE, ON_ORANGE);
        float cw = text("" + coins, l + 70 * dp, y + 32 * dp, 28 * dp, ink, LEFT, bold, 0);
        text(t("coins"), l + 80 * dp + cw, y + 34 * dp, 15 * dp, muted, LEFT, normal, 0);
        y += 76 * dp;
        y += paragraph(t("earn"), l + 4 * dp, y, w - 8 * dp, 15 * dp, muted, true) + 14 * dp;
        for (int g = 0; g < 3; g++) {
            text(t(GOODS[g]), l + 4 * dp, y + 10 * dp, 20 * dp, ink, LEFT, bold, w);
            y += 30 * dp;
            float rh = 60 * dp;
            int n = PRICE[g].length;
            box(l, y, rr, y + rh * n, 16 * dp, tile);
            for (int i = 0; i < n; i++, y += rh) {
                float m = y + rh / 2, s = 19 * dp, ix = l + 36 * dp;
                boolean own = (owned[g] >> i & 1) != 0, on = worn[g] == i;
                if (g == 0) shape(worn[1] == LINES ? TILE : worn[1], ix - s, m - s, 2 * s, ACCENT[i], 0);
                else if (g == 1 && i == LINES) sheet(ix - s + 2 * dp, m - s + 2 * dp, 2 * s - 4 * dp, tile, ink, ink, dp);
                else {
                    shape(g == 1 ? i : TILE, ix - s, m - s, 2 * s, g == 1 ? accent : bg, 0);
                    number("5", ix, m, g == 1 ? 20 * dp : 25 * dp, g == 1 ? onAccent : ink, g == 1 ? digitFace : face(i), 0);
                }
                String s2 = on ? t("inUse") : own ? t("use") : "" + PRICE[g][i];
                float mark = on || own ? 0 : 12 * dp;
                boolean can = own || coins >= PRICE[g][i];
                float bw = Math.min(w * .42f, Math.max(92 * dp, width(s2, 15 * dp, normal) + 26 * dp + mark * 2));
                if (!on) {
                    box(rr - 14 * dp - bw, m - 19 * dp, rr - 14 * dp, m + 19 * dp, 12 * dp, can ? own ? bg : accent : mix(tile, line, .5f));
                    hit(l, y, rr, y + rh, ITEM, g << 8 | i, false);
                }
                if (mark > 0) coin(rr - 14 * dp - bw / 2 - width(s2, 15 * dp, normal) / 2, m, 20 * dp, can ? onAccent : muted, can ? accent : tile);
                text(s2, rr - 14 * dp - bw / 2 + mark, m, 15 * dp, on ? mine : !can ? muted : own ? ink : onAccent, CENTER, normal, bw - 16 * dp);
                text(t(GOODS[g] + i), l + 68 * dp, m, 17 * dp, ink, LEFT, normal, w - 92 * dp - bw);
            }
            y += 20 * dp;
        }
        endPage(y, t("shop"));
    }

    private void how() {
        float l = column(520), rr = x0 + x1 - l, y = page(), w = rr - l - 32 * dp;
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
