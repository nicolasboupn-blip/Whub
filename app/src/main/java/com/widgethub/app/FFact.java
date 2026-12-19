package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Calendar;

/** A new fact, word or thing every day. Read-only displays. */
final class FFact {
    private FFact() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "fa01": element(c, w, h, k); return true;
            case "fa02": color(c, w, h, k); return true;
            case "fa03": pair(c, w, h, k, "PLANET OF THE DAY", FactData.PLANETS, true); return true;
            case "fa04": pair(c, w, h, k, "ANIMAL OF THE DAY", FactData.ANIMALS, true); return true;
            case "fa05": country(c, w, h, k); return true;
            case "fa06": pair(c, w, h, k, "HELLO IN", FactData.HELLO, false); return true;
            case "fa07": letter(c, w, h, k, FactData.NATO[idx(k, 26)].substring(0, 1), FactData.NATO[idx(k, 26)], "NATO ALPHABET"); return true;
            case "fa08": letter(c, w, h, k, FactData.GREEK[idx(k, 24)][1], FactData.GREEK[idx(k, 24)][0], "GREEK LETTER"); return true;
            case "fa09": constant(c, w, h, k); return true;
            case "fa10": proverb(c, w, h, k); return true;
            case "fa11": bar(c, w, h, k, "MOUNTAIN OF THE DAY", FactData.MOUNTAINS, " M", 8849f); return true;
            case "fa12": bar(c, w, h, k, "RIVER OF THE DAY", FactData.RIVERS, " KM", 6650f); return true;
            case "fa13": pair(c, w, h, k, "DINOSAUR OF THE DAY", FactData.DINOS, false); return true;
            case "fa14": invention(c, w, h, k); return true;
            case "fa15": pair(c, w, h, k, "SWISS GERMAN", FactData.SWISSGERMAN, false); return true;
            case "fa16": pair(c, w, h, k, "CROATIAN", FactData.CROATIAN, false); return true;
            case "fa17": pair(c, w, h, k, "RUSSIAN", FactData.RUSSIAN, false); return true;
            case "fa18": dayNumber(c, w, h, k); return true;
            case "fa19": dateWords(c, w, h, k); return true;
            case "fa20": romanDate(c, w, h, k); return true;
            default: return false;
        }
    }

    static int idx(Cfg k, int n) {
        return (k.now.get(Calendar.YEAR) * 7 + k.now.get(Calendar.DAY_OF_YEAR)) % n;
    }

    static void label(Canvas c, float w, float h, Cfg k, String s) {
        Gfx.txt(c, s, 0, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    /** Big word with a second line. If wrapSub, the second line is a wrapped sentence. */
    static void pair(Canvas c, float w, float h, Cfg k, String lab, String[][] list, boolean wrapSub) {
        String[] e = list[idx(k, list.length)];
        if (wrapSub) {
            Gfx.fit(c, e[0], "HUMMINGBIRD", 0, 0, w, h * 0.34f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.wrap(c, e[1], 0, h * 0.4f, w, h * 0.86f, k.acc, k.tf, Paint.Align.LEFT, h * 0.22f);
        } else {
            Gfx.fit(c, e[0], "PARASAUROLOPHUS", 0, h * 0.04f, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.fit(c, e[1].toUpperCase(java.util.Locale.US), "LATE CRETACEOUS", 0, h * 0.56f, w, h * 0.76f, k.acc, k.mono, Paint.Align.LEFT, 0f);
        }
        label(c, w, h, k, lab);
    }

    static void element(Canvas c, float w, float h, Cfg k) {
        String[] e = FactData.ELEMENTS[idx(k, FactData.ELEMENTS.length)];
        float s = Math.min(h * 0.92f, w * 0.45f);
        Gfx.rrect(c, 0, 0, s, s, s * 0.06f, Gfx.line(k.acc, Math.max(2.5f, k.dp(2.5f))));
        Gfx.txt(c, e[2], s * 0.12f, s * 0.24f, s * 0.2f, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, e[0], "Mg", s * 0.14f, s * 0.26f, s * 0.86f, s * 0.78f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, e[3], s / 2f, s * 0.92f, s * 0.12f, k.dim, Paint.Align.CENTER, k.mono);
        float x = s + k.dp(14f);
        Gfx.txt(c, "ELEMENT OF THE DAY", x, h * 0.12f, Math.min(h * 0.1f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, e[1].toUpperCase(java.util.Locale.US), "PHOSPHORUS", x, h * 0.26f, w, h * 0.58f, k.fg, k.tf, Paint.Align.LEFT, 0f);
    }

    static void color(Canvas c, float w, float h, Cfg k) {
        String[] e = FactData.COLORS[idx(k, FactData.COLORS.length)];
        int col = 0xFF000000 | Integer.parseInt(e[1], 16);
        float s = Math.min(h, w * 0.5f);
        Gfx.rrect(c, 0, 0, s, s, s * 0.1f, Gfx.fill(col));
        float x = s + k.dp(14f);
        Gfx.fit(c, e[0], "TANGERINE", x, h * 0.1f, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "#" + e[1], x, h * 0.74f, Math.min(h * 0.16f, k.dp(14f)), k.acc, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "COLOR OF THE DAY", x, h, Math.min(h * 0.1f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void country(Canvas c, float w, float h, Cfg k) {
        String[] e = FactData.COUNTRIES[idx(k, FactData.COUNTRIES.length)];
        Gfx.fit(c, e[0], "NEW ZEALAND", 0, 0, w, h * 0.45f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "CAPITAL", 0, h * 0.58f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, e[1], "BUENOS AIRES", 0, h * 0.64f, w, h * 0.94f, k.acc, k.tf, Paint.Align.LEFT, 0f);
    }

    static void letter(Canvas c, float w, float h, Cfg k, String big, String word, String lab) {
        float s = Math.min(h, w * 0.4f);
        Gfx.fit(c, big, "W", 0, 0, s, h * 0.92f, k.acc, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, word, "NOVEMBER", s + k.dp(12f), h * 0.2f, w, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, lab, s + k.dp(12f), h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void constant(Canvas c, float w, float h, Cfg k) {
        String[] e = FactData.CONSTANTS[idx(k, FactData.CONSTANTS.length)];
        Gfx.fit(c, e[0], "EULER GAMMA", 0, 0, w, h * 0.3f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        String a = e[1].substring(0, Math.min(9, e[1].length())), b = e[1].length() > 9 ? e[1].substring(9) : "";
        Gfx.fit(c, a, "0.0000000", 0, h * 0.36f, w, h * 0.6f, k.acc, k.mono, Paint.Align.LEFT, 0f);
        Gfx.fit(c, b, "0.0000000", 0, h * 0.62f, w, h * 0.86f, k.fg, k.mono, Paint.Align.LEFT, 0f);
        label(c, w, h, k, "CONSTANT OF THE DAY");
    }

    static void proverb(Canvas c, float w, float h, Cfg k) {
        c.drawRect(0, 0, k.dp(4f), h, Gfx.fill(k.acc));
        Gfx.wrap(c, FactData.PROVERBS[idx(k, FactData.PROVERBS.length)], k.dp(14f), 0, w, h * 0.88f, k.fg, k.tf, Paint.Align.LEFT, h * 0.4f);
        Gfx.txt(c, "PROVERB", k.dp(14f), h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void bar(Canvas c, float w, float h, Cfg k, String lab, String[][] list, String unit, float max) {
        String[] e = list[idx(k, list.length)];
        float v = Float.parseFloat(e[1]);
        Gfx.fit(c, e[0], "KANGCHENJUNGA", 0, 0, w, h * 0.3f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, e[1] + unit, "0000 KM", 0, h * 0.36f, w * 0.7f, h * 0.66f, k.acc, k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.74f, w, h * 0.82f, Gfx.fill(Gfx.alpha(k.dim, 70)));
        c.drawRect(0, h * 0.74f, w * v / max, h * 0.82f, Gfx.fill(k.acc));
        label(c, w, h, k, lab);
    }

    static void invention(Canvas c, float w, float h, Cfg k) {
        String[] e = FactData.INVENTIONS[idx(k, FactData.INVENTIONS.length)];
        Gfx.fit(c, e[1], "c. 0000", 0, 0, w, h * 0.5f, k.acc, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, e[0], "INTEGRATED CIRCUIT", 0, h * 0.56f, w, h * 0.84f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        label(c, w, h, k, "INVENTED");
    }

    static boolean prime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++) if (n % i == 0) return false;
        return true;
    }

    static String factors(int n) {
        if (prime(n)) return "PRIME";
        StringBuilder sb = new StringBuilder();
        int m = n;
        for (int p = 2; m > 1 && p <= m; p++) {
            while (m % p == 0) { if (sb.length() > 0) sb.append(" x "); sb.append(p); m /= p; }
        }
        return sb.toString();
    }

    static void dayNumber(Canvas c, float w, float h, Cfg k) {
        int d = k.now.get(Calendar.DAY_OF_YEAR);
        Gfx.fit(c, String.valueOf(d), "000", 0, 0, w * 0.5f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        float x = w * 0.54f;
        Gfx.txt(c, prime(d) ? "PRIME" : "NOT PRIME", x, h * 0.22f, Math.min(h * 0.14f, k.dp(12f)), prime(d) ? k.acc : k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, factors(d), x, h * 0.46f, Math.min(h * 0.14f, k.dp(12f)), k.fg, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, Integer.toBinaryString(d), x, h * 0.7f, Math.min(h * 0.14f, k.dp(12f)), k.dim, Paint.Align.LEFT, k.mono);
        label(c, w, h, k, "DAY " + d + " OF THE YEAR, THE NUMBER");
    }

    static void dateWords(Canvas c, float w, float h, Cfg k) {
        String s = FactData.ORDINALS[k.now.get(Calendar.DAY_OF_MONTH) - 1] + " OF " + Data.MONTHS[k.now.get(Calendar.MONTH)];
        Gfx.wrap(c, s, 0, 0, w, h * 0.86f, k.fg, k.tf, Paint.Align.LEFT, h * 0.5f);
        label(c, w, h, k, Data.DAYS[k.now.get(Calendar.DAY_OF_WEEK) - 1] + "  " + k.now.get(Calendar.YEAR));
    }

    static void romanDate(Canvas c, float w, float h, Cfg k) {
        String s = FWorld.roman(k.now.get(Calendar.DAY_OF_MONTH)) + " . " + FWorld.roman(k.now.get(Calendar.MONTH) + 1) + " . " + FWorld.roman(k.now.get(Calendar.YEAR));
        Gfx.fit(c, s, "XXXIII . XII . MMMDCCC", 0, h * 0.1f, w, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        label(c, w, h, k, "TODAY IN ROMAN NUMERALS");
    }
}
