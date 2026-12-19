package com.widgethub.app;

/** Tiny time string helper for faces outside FTime. */
final class TimeHelp {
    private TimeHelp() {}

    static String hm(Cfg k) { return FTime.hh(k) + ":" + FTime.mm(k); }
}
