package com.example.soldering_game.phase;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.Layout;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.SoundSynth;
import com.example.soldering_game.model.JointQuality;
import com.example.soldering_game.model.Levels;
import com.example.soldering_game.model.PcbBoard;
import com.example.soldering_game.model.SolderJoint;
import com.example.soldering_game.model.SolderingConditions;
import com.example.soldering_game.model.SolderingJob;
import com.example.soldering_game.screens.MainMenuScreen;
import com.example.soldering_game.ui.BoardLayout;
import com.example.soldering_game.ui.Gfx;
import com.example.soldering_game.ui.Palette;
import com.example.soldering_game.ui.PcbRenderer;
import com.example.soldering_game.ui.SolderSetupPanel;
import com.example.soldering_game.ui.SolderRenderer;
import com.example.soldering_game.ui.Texts;
import com.example.soldering_game.ui.UiButton;
import com.example.soldering_game.ui.WrappedText;

import java.util.HashMap;
import java.util.Map;

/**
 * Krok 3: mechanika lutowania dotykiem (jednym palcem).
 *
 * <ol>
 *   <li><b>Dotknij pada</b> - grot zostaje przyłożony i pad zaczyna się nagrzewać
 *       (wskaźnik temperatury).</li>
 *   <li>Gdy wskaźnik wejdzie na zielone, <b>przytrzymaj "Cyna"</b> - cyna topi się na gorącym
 *       padzie (wskaźnik ilości cyny). Puść, gdy wskaźnik jest na zielono.</li>
 *   <li><b>"Zdejmij grot"</b> - najpierw przestajemy podawać cynę, potem zdejmujemy grot.</li>
 * </ol>
 * Zasady są zgodne z "Pigułką wiedzy": grzanie 1-2 s, cyna do nagrzanego styku, cyna przed
 * grotem, a zbyt długie grzanie niszczy pad. Cała logika jest w modelu
 * ({@link SolderingJob}); ta klasa tłumaczy dotyk, rysuje płytkę "od spodu" (elementy lekko
 * prześwitują) i pokazuje komunikaty. Po zlutowaniu wszystkich padów pojawia się podsumowanie.
 */
public final class SolderingPhase extends GamePhase {

    private static final float TITLE_MAX_WIDTH = 680f;
    private static final float RESULT_SECONDS = 3.5f;

    private static final float GAUGE_X = 60f;
    private static final float GAUGE_WIDTH = 600f;
    private static final float GAUGE_HEIGHT = 26f;
    private static final float HEAT_GAUGE_Y = 1085f;
    private static final float SOLDER_GAUGE_Y = 1170f;

    private static final int COLOR_BAD_LOW = 0xFF3B82F6;
    private static final int COLOR_OK = 0xFF22C55E;
    private static final int COLOR_BAD_HIGH = 0xFFF97316;
    private static final int COLOR_LOW_SOLDER = 0xFF94A3B8;
    private static final int COLOR_BURNED = 0xFFDC2626;

    private final PcbBoard board;
    private final BoardLayout layout;
    private final SolderSetupPanel setupPanel;
    /** Przycisk u góry ekranu: aktualne warunki i powrót do wyboru (null, gdy wybór wyłączony). */
    private final UiButton setupChip;
    private final boolean markings;
    private final int levelIndex;
    private final String title;
    private final SolderingJob job;
    private final PcbRenderer boardRenderer;
    private final SolderRenderer solderRenderer = new SolderRenderer();
    private final UiButton menuButton;
    /** Przycisk "Następny poziom" - null, gdy to ostatni poziom. */
    private final UiButton nextButton;

    private final RectF panel = new RectF(20f, 975f, 700f, 1420f);
    private final RectF boardOverlay = new RectF();
    private final RectF solderButton = new RectF(40f, 1245f, 420f, 1355f);
    private final RectF liftButton = new RectF(440f, 1245f, 680f, 1355f);
    private final RectF gaugeRect = new RectF();

    private final Paint titlePaint = Gfx.textPaint(44f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint gaugeLabelPaint = Gfx.textPaint(22f, Palette.TEXT_SECONDARY, true, Paint.Align.LEFT);
    private final Paint zoneLabelPaint = Gfx.textPaint(18f, Palette.TEXT_SECONDARY, false, Paint.Align.CENTER);
    private final Paint buttonTextPaint = Gfx.textPaint(30f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint progressPaint = Gfx.textPaint(24f, Palette.TEXT_SECONDARY, true, Paint.Align.CENTER);
    private final Paint bottomViewPaint = Gfx.textPaint(22f, 0xCCEFEFE6, false, Paint.Align.CENTER);
    private final Paint doneTitlePaint = Gfx.textPaint(56f, Palette.GOOD, true, Paint.Align.CENTER);
    private final Paint doneInfoPaint = Gfx.textPaint(28f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint markerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final WrappedText hint = new WrappedText(Texts.SOLDERING_HINT,
            Gfx.wrapPaint(24f, Palette.TEXT_SECONDARY), 640, Layout.Alignment.ALIGN_CENTER);
    /** Komunikaty są stałymi z {@link Texts}, więc cache jest ograniczony i nie alokujemy co klatkę. */
    private final Map<String, WrappedText> statusCache = new HashMap<>();
    private final Map<String, WrappedText> ratingCache = new HashMap<>();

    private boolean feeding;
    private float animTime;
    private boolean finished;

    // Wynik ostatniego luta (pokazywany kilka sekund)
    private String resultText;
    private int resultColor;
    private float resultTimeLeft;

    /** Lutowanie płytki ułożonej przez gracza; po zakończeniu "Następny poziom" zaczyna od układania. */
    public static SolderingPhase forPlacedBoard(GameContext ctx, PhaseMachine machine,
                                                PcbBoard placedBoard, int levelIndex) {
        Runnable next = Levels.hasNext(levelIndex)
                ? () -> machine.change(new PlacementPhase(ctx, machine, levelIndex + 1))
                : null;
        return new SolderingPhase(ctx, machine, placedBoard, levelIndex, next);
    }

    /** Tryb "Tylko Lutowanie": płytka poziomu jest od razu ułożona, a następny poziom też. */
    public static SolderingPhase forAssembledLevel(GameContext ctx, PhaseMachine machine, int levelIndex) {
        Runnable next = Levels.hasNext(levelIndex)
                ? () -> machine.change(forAssembledLevel(ctx, machine, levelIndex + 1))
                : null;
        return new SolderingPhase(ctx, machine, Levels.get(levelIndex).createAssembledBoard(), levelIndex, next);
    }

    private SolderingPhase(GameContext ctx, PhaseMachine machine, PcbBoard assembledBoard,
                           int levelIndex, Runnable onNextLevel) {
        super(ctx, machine);
        this.board = assembledBoard;
        this.layout = BoardLayout.forSoldering(assembledBoard);
        this.levelIndex = levelIndex;
        Levels.LevelDef level = Levels.get(levelIndex);
        this.markings = level.hasBoardMarkings();
        this.title = Texts.levelTitle(level.getNumber(), level.getName());
        Gfx.fitTextSize(titlePaint, title, TITLE_MAX_WIDTH, 44f);
        this.job = new SolderingJob(assembledBoard, ctx.settings().resolveSolderingConditions());
        this.boardRenderer = new PcbRenderer(ctx.assets());
        if (onNextLevel != null) {
            this.nextButton = new UiButton(110f, 1205f, 500f, 90f, Texts.BTN_NEXT_LEVEL, Palette.ACCENT,
                    onNextLevel);
            this.menuButton = new UiButton(110f, 1315f, 500f, 90f, Texts.BTN_BACK_TO_MENU, Palette.NEUTRAL,
                    () -> MainMenuScreen.showAsRoot(ctx));
        } else {
            this.nextButton = null;
            this.menuButton = new UiButton(110f, 1290f, 500f, 110f, Texts.BTN_BACK_TO_MENU, Palette.ACCENT,
                    () -> MainMenuScreen.showAsRoot(ctx));
        }

        // Wybór rodzaju cyny i temperatury grota (każdą część można wyłączyć w Ustawieniach).
        if (ctx.settings().isSolderSetupEnabled()) {
            setupPanel = new SolderSetupPanel(ctx.settings(), this::applySetup);
            setupChip = new UiButton(100f, 100f, 520f, 64f, "", Palette.NEUTRAL, this::reopenSetup);
            setupChip.setMaxTextSize(24f);
            updateChipLabel();
            setupPanel.open();
        } else {
            setupPanel = null;
            setupChip = null;
        }

        markerPaint.setStyle(Paint.Style.FILL);
        boardOverlay.set(0f, 0f, assembledBoard.getWidth(), assembledBoard.getHeight());
    }

    // ---------------------------------------------------------------- wybór cyny i grota

    /** Gracz potwierdził wybór: nowe warunki dla wszystkich padów. */
    private void applySetup() {
        job.setConditions(ctx.settings().resolveSolderingConditions());
        updateChipLabel();
    }

    private void updateChipLabel() {
        SolderingConditions conditions = ctx.settings().resolveSolderingConditions();
        setupChip.setLabel(Texts.solderSetupChip(conditions.getType().getShortName(),
                conditions.getTemperatureC()));
    }

    /** Powrót do wyboru - tylko gdy grot nie jest przyłożony (nie zmieniamy warunków w trakcie luta). */
    private void reopenSetup() {
        if (job.getActive() != null) {
            showResult(Texts.SETUP_BUSY, Palette.WARNING);
            return;
        }
        setupPanel.open();
    }

    private boolean setupOpen() {
        return setupPanel != null && setupPanel.isOpen();
    }

    // ---------------------------------------------------------------- aktualizacja

    @Override
    public void update(float deltaSeconds) {
        animTime += deltaSeconds;
        if (resultTimeLeft > 0f) {
            resultTimeLeft -= deltaSeconds;
            if (resultTimeLeft <= 0f) {
                resultText = null;
            }
        }
        if (finished) {
            return;
        }
        SolderJoint burned = job.update(deltaSeconds, feeding && job.getActive() != null);
        if (burned != null) {
            feeding = false;
            ctx.sound().play(SoundSynth.Effect.BURNED);
            showResult(burnedMessage(), Palette.DANGER);
        }
    }

    // ---------------------------------------------------------------- rysowanie

    @Override
    public void render(Canvas canvas) {
        if (setupOpen()) {
            setupPanel.render(canvas);
            return;
        }
        canvas.drawColor(Palette.BACKGROUND);

        Gfx.centeredText(canvas, title, GameContext.WORLD_WIDTH / 2f, 70f, titlePaint);
        if (setupChip != null) {
            setupChip.draw(canvas);
        } else {
            hint.draw(canvas, 40f, 105f);
        }

        drawBoard(canvas);

        if (finished) {
            drawSummary(canvas);
        } else {
            drawControls(canvas);
        }
    }

    private void drawBoard(Canvas canvas) {
        canvas.save();
        layout.apply(canvas);
        boardRenderer.draw(canvas, board, null, false, markings);
        // Lutujemy od spodu: elementy tylko prześwitują, a na wierzchu widać pady z lutem.
        Gfx.roundRect(canvas, boardOverlay, 28f, 0xB0146B3A, 0, 0f);
        Gfx.centeredText(canvas, Texts.SOLDERING_BOTTOM_VIEW, board.getWidth() / 2f,
                board.getHeight() - 28f, bottomViewPaint);

        SolderJoint active = job.getActive();
        boolean hintPads = active == null && !finished;
        for (SolderJoint joint : job.getJoints()) {
            solderRenderer.drawJoint(canvas, joint, animTime, hintPads);
        }
        if (active != null) {
            if (feeding && active.isHotEnough()) {
                solderRenderer.drawSolderWire(canvas, active);
            }
            solderRenderer.drawIron(canvas, active);
        }
        canvas.restore();
    }

    private void drawControls(Canvas canvas) {
        Gfx.roundRect(canvas, panel, 28f, Palette.PANEL, Palette.PANEL_BORDER, 3f);

        drawStatus(canvas);

        SolderJoint active = job.getActive();
        float heat = active != null ? active.getHeatSeconds() : 0f;
        float solder = active != null ? active.getSolderSeconds() : 0f;

        // Wskaźnik temperatury: zimno | dobrze | uwaga | spalony (wejście w "spalony" = zepsuty lut)
        drawGauge(canvas, HEAT_GAUGE_Y, Texts.GAUGE_HEAT, active != null, heat, SolderJoint.HEAT_GAUGE_MAX,
                new float[]{SolderJoint.HEAT_READY_SECONDS, SolderJoint.HEAT_WARNING_SECONDS,
                        SolderJoint.HEAT_BURN_SECONDS, SolderJoint.HEAT_GAUGE_MAX},
                new int[]{COLOR_BAD_LOW, COLOR_OK, COLOR_BAD_HIGH, COLOR_BURNED},
                new String[]{Texts.GAUGE_COLD, Texts.GAUGE_OK, Texts.GAUGE_TOO_HOT, Texts.GAUGE_BURNED});
        // Wskaźnik cyny: za mało | dobrze | za dużo
        drawGauge(canvas, SOLDER_GAUGE_Y, Texts.GAUGE_SOLDER, active != null, solder, SolderJoint.SOLDER_MAX,
                new float[]{SolderJoint.SOLDER_GOOD_MIN, SolderJoint.SOLDER_GOOD_MAX, SolderJoint.SOLDER_MAX},
                new int[]{COLOR_LOW_SOLDER, COLOR_OK, COLOR_BAD_HIGH},
                new String[]{Texts.GAUGE_LITTLE, Texts.GAUGE_OK, Texts.GAUGE_TOO_MUCH});

        boolean ironOn = active != null;
        drawButton(canvas, solderButton, Texts.BTN_SOLDER, ironOn ? Palette.NEUTRAL : 0xFF2A3A36, feeding);
        drawButton(canvas, liftButton, Texts.BTN_LIFT_IRON, ironOn ? Palette.ACCENT : 0xFF2A3A36, false);

        Gfx.centeredText(canvas, Texts.solderProgress(job.goodCount(), job.totalCount()),
                GameContext.WORLD_WIDTH / 2f, 1392f, progressPaint);
    }

    private void drawStatus(Canvas canvas) {
        String text = currentStatus();
        int color = Palette.TEXT_PRIMARY;
        if (resultText != null) {
            text = resultText;
            color = resultColor;
        } else if (job.getActive() != null && (job.getActive().getHeatSeconds() > SolderJoint.HEAT_WARNING_SECONDS
                || (feeding && !job.getActive().isHotEnough()))) {
            color = Palette.WARNING;
        }
        String key = text + color;
        WrappedText wrapped = statusCache.get(key);
        if (wrapped == null) {
            wrapped = new WrappedText(text, Gfx.wrapPaint(26f, color), 640, Layout.Alignment.ALIGN_CENTER);
            statusCache.put(key, wrapped);
        }
        wrapped.draw(canvas, 40f, 985f);
    }

    /** Co gracz ma teraz zrobić - zależnie od stanu pada. */
    private String currentStatus() {
        SolderJoint active = job.getActive();
        if (active == null) {
            return Texts.SOLDER_IDLE;
        }
        if (active.getHeatSeconds() > SolderJoint.HEAT_WARNING_SECONDS) {
            return Texts.SOLDER_OVERHEAT;
        }
        if (active.isHotButSolderWontMelt()) {
            return Texts.SOLDER_WONT_MELT;
        }
        if (!active.isHotEnough()) {
            return feeding ? Texts.SOLDER_COLD_FEED : Texts.SOLDER_HEATING;
        }
        if (feeding) {
            return Texts.SOLDER_FEEDING;
        }
        return active.getSolderSeconds() > 0f ? Texts.SOLDER_REMOVE_IRON : Texts.SOLDER_HOT;
    }

    /** Pasek ze strefami kolorów, zaciemnieniem części jeszcze nieosiągniętej i znacznikiem. */
    private void drawGauge(Canvas canvas, float y, String label, boolean enabled, float value, float max,
                           float[] limits, int[] colors, String[] zoneLabels) {
        canvas.drawText(label, GAUGE_X, y - 12f, gaugeLabelPaint);

        float start = 0f;
        for (int i = 0; i < limits.length; i++) {
            float x0 = GAUGE_X + GAUGE_WIDTH * start / max;
            float x1 = GAUGE_X + GAUGE_WIDTH * limits[i] / max;
            gaugeRect.set(x0, y, x1, y + GAUGE_HEIGHT);
            markerPaint.setColor(enabled ? colors[i] : Palette.darken(colors[i], 0.35f));
            canvas.drawRect(gaugeRect, markerPaint);
            Gfx.centeredText(canvas, zoneLabels[i], (x0 + x1) / 2f, y + GAUGE_HEIGHT + 18f, zoneLabelPaint);
            start = limits[i];
        }

        if (enabled) {
            float markerX = GAUGE_X + GAUGE_WIDTH * Math.min(value, max) / max;
            gaugeRect.set(markerX, y, GAUGE_X + GAUGE_WIDTH, y + GAUGE_HEIGHT);
            markerPaint.setColor(0x99000000);
            canvas.drawRect(gaugeRect, markerPaint);
            gaugeRect.set(markerX - 3f, y - 6f, markerX + 3f, y + GAUGE_HEIGHT + 6f);
            markerPaint.setColor(0xFFFFFFFF);
            canvas.drawRect(gaugeRect, markerPaint);
        }
    }

    private void drawButton(Canvas canvas, RectF rect, String text, int color, boolean pressed) {
        Gfx.roundRect(canvas, rect, 26f, pressed ? Palette.darken(color, 0.7f) : color,
                pressed ? Palette.GOOD : Palette.PANEL_BORDER, pressed ? 5f : 3f);
        Gfx.centeredText(canvas, text, rect.centerX(), rect.centerY(), buttonTextPaint);
    }

    private void drawSummary(Canvas canvas) {
        Gfx.roundRect(canvas, panel, 28f, Palette.PANEL, Palette.PANEL_BORDER, 3f);
        boolean hasNext = nextButton != null;
        Gfx.centeredText(canvas, Texts.SOLDERING_DONE, GameContext.WORLD_WIDTH / 2f,
                hasNext ? 1030f : 1050f, doneTitlePaint);
        Gfx.centeredText(canvas, Texts.solderSummary(job.goodCount(), job.totalCount(), job.totalAttempts()),
                GameContext.WORLD_WIDTH / 2f, hasNext ? 1090f : 1130f, doneInfoPaint);
        String rating = Texts.solderRating(job.totalCount(), job.totalAttempts());
        WrappedText wrapped = ratingCache.get(rating);
        if (wrapped == null) {
            wrapped = new WrappedText(rating, Gfx.wrapPaint(26f, Palette.TEXT_SECONDARY), 600,
                    Layout.Alignment.ALIGN_CENTER);
            ratingCache.put(rating, wrapped);
        }
        wrapped.draw(canvas, 60f, hasNext ? 1120f : 1175f);
        if (!Levels.hasNext(levelIndex)) {
            Gfx.centeredText(canvas, Texts.ALL_LEVELS_DONE, GameContext.WORLD_WIDTH / 2f, 1250f, doneInfoPaint);
        }
        if (hasNext) {
            nextButton.draw(canvas);
        }
        menuButton.draw(canvas);
    }

    // ---------------------------------------------------------------- dotyk

    @Override
    public void onTouchDown(float x, float y) {
        if (setupOpen()) {
            setupPanel.onTouchDown(x, y);
            return;
        }
        if (setupChip != null && !finished) {
            setupChip.onTouchDown(x, y);
        }
        if (finished) {
            if (nextButton != null) {
                nextButton.onTouchDown(x, y);
            }
            menuButton.onTouchDown(x, y);
            return;
        }
        if (solderButton.contains(x, y)) {
            if (job.getActive() != null) {
                feeding = true;
                resultText = null;
            } else {
                showResult(Texts.SOLDER_NEED_IRON, Palette.WARNING);
            }
            return;
        }
        if (liftButton.contains(x, y)) {
            liftIron();
            return;
        }
        SolderJoint joint = job.touchPad(layout.toBoardX(x), layout.toBoardY(y));
        if (joint != null) {
            resultText = null;
            resultTimeLeft = 0f;
        }
    }

    @Override
    public void onTouchMove(float x, float y) {
        if (setupOpen()) {
            setupPanel.onTouchMove(x, y);
            return;
        }
        if (setupChip != null) {
            setupChip.onTouchMove(x, y);
        }
        if (finished) {
            if (nextButton != null) {
                nextButton.onTouchMove(x, y);
            }
            menuButton.onTouchMove(x, y);
        } else if (feeding && !solderButton.contains(x, y)) {
            feeding = false;   // palec zjechał z przycisku - przestajemy podawać cynę
        }
    }

    @Override
    public void onTouchUp(float x, float y) {
        if (setupOpen()) {
            setupPanel.onTouchUp(x, y);
            return;
        }
        if (setupChip != null && !finished) {
            setupChip.onTouchUp(x, y);
        }
        feeding = false;
        if (finished) {
            // Kliknięcie podmienia fazę/ekran, więc wywołujemy tylko jedną akcję.
            if (nextButton != null) {
                nextButton.onTouchUp(x, y);
            }
            menuButton.onTouchUp(x, y);
        }
    }

    @Override
    public void onTouchCancel() {
        if (setupPanel != null) {
            setupPanel.onTouchCancel();
            setupChip.onTouchCancel();
        }
        feeding = false;
        if (nextButton != null) {
            nextButton.onTouchCancel();
        }
        menuButton.onTouchCancel();
    }

    /** Zdjęcie grota: ocena luta i komunikat; po ostatnim dobrym locie - podsumowanie. */
    private void liftIron() {
        feeding = false;
        SolderJoint joint = job.liftIron();
        if (joint == null) {
            showResult(Texts.SOLDER_NEED_IRON, Palette.WARNING);
            return;
        }
        JointQuality quality = joint.getQuality();
        switch (quality) {
            case GOOD:
                if (!job.isDone()) {
                    ctx.sound().play(SoundSynth.Effect.SOLDER_GOOD);
                }
                showResult(Texts.RESULT_GOOD, Palette.GOOD);
                break;
            case TOO_LITTLE:
                ctx.sound().play(SoundSynth.Effect.SOLDER_BAD);
                showResult(Texts.RESULT_TOO_LITTLE, Palette.DANGER);
                break;
            case TOO_MUCH:
                ctx.sound().play(SoundSynth.Effect.SOLDER_BAD);
                showResult(Texts.RESULT_TOO_MUCH, Palette.DANGER);
                break;
            case BURNED:
                ctx.sound().play(SoundSynth.Effect.BURNED);
                showResult(burnedMessage(), Palette.DANGER);
                break;
            case NONE:
            default:
                showResult(Texts.RESULT_NO_SOLDER, Palette.WARNING);
                break;
        }
        if (job.isDone()) {
            ctx.sound().play(SoundSynth.Effect.LEVEL_DONE);
            finished = true;
            resultText = null;
        }
    }

    /** Przy zbyt gorącym grocie wyjaśniamy, czemu pad spalił się tak szybko. */
    private String burnedMessage() {
        return ctx.settings().resolveSolderingConditions().isTooHot()
                ? Texts.RESULT_BURNED_HOT : Texts.RESULT_BURNED;
    }

    private void showResult(String text, int color) {
        resultText = text;
        resultColor = color;
        resultTimeLeft = RESULT_SECONDS;
    }
}
