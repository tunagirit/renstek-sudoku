package renstek.core;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.widget.Scroller;
import java.text.BreakIterator;
import java.util.HashMap;

/**
 * Ortak ekran: çizim yardımcıları, dokunma, kaydırma, klavye ve trackball odağı.
 * Yalnızca bir şey değişince çizer; animasyon sürerken her ekran yenilemesinde bir kare ister.
 */
public abstract class Ui extends View {
    public static final int LEFT = 0, CENTER = 1, RIGHT = 2;
    public static final int ORANGE = 0xFFF26B1F, ON_ORANGE = 0xFF1B1B1D;

    protected final Activity activity;
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final RectF rect = new RectF();
    protected Canvas canvas;
    /** Bir dp'nin piksel karşılığı, güvenli alan ve son kareden beri geçen süre (sn). */
    protected float dp, x0, y0, x1, y1, dt;
    protected int bg, tile, ink, muted, line;
    /** Kaydırılan içeriğin dışında duran düğme: odak ona gelince sayfa kaymaz. */
    protected int still = -1;
    /** Dokunmayı yalnızca yutan yer; odak buraya gitmez. */
    protected int mute = -1;
    protected Typeface normal, bold;
    /** Oyun adının ve sade rakamların yazı tipi; dile göre değişmez. */
    protected final Typeface title, plain;
    private final Typeface plainBold;
    /** Sağdan sola yazılan dil ve yüksek satırlı yazı. */
    protected boolean rtl;
    private boolean tall, flip;
    private float axis;

    private final Matrix matrix = new Matrix();
    private final Path scaled = new Path();
    private int inL, inT, inR, inB;
    private long last;
    private boolean moving;

    // Bu karede çizilen dokunulabilir yerler: sol, üst, sağ, alt
    private float[] box = new float[4 * 64];
    private int[] ids = new int[64], args = new int[64];
    private boolean[] quick = new boolean[64];
    private int hits;
    private int downId = -1, downArg;
    protected int focusId = -1, focusArg;
    protected boolean keys;

    protected float scroll, scrollMax;
    private float downY, lastY;
    private boolean dragging, jumped;
    /** Bırakınca kayma: sistemin kendi eğrisi ve hız ölçümü. */
    private final Scroller fling;
    private VelocityTracker track;

    protected Ui(Activity a) {
        super(a);
        activity = a;
        fling = new Scroller(a);
        dp = getResources().getDisplayMetrics().density;
        normal = plain = Typeface.createFromAsset(a.getAssets(), "yazi.ttf");
        bold = plainBold = Typeface.createFromAsset(a.getAssets(), "yazi-kalin.ttf");
        title = Typeface.createFromAsset(a.getAssets(), "ad.ttf");
        setFocusable(true);
        setFocusableInTouchMode(true);
        if (Modern.SDK >= 21) Modern.edges(a, this);
        if (Modern.SDK >= 35) Modern.highRate(this);
    }

    protected abstract void draw();

    protected abstract void click(int id, int arg);

    /** Yön ve sayı tuşları; işlenirse true. */
    protected abstract boolean key(int code, KeyEvent e);

    void insets(int l, int t, int r, int b) {
        inL = l;
        inT = t;
        inR = r;
        inB = b;
        invalidate();
    }

    protected void colors(int bg, int tile, int ink, int muted, int line, boolean light) {
        this.bg = bg;
        this.tile = tile;
        this.ink = ink;
        this.muted = muted;
        this.line = line;
        if (Modern.SDK >= 21) Modern.bars(activity, this, bg, light);
        invalidate();
    }

    /** Renkli zeminli ekranda sistem çubuklarının simgelerini uydurur. */
    protected void bars(int back, boolean light) {
        if (Modern.SDK >= 21) Modern.bars(activity, this, back, light);
    }

    /** Telefon koyu temada mı? Android 2.2'den önce koyu tema yok. */
    protected boolean night() {
        return Modern.SDK >= 8 && Modern.night(getResources());
    }

    /** Yazı tipini ve yazı yönünü dile göre ayarlar. */
    protected void language(int lang) {
        normal = font(lang);
        bold = Text.is(lang, Text.SYSTEM) ? Typeface.DEFAULT_BOLD : plainBold;
        rtl = Text.is(lang, Text.RTL);
        tall = Text.is(lang, Text.TALL);
        broken.clear();
        invalidate();
    }

    protected Typeface font(int lang) {
        return Text.is(lang, Text.SYSTEM) ? Typeface.DEFAULT : plain;
    }

    /** Oyun adının yazı tipi: Latin harflerinde Space Grotesk, öbür alfabelerde o dilin kalın yazısı. */
    protected Typeface named(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x250 && (c < 0x1E00 || c > 0x1EFF) && c != 0x2018) return bold;
        }
        return title;
    }

    /** O dilin kalın yazı tipi. */
    protected Typeface heavy(int lang) {
        return Text.is(lang, Text.SYSTEM) ? Typeface.DEFAULT_BOLD : plainBold;
    }

    /** Telefonda bu dilin harfleri var mı? Dilin adındaki ilk harfe bakar. */
    protected boolean readable(int lang) {
        if (!Text.is(lang, Text.SYSTEM)) return true;
        String s = Text.LANGS[lang][1].substring(0, 1);
        Paint p = new Paint();
        p.setTextSize(24);
        if (Modern.SDK >= 23) return Modern.hasGlyph(p, s);
        // Eski Android söylemez: olmayan harf boş ya da bilinmeyen harfle aynı çizilir
        int[] a = drawn(p, s), none = drawn(p, "\u2fe0");
        boolean empty = true, same = true;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != 0) empty = false;
            if (a[i] != none[i]) same = false;
        }
        return !empty && !same;
    }

    private static int[] drawn(Paint p, String s) {
        Bitmap b = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888);
        new Canvas(b).drawText(s, 4, 28, p);
        int[] px = new int[1600];
        b.getPixels(px, 0, 40, 0, 0, 40, 40);
        b.recycle();
        return px;
    }

    /** Sağdan sola dillerde unmirror'a kadar çizilenleri center çevresinde aynalar; yazı ve simgeler düz kalır. */
    protected void mirror(float center) {
        if (!rtl) return;
        flip = true;
        axis = center;
        canvas.save();
        canvas.scale(-1, 1, center, 0);
    }

    protected void unmirror() {
        if (!flip) return;
        flip = false;
        canvas.restore();
    }

    /** Aynalanmış yerde yazıyı x çevresinde düz çizer. */
    private void put(String s, float x, float y) {
        if (rtl && Modern.SDK >= 14) for (int i = 0; i < s.length(); i++) if (s.charAt(i) >= 0x590 && s.charAt(i) < 0x700) {
            // Latin harfle başlayan satır da sağdan sola dizilsin
            s = "\u200f" + s;
            break;
        }
        canvas.drawText(s, x, y, paint);
    }

    private void straight(float x) {
        if (!flip) return;
        canvas.save();
        canvas.scale(-1, 1, x, 0);
    }

    private void bend() {
        if (flip) canvas.restore();
    }

    /** Çizim sürerken çağrılır: bir kare daha gerekir. */
    protected void more() {
        moving = true;
    }

    /** 0-1 arası ilerlemeyi yürütür; bitince 1'de kalır. */
    protected float run(float t, float seconds) {
        if (t >= 1) return 1;
        moving = true;
        return Math.min(1, t + dt / seconds);
    }

    protected static float ease(float t) {
        float u = 1 - t;
        return 1 - u * u * u;
    }

    protected void onDraw(Canvas c) {
        long now = SystemClock.uptimeMillis();
        dt = last == 0 ? 0 : Math.min(.05f, (now - last) / 1000f);
        // Katlanınca ya da ekran değişince yoğunluk da değişebilir; tablette her şey biraz büyür
        float d = getResources().getDisplayMetrics().density;
        dp = d * Math.max(1, Math.min(1.3f, Math.min(getWidth(), getHeight()) / d / 560));
        canvas = c;
        moving = false;
        hits = 0;
        x0 = inL;
        y0 = inT;
        x1 = getWidth() - inR;
        y1 = getHeight() - inB;
        c.drawColor(bg);
        if (!dragging && !fling.isFinished()) {
            if (fling.computeScrollOffset()) scroll = fling.getCurrY();
            if (!fling.isFinished()) moving = true;
        }
        scroll = Math.max(0, Math.min(scrollMax, scroll));
        draw();
        if (keys && focusId >= 0) for (int i = 0; i < hits; i++) if (ids[i] == focusId && args[i] == focusArg) ring(i);
        last = moving ? now : 0;
        if (moving) invalidate();
    }

    private void ring(int i) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3 * dp);
        paint.setColor(ORANGE);
        rect.set(box[i * 4] + 1.5f * dp, box[i * 4 + 1] + 1.5f * dp, box[i * 4 + 2] - 1.5f * dp, box[i * 4 + 3] - 1.5f * dp);
        canvas.drawRoundRect(rect, 12 * dp, 12 * dp, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    protected void resetScroll() {
        fling.abortAnimation();
        scroll = scrollMax = 0;
    }

    // --- çizim ---

    protected void box(float l, float t, float r, float b, float radius, int color) {
        paint.setColor(color);
        rect.set(l, t, r, b);
        canvas.drawRoundRect(rect, radius, radius, paint);
    }

    protected void frame(float l, float t, float r, float b, float radius, float width, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        box(l + width / 2, t + width / 2, r - width / 2, b - width / 2, radius, color);
        paint.setStyle(Paint.Style.FILL);
    }

    /** y yazının dikey ortasıdır; sığmayan yazı küçülür. Çizilen genişliği döndürür. */
    protected float text(String s, float x, float y, float size, int color, int align, Typeface face, float most) {
        paint.setTypeface(face);
        paint.setTextSize(size);
        float w = paint.measureText(s);
        if (most > 0 && w > most) {
            paint.setTextSize(size *= most / w);
            w = paint.measureText(s);
        }
        paint.setColor(color);
        if (flip) align = RIGHT - align;
        straight(x);
        put(s, align == LEFT ? x : align == CENTER ? x - w / 2 : x - w, y + size * .355f);
        bend();
        return w;
    }

    private final Rect bounds = new Rect();

    /**
     * Rakamı tam ortalar. Yazı tiplerinin boyu ve taban çizgisi farklı olduğundan "0" ölçülür;
     * size bütün yazı tiplerinde aynı yüksekliği verir.
     */
    protected void number(String s, float x, float y, float size, int color, Typeface face, float most) {
        paint.setTypeface(face);
        paint.setTextSize(100);
        paint.getTextBounds("0", 0, 1, bounds);
        float mid = (bounds.top + bounds.bottom) / 200f, z = size * 72 / Math.max(20, bounds.height());
        paint.setTextSize(z);
        float w = paint.measureText(s);
        if (most > 0 && w > most) {
            paint.setTextSize(z *= most / w);
            w = most;
        }
        paint.setColor(color);
        straight(x);
        canvas.drawText(s, x - w / 2, y - mid * z, paint);
        bend();
    }

    /** RensPoint: üstünde R yazan para. */
    protected void coin(float x, float y, float size, int color, int on) {
        paint.setColor(color);
        canvas.drawCircle(x, y, size / 2, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(size * .055f);
        paint.setColor(on);
        canvas.drawCircle(x, y, size * .39f, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(title);
        paint.setTextSize(size * .54f);
        straight(x);
        canvas.drawText("R", x - paint.measureText("R") / 2, y + size * .19f, paint);
        bend();
    }

    protected float width(String s, float size, Typeface face) {
        paint.setTypeface(face);
        paint.setTextSize(size);
        return paint.measureText(s);
    }

    /** Satırlara bölerek yazar; yüksekliği döndürür. show false ise yalnızca ölçer. */
    protected float paragraph(String s, float x, float top, float width, float size, int color, boolean show) {
        paint.setTypeface(normal);
        paint.setTextSize(size);
        paint.setColor(color);
        float step = size * (tall ? 1.6f : 1.4f), y = top;
        int[] cut = lines(s, width, size);
        for (int i = 0; i < cut.length; i += 2, y += step) {
            if (!show) continue;
            String line = s.substring(cut[i], cut[i + 1]);
            straight(x);
            put(line, flip ? x - paint.measureText(line) : x, y + step / 2 + size * .355f);
            bend();
        }
        return y - top;
    }

    private final HashMap broken = new HashMap();
    private final BreakIterator breaks = BreakIterator.getLineInstance();

    /** Satırların başı ve sonu. Boşluksuz yazılan dilleri de (Çince, Tayca…) sistem böler; sonuç saklanır. */
    private int[] lines(String s, float width, float size) {
        String key = (int) width + " " + size + s;
        int[] r = (int[]) broken.get(key);
        if (r != null) return r;
        r = new int[16];
        int n = 0;
        breaks.setText(s);
        int from = 0;
        while (from < s.length()) {
            int end = s.indexOf('\n', from), stop = end < 0 ? s.length() : end;
            int at = from;
            do {
                int cut = at, b = at;
                while (b < stop) {
                    b = breaks.following(b);
                    if (b == BreakIterator.DONE || b > stop) b = stop;
                    int e = b;
                    while (e > at + 1 && s.charAt(e - 1) == ' ') e--;
                    if (paint.measureText(s, at, e) > width) break;
                    cut = e;
                }
                if (cut == at && at < stop) cut = at + Math.max(1, paint.breakText(s.substring(at, stop), true, width, null));
                if (n + 2 > r.length) {
                    int[] more = new int[n * 2];
                    System.arraycopy(r, 0, more, 0, n);
                    r = more;
                }
                r[n++] = at;
                r[n++] = cut;
                at = cut;
                while (at < stop && s.charAt(at) == ' ') at++;
            } while (at < stop);
            from = stop + 1;
        }
        int[] done = new int[n];
        System.arraycopy(r, 0, done, 0, n);
        if (broken.size() > 60) broken.clear();
        broken.put(key, done);
        return done;
    }

    /** 24 birimlik kutuda çizilmiş yolu, ortası (x, y) olacak şekilde çizer. */
    protected void icon(Path p, float x, float y, float size, int color) {
        straight(x);
        arrow(p, x, y, size, color);
        bend();
    }

    /** Yön gösteren simge: aynalanan yerde o da döner. */
    protected void arrow(Path p, float x, float y, float size, int color) {
        // Tuvali büyütmek eski Android'de çizgiyi tırtıklı yapar; yolun kendisi büyütülür
        matrix.setScale(size / 24, size / 24);
        matrix.postTranslate(x - size / 2, y - size / 2);
        p.transform(matrix, scaled);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(size / 12);
        paint.setColor(color);
        canvas.drawPath(scaled, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    /** "M x y L x y C … Z" biçimindeki kısa yol dilini çözer. */
    public static Path path(String s) {
        Path p = new Path();
        String[] t = s.split(" ");
        for (int i = 0; i < t.length; ) {
            char c = t[i++].charAt(0);
            if (c == 'Z') {
                p.close();
                continue;
            }
            float a = Float.parseFloat(t[i++]), b = Float.parseFloat(t[i++]);
            if (c == 'M') p.moveTo(a, b);
            else if (c == 'L') p.lineTo(a, b);
            else if (c == 'O') p.addCircle(a, b, Float.parseFloat(t[i++]), Path.Direction.CW);
            else if (c == 'C') {
                p.cubicTo(a, b, Float.parseFloat(t[i]), Float.parseFloat(t[i + 1]), Float.parseFloat(t[i + 2]), Float.parseFloat(t[i + 3]));
                i += 4;
            }
        }
        return p;
    }

    public static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 0; s < 32; s += 8) {
            int x = a >>> s & 255, y = b >>> s & 255;
            r |= (int) (x + (y - x) * t + .5f) << s;
        }
        return r;
    }

    protected boolean pressed(int id, int arg) {
        return downId == id && downArg == arg && !dragging;
    }

    /** Parmak değdi; id < 0 ise boşluğa. release: iş parmak kalkınca yapılacak. */
    protected void touched(int id, boolean release) {
    }

    /** fast: parmak kalkmadan çalışır. */
    protected void hit(float l, float t, float r, float b, int id, int arg, boolean fast) {
        if (hits == ids.length) {
            int n = hits * 2;
            float[] nb = new float[n * 4];
            int[] ni = new int[n], na = new int[n];
            boolean[] nq = new boolean[n];
            System.arraycopy(box, 0, nb, 0, hits * 4);
            System.arraycopy(ids, 0, ni, 0, hits);
            System.arraycopy(args, 0, na, 0, hits);
            System.arraycopy(quick, 0, nq, 0, hits);
            box = nb;
            ids = ni;
            args = na;
            quick = nq;
        }
        if (flip) {
            float old = l;
            l = 2 * axis - r;
            r = 2 * axis - old;
        }
        box[hits * 4] = l;
        box[hits * 4 + 1] = t;
        box[hits * 4 + 2] = r;
        box[hits * 4 + 3] = b;
        ids[hits] = id;
        args[hits] = arg;
        quick[hits++] = fast;
    }

    /** Altta kalan her şeyi dokunmaya kapatır (açılan panel için). */
    protected void clearHits() {
        hits = 0;
    }

    /** Ekrandaki parmak sayısı; çoklu dokunma Android 2.0'da geldi. */
    protected static int fingers(MotionEvent e) {
        return Modern.SDK >= 5 ? Modern.fingers(e) : 1;
    }

    protected static float finger(MotionEvent e, int i, boolean down) {
        return Modern.finger(e, i, down);
    }

    private int find(float x, float y) {
        for (int i = hits - 1; i >= 0; i--)
            if (x >= box[i * 4] && x < box[i * 4 + 2] && y >= box[i * 4 + 1] && y < box[i * 4 + 3]) return i;
        return -1;
    }

    /** Parmağı izler. Telefon takılınca ara hareket gelmeyebilir; bu yüzden parmak kalkarken de çağrılır. */
    private void drag(float y) {
        if (jumped) lastY = y;
        jumped = false;
        if (!dragging && scrollMax > 0 && Math.abs(y - downY) > 8 * dp) {
            // Yalnızca eşik düşülür: hızlı kaydırmanın başı kaybolmaz, yavaşta sıçramaz
            dragging = true;
            lastY = downY + (y > downY ? 8 : -8) * dp;
        }
        if (!dragging) return;
        scroll = Math.max(0, Math.min(scrollMax, scroll + lastY - y));
        lastY = y;
    }

    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        if (track == null) track = VelocityTracker.obtain();
        track.addMovement(e);
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN: {
                keys = false;
                track.clear();
                track.addMovement(e);
                boolean flying = !fling.isFinished();
                fling.abortAnimation();
                dragging = jumped = false;
                downY = lastY = y;
                int i = flying ? -1 : find(x, y);
                downId = i < 0 ? -1 : ids[i];
                downArg = i < 0 ? 0 : args[i];
                touched(downId, i >= 0 && !quick[i] && scrollMax <= 0);
                if (i >= 0 && quick[i]) click(ids[i], args[i]);
                break;
            }
            case MotionEvent.ACTION_MOVE:
                drag(y);
                break;
            case MotionEvent.ACTION_UP: {
                drag(y);
                int i = find(x, y);
                boolean same = !dragging && i >= 0 && !quick[i] && ids[i] == downId && args[i] == downArg;
                if (dragging) {
                    track.computeCurrentVelocity(1000);
                    float v = Math.max(-8000 * dp, Math.min(8000 * dp, -track.getYVelocity()));
                    if (Math.abs(v) > 50 * dp) fling.fling(0, (int) scroll, 0, (int) v, 0, 0, 0, (int) scrollMax);
                }
                dragging = false;
                downId = -1;
                if (same) click(ids[i], args[i]);
                break;
            }
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                downId = -1;
                break;
            default:
                // İkinci parmak: hangi parmağın izlendiği değişebilir, sayfa sıçramasın
                jumped = true;
        }
        invalidate();
        return true;
    }

    /** Yön tuşları önce ekrana sorulur; istemezse odak en yakın düğmeye gider. */
    public boolean onKeyDown(int code, KeyEvent e) {
        invalidate();
        if (key(code, e)) return true;
        int dx = code == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : code == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
        int dy = code == KeyEvent.KEYCODE_DPAD_UP ? -1 : code == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
        if (dx != 0 || dy != 0) {
            keys = true;
            focus(dx, dy);
            return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER) {
            // Basılı tutulan tuş düğmeye bir kez basar
            if (e.getRepeatCount() > 0) return true;
            for (int i = 0; keys && i < hits; i++) if (ids[i] == focusId && args[i] == focusArg) {
                click(focusId, focusArg);
                return true;
            }
            keys = true;
            return true;
        }
        return super.onKeyDown(code, e);
    }

    private void focus(int dx, int dy) {
        int from = -1, best = -1;
        for (int i = 0; i < hits; i++) if (ids[i] == focusId && args[i] == focusArg) from = i;
        float least = Float.MAX_VALUE;
        for (int i = 0; i < hits; i++) {
            // Yalnızca dokunmayı yutan yerler ve bütün ekranı kaplayan kapatma alanı odak almaz
            if (i == from || ids[i] == mute || box[i * 4 + 2] - box[i * 4] >= getWidth() && box[i * 4 + 3] - box[i * 4 + 1] >= getHeight()) continue;
            float d;
            if (from < 0) d = box[i * 4 + 1] * 4 + box[i * 4];
            else {
                float ax = (box[i * 4] + box[i * 4 + 2] - box[from * 4] - box[from * 4 + 2]) / 2;
                float ay = (box[i * 4 + 1] + box[i * 4 + 3] - box[from * 4 + 1] - box[from * 4 + 3]) / 2;
                float along = ax * dx + ay * dy, side = Math.abs(ax * dy) + Math.abs(ay * dx);
                if (along < dp) continue;
                d = along + side * 2;
            }
            if (d < least) {
                least = d;
                best = i;
            }
        }
        fling.abortAnimation();
        if (best < 0) {
            scroll += dy * 60 * dp;
            return;
        }
        focusId = ids[best];
        focusArg = args[best];
        // Odaktaki satır ekranın dışındaysa oraya kay
        if (focusId != still && scrollMax > 0) {
            if (box[best * 4 + 3] > y1 - 60 * dp) scroll += box[best * 4 + 3] - y1 + 60 * dp;
            if (box[best * 4 + 1] < y0 + 80 * dp) scroll -= y0 + 80 * dp - box[best * 4 + 1];
        }
    }
}
