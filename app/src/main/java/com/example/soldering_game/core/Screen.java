package com.example.soldering_game.core;

import android.graphics.Canvas;

/**
 * Pojedynczy ekran gry (menu, ustawienia, tryb gry...). Zarządza nimi {@link ScreenManager}.
 * Wszystkie współrzędne dotyku są podane we współrzędnych świata gry (patrz {@link Viewport}).
 */
public abstract class Screen {

    protected final GameContext ctx;

    protected Screen(GameContext ctx) {
        this.ctx = ctx;
    }

    /** Ekran stał się aktywny (wszedł na wierzch stosu). */
    public void onShow() {
    }

    /** Ekran przestał być aktywny (przykryty innym lub usunięty). */
    public void onHide() {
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

    /**
     * Przycisk "wstecz".
     *
     * @return true, jeśli ekran sam obsłużył zdarzenie; false = domyślne zachowanie
     * ({@link ScreenManager#handleBack()} zdejmie ekran ze stosu).
     */
    public boolean onBackPressed() {
        return false;
    }
}
