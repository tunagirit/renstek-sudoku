package renstek.core;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;

/** Metinler: assets/<kod>.txt içinde "anahtar=metin". Eksik metin İngilizceden gelir. */
public final class Text {
    /** Sağdan sola yazılır; Manrope'ta olmayan harfi var, sistem fontu kullanılır; satırları yüksektir. */
    public static final int RTL = 1, SYSTEM = 2, TALL = 4;
    /** Kod, dilin kendi adı ve yukarıdaki işaretler. İşaretleri diller.js hesaplar. */
    public static final String[][] LANGS = {
            {"af", "Afrikaans", "0"},
            {"az", "Azərbaycan", "2"},
            {"id", "Bahasa Indonesia", "0"},
            {"ms", "Bahasa Melayu", "0"},
            {"bs", "Bosanski", "0"},
            {"ca", "Català", "0"},
            {"cs", "Čeština", "0"},
            {"cy", "Cymraeg", "0"},
            {"da", "Dansk", "0"},
            {"de", "Deutsch", "0"},
            {"et", "Eesti", "0"},
            {"en", "English", "0"},
            {"es", "Español", "0"},
            {"eo", "Esperanto", "0"},
            {"eu", "Euskara", "0"},
            {"fil", "Filipino", "0"},
            {"fr", "Français", "0"},
            {"ga", "Gaeilge", "0"},
            {"gl", "Galego", "0"},
            {"hr", "Hrvatski", "0"},
            {"is", "Íslenska", "0"},
            {"it", "Italiano", "0"},
            {"sw", "Kiswahili", "0"},
            {"ku", "Kurdî", "0"},
            {"lv", "Latviešu", "0"},
            {"lb", "Lëtzebuergesch", "0"},
            {"lt", "Lietuvių", "0"},
            {"hu", "Magyar", "0"},
            {"mt", "Malti", "0"},
            {"nl", "Nederlands", "0"},
            {"nb", "Norsk bokmål", "0"},
            {"uz", "O‘zbekcha", "0"},
            {"pl", "Polski", "0"},
            {"pt-BR", "Português (Brasil)", "0"},
            {"pt", "Português (Portugal)", "0"},
            {"ro", "Română", "0"},
            {"sq", "Shqip", "0"},
            {"sk", "Slovenčina", "0"},
            {"sl", "Slovenščina", "0"},
            {"fi", "Suomi", "0"},
            {"sv", "Svenska", "0"},
            {"vi", "Tiếng Việt", "0"},
            {"tr", "Türkçe", "0"},
            {"tk", "Türkmençe", "0"},
            {"el", "Ελληνικά", "0"},
            {"be", "Беларуская", "0"},
            {"bg", "Български", "0"},
            {"kk", "Қазақша", "2"},
            {"ky", "Кыргызча", "2"},
            {"mk", "Македонски", "0"},
            {"mn", "Монгол", "0"},
            {"ru", "Русский", "0"},
            {"sr", "Српски", "0"},
            {"tg", "Тоҷикӣ", "2"},
            {"uk", "Українська", "0"},
            {"hy", "Հայերեն", "2"},
            {"ka", "ქართული", "2"},
            {"he", "עברית", "3"},
            {"ar", "العربية", "3"},
            {"fa", "فارسی", "3"},
            {"ur", "اردو", "3"},
            {"hi", "हिन्दी", "6"},
            {"mr", "मराठी", "6"},
            {"ne", "नेपाली", "6"},
            {"bn", "বাংলা", "6"},
            {"pa", "ਪੰਜਾਬੀ", "6"},
            {"gu", "ગુજરાતી", "6"},
            {"or", "ଓଡ଼ିଆ", "6"},
            {"ta", "தமிழ்", "6"},
            {"te", "తెలుగు", "6"},
            {"kn", "ಕನ್ನಡ", "6"},
            {"ml", "മലയാളം", "6"},
            {"si", "සිංහල", "6"},
            {"th", "ไทย", "6"},
            {"lo", "ລາວ", "6"},
            {"km", "ខ្មែរ", "6"},
            {"my", "မြန်မာ", "6"},
            {"am", "አማርኛ", "2"},
            {"ja", "日本語", "2"},
            {"ko", "한국어", "2"},
            {"zh-Hans", "简体中文", "2"},
            {"zh-Hant", "繁體中文", "2"}
    };
    private final HashMap map = new HashMap();
    /** LANGS içindeki sıra. */
    public int lang;

    public Text(Context c, int lang) {
        this.lang = lang;
        read(c, "en");
        if (!LANGS[lang][0].equals("en")) read(c, LANGS[lang][0]);
    }

    public static boolean is(int lang, int flag) {
        return (LANGS[lang][2].charAt(0) - '0' & flag) != 0;
    }

    public static int find(String code) {
        for (int i = 0; i < LANGS.length; i++) if (LANGS[i][0].equals(code)) return i;
        return -1;
    }

    /** Telefonun dili; listede yoksa İngilizce. */
    public static int system() {
        Locale l = Locale.getDefault();
        String code = l.getLanguage(), all = l.toString(), at = l.getCountry();
        // Java bazı dillerin eski kodunu döndürür
        if (code.equals("iw")) code = "he";
        else if (code.equals("in")) code = "id";
        else if (code.equals("tl")) code = "fil";
        else if (code.equals("no") || code.equals("nn")) code = "nb";
        else if (code.equals("pt") && at.equals("BR")) code = "pt-BR";
        else if (code.equals("zh")) {
            boolean old = at.equals("TW") || at.equals("HK") || at.equals("MO");
            code = all.indexOf("Hant") >= 0 || old && all.indexOf("Hans") < 0 ? "zh-Hant" : "zh-Hans";
        }
        int i = find(code);
        return i < 0 ? find("en") : i;
    }

    private void read(Context c, String code) {
        try {
            InputStream in = c.getAssets().open(code + ".txt");
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[4096];
            for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
            in.close();
            String[] l = new String(o.toByteArray(), "UTF-8").split("\n");
            for (int i = 0; i < l.length; i++) {
                int e = l[i].indexOf('=');
                if (e > 0) map.put(l[i].substring(0, e), l[i].substring(e + 1).trim().replace("\\n", "\n"));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String get(String key) {
        String s = (String) map.get(key);
        return s == null ? key : s;
    }

    /** {0}, {1}… yerlerini doldurur. */
    public String get(String key, String a, String b) {
        return get(key).replace("{0}", a).replace("{1}", b);
    }
}
