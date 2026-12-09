package com.example.soldering_game.phase;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.Layout;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.ui.CircuitBackground;
import com.example.soldering_game.ui.Gfx;
import com.example.soldering_game.ui.Palette;
import com.example.soldering_game.ui.Texts;
import com.example.soldering_game.ui.UiButton;
import com.example.soldering_game.ui.WrappedText;

/**
 * Krok 0: "Pigułka wiedzy - jak lutować?". Pierwszy ekran trybu pełnego. Trzy krótkie bloki:
 * temperatura grota dla obu rodzajów cyny, kolejność i czasy lutowania (z animowaną osią czasu)
 * oraz jak wygląda dobry lut. Treść pochodzi z {@link Texts} - łatwo ją zmienić.
 *
 * <p>Zasady (źródła: SparkFun, Adafruit, MG Chemicals, Indium): grzejemy pad i nóżkę razem
 * (do ok. 2 s), cynę przykładamy do nagrzanego styku, a nie do grota, najpierw zdejmujemy
 * cynę, potem lutownicę, a element nie może się poruszyć, dopóki cyna nie zastygnie.
 */
public final class KnowledgePillPhase extends GamePhase {

    private static final float W = GameContext.WORLD_WIDTH;

    // Oś czasu: proporcje odcinków (grzanie, cyna, zdejmowanie, stygnięcie) i ich kolory.
    private static final float[] SEGMENT_UNITS = {2f, 2f, 1.2f, 1.5f};
    private static final int[] SEGMENT_COLORS = {0xFFE0802A, 0xFFB8C4CC, 0xFF3B82F6, 0xFF2A9D63};
    private static final float TIMELINE_X = 50f;
    private static final float TIMELINE_WIDTH = 620f;
    private static final float TIMELINE_Y = 905f;
    private static final float TIMELINE_HEIGHT = 50f;
    private static final float TIMELINE_GAP = 3f;
    private static final float LOOP_SECONDS = 6f;

    private static final float FIRST_ROW_Y = 525f;
    private static final float ROW_HEIGHT = 88f;

    private final CircuitBackground background = new CircuitBackground(W, GameContext.WORLD_HEIGHT, 11L);

    private final RectF temperaturePanel = new RectF(30f, 120f, 690f, 440f);
    private final RectF leadedBox = new RectF(50f, 190f, 350f, 340f);
    private final RectF leadFreeBox = new RectF(370f, 190f, 670f, 340f);
    private final RectF stepsPanel = new RectF(30f, 460f, 690f, 1060f);
    private final RectF goodJointPanel = new RectF(30f, 1080f, 690f, 1255f);
    private final RectF chip = new RectF();
    private final RectF[] segments = new RectF[SEGMENT_UNITS.length];

    private final Paint titlePaint = Gfx.textPaint(38f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint headerPaint = Gfx.textPaint(30f, Palette.WARNING, true, Paint.Align.LEFT);
    private final Paint tempPaint = Gfx.textPaint(46f, Palette.WARNING, true, Paint.Align.CENTER);
    private final Paint numberPaint = Gfx.textPaint(26f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint chipPaint = Gfx.textPaint(20f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint segmentLightPaint = Gfx.textPaint(18f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint segmentDarkPaint = Gfx.textPaint(18f, 0xFF1B2733, true, Paint.Align.CENTER);
    private final Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final WrappedText leadedName = boxText(Texts.PILL_LEADED_NAME);
    private final WrappedText leadFreeName = boxText(Texts.PILL_LEADFREE_NAME);
    private final WrappedText temperatureNote = new WrappedText(Texts.PILL_TEMP_NOTE,
            Gfx.wrapPaint(22f, Palette.TEXT_SECONDARY), 620, Layout.Alignment.ALIGN_NORMAL);
    private final WrappedText[] stepTexts = new WrappedText[Texts.PILL_STEPS.length];
    private final WrappedText timelineNote = new WrappedText(Texts.PILL_TIMELINE_NOTE,
            Gfx.wrapPaint(22f, Palette.TEXT_SECONDARY), 620, Layout.Alignment.ALIGN_NORMAL);
    private final WrappedText goodJointText = new WrappedText(Texts.PILL_GOOD_BODY,
            Gfx.wrapPaint(24f, Palette.TEXT_PRIMARY), 620, Layout.Alignment.ALIGN_NORMAL);

    private final UiButton nextButton;
    private float elapsedSeconds;

    public KnowledgePillPhase(GameContext ctx, PhaseMachine machine) {
        super(ctx, machine);

        for (int i = 0; i < stepTexts.length; i++) {
            stepTexts[i] = new WrappedText(Texts.PILL_STEPS[i],
                    Gfx.wrapPaint(24f, Palette.TEXT_PRIMARY), 420, Layout.Alignment.ALIGN_NORMAL);
        }

        float totalUnits = 0f;
        for (float units : SEGMENT_UNITS) {
            totalUnits += units;
        }
        float x = TIMELINE_X;
        for (int i = 0; i < segments.length; i++) {
            float width = TIMELINE_WIDTH * SEGMENT_UNITS[i] / totalUnits;
            segments[i] = new RectF(x, TIMELINE_Y, x + width - TIMELINE_GAP, TIMELINE_Y + TIMELINE_HEIGHT);
            x += width;
        }

        circlePaint.setStyle(Paint.Style.FILL);
        circlePaint.setColor(Palette.ACCENT);
        markerPaint.setStyle(Paint.Style.STROKE);
        markerPaint.setStrokeWidth(4f);
        markerPaint.setStrokeCap(Paint.Cap.ROUND);
        markerPaint.setColor(Palette.TEXT_PRIMARY);

        nextButton = new UiButton(110f, 1290f, 500f, 110f, Texts.BTN_PILL_NEXT, Palette.ACCENT,
                () -> machine.change(new InfographicPhase(ctx, machine)));
    }

    private static WrappedText boxText(String text) {
        return new WrappedText(text, Gfx.wrapPaint(22f, Palette.TEXT_PRIMARY), 270, Layout.Alignment.ALIGN_CENTER);
    }

    @Override
    public void update(float deltaSeconds) {
        elapsedSeconds += deltaSeconds;
    }

    @Override
    public void render(Canvas canvas) {
        background.draw(canvas);
        Gfx.centeredText(canvas, Texts.PILL_TITLE, W / 2f, 70f, titlePaint);

        drawTemperaturePanel(canvas);
        drawStepsPanel(canvas);
        drawGoodJointPanel(canvas);
        nextButton.draw(canvas);
    }

    private void drawTemperaturePanel(Canvas canvas) {
        Gfx.roundRect(canvas, temperaturePanel, 24f, Palette.PANEL, Palette.PANEL_BORDER, 3f);
        Gfx.centeredText(canvas, Texts.PILL_TEMP_HEADER,
                temperaturePanel.left + 24f, temperaturePanel.top + 40f, headerPaint);

        drawTemperatureBox(canvas, leadedBox, leadedName, Texts.PILL_LEADED_TEMP);
        drawTemperatureBox(canvas, leadFreeBox, leadFreeName, Texts.PILL_LEADFREE_TEMP);

        temperatureNote.draw(canvas, temperaturePanel.left + 20f, 354f);
    }

    private void drawTemperatureBox(Canvas canvas, RectF box, WrappedText name, String temperature) {
        Gfx.roundRect(canvas, box, 20f, 0x22FFFFFF, Palette.PANEL_BORDER, 3f);
        name.draw(canvas, box.left + 15f, box.top + 12f);
        Gfx.centeredText(canvas, temperature, box.centerX(), box.bottom - 40f, tempPaint);
    }

    private void drawStepsPanel(Canvas canvas) {
        Gfx.roundRect(canvas, stepsPanel, 24f, Palette.PANEL, Palette.PANEL_BORDER, 3f);
        Gfx.centeredText(canvas, Texts.PILL_STEPS_HEADER,
                stepsPanel.left + 24f, stepsPanel.top + 40f, headerPaint);

        for (int i = 0; i < stepTexts.length; i++) {
            float rowTop = FIRST_ROW_Y + i * ROW_HEIGHT;
            canvas.drawCircle(70f, rowTop + 34f, 22f, circlePaint);
            Gfx.centeredText(canvas, String.valueOf(i + 1), 70f, rowTop + 34f, numberPaint);
            stepTexts[i].draw(canvas, 110f, rowTop + 4f);

            chip.set(540f, rowTop + 14f, 675f, rowTop + 54f);
            Gfx.roundRect(canvas, chip, 20f, 0x33FFFFFF, Palette.PANEL_BORDER, 2f);
            Gfx.centeredText(canvas, Texts.PILL_STEP_CHIPS[i], chip.centerX(), chip.centerY(), chipPaint);
        }

        drawTimeline(canvas);
        timelineNote.draw(canvas, TIMELINE_X, TIMELINE_Y + TIMELINE_HEIGHT + 14f);
    }

    /** Pasek czasu z przesuwającym się znacznikiem: grzanie → cyna → zdjęcie cyny i grota → stygnięcie. */
    private void drawTimeline(Canvas canvas) {
        for (int i = 0; i < segments.length; i++) {
            Gfx.roundRect(canvas, segments[i], 10f, SEGMENT_COLORS[i], 0, 0f);
            Paint labelPaint = i == 1 ? segmentDarkPaint : segmentLightPaint;
            Gfx.centeredText(canvas, Texts.PILL_TIMELINE_LABELS[i],
                    segments[i].centerX(), segments[i].centerY(), labelPaint);
        }
        float progress = (elapsedSeconds % LOOP_SECONDS) / LOOP_SECONDS;
        float markerX = TIMELINE_X + TIMELINE_WIDTH * progress;
        canvas.drawLine(markerX, TIMELINE_Y - 10f, markerX, TIMELINE_Y + TIMELINE_HEIGHT + 10f, markerPaint);
        canvas.drawCircle(markerX, TIMELINE_Y - 12f, 7f, circlePaint);
    }

    private void drawGoodJointPanel(Canvas canvas) {
        Gfx.roundRect(canvas, goodJointPanel, 24f, Palette.PANEL, Palette.PANEL_BORDER, 3f);
        Gfx.centeredText(canvas, Texts.PILL_GOOD_HEADER,
                goodJointPanel.left + 24f, goodJointPanel.top + 40f, headerPaint);
        goodJointText.draw(canvas, goodJointPanel.left + 20f, goodJointPanel.top + 68f);
    }

    @Override
    public void onTouchDown(float x, float y) {
        nextButton.onTouchDown(x, y);
    }

    @Override
    public void onTouchMove(float x, float y) {
        nextButton.onTouchMove(x, y);
    }

    @Override
    public void onTouchUp(float x, float y) {
        nextButton.onTouchUp(x, y);
    }

    @Override
    public void onTouchCancel() {
        nextButton.onTouchCancel();
    }
}
