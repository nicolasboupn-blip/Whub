package com.widgethub.app;

import android.content.Context;
import android.graphics.Typeface;
import java.util.Calendar;

/** Everything a widget face needs to draw itself: style, state, colours, fonts, time. */
public final class Cfg {
    public Context ctx;
    public Calendar now = Calendar.getInstance();
    public float u = 1f;                 // pixels per dp for this bitmap

    // style (what the user picks)
    public int theme, accent, radius = 10, opacity = 100, font, bgStyle;
    public boolean labels = true, h24 = true;
    public String text = "";
    public long date;

    // per-widget state (counters etc.)
    public int n;
    public String sdata = "";

    // resolved colours and fonts, call resolve() after setting the style
    public int bg, fg, dim, acc, onAcc;
    public Typeface tf, mono;

    public float dp(float v) { return v * u; }

    public void resolve() {
        int a = accent;
        double lum = (0.299 * ((a >> 16) & 255) + 0.587 * ((a >> 8) & 255) + 0.114 * (a & 255)) / 255.0;
        onAcc = lum > 0.6 ? 0xFF0B0B0B : 0xFFFFFFFF;
        switch (theme) {
            case 1:  // Paper
                bg = 0xFFEDEDE8; fg = 0xFF0E0E0E; dim = 0xFF77776F; acc = a; break;
            case 2:  // Void
                bg = 0xFF000000; fg = 0xFFF4F4F4; dim = 0xFF777777; acc = a; break;
            case 3:  // Accent block
                bg = a; fg = onAcc; dim = (onAcc & 0x00FFFFFF) | 0xA0000000; acc = onAcc; break;
            default: // Carbon
                bg = 0xFF141414; fg = 0xFFF2F2F2; dim = 0xFF858585; acc = a; break;
        }
        switch (font) {
            case 1: tf = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD); break;
            case 2: tf = Typeface.create("sans-serif-black", Typeface.NORMAL); break;
            case 3: tf = Typeface.create(Typeface.SERIF, Typeface.BOLD); break;
            default: tf = Typeface.create("sans-serif-condensed", Typeface.BOLD); break;
        }
        mono = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);
    }
}
