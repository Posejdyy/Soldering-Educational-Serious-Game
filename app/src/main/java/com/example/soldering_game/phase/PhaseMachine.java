package com.example.soldering_game.phase;

import android.graphics.Canvas;

/**
 * Maszyna stanów ("context" we wzorcu State): trzyma aktualną fazę, deleguje do niej
 * aktualizację, rysowanie i dotyk oraz obsługuje przejścia między fazami.
 */
public final class PhaseMachine {

    private GamePhase current;

    /** Kończy bieżącą fazę (exit) i uruchamia następną (enter). */
    public void change(GamePhase next) {
        if (current != null) {
            current.exit();
        }
        current = next;
        current.enter();
    }

    public GamePhase getCurrent() {
        return current;
    }

    public void update(float deltaSeconds) {
        if (current != null) {
            current.update(deltaSeconds);
        }
    }

    public void render(Canvas canvas) {
        if (current != null) {
            current.render(canvas);
        }
    }

    public void onTouchDown(float x, float y) {
        if (current != null) {
            current.onTouchDown(x, y);
        }
    }

    public void onTouchMove(float x, float y) {
        if (current != null) {
            current.onTouchMove(x, y);
        }
    }

    public void onTouchUp(float x, float y) {
        if (current != null) {
            current.onTouchUp(x, y);
        }
    }

    public void onTouchCancel() {
        if (current != null) {
            current.onTouchCancel();
        }
    }

    public boolean onBackPressed() {
        return current != null && current.onBackPressed();
    }
}
