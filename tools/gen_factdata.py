#!/usr/bin/env python3
"""Generates FactData.java (all non-ASCII escaped so any encoding works)."""
import os
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "app/src/main/java/com/widgethub/app/FactData.java")

def esc(s):
    return "".join(c if ord(c) < 128 and c not in '"\\' else ("\\\"" if c == '"' else ("\\\\" if c == "\\" else "\\u%04x" % ord(c))) for c in s)

def arr(name, rows):
    if rows and isinstance(rows[0], (list, tuple)):
        body = ",\n        ".join("{" + ", ".join('"%s"' % esc(x) for x in r) + "}" for r in rows)
        return "    static final String[][] %s = {\n        %s\n    };\n" % (name, body)
    body = ",\n        ".join('"%s"' % esc(x) for x in rows)
    return "    static final String[] %s = {\n        %s\n    };\n" % (name, body)

D = {}
D["ELEMENTS"] = [("H","Hydrogen","1","1.008"),("He","Helium","2","4.003"),("Li","Lithium","3","6.94"),("Be","Beryllium","4","9.012"),
 ("B","Boron","5","10.81"),("C","Carbon","6","12.011"),("N","Nitrogen","7","14.007"),("O","Oxygen","8","15.999"),("F","Fluorine","9","18.998"),
 ("Ne","Neon","10","20.180"),("Na","Sodium","11","22.990"),("Mg","Magnesium","12","24.305"),("Al","Aluminium","13","26.982"),("Si","Silicon","14","28.085"),
 ("P","Phosphorus","15","30.974"),("S","Sulfur","16","32.06"),("Cl","Chlorine","17","35.45"),("Ar","Argon","18","39.948"),("K","Potassium","19","39.098"),
 ("Ca","Calcium","20","40.078"),("Fe","Iron","26","55.845"),("Cu","Copper","29","63.546"),("Zn","Zinc","30","65.38"),("Ag","Silver","47","107.868"),
 ("Sn","Tin","50","118.71"),("I","Iodine","53","126.904"),("Au","Gold","79","196.967"),("Hg","Mercury","80","200.59"),("Pb","Lead","82","207.2"),("U","Uranium","92","238.029")]
D["COLORS"] = [("CRIMSON","DC143C"),("TANGERINE","F28500"),("AMBER","FFBF00"),("LIME","32CD32"),("EMERALD","50C878"),("TEAL","008080"),("CYAN","00FFFF"),
 ("AZURE","007FFF"),("COBALT","0047AB"),("INDIGO","4B0082"),("VIOLET","8F00FF"),("MAGENTA","FF00FF"),("ROSE","FF007F"),("CORAL","FF7F50"),
 ("SALMON","FA8072"),("GOLD","FFD700"),("OLIVE","808000"),("MAROON","800000"),("SLATE","708090"),("IVORY","FFFFF0")]
D["PLANETS"] = [("MERCURY","A day on Mercury lasts about 176 Earth days."),("VENUS","Venus spins backwards compared to most planets."),
 ("EARTH","About 71 percent of Earth's surface is water."),("MARS","Mars has the tallest known volcano, Olympus Mons."),
 ("JUPITER","Jupiter's Great Red Spot is a storm wider than Earth."),("SATURN","Saturn is less dense than water."),
 ("URANUS","Uranus rotates on its side."),("NEPTUNE","Neptune has the fastest winds in the solar system.")]
D["ANIMALS"] = [("OCTOPUS","Has three hearts."),("GIRAFFE","Has seven neck bones, same as a human."),("AXOLOTL","Can regrow lost limbs."),
 ("WOMBAT","Produces cube shaped droppings."),("TARDIGRADE","Can survive in the vacuum of space."),("ELEPHANT","Cannot jump."),
 ("FLAMINGO","Is born grey, not pink."),("PENGUIN","Emperor penguins huddle together to survive winter."),("CAT","Sleeps 12 to 16 hours a day."),
 ("DOLPHIN","Sleeps with half its brain at a time."),("CROW","Can recognize individual human faces."),("HONEY BEE","Communicates with a waggle dance."),
 ("SHARK","Sharks are older than trees."),("KOALA","Has fingerprints very similar to humans."),("HUMMINGBIRD","Can fly backwards."),
 ("SNAIL","Can sleep for long spells in dry weather."),("CAMEL","Has three eyelids."),("JELLYFISH","Has no brain."),
 ("CAPYBARA","Is the largest living rodent."),("OWL","Cannot move its eyes in their sockets.")]
D["COUNTRIES"] = [("SWITZERLAND","BERN"),("GERMANY","BERLIN"),("FRANCE","PARIS"),("ITALY","ROME"),("SPAIN","MADRID"),("PORTUGAL","LISBON"),
 ("AUSTRIA","VIENNA"),("CROATIA","ZAGREB"),("GREECE","ATHENS"),("POLAND","WARSAW"),("UKRAINE","KYIV"),("NORWAY","OSLO"),("SWEDEN","STOCKHOLM"),
 ("FINLAND","HELSINKI"),("ICELAND","REYKJAVIK"),("JAPAN","TOKYO"),("SOUTH KOREA","SEOUL"),("INDIA","NEW DELHI"),("THAILAND","BANGKOK"),
 ("VIETNAM","HANOI"),("AUSTRALIA","CANBERRA"),("NEW ZEALAND","WELLINGTON"),("CANADA","OTTAWA"),("BRAZIL","BRASILIA"),
 ("ARGENTINA","BUENOS AIRES"),("PERU","LIMA"),("MOROCCO","RABAT"),("EGYPT","CAIRO"),("KENYA","NAIROBI"),("TURKEY","ANKARA")]
D["HELLO"] = [("Hello","English"),("Hallo","German"),("Bonjour","French"),("Ciao","Italian"),("Hola","Spanish"),("Ol\u00e1","Portuguese"),
 ("Zdravo","Croatian"),("\u041f\u0440\u0438\u0432\u0435\u0442","Russian"),("Hej","Swedish"),("Moi","Finnish"),("Merhaba","Turkish"),
 ("Yassou","Greek"),("Konnichiwa","Japanese"),("Annyeong","Korean"),("Namaste","Hindi"),("Sawasdee","Thai"),("Xin chao","Vietnamese"),
 ("Jambo","Swahili"),("Shalom","Hebrew"),("Marhaba","Arabic")]
D["NATO"] = ["ALFA","BRAVO","CHARLIE","DELTA","ECHO","FOXTROT","GOLF","HOTEL","INDIA","JULIETT","KILO","LIMA","MIKE","NOVEMBER","OSCAR","PAPA","QUEBEC","ROMEO","SIERRA","TANGO","UNIFORM","VICTOR","WHISKEY","X-RAY","YANKEE","ZULU"]
D["GREEK"] = [("ALPHA","\u03b1"),("BETA","\u03b2"),("GAMMA","\u03b3"),("DELTA","\u03b4"),("EPSILON","\u03b5"),("ZETA","\u03b6"),("ETA","\u03b7"),("THETA","\u03b8"),
 ("IOTA","\u03b9"),("KAPPA","\u03ba"),("LAMBDA","\u03bb"),("MU","\u03bc"),("NU","\u03bd"),("XI","\u03be"),("OMICRON","\u03bf"),("PI","\u03c0"),
 ("RHO","\u03c1"),("SIGMA","\u03c3"),("TAU","\u03c4"),("UPSILON","\u03c5"),("PHI","\u03c6"),("CHI","\u03c7"),("PSI","\u03c8"),("OMEGA","\u03c9")]
D["CONSTANTS"] = [("PI","3.14159265358979"),("E","2.71828182845904"),("PHI","1.61803398874989"),("SQRT 2","1.41421356237309"),
 ("SQRT 3","1.73205080756887"),("EULER GAMMA","0.57721566490153"),("LN 2","0.69314718055994"),("TAU","6.28318530717958")]
D["PROVERBS"] = ["A stitch in time saves nine.","Actions speak louder than words.","Better late than never.","Practice makes perfect.",
 "Slow and steady wins the race.","The early bird gets the worm.","Fortune favors the bold.","Every cloud has a silver lining.",
 "Look before you leap.","Rome was not built in a day.","Two heads are better than one.","Where there is a will, there is a way.",
 "When in Rome, do as the Romans do.","Haste makes waste.","Well begun is half done.","A journey of a thousand miles begins with a single step.",
 "Do not count your chickens before they hatch.","Many hands make light work.","Still waters run deep.","The pen is mightier than the sword."]
D["MOUNTAINS"] = [("EVEREST","8849"),("K2","8611"),("KANGCHENJUNGA","8586"),("LHOTSE","8516"),("MAKALU","8485"),("CHO OYU","8188"),("ANNAPURNA","8091"),
 ("ACONCAGUA","6961"),("DENALI","6190"),("KILIMANJARO","5895"),("ELBRUS","5642"),("MONT BLANC","4806"),("DUFOURSPITZE","4634"),("MATTERHORN","4478"),
 ("JUNGFRAU","4158"),("EIGER","3967"),("MOUNT FUJI","3776"),("ZUGSPITZE","2962"),("TRIGLAV","2864"),("BEN NEVIS","1345")]
D["RIVERS"] = [("NILE","6650"),("AMAZON","6400"),("YANGTZE","6300"),("MISSISSIPPI","6275"),("YENISEI","5539"),("YELLOW","5464"),("PARANA","4880"),
 ("CONGO","4700"),("AMUR","4444"),("LENA","4400"),("MEKONG","4350"),("NIGER","4180"),("DANUBE","2850"),("RHINE","1230"),("ELBE","1094"),
 ("RHONE","813"),("SEINE","777"),("THAMES","346"),("AARE","288"),("INN","517")]
D["DINOS"] = [("T. REX","LATE CRETACEOUS"),("TRICERATOPS","LATE CRETACEOUS"),("STEGOSAURUS","LATE JURASSIC"),("VELOCIRAPTOR","LATE CRETACEOUS"),
 ("BRACHIOSAURUS","LATE JURASSIC"),("DIPLODOCUS","LATE JURASSIC"),("ANKYLOSAURUS","LATE CRETACEOUS"),("SPINOSAURUS","CRETACEOUS"),
 ("ALLOSAURUS","LATE JURASSIC"),("IGUANODON","EARLY CRETACEOUS"),("PARASAUROLOPHUS","LATE CRETACEOUS"),("GALLIMIMUS","LATE CRETACEOUS"),
 ("ARCHAEOPTERYX","LATE JURASSIC"),("ARGENTINOSAURUS","LATE CRETACEOUS"),("PACHYCEPHALOSAURUS","LATE CRETACEOUS")]
D["INVENTIONS"] = [("PRINTING PRESS","c. 1450"),("TELESCOPE","1608"),("STEAM ENGINE","1712"),("BATTERY","1800"),("BICYCLE","1817"),("PHOTOGRAPHY","1826"),
 ("TELEGRAPH","1837"),("DYNAMITE","1867"),("TELEPHONE","1876"),("LIGHT BULB","1879"),("ZIPPER","1893"),("RADIO","1895"),("AIRPLANE","1903"),
 ("TELEVISION","1927"),("PENICILLIN","1928"),("MICROWAVE OVEN","1945"),("TRANSISTOR","1947"),("INTEGRATED CIRCUIT","1958"),("LASER","1960"),("WORLD WIDE WEB","1989")]
D["SWISSGERMAN"] = [("Gr\u00fcezi","hello"),("Merci vilmal","thank you very much"),("Zn\u00fcni","morning snack"),("Zvieri","afternoon snack"),
 ("Chuchich\u00e4scht li".replace(" ",""),"kitchen cabinet"),("Velo","bicycle"),("Glace","ice cream"),("Trottoir","sidewalk"),("Poschte","to go shopping"),
 ("Gipfeli","croissant"),("Uf Widerl\u00fcege","goodbye"),("Schn\u00e4gg","snail"),("Zmorge","breakfast"),("Zmittag","lunch"),("Znacht","dinner"),
 ("Plausch","fun"),("Anke","butter"),("R\u00fcebli","carrot"),("Fasnacht","carnival"),("G\u00e4big","handy")]
D["CROATIAN"] = [("dobar dan","good day"),("hvala","thank you"),("molim","please"),("voda","water"),("kruh","bread"),("mlijeko","milk"),
 ("ku\u0107a","house"),("pas","dog"),("ma\u010dka","cat"),("knjiga","book"),("grad","city"),("more","sea"),("sunce","sun"),("mjesec","moon"),
 ("prijatelj","friend"),("ljubav","love"),("dobro","good"),("lijepo","beautiful"),("kava","coffee"),("pivo","beer")]
D["RUSSIAN"] = [("\u043f\u0440\u0438\u0432\u0435\u0442","privet  hello"),("\u0441\u043f\u0430\u0441\u0438\u0431\u043e","spasibo  thank you"),
 ("\u043f\u043e\u0436\u0430\u043b\u0443\u0439\u0441\u0442\u0430","pozhaluysta  please"),("\u0434\u0430","da  yes"),("\u043d\u0435\u0442","nyet  no"),
 ("\u0432\u043e\u0434\u0430","voda  water"),("\u0445\u043b\u0435\u0431","khleb  bread"),("\u0434\u043e\u043c","dom  house"),
 ("\u0434\u0440\u0443\u0433","drug  friend"),("\u043a\u043d\u0438\u0433\u0430","kniga  book"),("\u0433\u043e\u0440\u043e\u0434","gorod  city"),
 ("\u0441\u043e\u043b\u043d\u0446\u0435","solntse  sun"),("\u043b\u0443\u043d\u0430","luna  moon"),("\u043b\u044e\u0431\u043e\u0432\u044c","lyubov  love"),
 ("\u0445\u043e\u0440\u043e\u0448\u043e","khorosho  good"),("\u043a\u0440\u0430\u0441\u0438\u0432\u043e","krasivo  beautiful"),("\u043a\u043e\u0444\u0435","kofe  coffee"),
 ("\u043c\u0438\u0440","mir  peace or world"),("\u0441\u043e\u0431\u0430\u043a\u0430","sobaka  dog"),("\u043a\u043e\u0448\u043a\u0430","koshka  cat")]
D["ORDINALS"] = ["FIRST","SECOND","THIRD","FOURTH","FIFTH","SIXTH","SEVENTH","EIGHTH","NINTH","TENTH","ELEVENTH","TWELFTH","THIRTEENTH","FOURTEENTH",
 "FIFTEENTH","SIXTEENTH","SEVENTEENTH","EIGHTEENTH","NINETEENTH","TWENTIETH","TWENTY FIRST","TWENTY SECOND","TWENTY THIRD","TWENTY FOURTH",
 "TWENTY FIFTH","TWENTY SIXTH","TWENTY SEVENTH","TWENTY EIGHTH","TWENTY NINTH","THIRTIETH","THIRTY FIRST"]

src = "package com.widgethub.app;\n\n// GENERATED by tools/gen_factdata.py, do not edit by hand.\nfinal class FactData {\n    private FactData() {}\n\n"
for k, v in D.items():
    src += arr(k, v) + "\n"
src += "}\n"
open(OUT, "w").write(src)
print("wrote", OUT, len(D), "lists")
