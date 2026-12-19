package com.widgethub.app;

import java.util.Random;

/** Tap logic for the second batch of interactive widgets. Pure Java. */
public final class LogicPlus {
    private LogicPlus() {}

    static String key(String k) { return k; }

    /** Daily counters: {max, unit}. Value resets when the day changes. */
    static int dailyMax(String key) {
        switch (key) {
            case "h_coffee": return 15;
            case "h_steps": return 60;
            case "h_cal": return 60;
            case "h_push": return 60;
            case "h_meditate": return 24;
            case "f_focus": return 32;
            case "f_deep": return 10;
            default: return -1;
        }
    }

    static boolean isToggle(String key) {
        return key.equals("h_stretch") || key.equals("h_nosugar") || key.equals("f_study") || key.equals("f_week");
    }

    public static boolean apply(String key, int code, Logic.St st, String text) {
        Random r = new Random();
        long now = System.currentTimeMillis();
        int dm = dailyMax(key);
        if (dm > 0) {
            String t = String.valueOf(Logic.today());
            int v = t.equals(st.s) ? st.n : 0;
            v += code == 1 ? 1 : -1;
            st.n = Math.max(0, Math.min(dm, v));
            st.s = t;
            return true;
        }
        if (isToggle(key)) {
            st.s = Logic.toggleDay(st.s, Logic.today());
            return true;
        }
        switch (key) {
            case "h_sleep":
                st.n = Math.max(0, Math.min(24, st.n + (code == 1 ? 1 : -1)));
                return true;
            case "h_weight": {
                int v = st.n == 0 ? 700 : st.n;
                st.n = Math.max(300, Math.min(2000, v + (code == 1 ? 1 : -1)));
                return true;
            }
            case "h_fast": {
                if (st.s.startsWith("R")) {
                    long mins = (now - parse(st.s.substring(1))) / 60000L;
                    st.s = "S" + mins;
                } else st.s = "R" + now;
                return true;
            }
            case "f_pomo":
                st.s = st.s.startsWith("R") ? "" : "R" + now;
                return true;
            case "f_stopw": {
                if (st.s.startsWith("R")) {
                    st.s = "S" + ((now - parse(st.s.substring(1))) / 60000L);
                } else if (st.s.startsWith("S")) st.s = "";
                else st.s = "R" + now;
                return true;
            }
            case "f_timer": {
                long end = st.s.length() > 0 ? parse(st.s) : 0L;
                if (code == 1) end = Math.max(now, end) + 300000L;
                else end = end - 300000L;
                st.s = end <= now ? "" : String.valueOf(end);
                return true;
            }
            case "f_break":
                st.s = String.valueOf(now);
                return true;
            case "f_top3": {
                int count = Logic.lineCount(text, 3);
                if (code == 0) {
                    int next = -1;
                    for (int i = 0; i < count; i++) if ((st.n & (1 << i)) == 0) { next = i; break; }
                    if (next < 0) st.n = 0; else st.n |= (1 << next);
                } else {
                    for (int i = count - 1; i >= 0; i--) if ((st.n & (1 << i)) != 0) { st.n &= ~(1 << i); break; }
                }
                return true;
            }
            case "f_goal":
                st.n = Math.max(0, Math.min(9999, st.n + (code == 1 ? 1 : -1)));
                return true;
            case "c_tip": {
                int v = st.n == 0 ? 15 : st.n;
                st.n = Math.max(1, Math.min(40, v + (code == 1 ? 1 : -1)));
                return true;
            }
            case "c_split": {
                int v = st.n == 0 ? 2 : st.n;
                st.n = Math.max(1, Math.min(30, v + (code == 1 ? 1 : -1)));
                return true;
            }
            // ---- games ----
            case "g_rps": {
                int y = 1 + r.nextInt(3), cp = 1 + r.nextInt(3);
                st.n = y * 10 + cp;
                int[] t = tally3(st.s);
                int res = (y - cp + 3) % 3;
                if (res == 0) t[2]++; else if (res == 1) t[0]++; else t[1]++;
                st.s = t[0] + "," + t[1] + "," + t[2];
                return true;
            }
            case "g_slots": {
                int a = r.nextInt(6), b = r.nextInt(6), c = r.nextInt(6);
                st.n = 1 + a * 36 + b * 6 + c;
                int credits = st.s.length() > 0 ? (int) parse(st.s) : 100;
                if (credits < 5) credits = 100;
                credits -= 5;
                if (a == b && b == c) credits += 100;
                else if (a == b || b == c || a == c) credits += 10;
                st.s = String.valueOf(credits);
                return true;
            }
            case "g_roulette": st.n = 1 + r.nextInt(37); return true;
            case "g_card": st.n = 1 + r.nextInt(52); return true;
            case "g_lotto": st.n = 1 + r.nextInt(900000); return true;
            case "g_dice2": st.n = (1 + r.nextInt(6)) * 10 + (1 + r.nextInt(6)); return true;
            case "g_d20": st.n = 1 + r.nextInt(20); return true;
            case "g_highlow": {
                int cur = st.n < 1 ? 7 : st.n;
                int nx = 1 + r.nextInt(13);
                int[] sb = score(st.s);
                boolean ok = (code == 0 && nx >= cur) || (code == 1 && nx <= cur);
                if (ok) sb[0]++; else sb[0] = 0;
                if (sb[0] > sb[1]) sb[1] = sb[0];
                st.s = sb[0] + "," + sb[1];
                st.n = nx;
                return true;
            }
            case "g_clicker": st.n = Math.min(999999, st.n + 1); return true;
            case "g_bottle": st.n = 1 + r.nextInt(360); return true;
            case "g_fortune": st.n = 1 + r.nextInt(20); return true;
            case "g_yesno": st.n = 1 + r.nextInt(3); return true;
            default: return false;
        }
    }

    static long parse(String s) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return 0L; }
    }

    static int[] tally3(String s) {
        int[] t = {0, 0, 0};
        try {
            String[] p = s.split(",");
            if (p.length == 3) for (int i = 0; i < 3; i++) t[i] = Integer.parseInt(p[i].trim());
        } catch (Exception e) { t[0] = t[1] = t[2] = 0; }
        return t;
    }

    static int[] score(String s) {
        int[] t = {0, 0};
        try {
            String[] p = s.split(",");
            if (p.length == 2) { t[0] = Integer.parseInt(p[0].trim()); t[1] = Integer.parseInt(p[1].trim()); }
        } catch (Exception e) { t[0] = t[1] = 0; }
        return t;
    }
}
