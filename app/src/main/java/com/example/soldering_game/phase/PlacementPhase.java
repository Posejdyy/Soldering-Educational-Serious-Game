package com.example.soldering_game.phase;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.text.Layout;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.SoundSynth;
import com.example.soldering_game.model.BoardSlot;
import com.example.soldering_game.model.Component;
import com.example.soldering_game.model.Levels;
import com.example.soldering_game.model.PcbBoard;
import com.example.soldering_game.model.PlacementResult;
import com.example.soldering_game.ui.BoardLayout;
import com.example.soldering_game.ui.ComponentIcon;
import com.example.soldering_game.ui.Gfx;
import com.example.soldering_game.ui.Palette;
import com.example.soldering_game.ui.PcbRenderer;
import com.example.soldering_game.ui.SchematicPanel;
import com.example.soldering_game.ui.Texts;
import com.example.soldering_game.ui.UiButton;
import com.example.soldering_game.ui.WrappedText;

import java.util.ArrayList;
import java.util.List;

/**
 * Krok 2: mechanika układania elementów (drag &amp; drop + obracanie).
 *
 * <p>Sterowanie: <b>dotknięcie</b> elementu w ekwipunku obraca go o 90° (zgodnie z ruchem
 * wskazówek zegara), <b>przeciągnięcie</b> przenosi go na płytkę. Cała weryfikacja (miejsce,
 * typ i orientacja) jest w modelu ({@link PcbBoard#tryPlace}); ta klasa tylko tłumaczy dotyk
 * na wywołania modelu, animuje obrót, rysuje wynik i pokazuje komunikaty. Po ułożeniu
 * wszystkich elementów pojawia się "Układ gotowy!" i przycisk przejścia do lutowania.
 */
public final class PlacementPhase extends GamePhase {

    // Układ ekranu (współrzędne świata gry); położenie płytki liczy BoardLayout.
    private static final float TITLE_MAX_WIDTH = 680f;
    private static final float FEEDBACK_MAX_Y = 1000f;
    private static final float INVENTORY_TOP = 1030f;
    /** Układ ekwipunku: jeden rząd (do 4 elementów) albo dwa rzędy mniejszych komórek. */
    private static final int MAX_ONE_ROW = 4;
    private static final float ONE_ROW_CELL_SIZE = 140f;
    private static final float ONE_ROW_ICON_SCALE = 0.7f;
    private static final float ONE_ROW_CENTER_Y = 1235f;
    private static final float TWO_ROW_CELL_SIZE = 120f;
    private static final float TWO_ROW_ICON_SCALE = 0.6f;
    private static final float[] TWO_ROW_CENTER_Y = {1160f, 1322f};

    /** Przeciągany element jest rysowany nad palcem, żeby palec go nie zasłaniał. */
    private static final float DRAG_LIFT = 80f;
    /** Ruch palca mniejszy niż ta odległość nadal jest "dotknięciem" (obrót), nie przeciąganiem. */
    private static final float TAP_SLOP = 18f;
    /** Prędkość animacji obrotu ikony (stopnie na sekundę). */
    private static final float ROTATION_SPEED_DEG = 900f;
    private static final float FEEDBACK_SECONDS = 2.5f;
    private static final float FEEDBACK_FADE_SECONDS = 0.5f;

    private final int levelIndex;
    private final PcbBoard board;
    private final Levels.LevelDef level;
    private final BoardLayout layout;
    private final String title;
    private final float iconScale;
    private final float labelOffset;
    private final PcbRenderer renderer;
    private final List<InventoryEntry> inventory = new ArrayList<>();
    private final UiButton continueButton;

    private final RectF schematicRect = new RectF(60f, 100f, 660f, 340f);
    private final RectF inventoryPanel = new RectF(20f, INVENTORY_TOP, 700f, 1420f);
    private final Paint titlePaint = Gfx.textPaint(44f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint panelTitlePaint = Gfx.textPaint(28f, Palette.TEXT_SECONDARY, true, Paint.Align.CENTER);
    private final Paint labelPaint = Gfx.textPaint(20f, Palette.TEXT_PRIMARY, false, Paint.Align.CENTER);
    private final Paint readyPaint = Gfx.textPaint(64f, Palette.GOOD, true, Paint.Align.CENTER);
    private final Paint readyHintPaint = Gfx.textPaint(26f, Palette.TEXT_SECONDARY, false, Paint.Align.CENTER);
    private final Paint feedbackPaint = Gfx.textPaint(26f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint arrowStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrowFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();
    private final Path arrowHead = new Path();
    private final WrappedText hint;

    // Stan dotyku: element dotknięty, ale jeszcze nie przeciągany (może to być dotknięcie = obrót)
    private InventoryEntry pending;
    private float pressX;
    private float pressY;

    // Stan przeciągania: współrzędne środka przeciąganej ikony (świat gry)
    private InventoryEntry dragged;
    private float dragX;
    private float dragY;

    // Komunikat zwrotny dla gracza
    private String feedback;
    private int feedbackColor;
    private float feedbackTimeLeft;

    /** @param levelIndex numer poziomu liczony od 0 (patrz {@link Levels}) */
    public PlacementPhase(GameContext ctx, PhaseMachine machine, int levelIndex) {
        super(ctx, machine);
        this.levelIndex = levelIndex;
        this.level = Levels.get(levelIndex);
        this.board = level.createBoard();
        this.layout = BoardLayout.forPlacement(board, level.hasSchematic());
        this.title = Texts.levelTitle(level.getNumber(), level.getName());
        Gfx.fitTextSize(titlePaint, title, TITLE_MAX_WIDTH, 44f);
        this.hint = new WrappedText(level.hasSchematic() ? Texts.PLACEMENT_HINT_SCHEMATIC : Texts.PLACEMENT_HINT,
                Gfx.wrapPaint(24f, Palette.TEXT_SECONDARY), 640, Layout.Alignment.ALIGN_CENTER);
        renderer = new PcbRenderer(ctx.assets());

        arrowStroke.setStyle(Paint.Style.STROKE);
        arrowStroke.setStrokeWidth(4f);
        arrowStroke.setStrokeCap(Paint.Cap.ROUND);
        arrowStroke.setColor(Palette.TEXT_SECONDARY);
        arrowFill.setStyle(Paint.Style.FILL);
        arrowFill.setColor(Palette.TEXT_SECONDARY);

        // Ekwipunek: po jednej komórce na element; do 4 sztuk w jednym rzędzie, więcej w dwóch.
        List<Component> components = board.createInventory();
        int count = components.size();
        int perRow = count <= MAX_ONE_ROW ? count : (count + 1) / 2;
        boolean twoRows = count > MAX_ONE_ROW;
        float cellSize = twoRows ? TWO_ROW_CELL_SIZE : ONE_ROW_CELL_SIZE;
        iconScale = twoRows ? TWO_ROW_ICON_SCALE : ONE_ROW_ICON_SCALE;
        labelOffset = twoRows ? 26f : 30f;
        for (int i = 0; i < count; i++) {
            int row = i / perRow;
            int indexInRow = i % perRow;
            int itemsInRow = Math.min(perRow, count - row * perRow);
            float cx = GameContext.WORLD_WIDTH * (indexInRow + 1) / (itemsInRow + 1);
            float cy = twoRows ? TWO_ROW_CENTER_Y[row] : ONE_ROW_CENTER_Y;
            inventory.add(new InventoryEntry(components.get(i), cx, cy, cellSize));
        }

        // Krok 3 (hook): przekazujemy złożoną płytkę do fazy lutowania.
        continueButton = new UiButton(110f, 1250f, 500f, 110f, Texts.BTN_GO_TO_SOLDERING, Palette.ACCENT,
                () -> machine.change(SolderingPhase.forPlacedBoard(ctx, machine, board, levelIndex)));
        continueButton.setVisible(false);
    }

    // ---------------------------------------------------------------- aktualizacja i rysowanie

    @Override
    public void update(float deltaSeconds) {
        if (feedbackTimeLeft > 0f) {
            feedbackTimeLeft -= deltaSeconds;
            if (feedbackTimeLeft <= 0f) {
                feedback = null;
            }
        }
        for (InventoryEntry entry : inventory) {
            entry.animate(deltaSeconds);
        }
    }

    @Override
    public void render(Canvas canvas) {
        canvas.drawColor(Palette.BACKGROUND);

        Gfx.centeredText(canvas, title, GameContext.WORLD_WIDTH / 2f, 70f, titlePaint);
        if (level.hasSchematic()) {
            SchematicPanel.draw(canvas, ctx.assets(), level.getSchematicAsset(), schematicRect);
            hint.draw(canvas, 40f, schematicRect.bottom + 12f);
        } else {
            hint.draw(canvas, 40f, 105f);
        }

        drawBoard(canvas);
        drawFeedback(canvas);
        drawInventory(canvas);
        drawDraggedComponent(canvas);
    }

    private void drawBoard(Canvas canvas) {
        BoardSlot highlight = null;
        boolean valid = false;
        if (dragged != null && level.hasBoardMarkings()) {
            highlight = board.findSlotAt(layout.toBoardX(dragX), layout.toBoardY(dragY));
            // Podświetlenie mówi tylko o miejscu i typie; orientację sprawdzamy przy upuszczeniu.
            valid = highlight != null
                    && highlight.getAcceptedType() == dragged.component.getType()
                    && !highlight.isOccupied();
        }
        canvas.save();
        layout.apply(canvas);
        renderer.draw(canvas, board, highlight, valid, level.hasBoardMarkings());
        canvas.restore();
    }

    private void drawFeedback(Canvas canvas) {
        if (feedback == null) {
            return;
        }
        float alpha = Math.min(1f, feedbackTimeLeft / FEEDBACK_FADE_SECONDS);
        feedbackPaint.setColor(feedbackColor);
        feedbackPaint.setAlpha((int) (255 * alpha));
        Gfx.centeredText(canvas, feedback, GameContext.WORLD_WIDTH / 2f,
                Math.min(layout.getBottom() + 40f, FEEDBACK_MAX_Y), feedbackPaint);
    }

    private void drawInventory(Canvas canvas) {
        Gfx.roundRect(canvas, inventoryPanel, 28f, Palette.PANEL, Palette.PANEL_BORDER, 3f);

        if (board.isComplete()) {
            Gfx.centeredText(canvas, Texts.BOARD_READY, GameContext.WORLD_WIDTH / 2f, 1130f, readyPaint);
            Gfx.centeredText(canvas, Texts.BOARD_READY_HINT, GameContext.WORLD_WIDTH / 2f, 1190f, readyHintPaint);
            continueButton.draw(canvas);
            return;
        }

        Gfx.centeredText(canvas, Texts.INVENTORY_TITLE, GameContext.WORLD_WIDTH / 2f, 1075f, panelTitlePaint);
        for (InventoryEntry entry : inventory) {
            Gfx.roundRect(canvas, entry.cell, 24f, 0x22FFFFFF, Palette.PANEL_BORDER, 3f);
            // Komórka jest pusta, gdy element leży na płytce lub właśnie jest przeciągany.
            if (!entry.component.isPlaced() && entry != dragged) {
                ComponentIcon.draw(canvas, ctx.assets(), entry.component.getType(),
                        entry.centerX, entry.centerY, iconScale, entry.shownDeg);
                drawRotateHint(canvas, entry.cell.right - 22f, entry.cell.top + 22f);
            }
            Gfx.centeredText(canvas, entry.component.getType().getDisplayName(),
                    entry.centerX, entry.cell.bottom + labelOffset, labelPaint);
        }
    }

    /** Mała strzałka obrotu w rogu komórki - podpowiada, że element można dotknąć i obrócić. */
    private void drawRotateHint(Canvas canvas, float cx, float cy) {
        float r = 11f;
        float startAngle = -60f;
        float sweep = 270f;
        arcRect.set(cx - r, cy - r, cx + r, cy + r);
        canvas.drawArc(arcRect, startAngle, sweep, false, arrowStroke);

        // Grot na końcu łuku, skierowany stycznie (zgodnie z ruchem wskazówek zegara).
        double end = Math.toRadians(startAngle + sweep);
        float px = cx + r * (float) Math.cos(end);
        float py = cy + r * (float) Math.sin(end);
        float tx = -(float) Math.sin(end);
        float ty = (float) Math.cos(end);
        float nx = ty;
        float ny = -tx;
        arrowHead.reset();
        arrowHead.moveTo(px + tx * 8f, py + ty * 8f);
        arrowHead.lineTo(px + nx * 6f, py + ny * 6f);
        arrowHead.lineTo(px - nx * 6f, py - ny * 6f);
        arrowHead.close();
        canvas.drawPath(arrowHead, arrowFill);
    }

    private void drawDraggedComponent(Canvas canvas) {
        if (dragged != null) {
            ComponentIcon.draw(canvas, ctx.assets(), dragged.component.getType(),
                    dragX, dragY, 1.2f, dragged.shownDeg);
        }
    }

    // ---------------------------------------------------------------- dotyk

    @Override
    public void onTouchDown(float x, float y) {
        if (board.isComplete()) {
            continueButton.onTouchDown(x, y);
            return;
        }
        for (InventoryEntry entry : inventory) {
            if (!entry.component.isPlaced() && entry.cell.contains(x, y)) {
                // Jeszcze nie wiemy, czy to dotknięcie (obrót), czy początek przeciągania.
                pending = entry;
                pressX = x;
                pressY = y;
                return;
            }
        }
    }

    @Override
    public void onTouchMove(float x, float y) {
        if (pending != null) {
            float dx = x - pressX;
            float dy = y - pressY;
            if (dx * dx + dy * dy > TAP_SLOP * TAP_SLOP) {
                dragged = pending;
                pending = null;
                moveDragTo(x, y);
            }
        } else if (dragged != null) {
            moveDragTo(x, y);
        } else {
            continueButton.onTouchMove(x, y);
        }
    }

    @Override
    public void onTouchUp(float x, float y) {
        if (pending != null) {
            // Palec nie wyszedł poza margines - to było dotknięcie: obracamy element.
            rotate(pending);
            pending = null;
            return;
        }
        if (dragged == null) {
            continueButton.onTouchUp(x, y);
            return;
        }
        moveDragTo(x, y);
        dropDraggedComponent();
    }

    @Override
    public void onTouchCancel() {
        pending = null;
        dragged = null;
        continueButton.onTouchCancel();
    }

    private void moveDragTo(float touchX, float touchY) {
        dragX = touchX;
        dragY = touchY - DRAG_LIFT;
    }

    private void rotate(InventoryEntry entry) {
        ctx.sound().play(SoundSynth.Effect.ROTATE);
        entry.component.rotateClockwise();
        entry.targetDeg += 90f;
        feedback = null;
        feedbackTimeLeft = 0f;
    }

    /** Weryfikacja upuszczenia: model sprawdza miejsce, typ i orientację, my pokazujemy wynik. */
    private void dropDraggedComponent() {
        Component component = dragged.component;
        dragged = null;

        float boardX = layout.toBoardX(dragX);
        float boardY = layout.toBoardY(dragY);
        BoardSlot target = board.findSlotAt(boardX, boardY);
        PlacementResult result = board.tryPlace(component, boardX, boardY);

        switch (result) {
            case ACCEPTED:
                if (board.isComplete()) {
                    ctx.sound().play(SoundSynth.Effect.LEVEL_DONE);
                    feedback = null;
                    continueButton.setVisible(true);
                } else {
                    ctx.sound().play(SoundSynth.Effect.PLACED);
                    showFeedback(Texts.placedOk(component.getType()), Palette.GOOD);
                }
                break;
            case WRONG_TYPE:
                ctx.sound().play(SoundSynth.Effect.WRONG);
                showFeedback(Texts.wrongSlot(target.getAcceptedType()), Palette.DANGER);
                break;
            case SLOT_OCCUPIED:
                ctx.sound().play(SoundSynth.Effect.WRONG);
                showFeedback(Texts.SLOT_OCCUPIED, Palette.WARNING);
                break;
            case WRONG_ORIENTATION:
                ctx.sound().play(SoundSynth.Effect.WRONG);
                showFeedback(level.hasBoardMarkings()
                        ? Texts.wrongOrientation(component.getType())
                        : Texts.wrongOrientationSchematic(component.getType()), Palette.DANGER);
                break;
            case MISSED:
            default:
                showFeedback(level.hasBoardMarkings() ? Texts.DROP_MISSED : Texts.DROP_MISSED_SCHEMATIC,
                        Palette.WARNING);
                break;
        }
        // Nieprawidłowo upuszczony element nie jest przypięty do płytki, więc po prostu
        // "wraca" do ekwipunku (komórka znów go rysuje) z zachowanym obrotem.
    }

    private void showFeedback(String text, int color) {
        feedback = text;
        feedbackColor = color;
        feedbackTimeLeft = FEEDBACK_SECONDS;
    }

    // ---------------------------------------------------------------- ekwipunek

    /** Komórka ekwipunku z elementem i animowanym kątem obrotu ikony. */
    private static final class InventoryEntry {
        final Component component;
        final float centerX;
        final float centerY;
        final RectF cell;
        /** Kąt, który aktualnie widać na ekranie (dąży do targetDeg). */
        float shownDeg;
        /** Kąt docelowy (rośnie o 90° przy każdym obrocie, więc animacja idzie zawsze w prawo). */
        float targetDeg;

        InventoryEntry(Component component, float centerX, float centerY, float cellSize) {
            this.component = component;
            this.centerX = centerX;
            this.centerY = centerY;
            this.cell = new RectF(centerX - cellSize / 2f, centerY - cellSize / 2f,
                    centerX + cellSize / 2f, centerY + cellSize / 2f);
            this.shownDeg = component.getRotationDeg();
            this.targetDeg = shownDeg;
        }

        void animate(float deltaSeconds) {
            if (shownDeg < targetDeg) {
                shownDeg = Math.min(targetDeg, shownDeg + ROTATION_SPEED_DEG * deltaSeconds);
            }
        }
    }
}
