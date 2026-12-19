package com.widgethub.app;

/** Built-in text content and the 5x7 dot font. */
final class Data {
    private Data() {}

    static final String[][] DOT = {
        {"01110", "10001", "10011", "10101", "11001", "10001", "01110"},
        {"00100", "01100", "00100", "00100", "00100", "00100", "01110"},
        {"01110", "10001", "00001", "00010", "00100", "01000", "11111"},
        {"11110", "00001", "00001", "01110", "00001", "00001", "11110"},
        {"00010", "00110", "01010", "10010", "11111", "00010", "00010"},
        {"11111", "10000", "11110", "00001", "00001", "10001", "01110"},
        {"00110", "01000", "10000", "11110", "10001", "10001", "01110"},
        {"11111", "00001", "00010", "00100", "01000", "01000", "01000"},
        {"01110", "10001", "10001", "01110", "10001", "10001", "01110"},
        {"01110", "10001", "10001", "01111", "00001", "00010", "01100"},
    };

    static final String[] MORSE = {
        "-----", ".----", "..---", "...--", "....-", ".....", "-....", "--...", "---..", "----."
    };

    static final String[] QUOTES = {
        "Start before you feel ready.",
        "Small steps still count as steps.",
        "Discipline beats mood.",
        "Done is louder than perfect.",
        "Be the one who ships.",
        "Hard now, easy later.",
        "Show up. Repeat.",
        "Quiet work, loud results.",
        "Cut the noise. Keep the signal.",
        "Today is a good day to build.",
        "Fall seven times, stand up eight.",
        "Make it work, then make it good.",
        "One thing at a time.",
        "Consistency compounds.",
        "Nobody is coming. Do it yourself.",
        "Earn it daily.",
        "Less talk. More reps.",
        "Sleep is also work.",
        "Finish what you started.",
        "Slow is smooth. Smooth is fast.",
        "Break big problems into boring ones.",
        "Check the plan, trust the process.",
    };

    static final String[][] LATIN = {
        {"CARPE DIEM", "Seize the day"},
        {"MEMENTO MORI", "Remember that you will die"},
        {"VENI, VIDI, VICI", "I came, I saw, I conquered"},
        {"ALEA IACTA EST", "The die is cast"},
        {"COGITO, ERGO SUM", "I think, therefore I am"},
        {"PER ASPERA AD ASTRA", "Through hardships to the stars"},
        {"FORTES FORTUNA ADIUVAT", "Fortune favors the bold"},
        {"DUM SPIRO, SPERO", "While I breathe, I hope"},
        {"TEMPUS FUGIT", "Time flies"},
        {"FESTINA LENTE", "Make haste slowly"},
        {"SAPERE AUDE", "Dare to know"},
        {"ERRARE HUMANUM EST", "To err is human"},
        {"NIL DESPERANDUM", "Never despair"},
        {"LABOR OMNIA VINCIT", "Work conquers all"},
        {"MENS SANA IN CORPORE SANO", "A sound mind in a sound body"},
        {"ARS LONGA, VITA BREVIS", "Art is long, life is short"},
        {"FIAT LUX", "Let there be light"},
        {"EXPERIENTIA DOCET", "Experience teaches"},
        {"AMOR FATI", "Love of fate"},
        {"AUDACES FORTUNA IUVAT", "Fortune favors the daring"},
        {"IN VINO VERITAS", "In wine, truth"},
        {"VIVAMUS ATQUE AMEMUS", "Let us live and let us love"},
    };

    static final String[] FACTS = {
        "Light from the Sun takes about 8 minutes and 20 seconds to reach Earth.",
        "A day on Venus is longer than its year.",
        "Octopuses have three hearts.",
        "Botanically, bananas are berries and strawberries are not.",
        "Water expands by about 9 percent when it freezes.",
        "Mount Everest is about 8,849 meters tall.",
        "Chess has more possible games than there are atoms in the observable universe.",
        "Sharks are older than trees.",
        "A group of crows is called a murder.",
        "Sound travels about 343 meters per second in air at 20 degrees Celsius.",
        "Lightning can be several times hotter than the surface of the Sun.",
        "Switzerland has four national languages: German, French, Italian and Romansh.",
        "The Moon moves away from Earth by about 3.8 centimeters every year.",
        "A year on Mercury lasts 88 Earth days.",
        "Wombat droppings are cube shaped.",
        "The first computer bug was a real moth, found in a Harvard computer in 1947.",
        "Antarctica is the driest continent on Earth.",
        "Venus is the hottest planet in our solar system.",
        "The Pacific Ocean covers about a third of Earth's surface.",
        "An adult human has 206 bones.",
    };

    static final String[] WORDS = {
        "FOCUS", "GRIND", "BUILD", "SHIP", "LEARN", "MOVE", "SILENCE", "DRIVE", "SHARP", "STEADY",
        "BOLD", "CALM", "REPS", "FORGE", "CLIMB", "RISE", "LOCK IN", "NOW", "PUSH", "EARN",
    };

    static final String[] EIGHT = {
        "YES", "NO", "MAYBE", "ASK LATER", "DEFINITELY", "NOPE", "LIKELY", "UNCLEAR", "DOUBTFUL", "GO FOR IT",
    };

    static final String[] MOODS = {"AWFUL", "BAD", "OK", "GOOD", "GREAT"};
    static final String[] DAYS3 = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};
    static final String[] DAYS = {"SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"};
    static final String[] MONTHS3 = {"JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"};
    static final String[] MONTHS = {"JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST",
        "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"};

    /** Word clock layout. */
    static final String[] WORDGRID = {
        "ITLISASTIME", "ACQUARTERDC", "TWENTYFIVEX", "HALFBTENFTO", "PASTERUNINE",
        "ONESIXTHREE", "FOURFIVETWO", "EIGHTELEVEN", "SEVENTWELVE", "TENSEOCLOCK",
    };
}
