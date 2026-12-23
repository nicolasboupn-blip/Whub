package com.widgethub.app;

import android.graphics.Bitmap;
import java.util.HashMap;

/** What is playing right now. Filled by MediaListener, read by the music faces. */
public final class Music {
    private Music() {}

    public static String title = "", artist = "", album = "", pkg = "";
    public static boolean has, playing;
    public static long posMs, durMs, stamp;
    public static float speed = 1f;
    public static int tint;
    /** Set while previews are drawn, so the gallery shows a sample track. */
    public static boolean demo;

    private static Bitmap art;
    private static final HashMap<Long, Bitmap> cache = new HashMap<Long, Bitmap>();

    public static synchronized void setArt(Bitmap b) {
        art = b;
        cache.clear();
    }

    public static synchronized Bitmap getArt() { return art; }

    public static final class Snap {
        public String title, artist;
        public boolean playing, hasArt, hasTrack;
        public long pos, dur;
        public float frac;
        public int tint;
        public Bitmap art;
    }

    public static Snap snap() {
        Snap s = new Snap();
        if (demo) {
            s.title = "Midnight City"; s.artist = "M83"; s.playing = true; s.hasTrack = true;
            s.pos = 133000; s.dur = 243000; s.tint = tintFor("Midnight City"); s.art = null;
        } else {
            s.hasTrack = has && title.length() > 0;
            s.title = s.hasTrack ? title : "Nothing playing";
            s.artist = s.hasTrack ? (artist.length() > 0 ? artist : album) : "Start a song";
            s.playing = has && playing;
            s.dur = durMs;
            long p = posMs;
            if (playing) p += (long) ((System.currentTimeMillis() - stamp) * speed);
            if (durMs > 0 && p > durMs) p = durMs;
            if (p < 0) p = 0;
            s.pos = p;
            s.tint = tint != 0 ? tint : tintFor(s.title);
            s.art = getArt();
        }
        s.hasArt = s.art != null;
        s.frac = s.dur > 0 ? Math.min(1f, s.pos / (float) s.dur) : 0f;
        return s;
    }

    public static String mmss(long ms) {
        long t = Math.max(0, ms / 1000);
        return (t / 60) + ":" + Gfx.two((int) (t % 60));
    }

    public static int hash(String s) {
        int h = 7;
        for (int i = 0; i < s.length(); i++) h = h * 31 + s.charAt(i);
        return h;
    }

    /** A pleasant colour from a string, used when there is no cover art. */
    public static int tintFor(String s) {
        float hue = ((hash(s) & 0x7fffffff) % 360);
        return hsv(hue, 0.62f, 0.92f);
    }

    public static int hsv(float h, float s, float v) {
        float c = v * s, x = c * (1f - Math.abs((h / 60f) % 2f - 1f)), m = v - c;
        float r, g, b;
        if (h < 60) { r = c; g = x; b = 0; }
        else if (h < 120) { r = x; g = c; b = 0; }
        else if (h < 180) { r = 0; g = c; b = x; }
        else if (h < 240) { r = 0; g = x; b = c; }
        else if (h < 300) { r = x; g = 0; b = c; }
        else { r = c; g = 0; b = x; }
        return 0xFF000000 | (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255);
    }

    /** Cover art centre-cropped and scaled to w x h, cached per size. */
    public static synchronized Bitmap artFit(Bitmap src, int w, int h) {
        if (src == null || w < 2 || h < 2) return null;
        long key = ((long) w << 20) | h;
        Bitmap b = cache.get(key);
        if (b != null) return b;
        try {
            int sw = src.getWidth(), sh = src.getHeight();
            float want = w / (float) h, have = sw / (float) sh;
            int cw = sw, ch = sh;
            if (have > want) cw = Math.round(sh * want); else ch = Math.round(sw / want);
            cw = Math.max(1, Math.min(sw, cw)); ch = Math.max(1, Math.min(sh, ch));
            Bitmap crop = Bitmap.createBitmap(src, (sw - cw) / 2, (sh - ch) / 2, cw, ch);
            b = Bitmap.createScaledBitmap(crop, w, h, true);
            if (cache.size() > 6) cache.clear();
            cache.put(key, b);
            return b;
        } catch (Throwable t) {
            return null;
        }
    }

    /** n x n colours sampled from the art (or made up from the tint) for the pixel widget. */
    public static int[] pixels(Snap s, int n) {
        int[] out = new int[n * n];
        Bitmap a = s.art;
        if (a != null) {
            try {
                Bitmap sm = Bitmap.createScaledBitmap(artFit(a, 64, 64) != null ? artFit(a, 64, 64) : a, n, n, true);
                for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) out[y * n + x] = 0xFF000000 | sm.getPixel(x, y);
                return out;
            } catch (Throwable t) {
                // fall through to made up pixels
            }
        }
        java.util.Random r = new java.util.Random(hash(s.title));
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            float d = (float) Math.hypot(x - n / 2f, y - n / 2f) / n;
            float hue = ((hash(s.title) & 0x7fffffff) % 360 + d * 90f + r.nextInt(25)) % 360f;
            out[y * n + x] = hsv(hue, 0.55f + r.nextFloat() * 0.3f, 0.45f + (1f - d) * 0.5f);
        }
        return out;
    }
}
