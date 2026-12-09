package com.example.soldering_game.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Prosty przycisk rysowany na Canvasie. Kliknięcie zostaje zaliczone, gdy palec zostanie
 * puszczony nad przyciskiem, a dotyk zaczął się na nim (zsunięcie palca anuluje kliknięcie).
 */
public final class UiButton {

    /** Wspólny dźwięk kliknięcia (ustawia go GameContext); null = bez dźwięku. */
    private static Runnable clickListener;

    private final RectF bounds;
    private String label;
    private int fillColor;
    private float maxTextSize = 38f;
    private final Runnable onClick;
    private final Paint textPaint = Gfx.textPaint(38f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);

    private boolean pressed;
    private boolean visible = true;

    public UiButton(float x, float y, float width, float height,
                    String label, int fillColor, Runnable onClick) {
        this.bounds = new RectF(x, y, x + width, y + height);
        this.label = label;
        this.fillColor = fillColor;
        this.onClick = onClick;
        // Długie etykiety (np. nazwy poziomów) zmniejszamy, żeby mieściły się w przycisku.
        Gfx.fitTextSize(textPaint, label, width - 36f, maxTextSize);
    }

    /** Największy rozmiar napisu (domyślnie 38); dłuższe napisy i tak są zmniejszane do szerokości. */
    public void setMaxTextSize(float size) {
        this.maxTextSize = size;
        Gfx.fitTextSize(textPaint, label, bounds.width() - 36f, size);
    }

    public static void setClickListener(Runnable listener) {
        clickListener = listener;
    }

    public void setLabel(String label) {
        this.label = label;
        Gfx.fitTextSize(textPaint, label, bounds.width() - 36f, maxTextSize);
    }

    public void setColor(int fillColor) {
        this.fillColor = fillColor;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if (!visible) {
            pressed = false;
        }
    }

    public void draw(Canvas canvas) {
        if (!visible) {
            return;
        }
        int fill = pressed ? Palette.darken(fillColor, 0.7f) : fillColor;
        Gfx.roundRect(canvas, bounds, 28f, fill, Palette.darken(fillColor, 0.55f), 4f);
        Gfx.centeredText(canvas, label, bounds.centerX(), bounds.centerY(), textPaint);
    }

    public void onTouchDown(float x, float y) {
        pressed = visible && bounds.contains(x, y);
    }

    public void onTouchMove(float x, float y) {
        if (pressed && !bounds.contains(x, y)) {
            pressed = false;
        }
    }

    public void onTouchUp(float x, float y) {
        boolean fire = pressed && bounds.contains(x, y);
        pressed = false;
        if (fire) {
            onClick.run();
            if (clickListener != null) {
                clickListener.run();
            }
        }
    }

    public void onTouchCancel() {
        pressed = false;
    }
}
