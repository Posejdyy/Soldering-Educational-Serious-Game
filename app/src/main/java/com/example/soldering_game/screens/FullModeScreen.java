package com.example.soldering_game.screens;

import android.graphics.Canvas;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.Screen;
import com.example.soldering_game.phase.KnowledgePillPhase;
import com.example.soldering_game.phase.PhaseMachine;
import com.example.soldering_game.phase.PlacementPhase;

/**
 * Tryb "Układanie i Lutowanie". Jest zwykłym ekranem dla {@code ScreenManager}, ale w środku
 * prowadzi gracza przez fazy (State Pattern): pigułka wiedzy → infografika → układanie → lutowanie.
 * Całą pracę wykonuje {@link PhaseMachine}; ten ekran tylko deleguje do niej zdarzenia.
 */
public final class FullModeScreen extends Screen {

    private final PhaseMachine phases = new PhaseMachine();

    public FullModeScreen(GameContext ctx) {
        super(ctx);
        // Poziom startowy z ustawień: 1 = pełna ścieżka od pigułki wiedzy, wyższy pomija wstęp.
        int start = ctx.settings().getStartLevel();
        phases.change(start > 0
                ? new PlacementPhase(ctx, phases, start)
                : new KnowledgePillPhase(ctx, phases));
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
