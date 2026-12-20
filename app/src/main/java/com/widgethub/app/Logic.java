package com.widgethub.app;

import java.util.ArrayList;
import java.util.Random;
import java.util.TimeZone;

/** What a tap does for the interactive widgets. Pure logic, no Android calls. */
public final class Logic {
    private Logic() {}

    public static final class St {
        public int n;
        public String s = "";
    }

    public static long today() {
        long now = System.currentTimeMillis();
        return (now + TimeZone.getDefault().getOffset(now)) / 86400000L;
    }

    public static int lineCount(String text, int max) {
        return Gfx.lines(text, max).length;
    }

    /** code 0 = left / first action, code 1 = right / second action. */
    public static void apply(String key, int code, St st, String text) {
        if (LogicPlus.apply(key, code, st, text)) return;
        if (LogicGen.apply(key, code, st, text)) return;
        Random r = new Random();
        if (key.equals("counter") || key.equals("tally")) {
            st.n += code == 1 ? 1 : -1;
            if (st.n < 0 && key.equals("tally")) st.n = 0;
            if (st.n < -999) st.n = -999;
            if (st.n > 9999) st.n = 9999;
        } else if (key.equals("check")) {
            int count = lineCount(text, 8);
            if (code == 0) {
                int next = -1;
                for (int i = 0; i < count; i++) if ((st.n & (1 << i)) == 0) { next = i; break; }
                if (next < 0) st.n = 0; else st.n |= (1 << next);
            } else {
                for (int i = count - 1; i >= 0; i--) if ((st.n & (1 << i)) != 0) { st.n &= ~(1 << i); break; }
            }
        } else if (key.equals("habit")) {
            st.s = toggleDay(st.s, today());
        } else if (key.equals("water")) {
            String t = String.valueOf(today());
            int v = t.equals(st.s) ? st.n : 0;
            v += code == 1 ? 1 : -1;
            if (v < 0) v = 0;
            if (v > 12) v = 12;
            st.n = v;
            st.s = t;
        } else if (key.equals("dice")) {
            st.n = 1 + r.nextInt(6);
        } else if (key.equals("coin")) {
            st.n = 1 + r.nextInt(2);
        } else if (key.equals("eight")) {
            st.n = 1 + r.nextInt(Data.EIGHT.length);
        } else if (key.equals("randnum")) {
            st.n = 1 + r.nextInt(100);
        } else if (key.equals("decide")) {
            int count = Math.max(1, lineCount(text, 8));
            st.n = 1 + r.nextInt(count);
        } else if (key.equals("score")) {
            int[] ab = score(st.s);
            if (code == 0) ab[0]++; else ab[1]++;
            st.s = ab[0] + "," + ab[1];
        } else if (key.equals("mood")) {
            st.n = code == 0 ? (st.n + 4) % 5 : (st.n + 1) % 5;
        } else if (key.equals("progress")) {
            st.n += code == 1 ? 10 : -10;
            if (st.n < 0) st.n = 0;
            if (st.n > 100) st.n = 100;
        }
    }

    public static int[] score(String s) {
        int[] ab = {0, 0};
        try {
            String[] p = s.split(",");
            if (p.length == 2) { ab[0] = Integer.parseInt(p[0].trim()); ab[1] = Integer.parseInt(p[1].trim()); }
        } catch (Exception e) {
            ab[0] = 0; ab[1] = 0;
        }
        return ab;
    }

    /** Habit data is a comma list of epoch days, the last 70 are kept. */
    public static boolean hasDay(String s, long day) {
        if (s == null || s.length() == 0) return false;
        for (String p : s.split(",")) if (p.equals(String.valueOf(day))) return true;
        return false;
    }

    public static String toggleDay(String s, long day) {
        ArrayList<String> days = new ArrayList<String>();
        if (s != null && s.length() > 0) for (String p : s.split(",")) if (p.length() > 0) days.add(p);
        String d = String.valueOf(day);
        if (days.contains(d)) days.remove(d); else days.add(d);
        while (days.size() > 70) days.remove(0);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < days.size(); i++) { if (i > 0) sb.append(','); sb.append(days.get(i)); }
        return sb.toString();
    }

    public static int streak(String s, long today) {
        int n = 0;
        long d = hasDay(s, today) ? today : today - 1;
        while (hasDay(s, d)) { n++; d--; }
        return n;
    }
}
