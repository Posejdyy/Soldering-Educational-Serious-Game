package com.example.soldering_game.phase;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.model.Levels;
import com.example.soldering_game.ui.CircuitBackground;
import com.example.soldering_game.ui.Gfx;
import com.example.soldering_game.ui.Palette;
import com.example.soldering_game.ui.Texts;
import com.example.soldering_game.ui.UiButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Wybór poziomu w trybie "Tylko Lutowanie": po jednym przycisku na poziom oraz "Powrót" do menu.
 * Wybrany poziom startuje od razu od lutowania na gotowej płytce.
 */
public final class LevelSelectPhase extends GamePhase {

    private static final float BUTTON_X = 80f;
    private static final float BUTTON_WIDTH = 560f;
    private static final float BUTTON_HEIGHT = 120f;
    private static final float BUTTON_GAP = 40f;
    private static final float FIRST_BUTTON_Y = 480f;

    private final CircuitBackground background =
            new CircuitBackground(GameContext.WORLD_WIDTH, GameContext.WORLD_HEIGHT, 77L);
    private final Paint titlePaint = Gfx.textPaint(58f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final List<UiButton> buttons = new ArrayList<>();

    public LevelSelectPhase(GameContext ctx, PhaseMachine machine) {
        super(ctx, machine);
        for (int i = 0; i < Levels.count(); i++) {
            final int levelIndex = i;
            Levels.LevelDef level = Levels.get(i);
            float y = FIRST_BUTTON_Y + i * (BUTTON_HEIGHT + BUTTON_GAP);
            buttons.add(new UiButton(BUTTON_X, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                    Texts.levelTitle(level.getNumber(), level.getName()), Palette.ACCENT,
                    () -> machine.change(SolderingPhase.forAssembledLevel(ctx, machine, levelIndex))));
        }
        buttons.add(new UiButton(110f, 1240f, 500f, 120f, Texts.BTN_BACK, Palette.NEUTRAL,
                () -> ctx.screens().pop()));
    }

    @Override
    public void render(Canvas canvas) {
        background.draw(canvas);
        Gfx.centeredText(canvas, Texts.LEVEL_SELECT_TITLE, GameContext.WORLD_WIDTH / 2f, 330f, titlePaint);
        for (UiButton button : buttons) {
            button.draw(canvas);
        }
    }

    @Override
    public void onTouchDown(float x, float y) {
        for (UiButton button : buttons) {
            button.onTouchDown(x, y);
        }
    }

    @Override
    public void onTouchMove(float x, float y) {
        for (UiButton button : buttons) {
            button.onTouchMove(x, y);
        }
    }

    @Override
    public void onTouchUp(float x, float y) {
        // Kliknięcie podmienia fazę lub ekran, więc iterujemy po kopii listy.
        for (UiButton button : new ArrayList<>(buttons)) {
            button.onTouchUp(x, y);
        }
    }

    @Override
    public void onTouchCancel() {
        for (UiButton button : buttons) {
            button.onTouchCancel();
        }
    }
}
