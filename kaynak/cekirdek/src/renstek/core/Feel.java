package renstek.core;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;
import android.os.Vibrator;

/** Ses ve titreşim. Kendi iş parçacığında çalışır; dokunuşu bekletmez. */
public final class Feel {
    public static final int TICK = 0, PLACE = 1, NOTE = 2, ERROR = 3, DONE = 4, WIN = 5;
    // Tür başına: ses yüksekliği, titreşim süresi (ms), gücü
    private static final float[] VOLUME = {.35f, .9f, .25f, .8f, .9f, 1f};
    private static final int[] MS = {8, 14, 8, 40, 24, 60}, POWER = {60, 110, 50, 200, 140, 200};

    // Ses çıkışı son dokunuştan sonra bu kadar uyanık kalır (ms)
    private static final int AWAKE = 20000;

    public boolean sound = true, haptic = true;
    /** Donanım yoksa false. Android 3'ten önce bilinemez, var sayılır. */
    public final boolean canVibrate;
    private final Vibrator vibrator;
    private final AudioManager audio;
    private final Handler thread;
    private SoundPool pool;
    private int id, warm;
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

    public Feel(final Context c, final int res) {
        vibrator = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        audio = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        canVibrate = vibrator != null && (Modern.SDK < 11 || Modern.hasVibrator(vibrator));
        HandlerThread t = new HandlerThread("ses", Process.THREAD_PRIORITY_URGENT_AUDIO);
        t.start();
        thread = new Handler(t.getLooper());
        thread.post(new Runnable() {
            public void run() {
                pool = Modern.SDK >= 21 ? Modern.pool() : new SoundPool(4, AudioManager.STREAM_MUSIC, 0);
                id = pool.load(c, res, 1);
            }
        });
    }

    private boolean loud() {
        return audio.getRingerMode() == AudioManager.RINGER_MODE_NORMAL;
    }

    /**
     * Android 3 saniye sessizlikten sonra ses çıkışını uyutur, ilk ses de geç gelir.
     * Her dokunuşta çağrılır: duyulmayan bir döngü, oynandığı sürece çıkışı uyanık tutar.
     */
    public void wake() {
        if (!sound || Modern.SDK < 21) return;
        here = true;
        thread.post(new Runnable() {
            public void run() {
                touched = SystemClock.uptimeMillis();
                if (warm != 0 || !loud()) return;
                warm = pool.play(id, 0, 0, 0, -1, 1);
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

    public void play(final int kind) {
        final boolean s = sound, h = haptic && canVibrate;
        if (!s && !h) return;
        thread.post(new Runnable() {
            public void run() {
                // Önce ses: titreşim çağrısı onu bekletmesin
                boolean play = s && loud();
                if (play) tok(VOLUME[kind]);
                if (h) {
                    if (Modern.SDK >= 26) Modern.vibrate(vibrator, MS[kind], POWER[kind]);
                    else vibrator.vibrate(MS[kind]);
                }
                if (!play) return;
                if (kind == ERROR) again(110, .8f);
                if (kind == DONE || kind == WIN) again(120, 1);
                if (kind == WIN) again(240, 1);
            }
        });
    }

    private void again(int delay, final float volume) {
        thread.postDelayed(new Runnable() {
            public void run() {
                tok(volume);
            }
        }, delay);
    }

    private void tok(float v) {
        pool.play(id, v, v, 1, 0, 1);
    }
}
