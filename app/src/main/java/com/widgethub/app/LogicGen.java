package com.widgethub.app;

import java.util.Random;

/** Tap logic for the third batch: counters k01.., habits hb01.., randoms rn01.., timers tm01.. */
public final class LogicGen {
    private LogicGen() {}

    public static boolean apply(String key, int code, Logic.St st, String text) {
        int i = GenSpec.idx(key, "k");
        if (i >= 0 && i < GenSpec.COUNTERS.length) {
            int max = (Integer) GenSpec.COUNTERS[i][2];
            String t = String.valueOf(Logic.today());
            int v = t.equals(st.s) ? st.n : 0;
            v += code == 1 ? 1 : -1;
            st.n = Math.max(0, Math.min(max, v));
            st.s = t;
            return true;
        }
        i = GenSpec.idx(key, "hb");
        if (i >= 0 && i < GenSpec.HABITS.length) {
            st.s = Logic.toggleDay(st.s, Logic.today());
            return true;
        }
        i = GenSpec.idx(key, "rn");
        if (i >= 0 && i < 12) {
            st.n = 1 + new Random().nextInt(1 << 29);
            return true;
        }
        i = GenSpec.idx(key, "tm");
        if (i >= 0 && i < GenSpec.TIMER_MIN.length) {
            long now = System.currentTimeMillis();
            boolean running = false;
            try { running = st.s.length() > 0 && Long.parseLong(st.s) > now; } catch (Exception e) { running = false; }
            st.s = running ? "" : String.valueOf(now + GenSpec.TIMER_MIN[i] * 60000L);
            return true;
        }
        return false;
    }
}
