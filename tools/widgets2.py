"""Second batch: 50 interactive + 100 display widgets. Imported by gen_widgets.py.
Row: (key, label, cat, cw, ch, live, zmode, needs, default text)"""

CATS2 = ["GAMES", "HEALTH", "FOCUS", "WORLD", "CALC", "CYCLES", "FACTS", "METERS", "SIGNS", "GAUGES"]

T = []
def add(cat, rows):
    for r in rows:
        T.append((r[0], r[1], cat, r[2], r[3], r[4], r[5], r[6], r[7] if len(r) > 7 else ""))

# key, label, cw, ch, live, zmode, needs[, text]
add("GAMES", [
    ("g_rps", "Rock Paper Scissors", 4, 2, 0, 5, 4),
    ("g_slots", "Slot Machine", 4, 2, 0, 5, 4),
    ("g_roulette", "Roulette", 2, 2, 0, 5, 4),
    ("g_card", "Card Draw", 2, 2, 0, 5, 4),
    ("g_lotto", "Lotto Picker", 4, 2, 0, 5, 4),
    ("g_dice2", "Two Dice", 4, 2, 0, 5, 4),
    ("g_d20", "D20", 2, 2, 0, 5, 4),
    ("g_highlow", "Higher Lower", 4, 2, 0, 1, 4),
    ("g_clicker", "Clicker", 2, 2, 0, 5, 4),
    ("g_bottle", "Spin the Bottle", 2, 2, 0, 5, 4),
    ("g_fortune", "Fortune Cookie", 4, 2, 0, 5, 4),
    ("g_yesno", "Yes or No", 2, 2, 0, 5, 4),
])
add("HEALTH", [
    ("h_coffee", "Coffee Counter", 2, 2, 0, 1, 4),
    ("h_steps", "Step Log", 2, 2, 0, 1, 4),
    ("h_cal", "Calorie Log", 4, 2, 0, 1, 4),
    ("h_push", "Push Ups", 4, 2, 0, 1, 4),
    ("h_meditate", "Meditation", 2, 2, 0, 1, 4),
    ("h_sleep", "Sleep Hours", 4, 2, 0, 1, 4),
    ("h_weight", "Weight", 2, 2, 0, 1, 4),
    ("h_stretch", "Stretch Streak", 4, 2, 0, 5, 4),
    ("h_nosugar", "No Sugar Streak", 4, 2, 0, 5, 4),
    ("h_fast", "Fasting Timer", 2, 2, 1, 5, 4),
])
add("FOCUS", [
    ("f_pomo", "Pomodoro", 2, 2, 1, 5, 4),
    ("f_stopw", "Stopwatch", 4, 2, 1, 5, 4),
    ("f_timer", "Add-Time Timer", 4, 2, 1, 1, 4),
    ("f_focus", "Focus Minutes", 4, 2, 0, 1, 4),
    ("f_deep", "Deep Work Sessions", 4, 2, 0, 1, 4),
    ("f_study", "Study Streak", 4, 2, 0, 5, 4),
    ("f_break", "Eye Break", 4, 2, 1, 5, 4),
    ("f_top3", "Top 3 Tasks", 4, 2, 0, 1, 5, "Ship the update\nReply to mail\nGo for a walk"),
    ("f_goal", "Goal Counter", 4, 2, 0, 1, 5, "Read pages\n20"),
    ("f_week", "Week Habit", 4, 2, 0, 5, 4),
])
add("WORLD", [
    ("w_tzlist", "World Times", 4, 2, 1, 0, 1, "Europe/Zurich\nAmerica/New_York\nAsia/Tokyo\nAustralia/Sydney"),
    ("w_tzbig", "Big Zone Time", 4, 2, 1, 0, 1, "Asia/Tokyo"),
    ("w_tzdiff", "Time Difference", 2, 2, 1, 0, 1, "America/New_York"),
    ("w_tzdual", "Dual Analog", 4, 2, 1, 0, 1, "Europe/Zurich\nAsia/Tokyo"),
    ("w_markets", "Market Hours", 4, 2, 1, 0, 0),
    ("w_weekend", "Weekend Countdown", 2, 2, 0, 0, 0),
    ("w_daynight", "Day or Night", 4, 2, 1, 0, 0),
    ("w_sunbar", "24h Sun Bar", 4, 1, 1, 0, 0),
])
add("CALC", [
    ("c_tip", "Tip Calculator", 4, 2, 0, 1, 5, "48.50"),
    ("c_split", "Bill Splitter", 4, 2, 0, 1, 5, "120"),
    ("c_c2f", "Celsius Fahrenheit", 2, 2, 0, 0, 1, "21"),
    ("c_kmmi", "Km Miles", 2, 2, 0, 0, 1, "10"),
    ("c_kglb", "Kg Pounds", 2, 2, 0, 0, 1, "70"),
    ("c_bin", "Number Bases", 4, 2, 0, 0, 1, "42"),
    ("c_pct", "Percent Of", 4, 2, 0, 0, 1, "25 200"),
    ("c_rate", "Hourly Rate", 4, 2, 0, 0, 1, "45"),
    ("c_roman", "Roman Numerals", 4, 2, 0, 0, 1, "2026"),
    ("c_age", "Age Counter", 2, 2, 0, 0, 2),
])
add("CYCLES", [
    ("cy01", "Season", 4, 2, 0, 0, 0), ("cy02", "Zodiac", 4, 2, 0, 0, 0), ("cy03", "Chinese Zodiac", 4, 2, 0, 0, 0),
    ("cy04", "Moon", 2, 2, 0, 0, 0), ("cy05", "Moon Info", 4, 2, 0, 0, 0), ("cy06", "Daylight Hours", 4, 2, 0, 0, 0),
    ("cy07", "Next Solstice", 4, 2, 0, 0, 0), ("cy08", "Year Dots", 4, 2, 0, 0, 0), ("cy09", "Decade", 4, 2, 0, 0, 0),
    ("cy10", "Century", 4, 2, 0, 0, 0), ("cy11", "Leap Year", 4, 2, 0, 0, 0), ("cy12", "Christmas", 4, 2, 0, 0, 0),
    ("cy13", "New Year", 4, 2, 1, 0, 0), ("cy14", "Birthday", 4, 2, 0, 0, 2), ("cy15", "Weekday Wheel", 2, 2, 0, 0, 0),
    ("cy16", "Month Wheel", 2, 2, 0, 0, 0), ("cy17", "Weeks Left", 4, 2, 0, 0, 0), ("cy18", "Payday", 4, 2, 0, 0, 0),
    ("cy19", "Sun Curve", 4, 2, 1, 0, 0), ("cy20", "Planet Day", 4, 2, 0, 0, 0),
])
add("FACTS", [
    ("fa01", "Element", 4, 2, 0, 0, 0), ("fa02", "Color", 4, 2, 0, 0, 0), ("fa03", "Planet", 4, 2, 0, 0, 0),
    ("fa04", "Animal", 4, 2, 0, 0, 0), ("fa05", "Country", 4, 2, 0, 0, 0), ("fa06", "Hello", 4, 2, 0, 0, 0),
    ("fa07", "NATO Letter", 4, 2, 0, 0, 0), ("fa08", "Greek Letter", 4, 2, 0, 0, 0), ("fa09", "Math Constant", 4, 2, 0, 0, 0),
    ("fa10", "Proverb", 4, 2, 0, 0, 0), ("fa11", "Mountain", 4, 2, 0, 0, 0), ("fa12", "River", 4, 2, 0, 0, 0),
    ("fa13", "Dinosaur", 4, 2, 0, 0, 0), ("fa14", "Invention", 4, 2, 0, 0, 0), ("fa15", "Swiss German", 4, 2, 0, 0, 0),
    ("fa16", "Croatian", 4, 2, 0, 0, 0), ("fa17", "Russian", 4, 2, 0, 0, 0), ("fa18", "Day Number", 4, 2, 0, 0, 0),
    ("fa19", "Date in Words", 4, 2, 0, 0, 0), ("fa20", "Roman Date", 4, 2, 0, 0, 0),
])
add("METERS", [
    ("me01", "Battery Thermometer", 2, 2, 1, 0, 0), ("me02", "Battery Dots", 4, 2, 1, 0, 0), ("me03", "Battery Tank", 2, 2, 1, 0, 0),
    ("me04", "Battery Ticks", 2, 2, 1, 0, 0), ("me05", "Battery Outline", 4, 2, 1, 0, 0), ("me06", "Battery and Temp", 4, 2, 1, 0, 0),
    ("me07", "Battery ASCII", 4, 1, 1, 0, 0), ("me08", "Storage Pie", 4, 2, 1, 0, 0), ("me09", "Storage Blocks", 4, 2, 1, 0, 0),
    ("me10", "Storage and RAM", 4, 2, 1, 0, 0), ("me11", "RAM Donut", 4, 2, 1, 0, 0), ("me12", "RAM Dots", 4, 2, 1, 0, 0),
    ("me13", "Volume Sliders", 4, 2, 1, 0, 0), ("me14", "Volume Dial", 2, 2, 1, 0, 0), ("me15", "Uptime Ring", 4, 2, 1, 0, 0),
    ("me16", "Uptime Dots", 4, 2, 1, 0, 0), ("me17", "Network Pill", 4, 1, 1, 0, 0), ("me18", "Device Card", 4, 2, 0, 0, 0),
    ("me19", "Screen Size", 4, 2, 0, 0, 0), ("me20", "System Board", 4, 2, 1, 0, 0),
])
add("SIGNS", [
    ("sg01", "Neon Sign", 4, 2, 0, 0, 1, "OPEN"), ("sg02", "Marquee", 4, 2, 0, 0, 1, "NOW PLAYING"),
    ("sg03", "Name Badge", 4, 2, 0, 0, 1, "YOUR NAME"), ("sg04", "Ticket", 4, 2, 0, 0, 1, "FRONT ROW"),
    ("sg05", "Street Sign", 4, 2, 0, 0, 1, "MAIN ST"), ("sg06", "Stamp", 4, 2, 0, 0, 1, "APPROVED"),
    ("sg07", "Label Tape", 4, 2, 0, 0, 1, "DESK"), ("sg08", "Warning Tape", 4, 2, 0, 0, 1, "CAUTION"),
    ("sg09", "Receipt", 4, 2, 0, 0, 1, "COFFEE\nCROISSANT\nTAXI"), ("sg10", "Ribbon", 4, 2, 0, 0, 1, "WELCOME"),
    ("sg11", "Big Initial", 4, 2, 0, 0, 1, "Always be shipping"), ("sg12", "Stacked Words", 4, 2, 0, 0, 1, "KEEP\nMOVING\nFORWARD"),
    ("sg13", "Ransom Note", 4, 2, 0, 0, 1, "RANSOM"), ("sg14", "Highlighter", 4, 2, 0, 0, 1, "Focus"),
    ("sg15", "Quote Card", 4, 2, 0, 0, 1, "Make it work, then make it good."), ("sg16", "Postcard", 4, 2, 0, 0, 1, "Wish you were here. Greetings from the couch."),
    ("sg17", "Prompt", 4, 2, 0, 0, 1, "hello world"), ("sg18", "Subtitle", 4, 2, 0, 0, 1, "We will be right back."),
    ("sg19", "Boarding Pass", 4, 2, 0, 0, 1, "ZURICH\nTOKYO"), ("sg20", "Round Badge", 2, 2, 0, 0, 1, "BEST DAY"),
])
add("GAUGES", [
    ("ga01", "Year Waffle", 4, 2, 0, 0, 0), ("ga02", "Week Stairs", 4, 2, 0, 0, 0), ("ga03", "Month Thermometer", 4, 2, 0, 0, 0),
    ("ga04", "Day Pie", 4, 2, 1, 0, 0), ("ga05", "Year Battery", 4, 2, 0, 0, 0), ("ga06", "Bullet Bars", 4, 2, 1, 0, 0),
    ("ga07", "Year Candle", 4, 2, 0, 0, 0), ("ga08", "Month Glass", 4, 2, 0, 0, 0), ("ga09", "Year Climb", 4, 2, 0, 0, 0),
    ("ga10", "Year Road", 4, 2, 0, 0, 0), ("ga11", "Day Speedo", 2, 2, 1, 0, 0), ("ga12", "Time Rings", 4, 2, 1, 0, 0),
    ("ga13", "Hour Bars", 4, 2, 1, 0, 0), ("ga14", "Daylight Sparkline", 4, 2, 0, 0, 0), ("ga15", "Month Bars", 4, 2, 0, 0, 0),
    ("ga16", "Life Grid", 4, 2, 0, 0, 2), ("ga17", "Year Ruler", 4, 2, 0, 0, 0), ("ga18", "Days Left Squares", 4, 2, 0, 0, 2),
    ("ga19", "Day Split Donut", 4, 2, 1, 0, 0), ("ga20", "Workday Bar", 4, 2, 1, 0, 0),
])
TABLE2 = T
