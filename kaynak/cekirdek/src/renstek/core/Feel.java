package renstek.core;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.os.Vibrator;

/** Ses ve titreşim. Kendi iş parçacığında çalışır; dokunuşu bekletmez. */
public final class Feel {
    public static final int TICK = 0, PLACE = 1, NOTE = 2, ERROR = 3, DONE = 4, WIN = 5, DEAL = 6, EXTRA = 7, MORE = 8, LAST = 9;
    // Tür başına: ses yüksekliği, titreşim süresi (ms), gücü
    private static final float[] VOLUME = {.35f, .9f, .35f, .8f, .9f, 1f, .8f, .9f, .9f, 1f};
    private static final int[] MS = {8, 14, 8, 40, 24, 60, 14, 20, 26, 60}, POWER = {60, 110, 50, 200, 140, 200, 90, 150, 170, 210};
    // Android 8 öncesinde güç ayarı yok; eski motorlar 15 ms'den kısasını hissettirmez
    private static final int[] OLD_MS = {22, 28, 20, 60, 40, 80, 28, 34, 40, 80};

    // Ses çıkışı son dokunuştan sonra bu kadar uyanık kalır (ms)
    private static final int AWAKE = 20000;

    public boolean sound = true, haptic = true;
    /** Uygulama arkada: ses ve titreşim çıkmaz. */
    public boolean away;
    /** Donanım yoksa false. Android 3'ten önce bilinemez, var sayılır. */
    public final boolean canVibrate;
    private final Vibrator vibrator;
    private final AudioManager audio;
    private final Handler thread;
    private SoundPool pool;
    private final int[] ids = new int[10];
    private int warm;
    private volatile boolean here;
    private long touched;
    private final Runnable cool = new Runnable() {
        public void run() {
            long left = touched + AWAKE - SystemClock.uptimeMillis();
            if (here && left > 0) thread.postDelayed(this, left);
            else {
                if (warm != 0) pool.stop(warm);
                warm = 0;
            }
        }
    };

    /** res: sesler, yukarıdaki sırayla (TICK … WIN, isteğe bağlı DEAL, EXTRA, MORE, LAST). */
    public Feel(final Context c, final int[] res) {
        vibrator = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        audio = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        canVibrate = vibrator != null && (Modern.SDK < 11 || Modern.hasVibrator(vibrator));
        HandlerThread t = new HandlerThread("ses", Process.THREAD_PRIORITY_URGENT_AUDIO);
        t.start();
        thread = new Handler(t.getLooper());
        // Açılışla yarışmasın: sesler ilk ekrandan sonra yüklenir
        thread.postDelayed(new Runnable() {
            public void run() {
                pool = Modern.SDK >= 21 ? Modern.pool() : new SoundPool(4, AudioManager.STREAM_MUSIC, 0);
                for (int i = 0; i < res.length; i++) ids[i] = pool.load(c, res[i], 1);
            }
        }, 400);
    }

    private boolean loud() {
        return audio.getRingerMode() == AudioManager.RINGER_MODE_NORMAL;
    }

    /**
     * Android 3 saniye sessizlikten sonra ses çıkışını uyutur, ilk ses de geç gelir.
     * Her dokunuşta çağrılır: duyulmayan bir döngü, oynandığı sürece çıkışı uyanık tutar.
     */
    public void wake() {
        away = false;
        if (!sound || Modern.SDK < 21) return;
        here = true;
        thread.post(new Runnable() {
            public void run() {
                touched = SystemClock.uptimeMillis();
                if (pool == null || warm != 0 || !loud()) return;
                warm = pool.play(ids[PLACE], 0, 0, 0, -1, 1);
                if (warm != 0) thread.postDelayed(cool, AWAKE);
            }
        });
    }

    /** Uygulama arkaya geçince ses çıkışını bırakır. */
    public void rest() {
        here = false;
        thread.removeCallbacks(cool);
        thread.post(cool);
    }

    /** Uygulama kapanınca sesleri ve iş parçacığını bırakır; yoksa her açılışta biri daha birikir. */
    public void close() {
        rest();
        thread.post(new Runnable() {
            public void run() {
                if (pool != null) pool.release();
                pool = null;
                warm = 0;
                Looper.myLooper().quit();
            }
        });
    }

    public void play(int kind) {
        play(kind, 1);
    }

    /** rate: sesin hızı ve perdesi, 0.5-2. */
    public void play(final int kind, final float rate) {
        if (away) return;
        final boolean s = sound, h = haptic && canVibrate;
        if (!s && !h) return;
        thread.post(new Runnable() {
            public void run() {
                // Önce ses: titreşim çağrısı onu bekletmesin
                if (s && pool != null && loud()) pool.play(ids[kind], VOLUME[kind], VOLUME[kind], 1, 0, rate);
                if (h) {
                    if (Modern.SDK >= 26) Modern.vibrate(vibrator, MS[kind], POWER[kind]);
                    else vibrator.vibrate(OLD_MS[kind]);
                }
            }
        });
    }
}
