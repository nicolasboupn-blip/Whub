package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Calendar;

/** Knowledge cards kn01..kn30: one entry per day from a short list. Read only. ASCII only. */
final class FGenK {
    private FGenK() {}

    // Each list: title of the list, then "Heading|Body" entries.
    static final String[][] L = {
        {"WORD OF THE DAY", "Ephemeral|Lasting a very short time", "Ubiquitous|Found everywhere at once", "Lucid|Clear and easy to understand", "Taciturn|Saying very little", "Serendipity|A happy accident", "Resilient|Quick to recover", "Pragmatic|Practical, not theoretical", "Candid|Open and honest", "Meticulous|Extremely careful", "Eloquent|Fluent and persuasive"},
        {"CONSTELLATION", "Orion|The hunter, with a belt of three stars", "Ursa Major|The Great Bear, home of the Big Dipper", "Cassiopeia|A W shape in the northern sky", "Lyra|Small, holds the star Vega", "Cygnus|The swan, also the Northern Cross", "Scorpius|Marked by red giant Antares", "Draco|The dragon winding round the pole", "Leo|The lion, with a backward question mark", "Pegasus|The great square of autumn", "Crux|The Southern Cross, smallest of all"},
        {"GREEK GOD", "Zeus|King of the gods, sky and thunder", "Athena|Wisdom and strategy", "Apollo|Sun, music and prophecy", "Hermes|Messenger of the gods", "Poseidon|Ruler of the seas", "Artemis|The hunt and the moon", "Hephaestus|Smith of the gods", "Demeter|Harvest and grain", "Ares|War and courage", "Hades|Lord of the underworld"},
        {"BIRTHSTONE", "January|Garnet", "February|Amethyst", "March|Aquamarine", "April|Diamond", "May|Emerald", "June|Pearl", "July|Ruby", "August|Peridot", "September|Sapphire", "October|Opal"},
        {"TREE", "Oak|Slow growing, can live 1000 years", "Birch|White bark that peels in strips", "Beech|Smooth grey bark, nuts for birds", "Maple|Famous for autumn color and syrup", "Linden|Flowers make a calming tea", "Spruce|Sharp needles, a classic Christmas tree", "Larch|A conifer that loses its needles", "Ash|Compound leaves, strong wood", "Willow|Loves water, flexible branches", "Pine|Long needles in bundles"},
        {"PROGRAMMING TERM", "Idempotent|Doing it twice equals doing it once", "Race condition|Outcome depends on timing", "Closure|A function that remembers its scope", "Recursion|A function that calls itself", "Mutex|Lets only one thread in at a time", "Cache|Fast copy of slow data", "Latency|Delay before a response", "Refactor|Improve code without changing behavior", "Regex|A pattern language for text", "Hash|Fixed size fingerprint of data"},
        {"GIT COMMAND", "git stash|Shelve changes for later", "git rebase|Replay commits on a new base", "git bisect|Binary search for a bad commit", "git reflog|History of where HEAD has been", "git cherry-pick|Copy one commit elsewhere", "git blame|Who changed each line", "git diff --staged|Review what will be committed", "git restore|Undo changes in a file", "git switch -c|Create and switch branch", "git log --oneline|Short history"},
        {"SHELL COMMAND", "grep -r|Search text in files", "find . -name|Find files by name", "tar -xzf|Extract a tar.gz", "chmod +x|Make a file executable", "tail -f|Follow a log live", "xargs|Turn lines into arguments", "df -h|Disk space, readable", "ps aux|All running processes", "ssh -L|Forward a local port", "curl -I|Fetch headers only"},
        {"SHORTCUT", "Ctrl + Shift + T|Reopen closed tab", "Ctrl + L|Focus the address bar", "Win + V|Clipboard history", "Alt + Tab|Switch windows", "Ctrl + Backspace|Delete a whole word", "Win + Shift + S|Screenshot a region", "Ctrl + D|Bookmark this page", "F2|Rename a file", "Ctrl + Z|Undo", "Win + D|Show the desktop"},
        {"HTTP STATUS", "200|OK", "201|Created", "204|No content", "301|Moved permanently", "304|Not modified", "400|Bad request", "401|Unauthorized", "403|Forbidden", "404|Not found", "418|I am a teapot", "429|Too many requests", "500|Server error", "503|Service unavailable"},
        {"SI PREFIX", "kilo|10^3, one thousand", "mega|10^6, one million", "giga|10^9, one billion", "tera|10^12, one trillion", "milli|10^-3, one thousandth", "micro|10^-6, one millionth", "nano|10^-9, one billionth", "pico|10^-12", "centi|10^-2, one hundredth", "peta|10^15"},
        {"SCIENTIST", "Marie Curie|Radioactivity, two Nobel prizes", "Isaac Newton|Gravity and the laws of motion", "Ada Lovelace|Wrote the first algorithm", "Alan Turing|Founded computer science", "Albert Einstein|Relativity", "Rosalind Franklin|DNA structure imaging", "Galileo Galilei|Telescope astronomy", "Nikola Tesla|Alternating current", "Charles Darwin|Natural selection", "Katherine Johnson|Orbital math for NASA"},
        {"MORSE CODE", "A|.-", "B|-...", "C|-.-.", "E|.", "K|-.-", "O|---", "R|.-.", "S|...", "T|-", "Z|--.."},
        {"MUSIC CHORD", "C major|C E G", "A minor|A C E", "G major|G B D", "D major|D F# A", "E minor|E G B", "F major|F A C", "B diminished|B D F", "E major|E G# B", "D minor|D F A", "A major|A C# E"},
        {"CHESS OPENING", "Italian Game|1.e4 e5 2.Nf3 Nc6 3.Bc4", "Sicilian|1.e4 c5", "French|1.e4 e6", "Queens Gambit|1.d4 d5 2.c4", "Kings Indian|Hypermodern with ...g6", "Ruy Lopez|1.e4 e5 2.Nf3 Nc6 3.Bb5", "Caro Kann|1.e4 c6", "English|1.c4", "London System|d4 Bf4 setup", "Scandinavian|1.e4 d5"},
        {"LOGICAL FALLACY", "Straw man|Attacking a distorted version", "Ad hominem|Attacking the person", "Slippery slope|One step means disaster", "False dilemma|Only two options shown", "Appeal to authority|Because an expert said so", "Circular reasoning|The proof assumes the claim", "Cherry picking|Only the helpful data", "Bandwagon|Everyone does it", "Red herring|A distracting side issue", "Post hoc|After this, so because of this"},
        {"CLOUD TYPE", "Cumulus|Puffy fair weather clouds", "Stratus|A flat grey blanket", "Cirrus|Thin, wispy and high", "Cumulonimbus|The towering storm cloud", "Altocumulus|Patches in the mid sky", "Nimbostratus|Steady rain clouds", "Stratocumulus|Low lumpy layer", "Lenticular|Lens shape near mountains", "Cirrostratus|Milky veil, makes halos", "Mammatus|Pouches under storm clouds"},
        {"MINERAL", "Quartz|Hardness 7, in most sand", "Talc|Hardness 1, the softest", "Diamond|Hardness 10, pure carbon", "Gypsum|Hardness 2, scratch with a nail", "Calcite|Fizzes in weak acid", "Fluorite|Glows under UV light", "Pyrite|Fools gold", "Topaz|Hardness 8", "Feldspar|The most common group", "Mica|Peels into thin sheets"},
        {"BEAUFORT SCALE", "0|Calm, smoke rises straight", "2|Light breeze, leaves rustle", "4|Moderate, dust and paper lift", "5|Fresh, small trees sway", "6|Strong, umbrellas struggle", "7|Near gale, trees in motion", "8|Gale, twigs break off", "9|Strong gale, slight damage", "10|Storm, trees uprooted", "12|Hurricane force"},
        {"CURRENCY", "CHF|Swiss franc", "EUR|Euro", "JPY|Japanese yen", "GBP|Pound sterling", "NOK|Norwegian krone", "AUD|Australian dollar", "CAD|Canadian dollar", "SEK|Swedish krona", "PLN|Polish zloty", "HRK|Old Croatian kuna, now euro"},
        {"FORMULA", "Circle area|pi x r squared", "Pythagoras|a2 + b2 = c2", "Quadratic|x = (-b +- sqrt(b2-4ac)) / 2a", "Speed|distance / time", "Density|mass / volume", "Ohms law|V = I x R", "Kinetic energy|1/2 m v2", "Sphere volume|4/3 pi r3", "Slope|rise / run", "Compound interest|P (1 + r)^n"},
        {"PORT NUMBER", "22|SSH", "25|SMTP mail", "53|DNS", "80|HTTP", "443|HTTPS", "3306|MySQL", "5432|PostgreSQL", "6379|Redis", "8080|Alternate HTTP", "27017|MongoDB"},
        {"ASCII", "A|65", "a|97", "0|48", "space|32", "newline|10", "Z|90", "z|122", "~|126", "@|64", "tab|9"},
        {"COFFEE DRINK", "Espresso|Short and strong", "Cortado|Espresso cut with warm milk", "Flat white|Microfoam over a double shot", "Lungo|Longer pull of espresso", "Cappuccino|Thirds of shot, milk and foam", "Ristretto|Even shorter than espresso", "Americano|Espresso with hot water", "Macchiato|Espresso stained with foam", "Latte|Lots of milk, little foam", "Affogato|Espresso over ice cream"},
        {"PASTA", "Penne|Tubes cut on the diagonal", "Orecchiette|Little ears from Puglia", "Tagliatelle|Long ribbons, great with ragu", "Rigatoni|Wide ridged tubes", "Farfalle|Butterfly shaped", "Fusilli|Corkscrew spirals", "Pappardelle|Wide flat ribbons", "Conchiglie|Shells that hold sauce", "Bucatini|Thick with a hole", "Gnocchi|Potato dumplings"},
        {"SWISS CHEESE", "Gruyere|Hard, nutty, melts for fondue", "Emmentaler|Mild, famous for its holes", "Appenzeller|Washed in herbal brine", "Raclette|Made to be melted", "Tete de Moine|Shaved into rosettes", "Sbrinz|Very hard, aged three years", "Vacherin Mont-d'Or|Soft, spooned from its box", "Tilsiter|Semi hard, sharp tang", "Sapsago|Green, flavored with clover", "Tomme|Soft rustic round"},
        {"SWISS CANTON", "Zurich|Largest city, banking hub", "Bern|The federal city", "Uri|Home of the Gotthard", "Ticino|Italian speaking, palm trees", "Valais|Matterhorn and vineyards", "Graubunden|Three languages, many valleys", "Geneva|French, international hub", "Basel-Stadt|Smallest canton by area", "Appenzell Innerrhoden|Smallest by population", "Jura|Youngest canton, born in 1979"},
        {"SWISS MOUNTAIN", "Dufourspitze|4634 m, highest in Switzerland", "Matterhorn|4478 m, iconic pyramid", "Eiger|3967 m, famous north face", "Jungfrau|4158 m, Jungfraujoch below", "Monch|4107 m, between Eiger and Jungfrau", "Piz Bernina|4048 m, highest in the eastern Alps", "Titlis|3238 m, rotating cable car", "Pilatus|2128 m, above Lucerne", "Saentis|2502 m, Appenzell Alps", "Uetliberg|869 m, Zurich's local hill"},
        {"SPICE", "Cumin|Warm and earthy", "Paprika|Sweet to smoky peppers", "Cardamom|Floral, used in coffee and baking", "Turmeric|Gold color, mild bitterness", "Saffron|The costliest spice by weight", "Cinnamon|Sweet bark from Ceylon", "Coriander|Seed is citrusy, leaf is fresh", "Nutmeg|Grate fresh, a little goes far", "Clove|Intense, numbing", "Sumac|Tart red powder"},
        {"HISTORY", "1291|Swiss Confederation's founding legend", "1440|Gutenberg's printing press", "1492|Columbus reaches the Americas", "1648|Switzerland recognized independent", "1789|French Revolution begins", "1848|Modern Swiss federal state", "1903|The Wright brothers fly", "1969|First footsteps on the Moon", "1989|The Berlin Wall falls", "2007|The first iPhone"},
        {"PLANET FACT", "Mercury|A day lasts 176 Earth days", "Venus|Hotter than Mercury", "Earth|The only known life", "Mars|Home of Olympus Mons", "Jupiter|The Great Red Spot storm", "Saturn|Would float in water", "Uranus|Rotates on its side", "Neptune|Winds over 2000 km/h", "Moon|Moves 3.8 cm away each year", "Sun|99.8 percent of system mass"},
    };

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "kn");
        if (i < 0 || i >= L.length) return false;
        String[] l = L[i];
        int n = l.length - 1;
        int doy = k.now.get(Calendar.DAY_OF_YEAR) + k.now.get(Calendar.YEAR) * 3 + i * 5;
        int e = ((doy % n) + n) % n;
        String[] it = l[1 + e].split("\\|", 2);
        String head = it[0], body = it.length > 1 ? it[1] : "";
        int style = i % 3;
        float gap = k.dp(6f);
        if (style == 0) {
            Gfx.fit(c, head, "WWWWWWWWWWWW", 0, 0, w, h * 0.42f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.wrap(c, body, 0, h * 0.46f, w, h * 0.88f, k.acc, k.tf, Paint.Align.LEFT, h * 0.26f);
            Gfx.lab(c, k, l[0], 0, h, Paint.Align.LEFT);
        } else if (style == 1) {
            c.drawRect(0, 0, k.dp(4f), h * 0.86f, Gfx.fill(k.acc));
            Gfx.fit(c, head, "WWWWWWWWWWWW", k.dp(14f), 0, w, h * 0.36f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.wrap(c, body, k.dp(14f), h * 0.42f, w, h * 0.86f, Gfx.mix(k.fg, k.dim, 0.3f), k.tf, Paint.Align.LEFT, h * 0.24f);
            Gfx.lab(c, k, l[0], k.dp(14f), h, Paint.Align.LEFT);
            Gfx.txt(c, (e + 1) + "/" + n, w, h, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.RIGHT, k.mono);
        } else {
            Gfx.txt(c, l[0], 0, h * 0.11f, Math.min(h * 0.12f, k.dp(10f)), k.acc, Paint.Align.LEFT, k.mono);
            c.drawRect(0, h * 0.16f, w, h * 0.16f + k.dp(1.5f), Gfx.fill(Gfx.alpha(k.dim, 120)));
            Gfx.fit(c, head, "WWWWWWWWWWWW", 0, h * 0.2f, w, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.wrap(c, body, 0, h * 0.6f, w, h, k.dim, k.tf, Paint.Align.LEFT, h * 0.24f);
        }
        return true;
    }
}
