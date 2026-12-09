package com.example.soldering_game.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;

/**
 * Małe helpery do rysowania. Współdzielone obiekty Paint unikają alokacji w każdej klatce
 * (rysujemy wyłącznie z wątku głównego, więc współdzielenie jest bezpieczne).
 */
public final class Gfx {

    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint STROKE = new Paint(Paint.ANTI_ALIAS_FLAG);

    static {
        FILL.setStyle(Paint.Style.FILL);
        STROKE.setStyle(Paint.Style.STROKE);
    }

    private Gfx() {
    }

    /** Zaokrąglony prostokąt z wypełnieniem i/lub obrysem (alfa 0 lub grubość 0 = pomiń). */
    public static void roundRect(Canvas canvas, RectF rect, float radius,
                                 int fillColor, int strokeColor, float strokeWidth) {
        if (Color.alpha(fillColor) > 0) {
            FILL.setColor(fillColor);
            canvas.drawRoundRect(rect, radius, radius, FILL);
        }
        if (strokeWidth > 0f) {
            STROKE.setColor(strokeColor);
            STROKE.setStrokeWidth(strokeWidth);
            canvas.drawRoundRect(rect, radius, radius, STROKE);
        }
    }

    /** Tworzy Paint do tekstu (zapisz go w polu - nie twórz w każdej klatce). */
    public static Paint textPaint(float size, int color, boolean bold, Paint.Align align) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(size);
        paint.setColor(color);
        paint.setTextAlign(align);
        paint.setTypeface(bold ? Typeface.create(Typeface.DEFAULT, Typeface.BOLD) : Typeface.DEFAULT);
        return paint;
    }

    /** TextPaint do tekstu zawijanego ({@link WrappedText}). */
    public static TextPaint wrapPaint(float size, int color) {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(size);
        paint.setColor(color);
        return paint;
    }

    /** Ustawia rozmiar tekstu tak, by {@code text} zmieścił się w {@code maxWidth} (nie większy niż maxSize). */
    public static void fitTextSize(Paint paint, String text, float maxWidth, float maxSize) {
        paint.setTextSize(maxSize);
        float width = paint.measureText(text);
        if (width > maxWidth) {
            paint.setTextSize(maxSize * maxWidth / width);
        }
    }

    /** Rysuje tekst wyśrodkowany w poziomie (Paint.Align.CENTER) i w pionie względem cy. */
    public static void centeredText(Canvas canvas, String text, float cx, float cy, Paint paint) {
        Paint.FontMetrics fm = paint.getFontMetrics();
        canvas.drawText(text, cx, cy - (fm.ascent + fm.descent) / 2f, paint);
    }
}
