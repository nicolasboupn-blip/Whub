package com.widgethub.app;

import android.graphics.Canvas;

/** Entry point of the drawing engine: background first, then the face for a widget key. */
public final class Faces {
    private Faces() {}

    public static void render(Canvas c, String key, float w, float h, Cfg k) {
        Gfx.background(c, w, h, k);
        float[] r = Gfx.content(w, h, k);
        c.save();
        c.translate(r[0], r[1]);
        boolean ok = FTime.draw(key, c, r[2], r[3], k)
            || FDate.draw(key, c, r[2], r[3], k)
            || FDev.draw(key, c, r[2], r[3], k)
            || FProd.draw(key, c, r[2], r[3], k)
            || FQuick.draw(key, c, r[2], r[3], k)
            || FInfo.draw(key, c, r[2], r[3], k)
            || FArt.draw(key, c, r[2], r[3], k)
            || FGame.draw(key, c, r[2], r[3], k)
            || FHealth.draw(key, c, r[2], r[3], k)
            || FWorld.draw(key, c, r[2], r[3], k)
            || FCycle.draw(key, c, r[2], r[3], k)
            || FFact.draw(key, c, r[2], r[3], k)
            || FMeter.draw(key, c, r[2], r[3], k)
            || FSign.draw(key, c, r[2], r[3], k)
            || FGauge.draw(key, c, r[2], r[3], k)
            || FGenI.draw(key, c, r[2], r[3], k)
            || FGenA.draw(key, c, r[2], r[3], k)
            || FGenB.draw(key, c, r[2], r[3], k)
            || FGenK.draw(key, c, r[2], r[3], k)
            || FGenT.draw(key, c, r[2], r[3], k)
            || FClock2.draw(key, c, r[2], r[3], k)
            || FExtra.draw(key, c, r[2], r[3], k)
            || FLights.draw(key, c, r[2], r[3], k)
            || FSchool.draw(key, c, r[2], r[3], k)
            || FMusic.draw(key, c, r[2], r[3], k)
            || FRadio.draw(key, c, r[2], r[3], k);
        if (!ok) Gfx.txt(c, key, 0, r[3] / 2f, k.dp(14f), k.fg, android.graphics.Paint.Align.LEFT, k.mono);
        c.restore();
    }
}
