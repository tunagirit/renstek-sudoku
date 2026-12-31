package renstek.core;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Insets;
import android.graphics.Paint;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

/** Android 1.1'den sonra eklenen her şey yalnızca burada. Her yöntem yanında yazan sürümden önce çağrılmaz. */
final class Modern {
    // Build.VERSION.SDK_INT 1.6'da geldi; 1.1'de yalnızca metin var
    static final int SDK = Integer.parseInt(Build.VERSION.SDK);

    /** 8 */
    static boolean night(Resources r) {
        return (r.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** 23 */
    static boolean hasGlyph(Paint p, String s) {
        return p.hasGlyph(s);
    }

    /** 11 */
    static boolean hasVibrator(Vibrator v) {
        return v.hasVibrator();
    }

    /** 26 */
    static void vibrate(Vibrator v, int ms, int power) {
        v.vibrate(VibrationEffect.createOneShot(ms, v.hasAmplitudeControl() ? power : VibrationEffect.DEFAULT_AMPLITUDE));
    }

    /** 21 */
    static SoundPool pool() {
        AudioAttributes a = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        return new SoundPool.Builder().setMaxStreams(5).setAudioAttributes(a).build();
    }

    /** 21: çubukların altına çizer; içeriğin güvenli kenarlarını bildirir. */
    static void edges(final Activity a, final Ui ui) {
        Window w = a.getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        if (SDK >= 28) cutout(w);
        if (SDK >= 29) w.setNavigationBarContrastEnforced(false);
        ui.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            public WindowInsets onApplyWindowInsets(View v, WindowInsets i) {
                if (SDK >= 30) {
                    Insets s = i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    ui.insets(s.left, s.top, s.right, s.bottom);
                } else ui.insets(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(), i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
                return i;
            }
        });
    }

    /** 28 */
    private static void cutout(Window w) {
        WindowManager.LayoutParams p = w.getAttributes();
        p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        w.setAttributes(p);
    }

    /** 21 */
    static void bars(Activity a, View v, int color, boolean light) {
        Window w = a.getWindow();
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        // 23'ten önce koyu simge, 26'dan önce koyu gezinme düğmesi yok: arkasını karart
        w.setStatusBarColor(light && SDK < 23 ? 0x55000000 : 0);
        w.setNavigationBarColor(light && SDK < 26 ? 0x55000000 : 0);
        if (light && SDK >= 23) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (light && SDK >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        v.setSystemUiVisibility(flags);
        if (SDK >= 30) controller(w, light);
    }

    /** 30 */
    private static void controller(Window w, boolean light) {
        WindowInsetsController c = w.getInsetsController();
        int m = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        if (c != null) c.setSystemBarsAppearance(light ? m : 0, m);
    }

    /** 23: ekranın aynı çözünürlükteki en hızlı kipini ister. */
    static void fastest(Activity a) {
        Display d = a.getWindowManager().getDefaultDisplay();
        Display.Mode now = d.getMode(), best = now;
        Display.Mode[] all = d.getSupportedModes();
        for (int i = 0; i < all.length; i++)
            if (all[i].getPhysicalWidth() == now.getPhysicalWidth() && all[i].getPhysicalHeight() == now.getPhysicalHeight()
                    && all[i].getRefreshRate() > best.getRefreshRate() + .1f) best = all[i];
        WindowManager.LayoutParams p = a.getWindow().getAttributes();
        p.preferredDisplayModeId = best.getModeId();
        a.getWindow().setAttributes(p);
    }

    /** 35: değişken hızlı ekranda animasyon en yüksek hızda çizilsin. */
    static void highRate(View v) {
        v.setRequestedFrameRate(View.REQUESTED_FRAME_RATE_CATEGORY_HIGH);
    }

    private Modern() {
    }
}
