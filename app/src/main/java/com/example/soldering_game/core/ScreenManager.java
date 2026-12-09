package com.example.soldering_game.core;

import android.graphics.Canvas;

import java.util.ArrayDeque;

/**
 * Stos ekranów. Aktywny jest zawsze ekran na wierzchu stosu; pozostałe czekają pod spodem
 * (np. menu pod ekranem ustawień), dzięki czemu "Powrót" jest zwykłym {@link #pop()}.
 */
public final class ScreenManager {

    private final ArrayDeque<Screen> stack = new ArrayDeque<>();

    /** Otwiera nowy ekran nad bieżącym (bieżący zostaje na stosie). */
    public void push(Screen screen) {
        Screen current = stack.peek();
        if (current != null) {
            current.onHide();
        }
        stack.push(screen);
        screen.onShow();
    }

    /** Zamyka bieżący ekran i wraca do poprzedniego. Ostatniego ekranu nie zdejmuje. */
    public void pop() {
        if (stack.size() <= 1) {
            return;
        }
        Screen removed = stack.pop();
        removed.onHide();
        stack.peek().onShow();
    }

    /** Czyści stos i ustawia podany ekran jako jedyny (np. powrót do menu głównego). */
    public void setRoot(Screen screen) {
        Screen current = stack.peek();
        if (current != null) {
            current.onHide();
        }
        stack.clear();
        stack.push(screen);
        screen.onShow();
    }

    /**
     * Obsługa przycisku "wstecz".
     *
     * @return false, gdy nie ma już nic do zamknięcia (aplikacja powinna się zamknąć)
     */
    public boolean handleBack() {
        Screen top = stack.peek();
        if (top == null) {
            return false;
        }
        if (top.onBackPressed()) {
            return true;
        }
        if (stack.size() > 1) {
            pop();
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------ delegacja do ekranu na wierzchu

    public void update(float deltaSeconds) {
        Screen top = stack.peek();
        if (top != null) {
            top.update(deltaSeconds);
        }
    }

    public void render(Canvas canvas) {
        Screen top = stack.peek();
        if (top != null) {
            top.render(canvas);
        }
    }

    public void onTouchDown(float x, float y) {
        Screen top = stack.peek();
        if (top != null) {
            top.onTouchDown(x, y);
        }
    }

    public void onTouchMove(float x, float y) {
        Screen top = stack.peek();
        if (top != null) {
            top.onTouchMove(x, y);
        }
    }

    public void onTouchUp(float x, float y) {
        Screen top = stack.peek();
        if (top != null) {
            top.onTouchUp(x, y);
        }
    }

    public void onTouchCancel() {
        Screen top = stack.peek();
        if (top != null) {
            top.onTouchCancel();
        }
    }
}
