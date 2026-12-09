package com.example.soldering_game.ui;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.example.soldering_game.model.JointQuality;
import com.example.soldering_game.model.SolderJoint;

/**
 * Rysuje pady do zlutowania: miedź, podpowiedź "dotknij mnie", żar nagrzewanego pada, cynę
 * (rosnącą w trakcie podawania i końcowy wygląd luta zależny od jakości), grot lutownicy
 * oraz drut cyny. Rysuje w układzie płytki (jak {@link PcbRenderer}).
 *
 * <p>TODO(grafika): tu można podmienić rysunki kodem na sprite'y (np. assets/solder/*.png).
 */
public final class SolderRenderer {

    private static final float PAD_RADIUS = 18f;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SolderRenderer() {
        fill.setStyle(Paint.Style.FILL);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
    }

    /**
     * @param animTime czas animacji w sekundach (pulsowanie podpowiedzi)
     * @param hintPads true = pulsujący pierścień na padach, które jeszcze wymagają lutowania
     */
    public void drawJoint(Canvas canvas, SolderJoint joint, float animTime, boolean hintPads) {
        float x = joint.getX();
        float y = joint.getY();
        JointQuality quality = joint.getQuality();

        drawPad(canvas, x, y, quality);

        if (hintPads && !quality.isGood() && !joint.isIronOn()) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(animTime * 4f);
            stroke.setStrokeWidth(3f);
            stroke.setColor(0xFFFFFFFF);
            stroke.setAlpha((int) (70 + 150 * pulse));
            canvas.drawCircle(x, y, 27f + 3f * pulse, stroke);
        }

        if (joint.isIronOn()) {
            drawHeatGlow(canvas, joint);
            if (joint.getSolderSeconds() > 0f) {
                drawSolderBlob(canvas, x, y, 13f + 6f * joint.getSolderSeconds(), true);
            }
            return;
        }

        switch (quality) {
            case GOOD:
                drawSolderBlob(canvas, x, y, 25f, true);
                drawMark(canvas, x + 26f, y - 26f, true);
                break;
            case TOO_LITTLE:
                drawSolderBlob(canvas, x, y, 10f, false);
                drawMark(canvas, x + 26f, y - 26f, false);
                break;
            case TOO_MUCH:
                drawSolderBlob(canvas, x, y, 40f, true);
                drawMark(canvas, x + 34f, y - 34f, false);
                break;
            case BURNED:
                drawMark(canvas, x + 26f, y - 26f, false);
                break;
            case NONE:
            default:
                break;
        }
    }

    private void drawPad(Canvas canvas, float x, float y, JointQuality quality) {
        if (quality == JointQuality.BURNED) {
            // Spalony pad: ciemny, zwęglony, z odspojoną miedzią.
            fill.setColor(0xFF2A1A10);
            canvas.drawCircle(x, y, PAD_RADIUS + 5f, fill);
            stroke.setStrokeWidth(4f);
            stroke.setColor(0xFF5B3A1E);
            stroke.setAlpha(255);
            canvas.drawCircle(x, y, PAD_RADIUS + 5f, stroke);
            fill.setColor(0xFF0C0806);
            canvas.drawCircle(x, y, 7f, fill);
            return;
        }
        fill.setColor(Palette.COPPER);
        canvas.drawCircle(x, y, PAD_RADIUS, fill);
        fill.setColor(Palette.PCB_GREEN_DARK);
        canvas.drawCircle(x, y, 7f, fill);
    }

    /** Żar wokół nagrzewanego pada: im dłużej grzejemy, tym czerwieńsza i większa poświata. */
    private void drawHeatGlow(Canvas canvas, SolderJoint joint) {
        float f = Math.min(1f, joint.getHeatSeconds() / SolderJoint.HEAT_BURN_SECONDS);
        int red = joint.getHeatSeconds() > SolderJoint.HEAT_WARNING_SECONDS ? 0xEF4444 : 0xFF9F2E;
        fill.setColor((int) (60 + 120 * f) << 24 | red);
        canvas.drawCircle(joint.getX(), joint.getY(), 30f + 14f * f, fill);
        fill.setColor((int) (50 + 90 * f) << 24 | red);
        canvas.drawCircle(joint.getX(), joint.getY(), 22f + 8f * f, fill);
    }

    /** Kropla cyny: srebrna z jasnym refleksem (błyszcząca) albo matowa, szara. */
    private void drawSolderBlob(Canvas canvas, float x, float y, float r, boolean shiny) {
        fill.setColor(shiny ? 0xFFB8BEC8 : 0xFF858A92);
        canvas.drawCircle(x, y, r, fill);
        stroke.setStrokeWidth(2.5f);
        stroke.setColor(shiny ? 0xFF7C838E : 0xFF5F646B);
        stroke.setAlpha(255);
        canvas.drawCircle(x, y, r, stroke);
        if (shiny) {
            fill.setColor(0xFFDDE2E9);
            canvas.drawCircle(x, y, r * 0.68f, fill);
            fill.setColor(0xFFF4F6F9);
            canvas.drawCircle(x - r * 0.2f, y - r * 0.2f, r * 0.34f, fill);
            fill.setColor(0xFFFFFFFF);
            canvas.drawCircle(x - r * 0.3f, y - r * 0.32f, r * 0.12f, fill);
        }
    }

    /** Ptaszek (dobry lut) albo krzyżyk (zły) - bez tekstu, czytelne bez znajomości języka. */
    private void drawMark(Canvas canvas, float x, float y, boolean good) {
        fill.setColor(good ? 0xFF1F9D55 : 0xFFC8473F);
        canvas.drawCircle(x, y, 12f, fill);
        stroke.setStrokeWidth(3.5f);
        stroke.setColor(0xFFFFFFFF);
        stroke.setAlpha(255);
        if (good) {
            canvas.drawLine(x - 5f, y, x - 1.5f, y + 4f, stroke);
            canvas.drawLine(x - 1.5f, y + 4f, x + 5.5f, y - 4f, stroke);
        } else {
            canvas.drawLine(x - 4.5f, y - 4.5f, x + 4.5f, y + 4.5f, stroke);
            canvas.drawLine(x - 4.5f, y + 4.5f, x + 4.5f, y - 4.5f, stroke);
        }
    }

    /** Grot lutownicy przyłożony do pada od prawej góry; rozgrzany grot świeci na pomarańczowo. */
    public void drawIron(Canvas canvas, SolderJoint joint) {
        float x = joint.getX();
        float y = joint.getY();
        float dir = 0.7071f;
        stroke.setAlpha(255);

        // Rączka i korpus (od końcówki w górę prawo)
        stroke.setStrokeWidth(30f);
        stroke.setColor(0xFF1F2937);
        canvas.drawLine(x + 130f * dir, y - 130f * dir, x + 300f * dir, y - 300f * dir, stroke);
        stroke.setStrokeWidth(20f);
        stroke.setColor(0xFF4B5563);
        canvas.drawLine(x + 58f * dir, y - 58f * dir, x + 130f * dir, y - 130f * dir, stroke);
        // Końcówka (grot)
        stroke.setStrokeWidth(11f);
        stroke.setColor(joint.isHotEnough() ? 0xFFFF9F2E : 0xFFE5E7EB);
        canvas.drawLine(x + 8f * dir, y - 8f * dir, x + 58f * dir, y - 58f * dir, stroke);
    }

    /** Drut cyny dotykający pada od lewej góry (rysowany podczas podawania cyny). */
    public void drawSolderWire(Canvas canvas, SolderJoint joint) {
        float x = joint.getX();
        float y = joint.getY();
        float dir = 0.7071f;
        stroke.setAlpha(255);
        stroke.setStrokeWidth(7f);
        stroke.setColor(0xFFD1D5DB);
        canvas.drawLine(x - 14f * dir, y - 14f * dir, x - 150f * dir, y - 150f * dir, stroke);
        stroke.setStrokeWidth(3f);
        stroke.setColor(0xFF9CA3AF);
        canvas.drawLine(x - 40f * dir, y - 40f * dir, x - 150f * dir, y - 150f * dir, stroke);
    }
}
