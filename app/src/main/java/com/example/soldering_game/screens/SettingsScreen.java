package com.example.soldering_game.screens;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Layout;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.Screen;
import com.example.soldering_game.model.Levels;
import com.example.soldering_game.ui.CircuitBackground;
import com.example.soldering_game.ui.Gfx;
import com.example.soldering_game.ui.Palette;
import com.example.soldering_game.ui.Texts;
import com.example.soldering_game.ui.UiButton;
import com.example.soldering_game.ui.WrappedText;

import java.util.ArrayList;
import java.util.List;

/**
 * Ustawienia: włączanie i wyłączanie dźwięku oraz wybór poziomu startowego trybu pełnego
 * (żeby szybko testować wyższe poziomy). Zmiany zapisują się od razu ({@link
 * com.example.soldering_game.core.Settings}).
 */
public final class SettingsScreen extends Screen {

    private static final float BUTTON_X = 80f;
    private static final float BUTTON_WIDTH = 560f;
    private static final float SOUND_BUTTON_Y = 300f;
    private static final float TOGGLE_HEIGHT = 90f;
    private static final float SETUP_HEADER_Y = 445f;
    private static final float TYPE_BUTTON_Y = 465f;
    private static final float TEMPERATURE_BUTTON_Y = 570f;
    private static final float LEVEL_HEADER_Y = 705f;
    private static final float LEVEL_NOTE_Y = 730f;
    private static final float FIRST_LEVEL_Y = 820f;
    private static final float LEVEL_HEIGHT = 90f;
    private static final float LEVEL_GAP = 15f;
    private static final float LEVEL_BUTTON_X = 140f;
    private static final float LEVEL_BUTTON_WIDTH = 500f;
    private static final float RADIO_X = 92f;

    private final CircuitBackground background =
            new CircuitBackground(GameContext.WORLD_WIDTH, GameContext.WORLD_HEIGHT, 99L);
    private final Paint titlePaint = Gfx.textPaint(58f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint headerPaint = Gfx.textPaint(28f, Palette.WARNING, true, Paint.Align.LEFT);
    private final Paint radioPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final WrappedText levelNote = new WrappedText(Texts.SETTINGS_LEVEL_NOTE,
            Gfx.wrapPaint(22f, Palette.TEXT_SECONDARY), 560, Layout.Alignment.ALIGN_NORMAL);

    private final UiButton soundButton;
    private final UiButton typeToggle;
    private final UiButton temperatureToggle;
    private final List<UiButton> levelButtons = new ArrayList<>();
    private final List<UiButton> allButtons = new ArrayList<>();

    public SettingsScreen(GameContext ctx) {
        super(ctx);
        soundButton = new UiButton(BUTTON_X, SOUND_BUTTON_Y, BUTTON_WIDTH, TOGGLE_HEIGHT, "",
                Palette.ACCENT, () -> ctx.settings().setSoundEnabled(!ctx.settings().isSoundEnabled()));
        typeToggle = new UiButton(BUTTON_X, TYPE_BUTTON_Y, BUTTON_WIDTH, TOGGLE_HEIGHT, "", Palette.ACCENT,
                () -> ctx.settings().setChooseSolderType(!ctx.settings().isChooseSolderType()));
        temperatureToggle = new UiButton(BUTTON_X, TEMPERATURE_BUTTON_Y, BUTTON_WIDTH, TOGGLE_HEIGHT, "",
                Palette.ACCENT, () -> ctx.settings().setChooseTemperature(!ctx.settings().isChooseTemperature()));
        typeToggle.setMaxTextSize(30f);
        temperatureToggle.setMaxTextSize(30f);
        allButtons.add(soundButton);
        allButtons.add(typeToggle);
        allButtons.add(temperatureToggle);

        for (int i = 0; i < Levels.count(); i++) {
            final int levelIndex = i;
            Levels.LevelDef level = Levels.get(i);
            float y = FIRST_LEVEL_Y + i * (LEVEL_HEIGHT + LEVEL_GAP);
            UiButton button = new UiButton(LEVEL_BUTTON_X, y, LEVEL_BUTTON_WIDTH, LEVEL_HEIGHT,
                    Texts.levelTitle(level.getNumber(), level.getName()), Palette.NEUTRAL,
                    () -> ctx.settings().setStartLevel(levelIndex));
            button.setMaxTextSize(26f);
            levelButtons.add(button);
            allButtons.add(button);
        }
        allButtons.add(new UiButton(110f, 1240f, 500f, 120f, Texts.BTN_BACK, Palette.NEUTRAL,
                () -> ctx.screens().pop()));

        radioPaint.setStrokeWidth(4f);
        refresh();
    }

    /** Dopasowuje napisy i kolory przycisków do zapisanych ustawień. */
    private void refresh() {
        boolean sound = ctx.settings().isSoundEnabled();
        soundButton.setLabel(sound ? Texts.SETTINGS_SOUND_ON : Texts.SETTINGS_SOUND_OFF);
        soundButton.setColor(sound ? Palette.ACCENT : Palette.NEUTRAL);
        boolean chooseType = ctx.settings().isChooseSolderType();
        typeToggle.setLabel(chooseType ? Texts.SETTINGS_CHOOSE_TYPE_ON : Texts.SETTINGS_CHOOSE_TYPE_OFF);
        typeToggle.setColor(chooseType ? Palette.ACCENT : Palette.NEUTRAL);
        boolean chooseTemperature = ctx.settings().isChooseTemperature();
        temperatureToggle.setLabel(chooseTemperature ? Texts.SETTINGS_CHOOSE_TEMP_ON : Texts.SETTINGS_CHOOSE_TEMP_OFF);
        temperatureToggle.setColor(chooseTemperature ? Palette.ACCENT : Palette.NEUTRAL);
        for (int i = 0; i < levelButtons.size(); i++) {
            levelButtons.get(i).setColor(i == ctx.settings().getStartLevel() ? Palette.ACCENT : Palette.NEUTRAL);
        }
    }

    @Override
    public void render(Canvas canvas) {
        refresh();
        background.draw(canvas);
        Gfx.centeredText(canvas, Texts.SETTINGS_TITLE, GameContext.WORLD_WIDTH / 2f, 170f, titlePaint);

        canvas.drawText(Texts.SETTINGS_SOUND_HEADER, BUTTON_X, SOUND_BUTTON_Y - 15f, headerPaint);
        canvas.drawText(Texts.SETTINGS_SETUP_HEADER, BUTTON_X, SETUP_HEADER_Y, headerPaint);
        canvas.drawText(Texts.SETTINGS_LEVEL_HEADER, BUTTON_X, LEVEL_HEADER_Y, headerPaint);
        levelNote.draw(canvas, BUTTON_X, LEVEL_NOTE_Y);

        for (UiButton button : allButtons) {
            button.draw(canvas);
        }
        // Przyciski wyboru poziomu mają z lewej "radio": wypełnione kółko = wybrany poziom.
        for (int i = 0; i < levelButtons.size(); i++) {
            float cy = FIRST_LEVEL_Y + i * (LEVEL_HEIGHT + LEVEL_GAP) + LEVEL_HEIGHT / 2f;
            radioPaint.setColor(Palette.TEXT_PRIMARY);
            radioPaint.setStyle(Paint.Style.STROKE);
            canvas.drawCircle(RADIO_X, cy, 16f, radioPaint);
            if (i == ctx.settings().getStartLevel()) {
                radioPaint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(RADIO_X, cy, 9f, radioPaint);
            }
        }
    }

    @Override
    public void onTouchDown(float x, float y) {
        for (UiButton button : allButtons) {
            button.onTouchDown(x, y);
        }
    }

    @Override
    public void onTouchMove(float x, float y) {
        for (UiButton button : allButtons) {
            button.onTouchMove(x, y);
        }
    }

    @Override
    public void onTouchUp(float x, float y) {
        for (UiButton button : new ArrayList<>(allButtons)) {
            button.onTouchUp(x, y);
        }
        refresh();
    }

    @Override
    public void onTouchCancel() {
        for (UiButton button : allButtons) {
            button.onTouchCancel();
        }
    }
}
