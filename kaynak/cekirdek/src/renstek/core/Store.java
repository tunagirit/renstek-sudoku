package renstek.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.HandlerThread;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/** Ayarlar, istatistik ve oyun kayıtları. */
public final class Store {
    private final SharedPreferences p;
    private final File dir;
    private final Handler disk;
    private volatile int latest;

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

    /** Diske yazmayı ekranı bekletmeden yapar. Araya daha yeni bir kayıt girdiyse vazgeçer. */
    public void later(final String name, final String s) {
        final int mine = ++latest;
        disk.post(new Runnable() {
            public void run() {
                synchronized (Store.this) {
                    if (mine == latest) write(name, s);
                }
            }
        });
    }

    public synchronized void save(String name, String s) {
        latest++;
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
