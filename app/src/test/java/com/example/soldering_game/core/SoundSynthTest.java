package com.example.soldering_game.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Testy syntezatora dźwięków i ustawień (bez Androida). */
public class SoundSynthTest {

    @Test
    public void everyEffectRendersNonSilentSamplesWithoutClipping() {
        for (SoundSynth.Effect effect : SoundSynth.Effect.values()) {
            short[] samples = SoundSynth.render(effect);
            assertTrue(effect + " jest puste", samples.length > 0);
            int peak = 0;
            for (short sample : samples) {
                peak = Math.max(peak, Math.abs((int) sample));
            }
            assertTrue(effect + " jest cichy", peak > 3000);
            assertTrue(effect + " przesterowany", peak < Short.MAX_VALUE * 0.5);
        }
    }

    @Test
    public void effectsFadeInAndOutSoTheyDoNotClick() {
        for (SoundSynth.Effect effect : SoundSynth.Effect.values()) {
            short[] samples = SoundSynth.render(effect);
            assertTrue(effect + " zaczyna od skoku", Math.abs(samples[0]) < 1500);
            assertTrue(effect + " kończy skokiem", Math.abs(samples[samples.length - 1]) < 1500);
        }
    }

    @Test
    public void durationsMatchDefinitions() {
        // CLICK to jedna nuta 25 ms.
        assertEquals(25 * SoundSynth.SAMPLE_RATE / 1000, SoundSynth.render(SoundSynth.Effect.CLICK).length);
        // Fanfara na koniec poziomu jest wyraźnie dłuższa od kliknięcia.
        assertTrue(SoundSynth.render(SoundSynth.Effect.LEVEL_DONE).length
                > 10 * SoundSynth.render(SoundSynth.Effect.CLICK).length);
    }

    @Test
    public void settingsDefaultsAndClampingWithoutStorage() {
        Settings settings = new Settings(null);
        assertTrue(settings.isSoundEnabled());
        assertEquals(0, settings.getStartLevel());
        settings.setSoundEnabled(false);
        assertTrue(!settings.isSoundEnabled());
        settings.setStartLevel(99);
        assertEquals(com.example.soldering_game.model.Levels.count() - 1, settings.getStartLevel());
        settings.setStartLevel(-5);
        assertEquals(0, settings.getStartLevel());
    }
}
