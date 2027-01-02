package renstek.core;

import android.app.Activity;
import android.graphics.Path;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import java.util.Calendar;
import java.util.Locale;

/**
 * Oyunların ortak kabuğu: ekranlar arası geçiş, alttan açılan paneller, tema, ayarlar, dil seçimi, düğmeler, süre.
 * Oyun yalnızca kendi ekranlarını çizer. Ayarların ilk beşi her oyunda aynıdır.
 */
public abstract class Shell extends Ui {
    // Ekranlar; oyunun kendi ekranları 10'dan başlar
    protected static final int HOME = 0, GAME = 1, SETTINGS = 2, STATS = 3, SHOP = 4, HOW = 5, LANGUAGES = 6;
    // Paneller; oyununkiler 10'dan başlar
    protected static final int NONE = 0, PICK = 1, SURE = 2, MENU = 3, WON = 4, LEAVE = 5;
    // Dokunma kimlikleri; oyununkiler 100'den başlar
    protected static final int GO = 1, SHEET = 2, CLOSE = 3, BACK = 4, ROW = 5, CHOOSE = 6, TONGUE = 7, SWALLOW = 8, DISCARD = 9, TAB = 10, TRY = 11, ITEM = 12;
    protected static final int MODE = 0, DARK = 1, LANG = 2, SOUND = 3, HAPTIC = 4;
    public static final int[] ACCENT = {ORANGE, 0xFF2E8FD0, 0xFF3C9A5F, 0xFF8D6BD6, 0xFFE0607E, 0xFFD23B3B, 0xFF14A3A0, 0xFF7FB53C, 0xFFF08BB4, 0xFF4458C7, 0xFFA8714A, 0xFFE3AE27};
    // Renk körü modlarının vurgu rengi
    private static final int[] SAFE = {0, 0xFF0072B2, 0xFF0072B2, 0xFF009E8E, 0xFF7A7A82};

    protected final Store store;
    protected final Feel feel;
    private boolean closed;
    /** Kapanmış uygulamanın bekleyen işleri çalışmaz. */
    protected final Handler handler = new Handler() {
        public void dispatchMessage(Message m) {
            if (!closed) super.dispatchMessage(m);
        }
    };
    private final String version;
    private Text text;
    private boolean auto, wasNight, ticked;
    private String locale;

    protected int screen = HOME, from = HOME, sheet = NONE;
    protected float enter = 1, slide = 1;
    private int pick;

    // Ayarlar: adı, baştaki değeri, seçenek sayısı (0 açma/kapama, -1 dil listesi, -2 oyunun kendi sayfası), gruplar
    private final String[] names;
    private final int[] options, groups;
    private final int blind;
    protected final int[] set;
    protected boolean light;
    /** accent düğme rengi, mine aynı rengin yazıda okunan tonu. */
    protected int accent, onAccent, mine;

    /** Alt çubuk: yatık telefonda sağda durur. strip çubuğun, barInk simgelerinin rengi. */
    protected boolean side;
    protected int strip, barInk;
    private float right, low;

    /** Mağaza: bölümler, fiyatlar, takılan ve alınmış görünümler; her oyunda aynı düzende çizilir. */
    private String[] goods;
    private int[][] price;
    private Path[] tabs;
    protected int[] worn = new int[0];
    private int[] owned;
    private int colors = -1;
    protected int tab, tried;

    private boolean focus;
    private long clock;

    protected final Path back = path("M 15 5 L 8 12 L 15 19"), cross = path("M 6 6 L 18 18 M 18 6 L 6 18"), gear = path("M 4 7 L 13 7 M 19 7 L 20 7 M 4 17 L 5 17 M 11 17 L 20 17 O 16 7 3 O 8 17 3"),
            bars = path("M 5 20 L 5 13 M 12 20 L 12 4 M 19 20 L 19 9"), bag = path("M 5 9 L 19 9 L 18 20 L 6 20 Z M 9 9 L 9 7 C 9 3 15 3 15 7 L 15 9"),
            help = path("M 8.5 9 C 8.5 4.3 15.5 4.3 15.5 9 C 15.5 11.5 12 11.5 12 14 M 12 18.4 L 12 18.6"),
            undo = path("M 9 6 L 4 11 L 9 16 M 4 11 L 14 11 C 21 11 21 21 14 21 L 11 21"), redo = path("M 15 6 L 20 11 L 15 16 M 20 11 L 10 11 C 3 11 3 21 10 21 L 13 21"),
            bulb = path("M 9 17 C 3 13.500 6 5 12 5 C 18 5 21 13.500 15 17 Z M 10 21 L 14 21"), dots = path("M 12 4.800 L 12 5.200 O 12 5 0.600 M 12 11.800 L 12 12.200 O 12 12 0.600 M 12 18.800 L 12 19.200 O 12 19 0.600"),
            check = path("M 5 13 L 10 18 L 19 6"), drop = path("M 12 3 C 16 8 19 11 19 15 C 19 24 5 24 5 15 C 5 11 8 8 12 3 Z");

    private final Runnable tick = new Runnable() {
        public void run() {
            if (!running()) return;
            sync();
            invalidate();
            handler.postDelayed(this, beat() - time() % beat() + 5);
        }
    };

    protected Shell(Activity a, String name, String version, int[] sounds, String[] names, int[] first, int[] options, int[] groups) {
        super(a);
        still = BACK;
        mute = SWALLOW;
        this.version = version;
        this.names = names;
        this.options = options;
        this.groups = groups;
        store = new Store(a, name);
        speak();
        feel = new Feel(a, sounds);
        set = new int[names.length];
        int b = -1;
        for (int i = 0; i < set.length; i++) {
            set[i] = store.num(names[i], first[i]);
            if (names[i].equals("blind")) b = i;
        }
        blind = b;
    }

    // --- oyunun dolduracakları ---

    protected abstract void drawScreen(int s);

    /** Panelin yüksekliği (piksel); tek satır düğme yüksekliği için row() kullanılır. */
    protected abstract float sheetHeight(float full);

    protected abstract void drawSheet(float l, float y, float r, float h);

    /** Oyun ekranında geri düğmesinden sonraki çubuk düğmeleri; her biri slot() ile çizilir. */
    protected abstract void tools();

    /** Oyunun kendi ekranlarında geri düğmesinden sonraki çubuk düğmeleri. */
    protected void extras() {
    }

    protected abstract void action(int id, int arg);

    /** Oyun sürüyor mu: süre işlesin mi? */
    protected abstract boolean ticking();

    protected abstract int time();

    /** Süre kaç milisaniyede bir yeniden çizilir; 1000'i tam bölmeli. */
    protected int beat() {
        return 1000;
    }

    protected abstract void passed(long ms);

    /** Şimdi diske yaz. */
    protected abstract void save();

    protected abstract void discard();

    /** Mağazadaki örnek; denenen görünüm look() ile okunur. */
    protected abstract void sample(float l, float t, float r, float b);

    /** Mağaza satırının küçük örneği; renk bölümünü kabuk çizer. */
    protected abstract void swatch(int g, int i, float x, float y);

    /** Mağazada bölüm değişti ya da (picked) bir görünüm seçildi. */
    protected void trying(boolean picked) {
    }

    /** Panel dışarı dokununca kapanmasın mı? */
    protected boolean modal() {
        return false;
    }

    /** Seçenek sayısı -2 olan ayarın yazısı; dokununca action(ROW, i) gelir. */
    protected String chosen(int i) {
        return "";
    }

    /** Ekran değişti. */
    protected void shown() {
    }

    /** Geri tuşu panelden önce buraya gelir. */
    protected boolean undoStep() {
        return false;
    }

    // --- dil ve görünüm ---

    protected String t(String k) {
        return text.get(k);
    }

    protected String t(String k, String a, String b) {
        return text.get(k, a, b);
    }

    /** Arayüz dilinin kodu. */
    protected String tongue() {
        return Text.LANGS[text.lang][0];
    }

    private void speak() {
        locale = Locale.getDefault().toString();
        int i = Text.find(store.text("lang"));
        auto = i < 0;
        if (auto) i = Text.system();
        if (!readable(i)) i = Text.find("en");
        if (text == null || text.lang != i) text = new Text(activity, i);
        language(i);
    }

    protected void style() {
        wasNight = night();
        light = set[MODE] == 1 || set[MODE] == 0 && !wasNight;
        int th = light ? 0 : 1 + set[DARK];
        accent = blind >= 0 && set[blind] > 0 ? SAFE[set[blind]] : colors < 0 ? ORANGE : ACCENT[worn[colors]];
        tint();
        feel.sound = set[SOUND] == 1;
        feel.haptic = set[HAPTIC] == 1;
        strip = th == 0 ? 0xFFDFE0E5 : th == 1 ? 0xFF26272D : 0xFF131316;
        barInk = light ? 0xFF1B1B1D : 0xFFF1F1F3;
        colors(th == 0 ? 0xFFECECEF : th == 1 ? 0xFF1B1C20 : 0xFF000000, th == 0 ? 0xFFFFFFFF : th == 1 ? 0xFF2B2C33 : 0xFF17171A,
                light ? 0xFF1B1B1D : 0xFFF1F1F3, light ? 0xFF66666D : 0xFFA3A3AD, light ? 0xFFD3D3D9 : 0xFF3B3C44, light);
    }

    private void tint() {
        onAccent = lum(accent) > 115 ? ON_ORANGE : 0xFFFFFFFF;
        mine = light ? mix(accent, 0xFF000000, .32f) : mix(accent, 0xFFFFFFFF, .3f);
    }

    public static int lum(int c) {
        return ((c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255)) / 10;
    }

    public void configured() {
        if (!locale.equals(Locale.getDefault().toString())) speak();
        if (night() != wasNight) style();
        invalidate();
    }

    // --- akış ---

    protected void show(int s) {
        if (s == GAME || screen == GAME) sync();
        if (screen == GAME) save();
        from = screen;
        screen = s;
        sheet = NONE;
        enter = 0;
        focusId = -1;
        resetScroll();
        if (s == SHOP) tried = worn[tab];
        shown();
        restartClock();
    }

    protected void open(int s) {
        sync();
        sheet = s;
        slide = 0;
        focusId = -1;
        restartClock();
    }

    protected void closeSheet() {
        if (sheet == WON) {
            show(HOME);
            return;
        }
        sheet = NONE;
        focusId = -1;
        restartClock();
    }

    protected boolean goBack() {
        if (sheet != NONE) closeSheet();
        else if (undoStep()) return true;
        else if (screen == HOME) return false;
        else if (screen == LANGUAGES) show(SETTINGS);
        else show(from == GAME && screen == HOW ? GAME : HOME);
        return true;
    }

    private boolean running() {
        return focus && screen == GAME && sheet == NONE && ticking();
    }

    /** Geçen süreyi oyuna ekler. */
    protected void sync() {
        long now = SystemClock.uptimeMillis();
        if (clock != 0 && ticking()) passed(now - clock);
        clock = clock == 0 ? 0 : now;
    }

    protected void restartClock() {
        handler.removeCallbacks(tick);
        invalidate();
        clock = running() ? SystemClock.uptimeMillis() : 0;
        if (clock != 0) handler.postDelayed(tick, beat() - time() % beat() + 5);
    }

    /** Yeni oyuna geçerken eski oyunun süresi karışmasın. */
    protected void stopClock() {
        clock = 0;
    }

    public void focused(boolean has) {
        sync();
        focus = has;
        restartClock();
    }

    /** Ekran odağı hiç gitmeden dönüldüyse odak haberi gelmez; süre yine de yürüsün. */
    public void resumed() {
        feel.away = false;
        if (!focus && hasWindowFocus()) focused(true);
    }

    public void close() {
        closed = true;
        feel.close();
        store.close();
    }

    public void pause() {
        feel.away = true;
        feel.rest();
        sync();
        focus = false;
        restartClock();
        save();
    }

    protected static String today(int back) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, -back);
        return String.valueOf(c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH));
    }

    protected static String clock(long ms) {
        long s = ms / 1000;
        String m = two(s / 60 % 60) + ":" + two(s % 60);
        return s >= 3600 ? s / 3600 + ":" + m : m;
    }

    private static String two(long v) {
        return v < 10 ? "0" + v : "" + v;
    }

    // --- dokunma ---

    /** Düğme sesini kendisi çıkaran kimlikler. */
    protected boolean silent(int id) {
        return id == SWALLOW || id == ITEM;
    }

    protected void touched(int id, boolean release) {
        feel.wake();
        ticked = release && !silent(id);
        if (ticked) feel.play(Feel.TICK);
    }

    protected void click(int id, int a) {
        if (id == SWALLOW) return;
        boolean heard = ticked;
        ticked = false;
        if (!heard && !silent(id)) feel.play(Feel.TICK);
        switch (id) {
            case GO: show(a); break;
            case SHEET: open(a); break;
            case CLOSE: closeSheet(); break;
            case BACK: goBack(); break;
            case DISCARD: discard(); break;
            case ROW:
                if (options[a] == -2) action(ROW, a);
                else if (options[a] < 0) languages();
                else if (options[a] > 0) {
                    pick = a;
                    open(PICK);
                } else if (a != HAPTIC || feel.canVibrate) {
                    set[a] ^= 1;
                    store.put(names[a], set[a]);
                    style();
                }
                break;
            case CHOOSE:
                set[pick] = a;
                store.put(names[pick], a);
                closeSheet();
                style();
                break;
            case TONGUE:
                store.text("lang", a < 0 ? "" : Text.LANGS[a][0]);
                speak();
                show(SETTINGS);
                break;
            case TAB:
                tab = a;
                tried = worn[a];
                resetScroll();
                trying(false);
                break;
            case TRY:
                tried = a;
                trying(true);
                break;
            case ITEM: buy(a); break;
            default: action(id, a);
        }
        invalidate();
    }

    // --- çizim ---

    protected void draw() {
        enter = run(enter, .2f);
        right = x1;
        low = y1;
        side = x1 - x0 > (y1 - y0) * 1.05f && y1 - y0 < 480 * dp;
        if (side) x1 -= 58 * dp;
        else y1 -= 54 * dp;
        canvas.save();
        if (enter < 1) canvas.translate((1 - ease(enter)) * 28 * dp * (screen == HOME != rtl ? -1 : 1), 0);
        if (screen != GAME) mirror((x0 + x1) / 2);
        if (screen == SETTINGS) settings();
        else if (screen == LANGUAGES) tongues();
        else if (screen == SHOP) shop();
        else drawScreen(screen);
        unmirror();
        canvas.restore();
        toolbar();
        x1 = right;
        y1 = low;
        if (sheet != NONE) sheet();
        unmirror();
    }

    private void toolbar() {
        float w = getWidth(), h = getHeight();
        paint.setColor(strip);
        if (side) {
            canvas.drawRect(x1, 0, w, h, paint);
            hit(x1, 0, w, h, SWALLOW, 0, true);
        } else {
            canvas.drawRect(0, y1, w, h, paint);
            hit(0, y1, w, h, SWALLOW, 0, true);
        }
        if (screen != HOME) {
            // Oyunda geri yerine çarpı durur ve çıkmadan önce sorar
            if (screen == GAME) {
                slot(0, 6, cross, true, false, SHEET, LEAVE);
                tools();
            } else {
                slot(0, 6, back, true, false, BACK, 0);
                extras();
            }
            return;
        }
        boolean wide = !side && right - x0 > (y1 - y0) * 1.05f;
        float half = Math.min(420 * dp, (wide ? (right - x0) / 2 : right - x0) - 40 * dp) / 2, c = wide ? x0 + (right - x0) * .75f : (x0 + right) / 2;
        float step = side ? Math.min(60 * dp, (low - y0 - 30 * dp) / 4) : Math.min(56 * dp, half / 2.6f);
        Path[] ic = {help, bars, bag, gear};
        int[] go = {HOW, STATS, SHOP, SETTINGS};
        for (int i = 0; i < 4; i++) {
            float x = c + half - 12 * dp - (3 - i) * step;
            if (side) item(ic[i], (x1 + right) / 2, y0 + step * (i + .5f), step, true, false, GO, go[i]);
            else item(ic[i], rtl ? x0 + right - x : x, (y1 + low) / 2, step, true, false, GO, go[i]);
        }
        float v = wide ? x0 + 20 * dp : c - half;
        if (side) text("v" + version, (x1 + right) / 2, low - 16 * dp, 13 * dp, muted, CENTER, normal, 52 * dp);
        else text("v" + version, rtl ? x0 + right - v : v, (y1 + low) / 2, 13 * dp, muted, rtl ? RIGHT : LEFT, normal, 0);
    }

    /** n düğmelik çubuğun i. düğmesi: 0 geri, sonuncusu menü. */
    protected void slot(int i, int n, Path p, boolean on, boolean lit, int id, int arg) {
        float most = Math.min(right - x0, (screen == GAME ? 560 : 544) * dp), step = Math.min((side ? 60 : 64) * dp, (side ? low - y0 : most) / n);
        float k = ((side ? low - y0 : most) - step) / (n - 1) * i + step / 2;
        // Sağdan sola dillerde yalnızca geri ile menü yer değiştirir; araçların sırası aynı kalır
        if (!side && rtl && (i == 0 || i == n - 1)) k = most - k;
        float x = side ? (x1 + right) / 2 : (x0 + right - most) / 2 + k, y = side ? low - k : (y1 + low) / 2;
        if (i == 0) mirror(x);
        item(p, x, y, step, on, lit, id, arg);
        if (i == 0) unmirror();
    }

    private void item(Path p, float x, float y, float room, boolean on, boolean lit, int id, int arg) {
        float a = side ? 29 * dp : room / 2, b = side ? room / 2 : 27 * dp;
        int c = !on ? mix(strip, barInk, .32f) : lit || pressed(id, arg) ? screen == GAME ? mix(accent, barInk, .25f) : mine : barInk;
        arrow(p, x, y, 26 * dp, c);
        if (lit) box(x - 18 * dp, y + 20 * dp, x + 18 * dp, y + 23 * dp, 1.5f * dp, c);
        if (on) hit(x - a, y - b, x + a, y + b, id, arg, screen == GAME && id != BACK && id != SHEET);
    }

    private void sheet() {
        slide = run(slide, .22f);
        paint.setColor((int) (120 * ease(slide)) << 24);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        clearHits();
        mirror((x0 + x1) / 2);
        hit(-getWidth(), 0, 2 * getWidth(), getHeight(), modal() ? SWALLOW : CLOSE, 0, modal());
        float w = Math.min(x1 - x0, 480 * dp), l = x0 + (x1 - x0 - w) / 2, r = l + w, pad = 20 * dp, full = y1 - y0 - 20 * dp - 2 * pad;
        float h = sheet == PICK ? 44 * dp + rows(options[pick], full - 44 * dp) : sheet == SURE || sheet == LEAVE ? 44 * dp + rows(2, full - 44 * dp) : sheetHeight(full);
        float y = y1 - h - 2 * pad + (1 - ease(slide)) * h * .6f;
        box(l, y, r, getHeight() + 40 * dp, 24 * dp, bg);
        hit(l, y, r, getHeight(), SWALLOW, 0, true);
        l += pad;
        r -= pad;
        y += pad;
        if (sheet == PICK || sheet == SURE || sheet == LEAVE) {
            int n = sheet == PICK ? options[pick] : 2;
            heading(t(sheet == PICK ? names[pick] : sheet == SURE ? "sure" : "leave"), l, y, r);
            y += 44 * dp;
            float bh = row(n, full - 44 * dp), step = bh + 10 * dp;
            if (sheet == SURE) {
                // Vazgeç, menüdeki silme düğmesinin yerinde durur; çift dokunuş oyunu silmez
                button(l, y, r, y + bh, t("delete"), null, DISCARD, 0, false);
                button(l, y + step, r, y + step + bh, t("cancel"), null, CLOSE, 0, false);
            } else if (sheet == LEAVE) {
                button(l, y, r, y + bh, t("home"), null, GO, HOME, true);
                button(l, y + step, r, y + step + bh, t("cancel"), null, CLOSE, 0, false);
            } else for (int i = 0; i < n; i++, y += step) {
                button(l, y, r, y + bh, t(names[pick] + i), "", CHOOSE, i, false);
                if (i == set[pick]) icon(check, r - 28 * dp, y + bh / 2, 24 * dp, mine);
            }
        } else drawSheet(l, y, r, h);
    }

    protected void heading(String s, float l, float y, float r) {
        text(s, l + 4 * dp, y + 14 * dp, 20 * dp, ink, LEFT, bold, r - l - 8 * dp);
    }

    /** room içine n düğme sığacak boy. */
    protected float row(int n, float room) {
        return Math.min(58 * dp, (room + 10 * dp) / n - 10 * dp);
    }

    protected float rows(int n, float room) {
        return n * (row(n, room) + 10 * dp) - 10 * dp;
    }

    protected void button(float l, float t, float rr, float b, String s, String side, int id, int arg, boolean main) {
        // Silme düğmesi her temada kırmızıdır
        boolean danger = id == DISCARD || id == SHEET && arg == SURE;
        int c = danger ? 0xFFD3303A : main ? accent : tile;
        if (pressed(id, arg)) c = mix(c, ink, .12f);
        box(l, t, rr, b, 16 * dp, c);
        int fg = danger ? 0xFFFFFFFF : main ? onAccent : ink;
        float y = (t + b) / 2;
        if (side == null) text(s, (l + rr) / 2, y, (main ? 21 : 19) * dp, fg, CENTER, main ? bold : normal, rr - l - 24 * dp);
        else {
            // Dar düğmede kenarlar ve yan yazı küçülür ki asıl yazı okunur kalsın
            boolean slim = rr - l < 200 * dp;
            float in = (slim ? 13 : 20) * dp;
            float w = side.length() == 0 ? 0 : text(side, rr - in, y, (slim ? 12 : 15) * dp, main ? onAccent : muted, RIGHT, normal, (rr - l) * .45f);
            text(s, l + in, y, 19 * dp, fg, LEFT, normal, rr - l - w - 2 * in - (slim ? 7 : 12) * dp);
        }
        hit(l, t, rr, b, id, arg, false);
    }

    /** Ortalanmış içerik sütunu: sol kenar. */
    protected float column(float most) {
        return Math.max(x0 + 20 * dp, (x0 + x1 - most * dp) / 2);
    }

    /** Kaydırılan sayfa başlar; top kadar yer yukarıda sabit kalır. İçeriğin ilk y değerini döndürür. */
    protected float page(float top) {
        canvas.save();
        canvas.clipRect(-getWidth(), y0 + top, 2 * getWidth(), getHeight());
        return y0 + top + 4 * dp - scroll;
    }

    protected void endPage(float bottom, float top, String name) {
        canvas.restore();
        scrollMax = Math.max(0, bottom + scroll - y1 + 16 * dp);
        paint.setColor(bg);
        canvas.drawRect(-getWidth(), 0, 2 * getWidth(), y0 + top, paint);
        hit(-getWidth(), 0, 2 * getWidth(), y0 + top, SWALLOW, 0, true);
        text(name, column(520) + 4 * dp, y0 + 32 * dp, 22 * dp, ink, LEFT, bold, x1 - x0 - 48 * dp);
    }

    protected void endPage(float bottom, String name) {
        endPage(bottom, 60 * dp, name);
    }

    /** İki satır arasındaki ince çizgi. */
    protected void rule(float l, float y, float r) {
        paint.setColor(mix(tile, line, .6f));
        canvas.drawRect(l + 16 * dp, y, r - 16 * dp, y + Math.max(1, dp * .7f), paint);
    }

    private void settings() {
        float l = column(520), rr = x0 + x1 - l, y = page(60 * dp);
        int i = 0;
        for (int g = 0; g < groups.length; g++) {
            float rh = 54 * dp, b = y + rh * groups[g];
            box(l, y, rr, b, 16 * dp, tile);
            for (int k = 0; k < groups[g]; k++, i++) {
                float m = y + rh * (k + .5f);
                boolean dead = i == HAPTIC && !feel.canVibrate;
                if (k > 0) rule(l, y + rh * k, rr);
                float side = 62 * dp;
                if (options[i] != 0) side = text(options[i] == -2 ? chosen(i) : options[i] < 0 ? Text.LANGS[text.lang][1] : t(names[i] + set[i]), rr - 16 * dp, m, 17 * dp, muted, RIGHT, normal, (rr - l) * .45f) + 30 * dp;
                else if (dead) side = text(t("noHaptic"), rr - 74 * dp, m, 14 * dp, muted, RIGHT, normal, (rr - l) * .35f) + 90 * dp;
                if (options[i] == 0) toggle(rr - 16 * dp, m, set[i] == 1 && !dead, dead);
                text(t(names[i]), l + 16 * dp, m, 17 * dp, dead ? muted : ink, LEFT, normal, rr - l - side - 24 * dp);
                hit(l, y + rh * k, rr, y + rh * (k + 1), ROW, i, false);
            }
            y = b + 10 * dp;
        }
        y = Math.max(y + 20 * dp, y1 - 66 * dp - scroll);
        text("renstek", (l + rr) / 2, y + 12 * dp, 24 * dp, ORANGE, CENTER, title, 0);
        text(t("version") + " " + version, (l + rr) / 2, y + 38 * dp, 13 * dp, muted, CENTER, normal, 0);
        endPage(y + 50 * dp, t("settings"));
    }

    private int[] shown;
    private int shownCount;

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

    private void tongues() {
        float l = column(520), rr = x0 + x1 - l, y = page(60 * dp), rh = 54 * dp;
        box(l, y, rr, y + rh * shownCount, 16 * dp, tile);
        for (int i = 0; i < shownCount; i++, y += rh) {
            // Klavye odağı ekranın biraz dışına da gidebilsin
            if (y + rh < y0 || y > getHeight() + rh) continue;
            int g = shown[i];
            boolean on = auto ? g < 0 : g == text.lang;
            float m = y + rh / 2;
            if (pressed(TONGUE, g)) box(l, y, rr, y + rh, 16 * dp, mix(tile, ink, .08f));
            if (i > 0) rule(l, y, rr);
            text(g < 0 ? t("mode0") : Text.LANGS[g][1], l + 16 * dp, m, 18 * dp, on ? mine : ink, LEFT, g < 0 ? normal : font(g), rr - l - 70 * dp);
            if (on) icon(check, rr - 28 * dp, m, 24 * dp, mine);
            hit(l, y, rr, y + rh, TONGUE, g, false);
        }
        endPage(y, t("language"));
    }

    // --- mağaza ---

    /** Mağazanın bölümleri; "accent" bölümü vurgu rengidir. Oyun kurulurken bir kez çağrılır. */
    protected void sells(String[] goods, int[][] price, Path[] tabs) {
        this.goods = goods;
        this.price = price;
        this.tabs = tabs;
        worn = new int[goods.length];
        owned = new int[goods.length];
        for (int i = 0; i < goods.length; i++) {
            worn[i] = store.num(goods[i], 0);
            owned[i] = store.num(goods[i] + "Own", 1);
            if (goods[i].equals("accent")) colors = i;
        }
    }

    /** Bölümde gösterilecek görünüm: mağazada denenen, yoksa takılan. */
    protected int look(int g) {
        return screen == SHOP && g == tab ? tried : worn[g];
    }

    private void buy(int i) {
        tried = i;
        trying(true);
        if ((owned[tab] >> i & 1) == 0) {
            int coins = store.num("coins", 0);
            if (coins < price[tab][i]) {
                feel.play(Feel.ERROR);
                return;
            }
            store.put("coins", coins - price[tab][i]);
            owned[tab] |= 1 << i;
            store.put(goods[tab] + "Own", owned[tab]);
            feel.play(Feel.DONE);
        } else feel.play(Feel.TICK);
        worn[tab] = i;
        store.put(goods[tab], i);
        style();
    }

    private void shop() {
        float l = column(520), rr = x0 + x1 - l, w = rr - l, ph = 132 * dp;
        // Yer varsa örnek masa yukarıda sabit kalır, liste altında kayar
        boolean stay = y1 - y0 > 520 * dp;
        float top = (stay ? 60 + 52 + 8 : 60) * dp + (stay ? ph : 0), y = page(top);
        int coins = store.num("coins", 0);
        if (!stay) {
            counter(l, y, rr, ph);
            y += ph + 60 * dp;
        }
        y += paragraph(t("earn"), l + 4 * dp, y + 4 * dp, w - 8 * dp, 14 * dp, muted, true) + 14 * dp;
        text(t(goods[tab]), l + 4 * dp, y + 10 * dp, 20 * dp, ink, LEFT, bold, w);
        y += 30 * dp;
        float rh = 62 * dp;
        int n = price[tab].length;
        box(l, y, rr, y + rh * n, 16 * dp, tile);
        for (int i = 0; i < n; i++, y += rh) {
            float m = y + rh / 2, ix = l + 36 * dp;
            boolean own = (owned[tab] >> i & 1) != 0, on = worn[tab] == i, can = own || coins >= price[tab][i];
            if (i == tried) box(l + 4 * dp, y + 3 * dp, rr - 4 * dp, y + rh - 3 * dp, 13 * dp, mix(tile, accent, .16f));
            canvas.save();
            if (rtl) canvas.scale(-1, 1, ix, 0);
            if (tab == colors) box(ix - 19 * dp, m - 19 * dp, ix + 19 * dp, m + 19 * dp, 10 * dp, ACCENT[i]);
            else swatch(tab, i, ix, m);
            canvas.restore();
            String s = on ? t("inUse") : own ? t("use") : "" + price[tab][i];
            float mark = on || own ? 0 : 12 * dp, bw = Math.min(w * .42f, Math.max(92 * dp, width(s, 15 * dp, normal) + 26 * dp + mark * 2));
            hit(l, y, rr, y + rh, TRY, i, false);
            if (!on) {
                box(rr - 14 * dp - bw, m - 19 * dp, rr - 14 * dp, m + 19 * dp, 12 * dp, can ? own ? bg : accent : mix(tile, line, .5f));
                hit(rr - 18 * dp - bw, y, rr, y + rh, ITEM, i, false);
            }
            if (mark > 0) coin(rr - 14 * dp - bw / 2 - width(s, 15 * dp, normal) / 2, m, 20 * dp, can ? onAccent : muted, can ? accent : tile);
            text(s, rr - 14 * dp - bw / 2 + mark, m, 15 * dp, on ? mine : !can ? muted : own ? ink : onAccent, CENTER, normal, bw - 16 * dp);
            text(t(goods[tab] + i), l + 68 * dp, m, 17 * dp, ink, LEFT, normal, w - 92 * dp - bw);
        }
        endPage(y, top, t("shop"));
        String s = "" + coins;
        float cw = text(s, rr - 2 * dp, y0 + 32 * dp, 19 * dp, ink, RIGHT, bold, 0);
        coin(rr - cw - 17 * dp, y0 + 32 * dp, 23 * dp, ORANGE, ON_ORANGE);
        if (stay) counter(l, y0 + 60 * dp, rr, ph);
    }

    /** Örnek masa ve altındaki bölüm düğmeleri. */
    private void counter(float l, float y, float r, float h) {
        int kept = accent;
        if (tab == colors) {
            accent = ACCENT[tried];
            tint();
        }
        sample(l, y, r, y + h);
        accent = kept;
        tint();
        y += h + 8 * dp;
        float w = (r - l) / goods.length;
        for (int i = 0; i < goods.length; i++) {
            if (i == tab) box(l + w * i + dp, y, l + w * (i + 1) - dp, y + 44 * dp, 12 * dp, accent);
            icon(tabs[i], l + w * (i + .5f), y + 22 * dp, 25 * dp, i == tab ? onAccent : ink);
            hit(l + w * i, y, l + w * (i + 1), y + 44 * dp, TAB, i, false);
        }
    }

    private void toggle(float r, float y, boolean on, boolean dead) {
        float w = 46 * dp, h = 26 * dp;
        box(r - w, y - h / 2, r, y + h / 2, h / 2, dead ? line : on ? accent : mix(tile, muted, .75f));
        paint.setColor(dead ? mix(line, tile, .5f) : 0xFFFFFFFF);
        canvas.drawCircle(on ? r - h / 2 : r - w + h / 2, y, h / 2 - 3 * dp, paint);
    }

    /** Ortalanmış küçük başlık; sığmıyorsa ortaya en yakın boşluktan ikiye bölünür. */
    protected void label(String s, float x, float y, float size, float most) {
        int cut = -1, mid = s.length() / 2;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == ' ' && (cut < 0 || Math.abs(i - mid) < Math.abs(cut - mid))) cut = i;
        if (cut < 0 || width(s, size, normal) <= most) {
            text(s, x, y, size, muted, CENTER, normal, most);
            return;
        }
        text(s.substring(0, cut), x, y - size * .35f, size, muted, CENTER, normal, most);
        text(s.substring(cut + 1), x, y + size * .85f, size, muted, CENTER, normal, most);
    }

    /** Yan yana büyük sayılar, altında adları; para olanın soluna R konur. Kutuyu çağıran çizer. */
    protected void figures(String[] v, String[] names, int coin, int lit, float l, float y, float r) {
        float w = (r - l) / v.length;
        for (int i = 0; i < v.length; i++) {
            float m = l + w * (i + .5f), shift = i == coin ? 12 * dp : 0;
            float tw = text(v[i], m + shift, y, 25 * dp, i == lit ? mine : ink, CENTER, bold, w - (i == coin ? 42 : 32) * dp);
            if (i == coin) coin(m + shift - tw / 2 - 14 * dp, y, 22 * dp, ORANGE, ON_ORANGE);
            label(names[i], m, y + 28 * dp, 13 * dp, w - 8 * dp);
        }
    }
}
