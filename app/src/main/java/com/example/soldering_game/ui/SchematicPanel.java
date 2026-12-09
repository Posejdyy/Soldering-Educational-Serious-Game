package com.example.soldering_game.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.example.soldering_game.core.Assets;

/**
 * Panel ze schematem układu nad płytką: jasne tło (schematy to ciemne linie na białym),
 * a grafika jest wpasowana z zachowaniem proporcji. Gdy pliku jeszcze nie ma, rysuje
 * ramkę zastępczą z nazwą brakującego pliku.
 */
public final class SchematicPanel {

    private static final float PADDING = 12f;
    private static final Paint BITMAP_PAINT = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final RectF IMAGE = new RectF();

    private SchematicPanel() {
    }

    public static void draw(Canvas canvas, Assets assets, String assetPath, RectF area) {
        Bitmap bitmap = assets.getBitmap(assetPath);
        if (bitmap == null) {
            ImagePlaceholder.draw(canvas, null, area, assetPath);
            return;
        }
        Gfx.roundRect(canvas, area, 20f, 0xFFF8FAFC, Palette.PANEL_BORDER, 3f);
        float maxW = area.width() - 2f * PADDING;
        float maxH = area.height() - 2f * PADDING;
        float scale = Math.min(maxW / bitmap.getWidth(), maxH / bitmap.getHeight());
        float w = bitmap.getWidth() * scale;
        float h = bitmap.getHeight() * scale;
        IMAGE.set(area.centerX() - w / 2f, area.centerY() - h / 2f,
                area.centerX() + w / 2f, area.centerY() + h / 2f);
        canvas.drawBitmap(bitmap, null, IMAGE, BITMAP_PAINT);
    }
}
