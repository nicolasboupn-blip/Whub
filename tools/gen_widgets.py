#!/usr/bin/env python3
"""Generates everything that has to exist once per widget: Reg.java, Providers.kt,
res/xml/w_<key>.xml, res/values/strings.xml and the <receiver> list in AndroidManifest.xml.
Edit TABLE, run `python3 tools/gen_widgets.py` from the repo root, commit the result."""
import os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
APP = os.path.join(ROOT, "app", "src", "main")
PKG = "com.widgethub.app"

# zmode: 6-12 are music modes, 13-15 radio modes (see Zones.kt)
# zmode: 0 tap opens app, 1 left/right halves, 2 eight tiles, 3 four columns, 4 whole widget is one launcher, 5 tap anywhere
# needs bits: 1 text, 2 date, 4 has state (reset button)
# (key, label, cat, cells w, cells h, live, zmode, needs, default text)
TABLE = [
    # TIME
    ("block", "Block Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("stack", "Stack Clock", "TIME", 2, 2, 1, 0, 0, ""),
    ("seg7", "Seven Segment", "TIME", 4, 2, 1, 0, 0, ""),
    ("dotm", "Dot Matrix Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("bin", "Binary Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("word", "Word Clock", "TIME", 3, 3, 1, 0, 0, ""),
    ("flip", "Flip Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("outl", "Outline Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("bars", "Bar Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("cells", "Cell Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("a_min", "Minimal Analog", "TIME", 2, 2, 1, 0, 0, ""),
    ("a_brut", "Brutal Analog", "TIME", 2, 2, 1, 0, 0, ""),
    ("a_mil", "24h Dial", "TIME", 2, 2, 1, 0, 0, ""),
    ("a_skel", "Skeleton Analog", "TIME", 2, 2, 1, 0, 0, ""),
    ("a_dots", "Dot Analog", "TIME", 2, 2, 1, 0, 0, ""),
    ("a_radar", "Radar Clock", "TIME", 2, 2, 1, 0, 0, ""),
    ("a_orbit", "Orbit Clock", "TIME", 2, 2, 1, 0, 0, ""),
    ("a_ticks", "Tick Ring", "TIME", 2, 2, 1, 0, 0, ""),
    ("a_square", "Square Analog", "TIME", 2, 2, 1, 0, 0, ""),
    ("arc", "Day Arc", "TIME", 4, 2, 1, 0, 0, ""),
    ("world", "World Clocks", "TIME", 4, 2, 1, 0, 1, "Europe/Zurich\nAmerica/New_York\nAsia/Tokyo"),
    ("dayprog", "Day Progress", "TIME", 4, 2, 1, 0, 0, ""),
    ("weekprog", "Week Progress", "TIME", 4, 2, 1, 0, 0, ""),
    ("yearprog", "Year Grid", "TIME", 4, 2, 1, 0, 0, ""),
    ("monthprog", "Month Bars", "TIME", 4, 2, 1, 0, 0, ""),
    ("unix", "Unix Time", "TIME", 4, 2, 1, 0, 0, ""),
    ("beats", "Swatch Beats", "TIME", 2, 2, 1, 0, 0, ""),
    ("roman", "Roman Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("morse", "Morse Clock", "TIME", 4, 2, 1, 0, 0, ""),
    ("utc", "Local and UTC", "TIME", 4, 2, 1, 0, 0, ""),
    # DATE
    ("datebig", "Big Date", "DATE", 2, 2, 1, 0, 0, ""),
    ("monthgrid", "Month Grid", "DATE", 4, 4, 1, 0, 0, ""),
    ("weekstrip", "Week Strip", "DATE", 4, 2, 1, 0, 0, ""),
    ("doy", "Day of Year", "DATE", 4, 2, 1, 0, 0, ""),
    ("weeknum", "Week Number", "DATE", 2, 2, 1, 0, 0, ""),
    ("daysleft", "Days Left", "DATE", 2, 2, 1, 0, 0, ""),
    ("moon", "Moon Phase", "DATE", 2, 2, 1, 0, 0, ""),
    ("weekday", "Weekday", "DATE", 4, 2, 1, 0, 0, ""),
    ("countdown", "Countdown", "DATE", 4, 2, 1, 0, 3, "COUNTDOWN"),
    ("since", "Days Since", "DATE", 2, 2, 1, 0, 3, "DAYS SINCE"),
    ("quarter", "Quarter", "DATE", 2, 2, 1, 0, 0, ""),
    ("stamp", "Date Stamp", "DATE", 4, 2, 1, 0, 0, ""),
    # DEVICE
    ("batt_ring", "Battery Ring", "DEVICE", 2, 2, 1, 0, 0, ""),
    ("batt_bar", "Battery Bar", "DEVICE", 4, 1, 1, 0, 0, ""),
    ("batt_big", "Battery Big", "DEVICE", 2, 2, 1, 0, 0, ""),
    ("batt_cells", "Battery Cells", "DEVICE", 2, 2, 1, 0, 0, ""),
    ("storage", "Storage", "DEVICE", 4, 2, 1, 0, 0, ""),
    ("ram", "Memory", "DEVICE", 2, 2, 1, 0, 0, ""),
    ("uptime", "Uptime", "DEVICE", 4, 1, 1, 0, 0, ""),
    ("devinfo", "Device Spec", "DEVICE", 4, 2, 1, 0, 0, ""),
    ("batt_temp", "Battery Health", "DEVICE", 4, 2, 1, 0, 0, ""),
    ("volumes", "Volumes", "DEVICE", 4, 2, 1, 0, 0, ""),
    ("net", "Network", "DEVICE", 2, 2, 1, 0, 0, ""),
    ("charge", "Charge State", "DEVICE", 4, 1, 1, 0, 0, ""),
    ("screen", "Screen Info", "DEVICE", 4, 1, 1, 0, 0, ""),
    ("batt_gauge", "Battery Gauge", "DEVICE", 4, 2, 1, 0, 0, ""),
    # TOOLS
    ("note", "Note", "TOOLS", 4, 2, 0, 0, 1, "WRITE YOUR NOTE\nIN WIDGET SETTINGS"),
    ("sticky", "Sticky Note", "TOOLS", 2, 2, 0, 0, 1, "BUY MILK\nCALL BACK\nSHIP IT"),
    ("check", "Checklist", "TOOLS", 4, 2, 0, 1, 5, "FIRST TASK\nSECOND TASK\nTHIRD TASK"),
    ("counter", "Counter", "TOOLS", 2, 2, 0, 1, 4, ""),
    ("tally", "Tally", "TOOLS", 4, 2, 0, 1, 4, ""),
    ("habit", "Habit Tracker", "TOOLS", 4, 2, 0, 5, 4, ""),
    ("water", "Water Tracker", "TOOLS", 2, 2, 1, 1, 4, ""),
    ("dice", "Dice", "TOOLS", 2, 2, 0, 5, 4, ""),
    ("coin", "Coin Flip", "TOOLS", 2, 2, 0, 5, 4, ""),
    ("eight", "Magic 8", "TOOLS", 2, 2, 0, 5, 4, ""),
    ("randnum", "Random Number", "TOOLS", 2, 2, 0, 5, 4, ""),
    ("decide", "Decider", "TOOLS", 4, 2, 0, 5, 5, "PIZZA\nBURGER\nSUSHI"),
    ("score", "Scoreboard", "TOOLS", 4, 2, 0, 1, 4, ""),
    ("mood", "Mood", "TOOLS", 2, 2, 0, 1, 4, ""),
    ("progress", "Progress Bar", "TOOLS", 4, 2, 0, 1, 5, "PROGRESS"),
    # QUICK
    ("ql_settings", "Settings Grid", "QUICK", 4, 2, 0, 2, 0, ""),
    ("ql_search", "Search Bar", "QUICK", 4, 1, 0, 4, 0, ""),
    ("ql_comm", "Comms Row", "QUICK", 4, 1, 0, 3, 0, ""),
    ("ql_time", "Time Tools", "QUICK", 4, 1, 0, 3, 0, ""),
    ("ql_panels", "Quick Panels", "QUICK", 4, 1, 0, 3, 0, ""),
    ("t_cam", "Camera Tile", "QUICK", 1, 1, 0, 4, 0, ""),
    ("t_wifi", "Wi-Fi Tile", "QUICK", 1, 1, 0, 4, 0, ""),
    ("t_alarm", "Alarm Tile", "QUICK", 1, 1, 0, 4, 0, ""),
    ("t_dial", "Dialer Tile", "QUICK", 1, 1, 0, 4, 0, ""),
    # TEXT
    ("quote", "Daily Quote", "TEXT", 4, 2, 1, 0, 0, ""),
    ("latin", "Latin Phrase", "TEXT", 4, 2, 1, 0, 0, ""),
    ("fact", "Daily Fact", "TEXT", 4, 2, 1, 0, 0, ""),
    ("dayword", "Word of the Day", "TEXT", 2, 2, 1, 0, 0, ""),
    ("term", "Terminal", "TEXT", 4, 2, 1, 0, 0, ""),
    ("greeting", "Greeting", "TEXT", 4, 2, 1, 0, 0, ""),
    ("bigtext", "Big Text", "TEXT", 4, 2, 0, 0, 1, "NO\nEXCUSES"),
    ("hazard", "Hazard Label", "TEXT", 4, 1, 0, 0, 1, "CAUTION"),
    ("stack3", "Text Stack", "TEXT", 4, 2, 0, 0, 1, "BUILD\nSHIP\nREPEAT"),
    # ART
    ("pixels", "Pixel Noise", "ART", 4, 2, 1, 0, 0, ""),
    ("topo", "Topo Lines", "ART", 4, 2, 1, 0, 0, ""),
    ("barcode", "Barcode", "ART", 4, 2, 1, 0, 0, ""),
    ("crosshair", "Crosshair", "ART", 2, 2, 1, 0, 0, ""),
    ("oscillo", "Oscilloscope", "ART", 4, 2, 1, 0, 0, ""),
    ("halftone", "Halftone", "ART", 2, 2, 0, 0, 0, ""),
    ("glitch", "Glitch Clock", "ART", 4, 2, 1, 0, 0, ""),
    ("mondrian", "Mondrian", "ART", 2, 2, 1, 0, 0, ""),
    ("speedo", "Speedometer", "ART", 2, 2, 1, 0, 0, ""),
    ("ping", "Radar Ping", "ART", 2, 2, 1, 0, 0, ""),
    ("eq", "Equalizer", "ART", 4, 2, 1, 0, 0, ""),
]

import sys as _sys
_sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from widgets2 import TABLE2, CATS2
from widgets3 import TABLE3, CATS3
from widgets4 import TABLE4
from widgets5 import TABLE5
from widgets6 import TABLE6
from widgets7 import TABLE7
from widgets8 import TABLE8
TABLE = TABLE + TABLE2 + TABLE3 + TABLE4 + TABLE5 + TABLE6 + TABLE7 + TABLE8
CATS = ["TIME", "DATE", "DEVICE", "TOOLS", "QUICK", "TEXT", "ART"] + CATS2 + CATS3 + ['LIGHTS', 'SCHOOL', 'MUSIC', 'RADIO']


def jstr(s):
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"').replace("\n", "\\n") + '"'


def dims(n):
    return 70 * n - 30


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)


def main():
    keys = [t[0] for t in TABLE]
    assert len(keys) == len(set(keys)), "duplicate key"
    for k in keys:
        assert re.fullmatch(r"[a-z][a-z0-9_]*", k), k

    # Reg.java
    rows = []
    for key, label, cat, cw, ch, live, zmode, needs, deftext in TABLE:
        rows.append("        new W(%s, %s, %s, %d, %d, %d, %d, %d, %s)" % (
            jstr(key), jstr(label), jstr(cat), cw, ch, live, zmode, needs, jstr(deftext)))
    java = """package %s;

import java.util.ArrayList;
import java.util.List;

/** GENERATED by tools/gen_widgets.py, do not edit by hand. */
public final class Reg {
    private Reg() {}

    public static final class W {
        public final String key, label, cat, defText;
        public final int cw, ch, live, zmode, needs;
        public W(String key, String label, String cat, int cw, int ch, int live, int zmode, int needs, String defText) {
            this.key = key; this.label = label; this.cat = cat; this.cw = cw; this.ch = ch;
            this.live = live; this.zmode = zmode; this.needs = needs; this.defText = defText;
        }
        public int defW() { return 70 * cw - 30; }
        public int defH() { return 70 * ch - 30; }
        public String provider() { return "%s.P" + key; }
    }

    public static final String[] CATS = {%s};

    public static final W[] ALL = {
%s
    };

    public static W byKey(String key) {
        for (W w : ALL) if (w.key.equals(key)) return w;
        return null;
    }

    public static W byProvider(String className) {
        int i = className.lastIndexOf('.');
        String n = i >= 0 ? className.substring(i + 1) : className;
        if (n.length() < 2 || n.charAt(0) != 'P') return null;
        return byKey(n.substring(1));
    }

    public static List<W> inCat(String cat) {
        ArrayList<W> out = new ArrayList<W>();
        for (W w : ALL) if (w.cat.equals(cat)) out.add(w);
        return out;
    }
}
""" % (PKG, PKG, ", ".join(jstr(c) for c in CATS), ",\n".join(rows))
    write(os.path.join(APP, "java", *PKG.split("."), "Reg.java"), java)

    # Providers.kt
    kt = "package %s\n\n// GENERATED by tools/gen_widgets.py, do not edit by hand.\n\n" % PKG
    kt += "\n".join("class P%s : BaseProvider()" % k for k in keys) + "\n"
    write(os.path.join(APP, "java", *PKG.split("."), "Providers.kt"), kt)

    # xml per widget
    xml_dir = os.path.join(APP, "res", "xml")
    for f in os.listdir(xml_dir) if os.path.isdir(xml_dir) else []:
        if f.startswith("w_") or f.startswith("widget_"):
            os.remove(os.path.join(xml_dir, f))
    for key, label, cat, cw, ch, live, zmode, needs, deftext in TABLE:
        x = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:configure="%s.ConfigActivity"
    android:description="@string/d_%s"
    android:initialLayout="@layout/widget_card"
    android:minWidth="%ddp"
    android:minHeight="%ddp"
    android:minResizeWidth="40dp"
    android:minResizeHeight="40dp"
    android:resizeMode="horizontal|vertical"
    android:targetCellWidth="%d"
    android:targetCellHeight="%d"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen"
    android:widgetFeatures="reconfigurable" />
""" % (PKG, key, dims(cw), dims(ch), cw, ch)
        write(os.path.join(xml_dir, "w_%s.xml" % key), x)

    # strings.xml
    s = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>", '    <string name="app_name">Widget Hub</string>']
    for key, label, cat, cw, ch, live, zmode, needs, deftext in TABLE:
        s.append('    <string name="l_%s">%s</string>' % (key, label.replace("&", "and")))
        s.append('    <string name="d_%s">%s  %dx%d</string>' % (key, cat.title(), cw, ch))
    s.append("</resources>")
    write(os.path.join(APP, "res", "values", "strings.xml"), "\n".join(s) + "\n")

    # manifest
    recv = []
    for key, *_ in TABLE:
        recv.append("""        <receiver
            android:name=".P%s"
            android:exported="true"
            android:label="@string/l_%s">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/w_%s" />
        </receiver>""" % (key, key, key))
    manifest = """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <queries>
        <intent>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent>
    </queries>

    <application
        android:allowBackup="true"
        android:usesCleartextTraffic="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:theme="@style/AppTheme">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- Opens when a widget is added, and when you tap a widget in "Your widgets" -->
        <activity
            android:name=".ConfigActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_CONFIGURE" />
            </intent-filter>
        </activity>

        <!-- Reads the active media session for the music widgets (user must grant notification access) -->
        <service
            android:name=".MediaListener"
            android:exported="true"
            android:label="Widget Hub music"
            android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE">
            <intent-filter>
                <action android:name="android.service.notification.NotificationListenerService" />
            </intent-filter>
        </service>

        <!-- UVB-76 stream player (foreground service) -->
        <service
            android:name=".RadioService"
            android:exported="false"
            android:foregroundServiceType="mediaPlayback" />

        <!-- Handles widget taps (counters, dice, ...) and the minute tick for live widgets -->
        <receiver
            android:name=".ZoneReceiver"
            android:exported="false" />

        <!-- GENERATED widget receivers, see tools/gen_widgets.py -->
%s
    </application>
</manifest>
""" % "\n".join(recv)
    write(os.path.join(APP, "AndroidManifest.xml"), manifest)
    print("generated", len(TABLE), "widgets")


if __name__ == "__main__":
    main()
