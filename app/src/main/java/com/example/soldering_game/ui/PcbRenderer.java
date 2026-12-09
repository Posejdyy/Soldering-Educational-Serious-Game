package com.example.soldering_game.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import com.example.soldering_game.core.Assets;
import com.example.soldering_game.model.BoardSlot;
import com.example.soldering_game.model.PcbBoard;

/**
 * Rysuje płytkę PCB wraz ze ścieżkami, polami na elementy (sitodruk ze SYMBOLAMI schematowymi),
 * padami i ułożonymi elementami. Rysuje w układzie płytki - wywołujący robi wcześniej
 * {@code canvas.translate()} do miejsca, w którym płytka ma się znaleźć. Ten sam renderer
 * posłuży w etapie lutowania.
 *
 * <p>Symbole na sitodruku: dioda (trójkąt z kreską katody), rezystor (prostokąt, norma IEC),
 * kondensator elektrolityczny (płytka prosta "+" i wygięta "-") oraz cewka (szereg zwojów).
 * Każdy symbol jest obrócony zgodnie z wymaganą orientacją pola, więc pokazuje graczowi,
 * jak ma ustawić element. Po ułożeniu elementu symbol znika, a w jego miejscu widać element.
 */
public final class PcbRenderer {

    private final Assets assets;

    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tracePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint symbolPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = Gfx.textPaint(28f, Palette.SILKSCREEN, true, Paint.Align.CENTER);
    private final Paint signPaint = Gfx.textPaint(30f, Palette.SILKSCREEN, true, Paint.Align.CENTER);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    public PcbRenderer(Assets assets) {
        this.assets = assets;

        fill.setStyle(Paint.Style.FILL);

        tracePaint.setStyle(Paint.Style.STROKE);
        tracePaint.setStrokeWidth(12f);
        tracePaint.setStrokeCap(Paint.Cap.ROUND);
        tracePaint.setStrokeJoin(Paint.Join.ROUND);
        tracePaint.setColor(Palette.COPPER_DARK);

        symbolPaint.setStyle(Paint.Style.STROKE);
        symbolPaint.setStrokeWidth(4f);
        symbolPaint.setStrokeCap(Paint.Cap.ROUND);
        symbolPaint.setStrokeJoin(Paint.Join.ROUND);
        symbolPaint.setColor(Palette.SILKSCREEN);

        dashPaint.setStyle(Paint.Style.STROKE);
        dashPaint.setStrokeWidth(3f);
        dashPaint.setColor(0xAAEFEFE6);
        dashPaint.setPathEffect(new DashPathEffect(new float[]{16f, 10f}, 0f));
    }

    /**
     * @param highlight      pole podświetlane podczas przeciągania (może być null)
     * @param highlightValid true = zielone (można upuścić), false = czerwone
     */
    public void draw(Canvas canvas, PcbBoard board, BoardSlot highlight, boolean highlightValid) {
        draw(canvas, board, highlight, highlightValid, true);
    }

    /**
     * @param markings false = płytka "bez opisu" (poziomy ze schematem): bez symboli, stref
     *                 upuszczania i nazw elementów - widać tylko ścieżki, pady i ułożone elementy
     */
    public void draw(Canvas canvas, PcbBoard board, BoardSlot highlight, boolean highlightValid,
                     boolean markings) {
        drawBase(canvas, board);
        drawTraces(canvas, board);
        if (markings) {
            for (BoardSlot slot : board.getSlots()) {
                drawFootprint(canvas, slot);
            }
        }
        if (highlight != null && markings) {
            drawHighlight(canvas, highlight, highlightValid);
        }
        for (BoardSlot slot : board.getSlots()) {
            drawPads(canvas, slot);
        }
        for (BoardSlot slot : board.getSlots()) {
            if (slot.isOccupied()) {
                ComponentIcon.draw(canvas, assets, slot.getOccupant().getType(),
                        slot.getCenterX(), slot.getCenterY(), 1f, slot.getOccupant().getRotationDeg());
            }
        }
    }

    private void drawBase(Canvas canvas, PcbBoard board) {
        rect.set(0f, 0f, board.getWidth(), board.getHeight());

        // TODO(grafika): docelowa tekstura płytki (assets/pcb/board.png) zastąpi poniższy rysunek.
        Bitmap bitmap = assets.getBitmap(Assets.PCB_BOARD);
        if (bitmap != null) {
            canvas.drawBitmap(bitmap, null, rect, bitmapPaint);
            return;
        }

        Gfx.roundRect(canvas, rect, 28f, Palette.PCB_GREEN, Palette.PCB_GREEN_DARK, 8f);
        // Otwory montażowe w rogach
        float inset = 38f;
        float[] xs = {inset, board.getWidth() - inset};
        float[] ys = {inset, board.getHeight() - inset};
        for (float x : xs) {
            for (float y : ys) {
                fill.setColor(Palette.COPPER);
                canvas.drawCircle(x, y, 18f, fill);
                fill.setColor(Palette.PCB_GREEN_DARK);
                canvas.drawCircle(x, y, 10f, fill);
            }
        }
    }

    private void drawTraces(Canvas canvas, PcbBoard board) {
        for (float[] points : board.getTraces()) {
            if (points.length < 4) {
                continue;
            }
            path.reset();
            path.moveTo(points[0], points[1]);
            for (int i = 2; i + 1 < points.length; i += 2) {
                path.lineTo(points[i], points[i + 1]);
            }
            canvas.drawPath(path, tracePaint);
        }
    }

    /** Sitodruk: oznaczenie pola (D1/R1/C1/L1), strefa upuszczania i symbol elementu. */
    private void drawFootprint(Canvas canvas, BoardSlot slot) {
        float cx = slot.getCenterX();
        float cy = slot.getCenterY();
        float halfW = slot.getWidth() / 2f;
        float halfH = slot.getHeight() / 2f;

        if (!slot.isOccupied()) {
            rect.set(cx - halfW, cy - halfH, cx + halfW, cy + halfH);
            canvas.drawRoundRect(rect, 18f, 18f, dashPaint);

            // Symbol rysujemy "poziomo", a canvas obracamy o wymaganą orientację pola.
            canvas.save();
            canvas.rotate(slot.getRequiredRotationDeg(), cx, cy);
            drawSymbol(canvas, slot);
            canvas.restore();
            drawPolaritySigns(canvas, slot);
        }

        Gfx.centeredText(canvas, slot.getLabel(), cx, cy - halfH - 20f, labelPaint);
    }

    private void drawSymbol(Canvas canvas, BoardSlot slot) {
        switch (slot.getAcceptedType()) {
            case DIODE:
                drawDiodeSymbol(canvas, slot);
                break;
            case RESISTOR:
                drawResistorSymbol(canvas, slot);
                break;
            case CAPACITOR:
                drawCapacitorSymbol(canvas, slot);
                break;
            case INDUCTOR:
            default:
                drawInductorSymbol(canvas, slot);
                break;
        }
    }

    /** Dioda: trójkąt (anoda po lewej) i kreska katody po prawej. */
    private void drawDiodeSymbol(Canvas canvas, BoardSlot slot) {
        float cx = slot.getCenterX();
        float cy = slot.getCenterY();
        float offset = slot.getPadOffset();
        canvas.drawLine(cx - offset, cy, cx - 18f, cy, symbolPaint);
        canvas.drawLine(cx + 18f, cy, cx + offset, cy, symbolPaint);

        path.reset();
        path.moveTo(cx - 18f, cy - 22f);
        path.lineTo(cx - 18f, cy + 22f);
        path.lineTo(cx + 18f, cy);
        path.close();
        canvas.drawPath(path, symbolPaint);
        canvas.drawLine(cx + 18f, cy - 22f, cx + 18f, cy + 22f, symbolPaint);
    }

    /** Rezystor: prostokąt (symbol wg normy IEC / PN-EN). */
    private void drawResistorSymbol(Canvas canvas, BoardSlot slot) {
        float cx = slot.getCenterX();
        float cy = slot.getCenterY();
        float offset = slot.getPadOffset();
        canvas.drawLine(cx - offset, cy, cx - 32f, cy, symbolPaint);
        canvas.drawLine(cx + 32f, cy, cx + offset, cy, symbolPaint);
        rect.set(cx - 32f, cy - 14f, cx + 32f, cy + 14f);
        canvas.drawRect(rect, symbolPaint);
    }

    /**
     * Kondensator elektrolityczny (spolaryzowany): płytka prosta to plus (po prawej),
     * wygięta to minus (po lewej) - zgodnie z oznaczeniem na ikonie elementu.
     */
    private void drawCapacitorSymbol(Canvas canvas, BoardSlot slot) {
        float cx = slot.getCenterX();
        float cy = slot.getCenterY();
        float offset = slot.getPadOffset();
        canvas.drawLine(cx - offset, cy, cx - 8f, cy, symbolPaint);
        canvas.drawLine(cx + 8f, cy, cx + offset, cy, symbolPaint);
        // Płytka dodatnia (prosta)
        canvas.drawLine(cx + 8f, cy - 22f, cx + 8f, cy + 22f, symbolPaint);
        // Płytka ujemna (wygięta w lewo)
        rect.set(cx - 8f, cy - 30f, cx + 52f, cy + 30f);
        canvas.drawArc(rect, 140f, 80f, false, symbolPaint);
    }

    /** Cewka: cztery zwoje (półkola). */
    private void drawInductorSymbol(Canvas canvas, BoardSlot slot) {
        float cx = slot.getCenterX();
        float cy = slot.getCenterY();
        float offset = slot.getPadOffset();
        float loopWidth = 24f;
        int loops = 4;
        float startX = cx - loops * loopWidth / 2f;
        float endX = cx + loops * loopWidth / 2f;
        canvas.drawLine(cx - offset, cy, startX, cy, symbolPaint);
        canvas.drawLine(endX, cy, cx + offset, cy, symbolPaint);
        for (int i = 0; i < loops; i++) {
            rect.set(startX + i * loopWidth, cy - 12f, startX + (i + 1) * loopWidth, cy + 12f);
            canvas.drawArc(rect, 180f, 180f, false, symbolPaint);
        }
    }

    /** Znaki "+" i "-" przy kondensatorze - rysowane prosto (nie obracane), ale w obróconych miejscach. */
    private void drawPolaritySigns(Canvas canvas, BoardSlot slot) {
        if (slot.getAcceptedType() != com.example.soldering_game.model.ComponentType.CAPACITOR) {
            return;
        }
        double angle = Math.toRadians(slot.getRequiredRotationDeg());
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        drawRotatedSign(canvas, slot, "+", 24f, -36f, cos, sin);
        drawRotatedSign(canvas, slot, "−", -22f, -36f, cos, sin);
    }

    private void drawRotatedSign(Canvas canvas, BoardSlot slot, String sign,
                                 float dx, float dy, float cos, float sin) {
        float x = slot.getCenterX() + dx * cos - dy * sin;
        float y = slot.getCenterY() + dx * sin + dy * cos;
        Gfx.centeredText(canvas, sign, x, y, signPaint);
    }

    private void drawHighlight(Canvas canvas, BoardSlot slot, boolean valid) {
        float margin = PcbBoard.SNAP_MARGIN;
        rect.set(slot.getCenterX() - slot.getWidth() / 2f - margin,
                slot.getCenterY() - slot.getHeight() / 2f - margin,
                slot.getCenterX() + slot.getWidth() / 2f + margin,
                slot.getCenterY() + slot.getHeight() / 2f + margin);
        Gfx.roundRect(canvas, rect, 24f, valid ? 0x5534D399 : 0x55EF4444, 0, 0f);
    }

    private void drawPads(Canvas canvas, BoardSlot slot) {
        for (int i = 0; i < 2; i++) {
            fill.setColor(Palette.COPPER);
            canvas.drawCircle(slot.getPadX(i), slot.getPadY(i), 15f, fill);
            fill.setColor(Palette.PCB_GREEN_DARK);
            canvas.drawCircle(slot.getPadX(i), slot.getPadY(i), 6f, fill);
        }
    }
}
