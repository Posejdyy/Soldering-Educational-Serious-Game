package com.example.soldering_game.core;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import java.util.EnumMap;
import java.util.Map;

/**
 * Odtwarza efekty z {@link SoundSynth} przez {@link AudioTrack} (jeden gotowy "static" track na
 * efekt, tworzony przy pierwszym użyciu). Respektuje ustawienie dźwięku, a każdy błąd audio
 * jest połykany - dźwięk nigdy nie może wywrócić gry.
 *
 * <p>TODO(dźwięk): jeśli pojawią się nagrania (np. assets/sounds/*.wav), podmień tu syntezę.
 */
public final class SoundPlayer {

    private final Settings settings;
    private final Map<SoundSynth.Effect, AudioTrack> tracks = new EnumMap<>(SoundSynth.Effect.class);

    public SoundPlayer(Settings settings) {
        this.settings = settings;
    }

    public void play(SoundSynth.Effect effect) {
        if (!settings.isSoundEnabled()) {
            return;
        }
        try {
            AudioTrack track = tracks.get(effect);
            if (track == null) {
                track = create(effect);
                tracks.put(effect, track);
            }
            track.stop();
            track.reloadStaticData();
            track.play();
        } catch (RuntimeException e) {
            // Brak dźwięku jest lepszy niż wyjątek w pętli gry.
        }
    }

    private static AudioTrack create(SoundSynth.Effect effect) {
        short[] samples = SoundSynth.render(effect);
        AudioTrack track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SoundSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(samples.length * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();
        track.write(samples, 0, samples.length);
        return track;
    }

    public void dispose() {
        for (AudioTrack track : tracks.values()) {
            try {
                track.release();
            } catch (RuntimeException e) {
                // ignorujemy - zamykamy grę
            }
        }
        tracks.clear();
    }
}
