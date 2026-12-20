package com.widgethub.app;

/** Data tables for the third widget batch (counters, habits, timers, random pickers). */
public final class GenSpec {
    private GenSpec() {}

    /** label, unit, max, goal, style, mult */
    static final Object[][] COUNTERS = {
        {"WATER", "GLASSES", 16, 8, 0, 1}, {"TEA", "CUPS", 10, 4, 1, 1}, {"VITAMINS", "TABLETS", 6, 2, 2, 1},
        {"READING", "PAGES", 60, 20, 3, 5}, {"SQUATS", "REPS", 40, 10, 4, 5}, {"SIT UPS", "REPS", 40, 6, 5, 5},
        {"LAPS", "LAPS", 40, 10, 0, 1}, {"PULL UPS", "REPS", 30, 10, 2, 1}, {"JUMP ROPE", "JUMPS", 40, 10, 3, 25},
        {"FRUIT", "PORTIONS", 10, 3, 1, 1}, {"VEGGIES", "PORTIONS", 10, 5, 5, 1}, {"STAIRS", "FLOORS", 40, 10, 0, 1},
        {"WALK", "KM", 40, 8, 3, 1}, {"CYCLING", "KM", 60, 10, 4, 5}, {"SWIM", "LENGTHS", 60, 20, 2, 1},
        {"PLANK", "MIN", 30, 5, 1, 1}, {"STRETCH", "MIN", 30, 10, 3, 1}, {"STUDY", "BLOCKS", 16, 6, 0, 1},
        {"EMAILS", "SENT", 40, 10, 5, 1}, {"CALLS", "CALLS", 20, 5, 2, 1}, {"COMMITS", "COMMITS", 30, 5, 3, 1},
        {"PROBLEMS", "SOLVED", 10, 3, 1, 1}, {"WRITING", "WORDS", 60, 10, 0, 50}, {"SNACKS", "SNACKS", 10, 2, 4, 1},
        {"EYE BREAKS", "BREAKS", 16, 6, 1, 1}, {"TIDY UP", "ITEMS", 30, 10, 3, 1}, {"PLANTS", "WATERED", 20, 5, 2, 1},
        {"DOG WALKS", "WALKS", 6, 3, 5, 1}, {"SKETCHES", "SKETCHES", 10, 2, 0, 1}, {"GRATITUDE", "THINGS", 10, 3, 1, 1},
    };

    static final String[] HABITS = {"MEDITATE", "READ", "WALK", "CODE", "WRITE", "COLD SHOWER", "NO PHONE", "EARLY RISE", "CLEAN", "LEARN"};

    static final int[] TIMER_MIN = {5, 10, 15, 20, 25, 30, 45, 60};

    static int idx(String key, String prefix) {
        if (!key.startsWith(prefix) || key.length() != prefix.length() + 2) return -1;
        try { return Integer.parseInt(key.substring(prefix.length())) - 1; } catch (Exception e) { return -1; }
    }
}
