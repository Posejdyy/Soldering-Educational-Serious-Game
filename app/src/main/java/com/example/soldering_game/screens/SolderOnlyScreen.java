package com.example.soldering_game.screens;

import android.graphics.Canvas;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.Screen;
import com.example.soldering_game.phase.LevelSelectPhase;
import com.example.soldering_game.phase.PhaseMachine;

/**
 * Tryb "Tylko Lutowanie" (uproszczony): gracz wybiera poziom ({@link LevelSelectPhase}) i od razu
 * lutuje płytkę z gotowymi, poprawnie ułożonymi elementami (pomija pigułkę wiedzy, infografikę
 * i układanie). Tak samo jak {@link FullModeScreen} deleguje zdarzenia do {@link PhaseMachine}.
 */
public final class SolderOnlyScreen extends Screen {

    private final PhaseMachine phases = new PhaseMachine();

    public SolderOnlyScreen(GameContext ctx) {
        super(ctx);
        phases.change(new LevelSelectPhase(ctx, phases));
    }

    @Override
    public void update(float deltaSeconds) {
        phases.update(deltaSeconds);
    }

    @Override
    public void render(Canvas canvas) {
        phases.render(canvas);
    }

    @Override
    public void onTouchDown(float x, float y) {
        phases.onTouchDown(x, y);
    }

    @Override
    public void onTouchMove(float x, float y) {
        phases.onTouchMove(x, y);
    }

    @Override
    public void onTouchUp(float x, float y) {
        phases.onTouchUp(x, y);
    }

    @Override
    public void onTouchCancel() {
        phases.onTouchCancel();
    }

    @Override
    public boolean onBackPressed() {
        // Jeśli faza nie obsłuży "wstecz", ScreenManager zdejmie ten ekran i wrócimy do menu.
        return phases.onBackPressed();
    }
}
