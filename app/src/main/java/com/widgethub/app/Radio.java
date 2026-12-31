package com.widgethub.app;

/** UVB-76 radio state: connection status, mute flag and a scrolling waterfall built from the audio. */
public final class Radio {
    private Radio() {}

    static final int COLS = 96, ROWS = 48;
    public static volatile boolean on, muted, demo;
    static volatile String status = "OFF";
    static volatile String err = "";
    static volatile float level;

    private static final byte[][] buf = new byte[ROWS][COLS];
    private static int head;

    static synchronized void push(byte[] row, float lvl) {
        System.arraycopy(row, 0, buf[head], 0, COLS);
        head = (head + 1) % ROWS;
        level = lvl;
    }

    static synchronized void clear() {
        for (int i = 0; i < ROWS; i++) java.util.Arrays.fill(buf[i], (byte) 0);
        level = 0f;
    }

    /** Newest row first. Values are 0..255 (unsigned). */
    static synchronized byte[][] rows() {
        byte[][] r = new byte[ROWS][];
        for (int i = 0; i < ROWS; i++) r[i] = demo ? demoRow(i) : buf[(head - 1 - i + 2 * ROWS) % ROWS].clone();
        if (demo) level = 0.62f;
        return r;
    }

    private static byte[] demoRow(int age) {
        byte[] r = new byte[COLS];
        java.util.Random rnd = new java.util.Random(1000 + age * 7919L);
        boolean buzz = (age % 9) < 5;
        boolean voice = age >= 30 && age <= 37;
        for (int c = 0; c < COLS; c++) {
            float v = 0.10f + 0.10f * rnd.nextFloat();
            if (buzz) {
                if (c >= 6 && c <= 9) v = 0.80f + 0.2f * rnd.nextFloat();
                if (c >= 19 && c <= 21) v = 0.55f + 0.2f * rnd.nextFloat();
                if (c >= 33 && c <= 34) v = 0.38f + 0.15f * rnd.nextFloat();
            }
            if (voice && c >= 3 && c <= 52) v = Math.max(v, 0.35f + 0.5f * rnd.nextFloat() * (1f - c / 60f));
            int car = 70 + Math.round(1.5f * (float) Math.sin(age * 0.4));
            if (c == car) v = Math.max(v, 0.6f);
            r[c] = (byte) Math.round(Math.min(1f, v) * 255f);
        }
        return r;
    }

    /** Turns PCM audio into waterfall rows (4 per second, 0..4 kHz). */
    static final class Fft {
        static final int N = 1024;
        private final float[] re = new float[N], im = new float[N], win = new float[N], ring = new float[N];
        private final float[] cs = new float[N / 2], sn = new float[N / 2];
        private final int[] rev = new int[N];
        private final float[] db = new float[COLS];
        private final byte[] row = new byte[COLS];
        private int pos, hop;
        private float lo = Float.NaN;

        Fft() {
            for (int i = 0; i < N; i++) win[i] = (float) (0.5 - 0.5 * Math.cos(2 * Math.PI * i / (N - 1)));
            for (int i = 0; i < N / 2; i++) {
                cs[i] = (float) Math.cos(-2 * Math.PI * i / N);
                sn[i] = (float) Math.sin(-2 * Math.PI * i / N);
            }
            int bits = 10;
            for (int i = 0; i < N; i++) {
                int x = i, r = 0;
                for (int b = 0; b < bits; b++) { r = (r << 1) | (x & 1); x >>= 1; }
                rev[i] = r;
            }
        }

        /** pcm: interleaved 16-bit samples, count = number of shorts. */
        void feed(short[] pcm, int count, int ch, int sr) {
            if (ch < 1) ch = 1;
            int hopSize = Math.max(512, sr / 4);
            for (int i = 0; i + ch <= count; i += ch) {
                float m = 0f;
                for (int j = 0; j < ch; j++) m += pcm[i + j];
                ring[pos] = m / ch / 32768f;
                pos = (pos + 1) % N;
                if (++hop >= hopSize) {
                    hop = 0;
                    compute(sr);
                }
            }
        }

        private void compute(int sr) {
            for (int i = 0; i < N; i++) {
                re[rev[i]] = ring[(pos + i) % N] * win[i];
                im[rev[i]] = 0f;
            }
            for (int len = 2; len <= N; len <<= 1) {
                int half = len / 2, step = N / len;
                for (int i = 0; i < N; i += len) {
                    for (int j = 0; j < half; j++) {
                        float wr = cs[j * step], wi = sn[j * step];
                        int a = i + j, b = a + half;
                        float tr = re[b] * wr - im[b] * wi, ti = re[b] * wi + im[b] * wr;
                        re[b] = re[a] - tr; im[b] = im[a] - ti;
                        re[a] += tr; im[a] += ti;
                    }
                }
            }
            float binHz = sr / (float) N;
            float maxHz = Math.min(4000f, sr / 2f);
            float kmax = maxHz / binHz;
            float sum = 0f, peak = -200f;
            for (int c = 0; c < COLS; c++) {
                int k0 = (int) (c * kmax / COLS), k1 = Math.max(k0 + 1, (int) Math.ceil((c + 1) * kmax / COLS));
                float m = 0f;
                for (int k = k0; k < k1 && k < N / 2; k++) {
                    float a = (float) Math.sqrt(re[k] * re[k] + im[k] * im[k]);
                    if (a > m) m = a;
                }
                db[c] = 20f * (float) Math.log10(m / N * 4f + 1e-9);
                sum += db[c];
                if (db[c] > peak) peak = db[c];
            }
            float mean = sum / COLS;
            lo = Float.isNaN(lo) ? mean : lo * 0.97f + mean * 0.03f;
            for (int c = 0; c < COLS; c++) {
                float v = (db[c] - lo) / 45f;
                row[c] = (byte) Math.round(Math.max(0f, Math.min(1f, v)) * 255f);
            }
            push(row, Math.max(0f, Math.min(1f, (peak - lo) / 45f)));
        }
    }
}
