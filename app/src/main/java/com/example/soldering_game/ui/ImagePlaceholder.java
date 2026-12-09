package com.example.soldering_game.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Rysuje grafikę w zadanym prostokącie albo - gdy pliku jeszcze nie ma - zastępczą ramkę
 * z nazwą brakującego pliku. Dzięki temu układ ekranów jest gotowy, zanim powstaną grafiki.
 */
public final class ImagePlaceholder {

    private static final Paint BITMAP_PAINT = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final Paint DASH_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint LABEL_PAINT =
            Gfx.textPaint(22f, Palette.TEXT_SECONDARY, false, Paint.Align.CENTER);
    private static final Paint PATH_PAINT =
            Gfx.textPaint(17f, Palette.TEXT_SECONDARY, false, Paint.Align.CENTER);

    static {
        DASH_PAINT.setStyle(Paint.Style.STROKE);
        DASH_PAINT.setStrokeWidth(3f);
        DASH_PAINT.setColor(Palette.TEXT_SECONDARY);
        DASH_PAINT.setPathEffect(new DashPathEffect(new float[]{14f, 10f}, 0f));
    }

    private ImagePlaceholder() {
    }

    /**
     * @param bitmap    załadowana grafika lub null (wtedy rysujemy ramkę zastępczą)
     * @param assetPath ścieżka pliku w assets - pokazywana w ramce, żeby było wiadomo, co dodać
     */
    public static void draw(Canvas canvas, Bitmap bitmap, RectF area, String assetPath) {
        if (bitmap != null) {
            // TODO: zachować proporcje grafiki (obecnie jest rozciągana do prostokąta).
            canvas.drawBitmap(bitmap, null, area, BITMAP_PAINT);
            return;
        }
        Gfx.roundRect(canvas, area, 16f, 0x22FFFFFF, 0, 0f);
        canvas.drawRoundRect(area, 16f, 16f, DASH_PAINT);
        Gfx.centeredText(canvas, Texts.IMAGE_PLACEHOLDER, area.centerX(), area.centerY() - 14f, LABEL_PAINT);
        Gfx.centeredText(canvas, assetPath, area.centerX(), area.centerY() + 16f, PATH_PAINT);
    }
}
