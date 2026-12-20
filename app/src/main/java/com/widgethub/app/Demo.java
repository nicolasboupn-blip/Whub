package com.widgethub.app;

/** Sample state so gallery previews look alive. Not used for real widgets. */
public final class Demo {
    private Demo() {}

    public static int n(String key) {
        switch (key) {
            case "counter": return 7;
            case "tally": return 13;
            case "check": return 3;
            case "water": return 5;
            case "dice": return 5;
            case "coin": return 1;
            case "eight": return 5;
            case "randnum": return 42;
            case "decide": return 2;
            case "mood": return 3;
            case "progress": return 60;
            case "g_rps": return 23;
            case "g_slots": return 1 + 2 * 36 + 2 * 6 + 2;
            case "g_roulette": return 19;
            case "g_card": return 24;
            case "g_lotto": return 48213;
            case "g_dice2": return 46;
            case "g_d20": return 17;
            case "g_highlow": return 9;
            case "g_clicker": return 137;
            case "g_bottle": return 140;
            case "g_fortune": return 4;
            case "g_yesno": return 1;
            case "h_coffee": return 3;
            case "h_steps": return 11;
            case "h_cal": return 14;
            case "h_push": return 7;
            case "h_meditate": return 3;
            case "f_focus": return 9;
            case "f_deep": return 2;
            case "h_sleep": return 15;
            case "h_weight": return 724;
            case "f_top3": return 1;
            case "f_goal": return 7;
            case "c_tip": return 18;
            case "c_split": return 4;
            default: {
                int i = GenSpec.idx(key, "k");
                if (i >= 0 && i < GenSpec.COUNTERS.length) return Math.max(1, (Integer) GenSpec.COUNTERS[i][3] * 3 / 4 + (i % 3));
                if (GenSpec.idx(key, "rn") >= 0) return 4242 + 977 * GenSpec.idx(key, "rn");
                return 0;
            }
        }
    }

    public static String s(String key, long nowMs) {
        long today = Logic.today();
        switch (key) {
            case "habit": case "h_stretch": case "h_nosugar": case "f_study": case "f_week": {
                int[] back = {0, 1, 2, 3, 5, 6, 9, 10};
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < back.length; i++) { if (i > 0) sb.append(','); sb.append(today - back[i]); }
                return sb.toString();
            }
            case "water": case "h_coffee": case "h_steps": case "h_cal": case "h_push": case "h_meditate": case "f_focus": case "f_deep":
                return String.valueOf(today);
            case "score": return "7,4";
            case "g_rps": return "5,3,2";
            case "g_slots": return "85";
            case "g_highlow": return "3,7";
            case "h_fast": return "R" + (nowMs - 9L * 3600000L - 12 * 60000L);
            case "f_pomo": return "R" + (nowMs - 8L * 60000L);
            case "f_stopw": return "R" + (nowMs - 75L * 60000L);
            case "f_timer": return String.valueOf(nowMs + 37L * 60000L);
            case "f_break": return String.valueOf(nowMs - 22L * 60000L);
            default: {
                if (GenSpec.idx(key, "k") >= 0) return String.valueOf(today);
                if (GenSpec.idx(key, "hb") >= 0) {
                    int[] back = {0, 1, 2, 3, 5, 6, 7, 8, 9, 11, 12, 15, 16, 17, 20};
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < back.length; i++) { if (i > 0) sb.append(','); sb.append(today - back[i]); }
                    return sb.toString();
                }
                int t = GenSpec.idx(key, "tm");
                if (t >= 0) return String.valueOf(nowMs + (GenSpec.TIMER_MIN[t] * 60000L * 2L / 3L));
                return "";
            }
        }
    }
}
