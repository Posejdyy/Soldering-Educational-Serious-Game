package com.example.soldering_game.phase;

import android.graphics.Canvas;

import com.example.soldering_game.core.GameContext;

/**
 * State Pattern: pojedyncza faza trybu "Układanie i Lutowanie" (infografika → układanie →
 * lutowanie). Faza sama decyduje, kiedy i do jakiej fazy przechodzimy, wołając
 * {@link PhaseMachine#change(GamePhase)}.
 */
public abstract class GamePhase {

    protected final GameContext ctx;
    protected final PhaseMachine machine;

    protected GamePhase(GameContext ctx, PhaseMachine machine) {
        this.ctx = ctx;
        this.machine = machine;
    }

    /** Faza stała się aktywna. */
    public void enter() {
    }

    /** Faza przestaje być aktywna (tu zwalniamy zasoby fazy). */
    public void exit() {
    }

    public void update(float deltaSeconds) {
    }

    public abstract void render(Canvas canvas);

    public void onTouchDown(float x, float y) {
    }

    public void onTouchMove(float x, float y) {
    }

    public void onTouchUp(float x, float y) {
    }

    public void onTouchCancel() {
    }

    /** @return true, jeśli faza obsłużyła "wstecz"; false = wracamy do poprzedniego ekranu (menu) */
    public boolean onBackPressed() {
        return false;
    }
}
