package com.example.soldering_game.core;

import android.content.Context;

import com.example.soldering_game.ui.UiButton;

/**
 * Wspólny "kontekst gry" przekazywany ekranom i fazom: nawigacja, zasoby graficzne i wyjście
 * z aplikacji. Dzięki temu ekrany nie znają Activity ani siebie nawzajem.
 */
public final class GameContext {

    /** Rozmiar świata gry (proporcje 1:2 - dobrze pasują do współczesnych telefonów w pionie). */
    public static final float WORLD_WIDTH = 720f;
    public static final float WORLD_HEIGHT = 1440f;

    private final Assets assets;
    private final Settings settings;
    private final SoundPlayer sound;
    private final ScreenManager screens = new ScreenManager();
    private final Runnable exitAction;

    public GameContext(Context context, Runnable exitAction) {
        this.assets = new Assets(context.getApplicationContext().getAssets());
        this.settings = new Settings(context.getApplicationContext()
                .getSharedPreferences("soldering_game_settings", Context.MODE_PRIVATE));
        this.sound = new SoundPlayer(settings);
        this.exitAction = exitAction;
        // Każdy przycisk (UiButton) klika tym samym dźwiękiem.
        UiButton.setClickListener(() -> sound.play(SoundSynth.Effect.CLICK));
    }

    public Settings settings() {
        return settings;
    }

    public SoundPlayer sound() {
        return sound;
    }

    public ScreenManager screens() {
        return screens;
    }

    public Assets assets() {
        return assets;
    }

    /** Zamyka aplikację. */
    public void exitGame() {
        exitAction.run();
    }

    public void dispose() {
        UiButton.setClickListener(null);
        sound.dispose();
        assets.dispose();
    }
}
