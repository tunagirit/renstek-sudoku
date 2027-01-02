package renstek.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;

/** Ayarlar, istatistik ve oyun kayıtları. */
public final class Store {
    private final SharedPreferences p;
    private final File dir;
    private final Handler disk;
    /** Dosya başına son kaydın sırası. */
    private final HashMap<String, Integer> latest = new HashMap<String, Integer>();

    public Store(Context c, String name) {
        p = c.getSharedPreferences(name, 0);
        dir = c.getFilesDir();
        HandlerThread t = new HandlerThread("kayit");
        t.start();
        disk = new Handler(t.getLooper());
    }

    public int num(String k, int d) {
        return p.getInt(k, d);
    }

    public void put(String k, long v) {
        p.edit().putInt(k, (int) Math.min(Integer.MAX_VALUE, v)).commit();
    }

    public void add(String k, long v) {
        put(k, (long) num(k, 0) + v);
    }

    public String text(String k) {
        return p.getString(k, "");
    }

    public void text(String k, String v) {
        p.edit().putString(k, v).commit();
    }

    private synchronized int turn(String name) {
        Integer n = latest.get(name);
        int v = n == null ? 1 : n.intValue() + 1;
        latest.put(name, Integer.valueOf(v));
        return v;
    }

    /** Diske yazmayı ekranı bekletmeden yapar. Araya aynı dosyanın daha yeni bir kaydı girdiyse vazgeçer. */
    public void later(final String name, final String s) {
        final int mine = turn(name);
        Runnable r = new Runnable() {
            public void run() {
                synchronized (Store.this) {
                    if (mine == latest.get(name).intValue()) write(name, s);
                }
            }
        };
        if (!disk.post(r)) r.run();
    }

    /** Bekleyen kayıtlar yazılınca iş parçacığını bırakır. */
    void close() {
        disk.post(new Runnable() {
            public void run() {
                Looper.myLooper().quit();
            }
        });
    }

    public synchronized void save(String name, String s) {
        turn(name);
        write(name, s);
    }

    /** Önce yan dosyaya yazar; yarım kalan kayıt eskisini bozmaz. */
    private void write(String name, String s) {
        try {
            File tmp = new File(dir, name + ".yeni");
            FileOutputStream o = new FileOutputStream(tmp);
            try {
                o.write(s.getBytes("UTF-8"));
                o.getFD().sync();
            } finally {
                o.close();
            }
            File f = new File(dir, name);
            if (!tmp.renameTo(f)) {
                f.delete();
                tmp.renameTo(f);
            }
        } catch (IOException e) {
            // Yer yoksa eski kayıt kalır
        }
    }

    public String load(String name) {
        File f = new File(dir, name);
        if (!f.exists()) return "";
        try {
            FileInputStream in = new FileInputStream(f);
            try {
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                byte[] b = new byte[4096];
                for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
                return new String(o.toByteArray(), "UTF-8");
            } finally {
                in.close();
            }
        } catch (IOException e) {
            return "";
        }
    }
}
