package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Calendar;

/** SCHOOL category: 20 live timetable widgets (sc01..sc20) for Klasse 1e, KS Hohe Promenade. */
final class FSchool {
    private FSchool() {}

    // ---- timetable data -------------------------------------------------------------------
    static final int[] ST = {455, 510, 565, 630, 685, 740, 790, 845, 900, 955, 1005};
    static final int[] EN = {500, 555, 610, 675, 730, 785, 835, 890, 945, 1000, 1050};
    /** Cell = "code|room". BG/Inf is the Gestalten + Informatik block. Empty = no lesson. */
    static final String[][] DAYS = {
        {"F", "F", "D", "M", "", "BG/Inf|G01", "BG/Inf|G01", "L", "KLS", "", ""},
        {"", "D", "D", "BG/Inf|G14", "BG/Inf|G14", "L", "", "F", "E", "", ""},
        {"", "M", "Gs", "Gs", "B|222", "E", "", "", "", "", ""},
        {"", "B|222", "Gs|415", "L", "M", "M", "", "S|H2", "F", "", ""},
        {"", "Mu", "Mu", "S|H2", "S|H2", "", "L", "D", "", "", ""},
    };
    static final String[] DN = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
    static final String[] DNL = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
    static final String[] CODES = {"BG", "B", "D", "E", "F", "Gs", "Inf", "KLS", "L", "M", "Mu", "S"};
    static final String[] NAMES = {"Bildnerisches Gestalten", "Biologie", "Deutsch", "Englisch", "Französisch", "Geschichte",
        "Informatik", "Klassenlehrerstunde", "Latein", "Mathematik", "Musik", "Sport"};
    static final String[] TEACH = {"Ebnöther, Frischknecht", "Nüesch", "Zeuch", "Zeller", "Valisa", "Pürro",
        "Liegmann", "Maissen", "Maissen", "Baur", "Kälin K.", "Luongo"};
    static final int[] COL = {0xFFE86AA8, 0xFF4CC27A, 0xFFF2B33D, 0xFF4A90E2, 0xFF9B6BFF, 0xFFC99A66,
        0xFF35C9C9, 0xFF9A9A9A, 0xFFE5584B, 0xFFFF8A3D, 0xFFD86BFF, 0xFF7BD84A};
    static final int INK = 0xFF101010;

    static final class L {
        String code, room, name, teacher;
        int color, p;
        String main() { int i = code.indexOf('/'); return i < 0 ? code : code.substring(0, i); }
    }

    static int ci(String code) {
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(code)) return i;
        return 0;
    }

    static L lesson(int day, int p) {
        if (day < 0 || day > 4 || p < 0 || p > 10) return null;
        String cell = DAYS[day][p];
        if (cell.length() == 0) return null;
        L l = new L();
        l.p = p;
        int bar = cell.indexOf('|');
        l.code = bar < 0 ? cell : cell.substring(0, bar);
        l.room = bar >= 0 ? cell.substring(bar + 1) : (cell.equals("Mu") ? "" : "306");
        if (l.code.indexOf('/') >= 0) {
            l.name = "Gestalten / Informatik";
            l.teacher = "Ebnöther, Frischknecht / Liegmann";
            l.color = COL[0];
        } else {
            int i = ci(l.code);
            l.name = NAMES[i];
            l.teacher = TEACH[i];
            l.color = COL[i];
        }
        return l;
    }

    /** {first, last, count} of lessons on a weekday, first = -1 if none. */
    static int[] info(int day) {
        int f = -1, l = -1, n = 0;
        for (int p = 0; p < 11; p++) if (lesson(day, p) != null) { if (f < 0) f = p; l = p; n++; }
        return new int[] {f, l, n};
    }

    // ---- live state -----------------------------------------------------------------------
    static final class St {
        int wd, day, min, cur = -1, f = -1, l = -1, total, lessonsLeft, done, dayStart, dayEnd, minLeft, bell = -1, prevEnd = -1;
        int kind; // 0 lesson, 1 free period, 2 break, 3 before school, 4 after school, 5 no school
        float frac;
        L now, next;
        int nextDay, nextOff, toNext;
    }

    static St state(Cfg k) {
        St s = new St();
        Calendar n = k.now;
        s.wd = (n.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        s.day = s.wd < 5 ? s.wd : -1;
        s.min = n.get(Calendar.HOUR_OF_DAY) * 60 + n.get(Calendar.MINUTE);
        boolean school = false;
        if (s.day >= 0) {
            int[] in = info(s.day);
            s.f = in[0]; s.l = in[1]; s.total = in[2];
            if (s.f >= 0) { s.dayStart = ST[s.f]; s.dayEnd = EN[s.l]; school = true; }
        }
        if (school) {
            for (int p = 0; p < 11; p++) {
                if (s.min >= ST[p] && s.min < EN[p]) s.cur = p;
                if (lesson(s.day, p) != null) {
                    if (EN[p] > s.min) s.lessonsLeft++; else s.done++;
                }
            }
        }
        if (!school) s.kind = 5;
        else if (s.min < s.dayStart) { s.kind = 3; s.bell = s.dayStart; }
        else if (s.min >= s.dayEnd) s.kind = 4;
        else if (s.cur >= 0) {
            s.now = lesson(s.day, s.cur);
            s.kind = s.now != null ? 0 : 1;
            s.minLeft = EN[s.cur] - s.min;
            s.bell = EN[s.cur];
            s.frac = (s.min - ST[s.cur]) / (float) (EN[s.cur] - ST[s.cur]);
        } else {
            s.kind = 2;
            for (int p = 0; p < 11; p++) if (ST[p] > s.min) { s.bell = ST[p]; break; }
            for (int p = 0; p < 11; p++) if (EN[p] <= s.min) s.prevEnd = EN[p];
            if (s.bell > 0 && s.prevEnd > 0) s.frac = (s.min - s.prevEnd) / (float) (s.bell - s.prevEnd);
        }
        if (school) {
            for (int p = 0; p < 11; p++) {
                if (ST[p] > s.min && lesson(s.day, p) != null) {
                    s.next = lesson(s.day, p); s.nextDay = s.day; s.nextOff = 0; s.toNext = ST[p] - s.min; break;
                }
            }
        }
        for (int d = 1; d <= 7 && s.next == null; d++) {
            int w2 = (s.wd + d) % 7;
            if (w2 > 4) continue;
            for (int p = 0; p < 11; p++) {
                L t = lesson(w2, p);
                if (t != null) { s.next = t; s.nextDay = w2; s.nextOff = d; s.toNext = d * 1440 - s.min + ST[p]; break; }
            }
        }
        return s;
    }

    /** Day shown by list-style widgets: today while school is still on, else the next school day. */
    static int target(St s) {
        if (s.day >= 0 && s.f >= 0 && s.min < s.dayEnd) return s.day;
        return s.nextDay;
    }

    static String hm(int m) { return Gfx.two((m / 60) % 24) + ":" + Gfx.two(m % 60); }

    static String sd(int m) {
        if (m < 0) m = 0;
        if (m < 60) return m + "M";
        if (m < 1440) return (m / 60) + "H " + Gfx.two(m % 60) + "M";
        return (m / 1440) + "D " + ((m % 1440) / 60) + "H";
    }

    static String when(St s) {
        if (s.nextOff == 0) return "TODAY";
        if (s.nextOff == 1) return "TOMORROW";
        return DN[s.nextDay];
    }

    // ---- unified view of "what is going on now" ------------------------------------------
    static final class V {
        String cap = "", title = "", code = "", room = "", teacher = "", big = "", unit = "";
        int col;
        float frac;
    }

    static V view(Cfg k, St s) {
        V v = new V();
        v.col = k.dim;
        v.frac = s.frac;
        switch (s.kind) {
            case 0:
                v.cap = "NOW"; v.title = s.now.name; v.code = s.now.main(); v.room = s.now.room; v.teacher = s.now.teacher;
                v.big = String.valueOf(s.minLeft); v.unit = "MIN LEFT"; v.col = s.now.color; break;
            case 1:
                v.cap = "NOW"; v.title = "Free period"; v.code = "FREE"; v.big = String.valueOf(s.minLeft); v.unit = "MIN FREE"; break;
            case 2:
                v.cap = "BREAK"; v.title = "Break"; v.code = "BRK"; v.big = String.valueOf(Math.max(0, s.bell - s.min)); v.unit = "MIN BREAK"; break;
            case 3:
                v.cap = "STARTS " + hm(s.dayStart); v.title = "Before school"; v.code = "ZZZ";
                v.big = sd(s.dayStart - s.min); v.unit = "TO START"; v.frac = 0f; break;
            case 4:
                v.cap = "DONE"; v.title = "School's out"; v.code = "OUT"; v.big = sd(s.toNext); v.unit = "TO NEXT"; v.frac = 1f; break;
            default:
                v.cap = "OFF"; v.title = s.wd >= 5 ? "Weekend" : "No school"; v.code = "OFF"; v.big = sd(s.toNext); v.unit = "TO NEXT"; v.frac = 0f; break;
        }
        return v;
    }

    // ---- drawing helpers ------------------------------------------------------------------
    static void cap(Canvas c, Cfg k, String s, float x, float y, Paint.Align al) {
        if (k.labels) Gfx.lab(c, k, s, x, y, al);
    }

    static String tpl(String s) { return s.length() < 2 ? "00" : s; }

    static void chip(Canvas c, Cfg k, String code, float l, float t, float r, float b, int col, int txt) {
        Gfx.rrect(c, l, t, r, b, Math.min((b - t) * 0.3f, k.dp(6f)), Gfx.fill(col));
        float m = (r - l) * 0.1f, mv = (b - t) * 0.2f;
        Gfx.fit(c, code, "KLS", l + m, t + mv, r - m, b - mv, txt, k.tf, Paint.Align.CENTER, 0f);
    }

    static void bar(Canvas c, Cfg k, float l, float t, float r, float b, float frac, int col) {
        float rad = (b - t) / 2f;
        Gfx.rrect(c, l, t, r, b, rad, Gfx.fill(Gfx.alpha(k.dim, 70)));
        float f = Math.max(0f, Math.min(1f, frac));
        if (f > 0f) Gfx.rrect(c, l, t, l + Math.max(b - t, (r - l) * f), b, rad, Gfx.fill(col));
    }

    static int bright(Cfg k, int col) { return col == k.dim ? k.fg : col; }

    // ---- entry ----------------------------------------------------------------------------
    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "sc");
        if (i < 0 || i >= 20) return false;
        St s = state(k);
        switch (i) {
            case 0: s01(c, w, h, k, s); break;
            case 1: s02(c, w, h, k, s); break;
            case 2: s03(c, w, h, k, s); break;
            case 3: s04(c, w, h, k, s); break;
            case 4: s05(c, w, h, k, s); break;
            case 5: s06(c, w, h, k, s); break;
            case 6: s07(c, w, h, k, s); break;
            case 7: s08(c, w, h, k, s); break;
            case 8: s09(c, w, h, k, s); break;
            case 9: s10(c, w, h, k, s); break;
            case 10: s11(c, w, h, k, s); break;
            case 11: s12(c, w, h, k, s); break;
            case 12: s13(c, w, h, k, s); break;
            case 13: s14(c, w, h, k, s); break;
            case 14: s15(c, w, h, k, s); break;
            case 15: s16(c, w, h, k, s); break;
            case 16: s17(c, w, h, k, s); break;
            case 17: s18(c, w, h, k, s); break;
            case 18: s19(c, w, h, k, s); break;
            default: s20(c, w, h, k, s); break;
        }
        return true;
    }

    // 01 NOW (wide)
    static void s01(Canvas c, float w, float h, Cfg k, St s) {
        V v = view(k, s);
        float lw = w * 0.58f;
        cap(c, k, v.cap + (v.room.length() > 0 ? "  ROOM " + v.room : ""), 0, k.dp(9f), Paint.Align.LEFT);
        Gfx.fit(c, v.title, null, 0, k.dp(14f), lw, h * 0.66f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, v.teacher.length() > 0 ? v.teacher : (s.next != null ? "Next: " + s.next.name : ""), null, 0, h * 0.7f, lw, h * 0.86f, k.dim, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, v.big, tpl(v.big), w * 0.66f, k.dp(4f), w, h * 0.62f, k.acc, k.tf, Paint.Align.RIGHT, 0f);
        cap(c, k, v.unit, w, h * 0.76f, Paint.Align.RIGHT);
        bar(c, k, 0, h - k.dp(4f), w, h, v.frac, bright(k, v.col));
    }

    // 02 NOW ring (square)
    static void s02(Canvas c, float w, float h, Cfg k, St s) {
        V v = view(k, s);
        float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) * 0.46f, sw = r * 0.15f;
        Gfx.ring(c, cx, cy, r - sw / 2f, sw, v.frac, bright(k, v.col), Gfx.alpha(k.dim, 70));
        Gfx.fit(c, v.code, "KLS", cx - r * 0.58f, cy - r * 0.56f, cx + r * 0.58f, cy + r * 0.1f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, v.big, tpl(v.big), cx - r * 0.5f, cy + r * 0.2f, cx + r * 0.5f, cy + r * 0.55f, k.acc, k.tf, Paint.Align.CENTER, 0f);
    }

    // 03 NEXT (wide)
    static void s03(Canvas c, float w, float h, Cfg k, St s) {
        L n = s.next;
        float lw = w * 0.56f;
        cap(c, k, "NEXT" + (s.nextOff > 0 ? "  " + when(s) : "") + (n != null && n.room.length() > 0 ? "  ROOM " + n.room : ""), 0, k.dp(9f), Paint.Align.LEFT);
        Gfx.fit(c, n == null ? "-" : n.name, null, 0, k.dp(14f), lw, h * 0.66f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, n == null ? "" : n.teacher, null, 0, h * 0.7f, lw, h * 0.86f, k.dim, k.tf, Paint.Align.LEFT, 0f);
        String t = n == null ? "--:--" : hm(ST[n.p]);
        Gfx.fit(c, t, "00:00", w * 0.62f, k.dp(4f), w, h * 0.6f, k.acc, k.tf, Paint.Align.RIGHT, 0f);
        cap(c, k, "IN " + sd(s.toNext), w, h * 0.76f, Paint.Align.RIGHT);
        if (n != null) Gfx.rrect(c, 0, h - k.dp(4f), w, h, k.dp(2f), Gfx.fill(n.color));
    }

    // 04 COUNTDOWN (wide and short)
    static void s04(Canvas c, float w, float h, Cfg k, St s) {
        V v = view(k, s);
        Gfx.fit(c, v.big, tpl(v.big), 0, 0, w * 0.56f, h, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, v.code, "KLS", w * 0.62f, 0, w, h * 0.6f, bright(k, v.col), k.tf, Paint.Align.RIGHT, 0f);
        float sz = Math.min(k.dp(8f), h * 0.3f);
        Gfx.txt(c, v.unit, w, h, sz, k.dim, Paint.Align.RIGHT, k.mono);
    }

    // 05 NOW + NEXT rows
    static void s05(Canvas c, float w, float h, Cfg k, St s) {
        V v = view(k, s);
        float rh = h / 2f, cw = rh * 1.45f, nx = cw + k.dp(8f), rx = w * 0.7f;
        for (int r = 0; r < 2; r++) {
            float y0 = r * rh;
            String code, name, right; int col;
            if (r == 0) { code = v.code; name = v.title; right = v.big + (s.kind <= 2 ? "M" : ""); col = bright(k, v.col); if (s.kind > 2) right = v.big; }
            else {
                L n = s.next;
                code = n == null ? "-" : n.main(); name = n == null ? "-" : n.name;
                right = n == null ? "" : hm(ST[n.p]); col = n == null ? k.dim : n.color;
            }
            chip(c, k, code, 0, y0 + rh * 0.14f, cw, y0 + rh * 0.86f, r == 0 && s.kind > 2 ? Gfx.alpha(k.dim, 90) : col, r == 0 && s.kind > 2 ? k.fg : INK);
            cap(c, k, r == 0 ? v.cap : "NEXT", nx, y0 + rh * 0.34f, Paint.Align.LEFT);
            Gfx.fit(c, name, null, nx, y0 + rh * 0.4f, rx - k.dp(6f), y0 + rh * 0.9f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.fit(c, right, right.length() > 5 ? right : "00:00", rx, y0 + rh * 0.18f, w, y0 + rh * 0.82f, r == 0 ? k.acc : k.fg, k.tf, Paint.Align.RIGHT, 0f);
        }
        c.drawLine(0, rh, w, rh, Gfx.line(Gfx.alpha(k.dim, 80), Math.max(1f, k.dp(0.8f))));
    }

    // 06 TODAY list (tall)
    static void s06(Canvas c, float w, float h, Cfg k, St s) {
        int td = target(s);
        boolean today = td == s.day && s.f >= 0 && s.min < s.dayEnd;
        int[] in = info(td);
        int n = in[1] - in[0] + 1;
        float hdr = k.dp(14f);
        cap(c, k, (today ? "TODAY  " : "NEXT  ") + DN[td] + "  " + in[2] + " LESSONS", 0, k.dp(9f), Paint.Align.LEFT);
        float rh = Math.min(k.dp(30f), (h - hdr) / n);
        float ty = hdr;
        for (int p = in[0]; p <= in[1]; p++) {
            L l = lesson(td, p);
            boolean cur = today && s.cur == p;
            boolean past = today && EN[p] <= s.min;
            float y0 = ty + (p - in[0]) * rh;
            if (cur) Gfx.rrect(c, 0, y0 + k.dp(1f), w, y0 + rh - k.dp(1f), k.dp(6f), Gfx.fill(k.acc));
            int tc = cur ? k.onAcc : (past ? Gfx.alpha(k.dim, 150) : k.fg);
            int dc = cur ? k.onAcc : k.dim;
            float ps = Math.min(rh * 0.42f, k.dp(11f));
            Gfx.txt(c, hm(ST[p]), k.dp(6f), y0 + rh / 2f + ps * 0.35f, ps, dc, Paint.Align.LEFT, k.mono);
            if (l == null) {
                Gfx.txt(c, "free", w * 0.3f, y0 + rh / 2f + ps * 0.35f, ps, dc, Paint.Align.LEFT, k.mono);
                continue;
            }
            float cw = w * 0.14f;
            chip(c, k, l.main(), w * 0.25f, y0 + rh * 0.16f, w * 0.25f + cw, y0 + rh * 0.84f, past ? Gfx.alpha(l.color, 110) : l.color, INK);
            Gfx.fit(c, l.name, null, w * 0.25f + cw + k.dp(8f), y0 + rh * 0.22f, w * 0.84f, y0 + rh * 0.78f, tc, k.tf, Paint.Align.LEFT, 0f);
            if (l.room.length() > 0) Gfx.txt(c, l.room, w - k.dp(6f), y0 + rh / 2f + ps * 0.35f, ps, dc, Paint.Align.RIGHT, k.mono);
        }
    }

    // 07 DAY PROGRESS strip
    static void s07(Canvas c, float w, float h, Cfg k, St s) {
        int td = target(s);
        boolean today = td == s.day && s.f >= 0 && s.min < s.dayEnd;
        int[] in = info(td);
        float dayFrac = s.kind == 4 ? 1f : (today ? Math.max(0f, Math.min(1f, (s.min - s.dayStart) / (float) Math.max(1, s.dayEnd - s.dayStart))) : 0f);
        cap(c, k, "SCHOOL DAY  " + DN[td], 0, k.dp(8f), Paint.Align.LEFT);
        cap(c, k, Math.round(dayFrac * 100f) + "%", w, k.dp(8f), Paint.Align.RIGHT);
        int n = in[1] - in[0] + 1;
        float t = h * 0.5f, gap = k.dp(2f), bw = (w - gap * (n - 1)) / n;
        for (int p = in[0]; p <= in[1]; p++) {
            float x = (p - in[0]) * (bw + gap);
            float f = !today ? 0f : (s.min >= EN[p] ? 1f : (s.min <= ST[p] ? 0f : (s.min - ST[p]) / (float) (EN[p] - ST[p])));
            Gfx.rrect(c, x, t, x + bw, h, k.dp(2f), Gfx.fill(Gfx.alpha(k.dim, lesson(td, p) == null ? 30 : 70)));
            if (f > 0f) Gfx.rrect(c, x, t, x + bw * f, h, k.dp(2f), Gfx.fill(k.acc));
        }
    }

    // 08 WEEK grid
    static void s08(Canvas c, float w, float h, Cfg k, St s) {
        int rows = 9;
        float hdr = k.dp(13f), gw = k.dp(10f), gap = k.dp(1.5f);
        float cw = (w - gw) / 5f, ch = (h - hdr) / rows;
        for (int d = 0; d < 5; d++) {
            float x0 = gw + d * cw;
            boolean td = d == s.day;
            if (td) Gfx.rrect(c, x0 + gap, 0, x0 + cw - gap, hdr - gap, k.dp(3f), Gfx.fill(k.acc));
            Gfx.fit(c, DN[d], "MON", x0 + cw * 0.15f, hdr * 0.12f, x0 + cw * 0.85f, hdr * 0.78f, td ? k.onAcc : k.dim, k.tf, Paint.Align.CENTER, 0f);
            for (int p = 0; p < rows; p++) {
                float y0 = hdr + p * ch;
                L l = lesson(d, p);
                if (l == null) {
                    Gfx.rrect(c, x0 + gap, y0 + gap, x0 + cw - gap, y0 + ch - gap, k.dp(3f), Gfx.fill(Gfx.alpha(k.dim, 26)));
                    continue;
                }
                boolean cur = td && s.cur == p;
                boolean past = td && EN[p] <= s.min;
                Gfx.rrect(c, x0 + gap, y0 + gap, x0 + cw - gap, y0 + ch - gap, k.dp(3f), Gfx.fill(past ? Gfx.alpha(l.color, 120) : l.color));
                if (cur) Gfx.rrect(c, x0 + gap, y0 + gap, x0 + cw - gap, y0 + ch - gap, k.dp(3f), Gfx.line(k.fg, k.dp(1.8f)));
                Gfx.fit(c, l.main(), "KLS", x0 + cw * 0.12f, y0 + ch * 0.2f, x0 + cw * 0.88f, y0 + ch * 0.8f, INK, k.tf, Paint.Align.CENTER, 0f);
            }
        }
        for (int p = 0; p < rows; p++) {
            Gfx.txt(c, String.valueOf(p + 1), gw * 0.5f, hdr + p * ch + ch / 2f + k.dp(3f), k.dp(8f), k.dim, Paint.Align.CENTER, k.mono);
        }
    }

    // 09 TIMELINE
    static void s09(Canvas c, float w, float h, Cfg k, St s) {
        int td = target(s);
        boolean today = td == s.day && s.f >= 0 && s.min < s.dayEnd;
        int[] in = info(td);
        int t0 = ST[in[0]], t1 = EN[in[1]];
        float sc = w / (float) (t1 - t0);
        cap(c, k, (today ? "TODAY  " : "NEXT  ") + DN[td] + "  " + hm(t0) + " - " + hm(t1), 0, k.dp(9f), Paint.Align.LEFT);
        float top = h * 0.24f, bot = h * 0.78f;
        for (int p = in[0]; p <= in[1]; p++) {
            L l = lesson(td, p);
            if (l == null) continue;
            float x0 = (ST[p] - t0) * sc, x1 = (EN[p] - t0) * sc;
            boolean past = today && EN[p] <= s.min;
            Gfx.rrect(c, x0, top, x1 - k.dp(1f), bot, k.dp(3f), Gfx.fill(past ? Gfx.alpha(l.color, 110) : l.color));
            if (x1 - x0 > k.dp(15f)) Gfx.fit(c, l.main(), "KLS", x0 + (x1 - x0) * 0.12f, top + (bot - top) * 0.3f, x1 - (x1 - x0) * 0.12f - k.dp(1f), bot - (bot - top) * 0.3f, INK, k.tf, Paint.Align.CENTER, 0f);
        }
        for (int hr = (t0 + 59) / 60; hr * 60 <= t1; hr++) {
            float x = (hr * 60 - t0) * sc;
            c.drawLine(x, bot + k.dp(1f), x, bot + k.dp(4f), Gfx.line(k.dim, Math.max(1f, k.dp(0.8f))));
            Gfx.txt(c, Gfx.two(hr), x, h, k.dp(8f), k.dim, Paint.Align.CENTER, k.mono);
        }
        if (today && s.min >= t0) {
            float x = (s.min - t0) * sc;
            c.drawLine(x, top - k.dp(4f), x, bot + k.dp(3f), Gfx.line(k.acc, k.dp(2f)));
            c.drawCircle(x, top - k.dp(4f), k.dp(2.5f), Gfx.fill(k.acc));
        }
    }

    // 10 DAY RING
    static void s10(Canvas c, float w, float h, Cfg k, St s) {
        float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) * 0.46f, sw = r * 0.15f;
        float frac; String big, small;
        if (s.kind == 3) { int to = s.dayStart - s.min; frac = 0f; big = (to / 60) + ":" + Gfx.two(to % 60); small = "TO START"; }
        else if (s.kind >= 4) { frac = s.kind == 4 ? 1f : 0f; big = s.kind == 4 ? "DONE" : "OFF"; small = s.kind == 4 ? "SCHOOL" : "NO SCHOOL"; }
        else {
            frac = (s.min - s.dayStart) / (float) (s.dayEnd - s.dayStart);
            int left = s.dayEnd - s.min;
            big = (left / 60) + ":" + Gfx.two(left % 60); small = "LEFT";
        }
        Gfx.ring(c, cx, cy, r - sw / 2f, sw, frac, k.acc, Gfx.alpha(k.dim, 70));
        Gfx.fit(c, big, "0:00", cx - r * 0.62f, cy - r * 0.4f, cx + r * 0.62f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        if (k.labels) Gfx.lab(c, k, small, cx, cy + r * 0.46f, Paint.Align.CENTER);
    }

    // 11 LESSONS LEFT
    static void s11(Canvas c, float w, float h, Cfg k, St s) {
        boolean school = s.f >= 0;
        int num = !school ? 0 : (s.kind == 3 ? s.total : s.lessonsLeft);
        cap(c, k, school && s.kind == 3 ? "LESSONS TODAY" : "LESSONS LEFT", 0, k.dp(9f), Paint.Align.LEFT);
        Gfx.fit(c, String.valueOf(num), "00", 0, k.dp(17f), w, h * 0.66f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        if (school && s.total > 0) {
            float d = Math.min(w / (s.total * 1.7f), k.dp(8f)), gap = d * 0.7f, y = h * 0.78f;
            int idx = 0;
            for (int p = 0; p < 11; p++) {
                if (lesson(s.day, p) == null) continue;
                float x = d / 2f + idx * (d + gap);
                boolean done = EN[p] <= s.min, cur = s.cur == p;
                if (done) c.drawCircle(x, y, d / 2f, Gfx.fill(k.acc));
                else if (cur) { c.drawCircle(x, y, d / 2f, Gfx.fill(Gfx.alpha(k.acc, 120))); c.drawCircle(x, y, d / 2f, Gfx.line(k.acc, k.dp(1.4f))); }
                else c.drawCircle(x, y, d / 2f - k.dp(0.7f), Gfx.line(Gfx.alpha(k.dim, 160), k.dp(1.2f)));
                idx++;
            }
            Gfx.txt(c, s.kind >= 4 ? "DONE" : "UNTIL " + hm(s.dayEnd), 0, h, k.dp(9f), k.dim, Paint.Align.LEFT, k.mono);
        } else {
            Gfx.txt(c, "NO SCHOOL TODAY", 0, h, k.dp(9f), k.dim, Paint.Align.LEFT, k.mono);
        }
    }

    // 12 SCHOOL ENDS (wide and short)
    static void s12(Canvas c, float w, float h, Cfg k, St s) {
        String big, rt, rb;
        if (s.f >= 0 && s.kind <= 3) { big = sd(s.dayEnd - s.min); rt = "ENDS"; rb = hm(s.dayEnd); }
        else { big = "OUT"; rt = "NEXT"; rb = s.next == null ? "" : hm(ST[s.next.p]); }
        Gfx.fit(c, big, "00H 00M", 0, 0, w * 0.6f, h, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, rt, w, h * 0.38f, Math.min(k.dp(8f), h * 0.3f), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.fit(c, rb, "00:00", w * 0.62f, h * 0.45f, w, h, k.acc, k.tf, Paint.Align.RIGHT, 0f);
    }

    // 13 NEXT BELL
    static void s13(Canvas c, float w, float h, Cfg k, St s) {
        cap(c, k, "NEXT BELL", 0, k.dp(9f), Paint.Align.LEFT);
        String big = s.bell < 0 ? "--" : String.valueOf(Math.max(0, s.bell - s.min));
        Gfx.fit(c, big, "00", 0, k.dp(17f), w, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, s.bell < 0 ? "NO BELL" : "MIN", w, h * 0.5f, k.dp(9f), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.seg(c, 0, h * 0.72f, w, h * 0.86f, 9, s.kind <= 2 ? s.frac : 0f, k.acc, Gfx.alpha(k.dim, 70), k.dp(2f));
        Gfx.txt(c, s.bell < 0 ? "SCHOOL IS OVER" : "RINGS " + hm(s.bell), 0, h, k.dp(9f), k.dim, Paint.Align.LEFT, k.mono);
    }

    // 14 TOMORROW
    static void s14(Canvas c, float w, float h, Cfg k, St s) {
        int d = 1, w2 = (s.wd + 1) % 7;
        while (w2 > 4 && d < 8) { d++; w2 = (s.wd + d) % 7; }
        int[] in = info(w2);
        cap(c, k, (d == 1 ? "TOMORROW  " : "") + DN[w2] + (d > 1 ? "  IN " + d + " DAYS" : ""), 0, k.dp(9f), Paint.Align.LEFT);
        Gfx.fit(c, hm(ST[in[0]]), "00:00", 0, k.dp(17f), w * 0.55f, h * 0.64f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, in[2] + " LESSONS", w, h * 0.33f, k.dp(9f), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.txt(c, "ENDS " + hm(EN[in[1]]), w, h * 0.55f, k.dp(9f), k.dim, Paint.Align.RIGHT, k.mono);
        int n = in[1] - in[0] + 1;
        float gap = k.dp(2f), bw = (w - gap * (n - 1)) / n, t = h * 0.72f;
        for (int p = in[0]; p <= in[1]; p++) {
            L l = lesson(w2, p);
            float x = (p - in[0]) * (bw + gap);
            if (l == null) { Gfx.rrect(c, x, t, x + bw, h, k.dp(3f), Gfx.fill(Gfx.alpha(k.dim, 30))); continue; }
            chip(c, k, l.main(), x, t, x + bw, h, l.color, INK);
        }
    }

    // 15 FIND SUBJECT (user types a subject code, e.g. M)
    static boolean match(L l, String q) {
        for (String part : l.code.split("/")) if (part.equalsIgnoreCase(q)) return true;
        return false;
    }

    static void s15(Canvas c, float w, float h, Cfg k, St s) {
        String q = k.text == null ? "" : k.text.trim();
        int cut = q.length();
        for (int i = 0; i < q.length(); i++) { char ch = q.charAt(i); if (ch == ' ' || ch == ',' || ch == ';') { cut = i; break; } }
        q = q.substring(0, cut);
        L hit = null; int hd = -1, hoff = 0;
        outer:
        for (int off = 0; off <= 7; off++) {
            int w2 = (s.wd + off) % 7;
            if (w2 > 4) continue;
            for (int p = 0; p < 11; p++) {
                L l = lesson(w2, p);
                if (l == null || !match(l, q)) continue;
                if (off == 0 && EN[p] <= s.min) continue;
                hit = l; hd = w2; hoff = off;
                break outer;
            }
        }
        if (hit == null) {
            cap(c, k, "FIND SUBJECT", 0, k.dp(9f), Paint.Align.LEFT);
            Gfx.fit(c, "NOT FOUND", null, 0, k.dp(17f), w, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.wrap(c, "Edit this widget and type a code: M D F L E Gs B S Mu Inf BG KLS", 0, h * 0.7f, w, h, k.dim, k.tf, Paint.Align.LEFT, k.dp(10f));
            return;
        }
        boolean live = hoff == 0 && ST[hit.p] <= s.min;
        int delta = hoff * 1440 + ST[hit.p] - s.min;
        cap(c, k, (live ? "NOW  " : "NEXT  ") + hit.main().toUpperCase() + "  " + hit.name, 0, k.dp(9f), Paint.Align.LEFT);
        String big = live ? "NOW" : (hoff == 0 ? hm(ST[hit.p]) : DN[hd] + " " + hm(ST[hit.p]));
        Gfx.fit(c, big, "WED 00:00", 0, k.dp(17f), w, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        String sub = (live ? "ends in " + (EN[hit.p] - s.min) + " min" : "in " + sd(delta)) + (hit.room.length() > 0 ? "   room " + hit.room : "");
        Gfx.fit(c, sub, null, 0, h * 0.68f, w, h - k.dp(8f), k.acc, k.tf, Paint.Align.LEFT, 0f);
        Gfx.rrect(c, 0, h - k.dp(3f), w, h, k.dp(1.5f), Gfx.fill(hit.color));
    }

    // 16 LETTER STRIP
    static void s16(Canvas c, float w, float h, Cfg k, St s) {
        int td = target(s);
        boolean today = td == s.day && s.f >= 0 && s.min < s.dayEnd;
        int[] in = info(td);
        int n = in[1] - in[0] + 1;
        float gap = k.dp(2f), bw = (w - gap * (n - 1)) / n;
        for (int p = in[0]; p <= in[1]; p++) {
            L l = lesson(td, p);
            float x = (p - in[0]) * (bw + gap);
            boolean cur = today && s.cur == p, past = today && EN[p] <= s.min;
            if (l == null) { Gfx.rrect(c, x, 0, x + bw, h, k.dp(4f), Gfx.fill(Gfx.alpha(k.dim, 28))); continue; }
            int fillc = cur ? l.color : (past ? Gfx.alpha(l.color, 70) : Gfx.mix(l.color, k.bg, 0.45f));
            Gfx.rrect(c, x, 0, x + bw, h, k.dp(4f), Gfx.fill(fillc));
            if (cur) Gfx.rrect(c, x, 0, x + bw, h, k.dp(4f), Gfx.line(k.fg, k.dp(1.6f)));
            Gfx.fit(c, l.main(), "KLS", x + bw * 0.1f, h * 0.2f, x + bw * 0.9f, h * 0.8f, cur ? INK : (past ? k.dim : k.fg), k.tf, Paint.Align.CENTER, 0f);
        }
    }

    // 17 WEEK BARS
    static void s17(Canvas c, float w, float h, Cfg k, St s) {
        cap(c, k, "LESSONS PER DAY", 0, k.dp(9f), Paint.Align.LEFT);
        float cw = w / 5f, base = h * 0.78f, maxH = h * 0.5f;
        for (int d = 0; d < 5; d++) {
            int[] in = info(d);
            float x0 = d * cw, bw = cw * 0.5f, bx = x0 + (cw - bw) / 2f;
            float bh = maxH * in[2] / 9f;
            boolean td = d == s.day;
            Gfx.rrect(c, bx, base - bh, bx + bw, base, k.dp(3f), Gfx.fill(td ? k.acc : Gfx.alpha(k.dim, 120)));
            Gfx.txt(c, String.valueOf(in[2]), x0 + cw / 2f, base - bh - k.dp(3f), k.dp(10f), td ? k.fg : k.dim, Paint.Align.CENTER, k.tf);
            Gfx.txt(c, DN[d], x0 + cw / 2f, base + k.dp(10f), k.dp(9f), td ? k.fg : k.dim, Paint.Align.CENTER, k.mono);
            Gfx.txt(c, hm(EN[in[1]]), x0 + cw / 2f, h, k.dp(8f), k.dim, Paint.Align.CENTER, k.mono);
        }
    }

    // 18 SCHOOL CLOCK
    static void s18(Canvas c, float w, float h, Cfg k, St s) {
        V v = view(k, s);
        cap(c, k, DN[s.wd] + "  " + v.cap, 0, k.dp(9f), Paint.Align.LEFT);
        Gfx.fit(c, FTime.hh(k) + ":" + FTime.mm(k), "00:00", 0, k.dp(15f), w, h * 0.57f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, v.title, null, 0, h * 0.62f, w, h * 0.82f, bright(k, v.col), k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, v.big + " " + v.unit, w / 2f, h, k.dp(9f), k.dim, Paint.Align.CENTER, k.mono);
    }

    // 19 ROOM
    static void s19(Canvas c, float w, float h, Cfg k, St s) {
        L l = s.kind == 0 ? s.now : s.next;
        boolean now = s.kind == 0;
        cap(c, k, now ? "ROOM NOW" : "ROOM NEXT", 0, k.dp(9f), Paint.Align.LEFT);
        String room = l == null || l.room.length() == 0 ? "-" : l.room;
        Gfx.fit(c, room, "000", 0, k.dp(17f), w, h * 0.72f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        if (l != null) {
            c.drawCircle(k.dp(4f), h - k.dp(5f), k.dp(4f), Gfx.fill(l.color));
            Gfx.txt(c, l.main() + "  " + (now ? "" : hm(ST[l.p])), k.dp(13f), h - k.dp(1f), k.dp(10f), k.dim, Paint.Align.LEFT, k.mono);
        }
    }

    // 20 TEACHER
    static void s20(Canvas c, float w, float h, Cfg k, St s) {
        L l = s.kind == 0 ? s.now : s.next;
        cap(c, k, s.kind == 0 ? "TEACHER NOW" : "TEACHER NEXT", 0, k.dp(9f), Paint.Align.LEFT);
        if (l == null) return;
        Gfx.wrap(c, l.teacher.replace(", ", ",\n").replace(" / ", "\n"), 0, k.dp(16f), w, h * 0.76f, k.fg, k.tf, Paint.Align.LEFT, k.dp(26f));
        Gfx.txt(c, l.name, 0, h, k.dp(9f), l.color, Paint.Align.LEFT, k.mono);
    }
}
