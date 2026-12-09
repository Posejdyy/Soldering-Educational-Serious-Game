package com.example.soldering_game.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Layout;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.Settings;
import com.example.soldering_game.model.SolderType;
import com.example.soldering_game.model.SolderingConditions;

import java.util.ArrayList;
import java.util.List;

/**
 * Pełnoekranowy panel "Przygotuj lutownicę": wybór rodzaju cyny i temperatury grota przed
 * lutowaniem płytki. Pokazuje tylko te sekcje, które są włączone w ustawieniach. Wybór zapisuje
 * się od razu w {@link Settings} (jest też podpowiedzią przy następnej płytce); przycisk
 * "Zaczynamy lutować" zamyka panel i wywołuje {@code onDone}.
 */
public final class SolderSetupPanel {

    private static final float CENTER_X = GameContext.WORLD_WIDTH / 2f;
    private static final float CONTENT_X = 80f;
    private static final float CONTENT_WIDTH = 560f;
    private static final float TYPE_HEIGHT = 100f;
    private static final float TYPE_GAP = 20f;
    private static final float TEMP_WIDTH = 100f;
    private static final float TEMP_GAP = 15f;
    private static final float TEMP_HEIGHT = 100f;

    private final Settings settings;
    private final CircuitBackground background =
            new CircuitBackground(GameContext.WORLD_WIDTH, GameContext.WORLD_HEIGHT, 123L);
    private final Paint titlePaint = Gfx.textPaint(52f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint headerPaint = Gfx.textPaint(28f, Palette.WARNING, true, Paint.Align.LEFT);
    private final WrappedText hint = new WrappedText(Texts.SETUP_HINT,
            Gfx.wrapPaint(24f, Palette.TEXT_SECONDARY), (int) CONTENT_WIDTH, Layout.Alignment.ALIGN_NORMAL);

    private final List<UiButton> typeButtons = new ArrayList<>();
    private final List<UiButton> temperatureButtons = new ArrayList<>();
    private final List<UiButton> all = new ArrayList<>();
    private float typeHeaderY = -1f;
    private float temperatureHeaderY = -1f;
    private float hintY;
    private boolean open;

    public SolderSetupPanel(Settings settings, Runnable onDone) {
        this.settings = settings;
        float y = 300f;
        if (settings.isChooseSolderType()) {
            typeHeaderY = y;
            y += 30f;
            for (SolderType type : SolderType.values()) {
                final SolderType chosen = type;
                UiButton button = new UiButton(CONTENT_X, y, CONTENT_WIDTH, TYPE_HEIGHT,
                        type.getDisplayName(), Palette.NEUTRAL, () -> settings.setSolderType(chosen));
                button.setMaxTextSize(30f);
                typeButtons.add(button);
                all.add(button);
                y += TYPE_HEIGHT + TYPE_GAP;
            }
            y += 50f;
        }
        if (settings.isChooseTemperature()) {
            temperatureHeaderY = y;
            y += 30f;
            int[] temperatures = SolderingConditions.TIP_TEMPERATURES;
            for (int i = 0; i < temperatures.length; i++) {
                final int index = i;
                UiButton button = new UiButton(CONTENT_X + i * (TEMP_WIDTH + TEMP_GAP), y, TEMP_WIDTH,
                        TEMP_HEIGHT, Texts.temperature(temperatures[i]), Palette.NEUTRAL,
                        () -> settings.setTemperatureIndex(index));
                button.setMaxTextSize(26f);
                temperatureButtons.add(button);
                all.add(button);
            }
            y += TEMP_HEIGHT + 40f;
        }
        hintY = y;
        all.add(new UiButton(110f, 1240f, 500f, 120f, Texts.BTN_SETUP_DONE, Palette.ACCENT, () -> {
            open = false;
            onDone.run();
        }));
        refresh();
    }

    public boolean isOpen() {
        return open;
    }

    public void open() {
        open = true;
        refresh();
    }

    /** Podświetla aktualny wybór. */
    private void refresh() {
        for (int i = 0; i < typeButtons.size(); i++) {
            boolean selected = SolderType.values()[i] == settings.getSolderType();
            typeButtons.get(i).setColor(selected ? Palette.ACCENT : Palette.NEUTRAL);
        }
        for (int i = 0; i < temperatureButtons.size(); i++) {
            temperatureButtons.get(i).setColor(i == settings.getTemperatureIndex() ? Palette.ACCENT : Palette.NEUTRAL);
        }
    }

    public void render(Canvas canvas) {
        refresh();
        background.draw(canvas);
        Gfx.centeredText(canvas, Texts.SETUP_TITLE, CENTER_X, 190f, titlePaint);
        if (typeHeaderY >= 0f) {
            canvas.drawText(Texts.SETUP_TYPE_HEADER, CONTENT_X, typeHeaderY, headerPaint);
        }
        if (temperatureHeaderY >= 0f) {
            canvas.drawText(Texts.SETUP_TEMP_HEADER, CONTENT_X, temperatureHeaderY, headerPaint);
        }
        hint.draw(canvas, CONTENT_X, hintY);
        for (UiButton button : all) {
            button.draw(canvas);
        }
    }

    public void onTouchDown(float x, float y) {
        for (UiButton button : all) {
            button.onTouchDown(x, y);
        }
    }

    public void onTouchMove(float x, float y) {
        for (UiButton button : all) {
            button.onTouchMove(x, y);
        }
    }

    public void onTouchUp(float x, float y) {
        // Przycisk zamykający panel zmienia stan, więc iterujemy po kopii listy.
        for (UiButton button : new ArrayList<>(all)) {
            button.onTouchUp(x, y);
        }
    }

    public void onTouchCancel() {
        for (UiButton button : all) {
            button.onTouchCancel();
        }
    }
}
