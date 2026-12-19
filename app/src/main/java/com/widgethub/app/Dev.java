package com.widgethub.app;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;

/** Reads simple device stats. Every call is safe: it returns zeros if something is unavailable. */
final class Dev {
    private Dev() {}

    /** {percent, plugged (0 none, 1 AC, 2 USB, 4 wireless), charging (0/1), tempTenthsC, millivolt} */
    static int[] battery(Context ctx) {
        int[] r = new int[5];
        try {
            Intent i = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (i == null) return r;
            int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
            int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            r[0] = scale > 0 ? level * 100 / scale : level;
            r[1] = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
            int st = i.getIntExtra(BatteryManager.EXTRA_STATUS, 0);
            r[2] = (st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL) ? 1 : 0;
            r[3] = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            r[4] = i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0);
        } catch (Exception e) {
            // keep zeros
        }
        return r;
    }

    /** {usedBytes, totalBytes} of internal storage. */
    static long[] storage() {
        try {
            StatFs s = new StatFs(Environment.getDataDirectory().getPath());
            long total = s.getTotalBytes();
            long free = s.getAvailableBytes();
            return new long[] {total - free, total};
        } catch (Exception e) {
            return new long[] {0, 1};
        }
    }

    /** {usedBytes, totalBytes} of RAM. */
    static long[] ram(Context ctx) {
        try {
            ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            return new long[] {mi.totalMem - mi.availMem, mi.totalMem};
        } catch (Exception e) {
            return new long[] {0, 1};
        }
    }

    static long uptimeMs() { return SystemClock.elapsedRealtime(); }

    /** Volume as 0..1 for media, ring, alarm, call. */
    static float[] volumes(Context ctx) {
        float[] v = new float[4];
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            int[] st = {AudioManager.STREAM_MUSIC, AudioManager.STREAM_RING, AudioManager.STREAM_ALARM, AudioManager.STREAM_VOICE_CALL};
            for (int i = 0; i < 4; i++) {
                int max = am.getStreamMaxVolume(st[i]);
                v[i] = max > 0 ? (float) am.getStreamVolume(st[i]) / max : 0f;
            }
        } catch (Exception e) {
            // keep zeros
        }
        return v;
    }

    /** "WIFI", "MOBILE", "ETHERNET", "VPN", or "OFFLINE". */
    static String net(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network n = cm.getActiveNetwork();
            if (n == null) return "OFFLINE";
            NetworkCapabilities nc = cm.getNetworkCapabilities(n);
            if (nc == null) return "OFFLINE";
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return "VPN";
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return "WIFI";
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return "MOBILE";
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return "ETHERNET";
            return "ONLINE";
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    static String gb(long bytes) {
        double g = bytes / 1073741824.0;
        if (g >= 100) return String.valueOf(Math.round(g));
        return String.valueOf(Math.round(g * 10.0) / 10.0);
    }
}
