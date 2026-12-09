package com.example.soldering_game.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.example.soldering_game.core.Assets;
import com.example.soldering_game.model.ComponentType;

/**
 * Rysuje ikonę elementu (widok z góry), wyśrodkowaną w (cx, cy).
 *
 * <p><b>Miejsce na grafiki:</b> jeśli w assets istnieje plik elementu (stałe
 * {@code Assets.COMPONENT_*}), rysowany jest on w rozmiarze logicznym z {@link #widthOf} x
 * {@link #heightOf}. W przeciwnym razie ikona jest rysowana kodem. Orientacja domyślna:
 * katoda diody (pasek) po prawej, minus kondensatora (jasny pasek) po lewej;
 * rezystor i cewka nie mają biegunowości.
 */
public final class ComponentIcon {

    private static final Paint BITMAP_PAINT = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint STROKE = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint SYMBOL = Gfx.textPaint(34f, 0xFF1E3A8A, true, Paint.Align.CENTER);
    private static final RectF TMP = new RectF();

    static {
        FILL.setStyle(Paint.Style.FILL);
        STROKE.setStyle(Paint.Style.STROKE);
        STROKE.setStrokeCap(Paint.Cap.ROUND);
    }

    private ComponentIcon() {
    }

    /** Szerokość ikony w jednostkach świata (dla scale = 1). */
    public static float widthOf(ComponentType type) {
        return type == ComponentType.CAPACITOR ? 110f : 170f;
    }

    /** Wysokość ikony w jednostkach świata (dla scale = 1). */
    public static float heightOf(ComponentType type) {
        switch (type) {
            case CAPACITOR:
                return 110f;
            case RESISTOR:
                return 40f;
            case TRANSFORMER:
                return 70f;
            default:
                return 56f;
        }
    }

    private static String assetPathOf(ComponentType type) {
        switch (type) {
            case DIODE:
                return Assets.COMPONENT_DIODE;
            case RESISTOR:
                return Assets.COMPONENT_RESISTOR;
            case CAPACITOR:
                return Assets.COMPONENT_CAPACITOR;
            case TRANSFORMER:
                return Assets.COMPONENT_TRANSFORMER;
            default:
                return Assets.COMPONENT_INDUCTOR;
        }
    }

    /**
     * @param rotationDeg obrót zgodnie z ruchem wskazówek zegara wokół środka ikony
     *                    (0 = orientacja domyślna)
     */
    public static void draw(Canvas canvas, Assets assets, ComponentType type,
                            float cx, float cy, float scale, float rotationDeg) {
        canvas.save();
        canvas.rotate(rotationDeg, cx, cy);
        drawUnrotated(canvas, assets, type, cx, cy, scale);
        canvas.restore();
    }

    private static void drawUnrotated(Canvas canvas, Assets assets, ComponentType type,
                                      float cx, float cy, float scale) {
        // TODO(grafika): tutaj podpinamy docelowe sprite'y elementów.
        Bitmap bitmap = assets.getBitmap(assetPathOf(type));
        if (bitmap != null) {
            float w = widthOf(type) * scale;
            float h = heightOf(type) * scale;
            TMP.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f);
            canvas.drawBitmap(bitmap, null, TMP, BITMAP_PAINT);
            return;
        }

        switch (type) {
            case DIODE:
                drawDiode(canvas, cx, cy, scale);
                break;
            case RESISTOR:
                drawResistor(canvas, cx, cy, scale);
                break;
            case CAPACITOR:
                drawCapacitor(canvas, cx, cy, scale);
                break;
            case TRANSFORMER:
                drawTransformer(canvas, cx, cy, scale);
                break;
            case INDUCTOR:
            default:
                drawInductor(canvas, cx, cy, scale);
                break;
        }
    }

    /** Wyprowadzenia osiowe (dioda, rezystor, cewka). */
    private static void drawLeads(Canvas canvas, float cx, float cy, float s) {
        STROKE.setColor(0xFFB8BEC4);
        STROKE.setStrokeWidth(6f * s);
        canvas.drawLine(cx - 80f * s, cy, cx + 80f * s, cy, STROKE);
    }

    private static void drawDiode(Canvas canvas, float cx, float cy, float s) {
        drawLeads(canvas, cx, cy, s);
        // Obudowa
        FILL.setColor(0xFF23262B);
        TMP.set(cx - 45f * s, cy - 20f * s, cx + 45f * s, cy + 20f * s);
        canvas.drawRoundRect(TMP, 8f * s, 8f * s, FILL);
        // Pasek katody (prawa strona)
        FILL.setColor(0xFFD9DCE0);
        TMP.set(cx + 22f * s, cy - 20f * s, cx + 34f * s, cy + 20f * s);
        canvas.drawRect(TMP, FILL);
    }

    private static void drawResistor(Canvas canvas, float cx, float cy, float s) {
        drawLeads(canvas, cx, cy, s);
        // Korpus
        FILL.setColor(0xFFD8B98A);
        TMP.set(cx - 44f * s, cy - 14f * s, cx + 44f * s, cy + 14f * s);
        canvas.drawRoundRect(TMP, 10f * s, 10f * s, FILL);
        // Paski kodu barwnego: brązowy, czarny, czerwony ... złoty (tolerancja)
        drawBand(canvas, cx - 30f * s, cy, s, 0xFF7B4A1E);
        drawBand(canvas, cx - 14f * s, cy, s, 0xFF111111);
        drawBand(canvas, cx + 2f * s, cy, s, 0xFFC0392B);
        drawBand(canvas, cx + 28f * s, cy, s, 0xFFC9A24B);
    }

    private static void drawBand(Canvas canvas, float x, float cy, float s, int color) {
        FILL.setColor(color);
        TMP.set(x, cy - 14f * s, x + 7f * s, cy + 14f * s);
        canvas.drawRect(TMP, FILL);
    }

    private static void drawInductor(Canvas canvas, float cx, float cy, float s) {
        drawLeads(canvas, cx, cy, s);
        // Rdzeń
        FILL.setColor(0xFF3F4756);
        TMP.set(cx - 44f * s, cy - 16f * s, cx + 44f * s, cy + 16f * s);
        canvas.drawRoundRect(TMP, 8f * s, 8f * s, FILL);
        // Uzwojenie z miedzianego drutu (skośne zwoje)
        STROKE.setColor(0xFFD08A3E);
        STROKE.setStrokeWidth(6f * s);
        for (int i = 0; i < 7; i++) {
            float x = cx - 36f * s + i * 12f * s;
            canvas.drawLine(x - 4f * s, cy - 21f * s, x + 4f * s, cy + 21f * s, STROKE);
        }
    }

    /** Transformator: obudowa z symbolem dwóch uzwojeń i rdzenia (czytelny w każdym obrocie). */
    private static void drawTransformer(Canvas canvas, float cx, float cy, float s) {
        drawLeads(canvas, cx, cy, s);
        FILL.setColor(0xFF3B4A5C);
        TMP.set(cx - 50f * s, cy - 35f * s, cx + 50f * s, cy + 35f * s);
        canvas.drawRoundRect(TMP, 10f * s, 10f * s, FILL);
        STROKE.setColor(0xFFE2E8F0);
        STROKE.setStrokeWidth(3f * s);
        // Rdzeń: dwie pionowe kreski pośrodku
        canvas.drawLine(cx - 4f * s, cy - 24f * s, cx - 4f * s, cy + 24f * s, STROKE);
        canvas.drawLine(cx + 4f * s, cy - 24f * s, cx + 4f * s, cy + 24f * s, STROKE);
        // Uzwojenia: po trzy półkola z każdej strony
        for (int i = 0; i < 3; i++) {
            float y0 = cy - 24f * s + i * 16f * s;
            TMP.set(cx - 30f * s, y0, cx - 6f * s, y0 + 16f * s);
            canvas.drawArc(TMP, 90f, 180f, false, STROKE);
            TMP.set(cx + 6f * s, y0, cx + 30f * s, y0 + 16f * s);
            canvas.drawArc(TMP, 270f, 180f, false, STROKE);
        }
    }

    private static void drawCapacitor(Canvas canvas, float cx, float cy, float s) {
        float r = 48f * s;
        // Obudowa (widok z góry)
        FILL.setColor(0xFF1E3A8A);
        canvas.drawCircle(cx, cy, r, FILL);
        // Jasny pasek po stronie ujemnej (lewa)
        FILL.setColor(0xFFCBD5E1);
        TMP.set(cx - r, cy - r, cx + r, cy + r);
        canvas.drawArc(TMP, 125f, 110f, false, FILL);
        // Obrys
        STROKE.setColor(0xFF0F1F4D);
        STROKE.setStrokeWidth(3f * s);
        canvas.drawCircle(cx, cy, r, STROKE);
        // Oznaczenia biegunów
        SYMBOL.setTextSize(34f * s);
        SYMBOL.setColor(0xFF1E3A8A);
        Gfx.centeredText(canvas, "−", cx - 38f * s, cy, SYMBOL);
        SYMBOL.setTextSize(30f * s);
        SYMBOL.setColor(0xFFE2E8F0);
        Gfx.centeredText(canvas, "+", cx + 28f * s, cy, SYMBOL);
    }
}
