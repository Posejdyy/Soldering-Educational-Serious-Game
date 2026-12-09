package com.example.soldering_game.core;

/**
 * Syntezator efektów dźwiękowych: krótkie sekwencje tonów liczone w kodzie, więc gra nie
 * potrzebuje żadnych plików audio. Czysta logika (bez Androida) - da się ją testować.
 * Docelowe nagrania można podpiąć później w {@link SoundPlayer}.
 */
public final class SoundSynth {

    public static final int SAMPLE_RATE = 22050;
    private static final float VOLUME = 0.35f;
    private static final float FADE_SECONDS = 0.006f;

    private SoundSynth() {
    }

    /** Efekty dźwiękowe gry. */
    public enum Effect {
        CLICK(new float[]{1200f}, new int[]{25}, 0f),
        ROTATE(new float[]{800f}, new int[]{20}, 0f),
        PLACED(new float[]{660f, 880f}, new int[]{60, 90}, 0f),
        WRONG(new float[]{240f, 200f}, new int[]{110, 160}, 0.6f),
        SOLDER_GOOD(new float[]{700f, 1050f}, new int[]{70, 120}, 0f),
        SOLDER_BAD(new float[]{320f, 250f}, new int[]{110, 160}, 0.4f),
        BURNED(new float[]{150f, 110f}, new int[]{160, 260}, 0.8f),
        LEVEL_DONE(new float[]{523f, 659f, 784f, 1047f}, new int[]{120, 120, 120, 260}, 0f);

        private final float[] frequencies;
        private final int[] millis;
        /** 0 = czysty ton, 1 = fala prostokątna (bardziej "brzęcząca"). */
        private final float harshness;

        Effect(float[] frequencies, int[] millis, float harshness) {
            this.frequencies = frequencies;
            this.millis = millis;
            this.harshness = harshness;
        }
    }

    /** Próbki 16-bit mono dla efektu (nuty jedna po drugiej, z łagodnym wejściem i wyjściem). */
    public static short[] render(Effect effect) {
        int total = 0;
        for (int ms : effect.millis) {
            total += ms * SAMPLE_RATE / 1000;
        }
        short[] samples = new short[total];
        int index = 0;
        int fade = Math.max(1, Math.round(FADE_SECONDS * SAMPLE_RATE));
        for (int note = 0; note < effect.frequencies.length; note++) {
            int length = effect.millis[note] * SAMPLE_RATE / 1000;
            double step = 2.0 * Math.PI * effect.frequencies[note] / SAMPLE_RATE;
            for (int i = 0; i < length; i++) {
                double sine = Math.sin(step * i);
                double square = sine >= 0 ? 1.0 : -1.0;
                double wave = (1.0 - effect.harshness) * sine + effect.harshness * square;
                double envelope = Math.min(1.0, Math.min((i + 1) / (double) fade, (length - i) / (double) fade));
                samples[index++] = (short) Math.round(wave * envelope * VOLUME * Short.MAX_VALUE);
            }
        }
        return samples;
    }
}
