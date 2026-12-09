package com.example.soldering_game.ui;

import android.graphics.Canvas;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

/**
 * Tekst zawijany do zadanej szerokości. Layout budowany jest raz (w konstruktorze),
 * więc rysowanie w każdej klatce jest tanie.
 */
public final class WrappedText {

    private final StaticLayout layout;

    public WrappedText(String text, TextPaint paint, int width, Layout.Alignment alignment) {
        layout = StaticLayout.Builder.obtain(text, 0, text.length(), paint, width)
                .setAlignment(alignment)
                .setLineSpacing(0f, 1.1f)
                .build();
    }

    /** Rysuje tekst, którego lewy górny róg znajduje się w (x, y). */
    public void draw(Canvas canvas, float x, float y) {
        canvas.save();
        canvas.translate(x, y);
        layout.draw(canvas);
        canvas.restore();
    }

    public int getHeight() {
        return layout.getHeight();
    }
}
