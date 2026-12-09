package com.example.soldering_game.screens;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.Screen;
import com.example.soldering_game.ui.CircuitBackground;
import com.example.soldering_game.ui.Gfx;
import com.example.soldering_game.ui.Palette;
import com.example.soldering_game.ui.Texts;
import com.example.soldering_game.ui.UiButton;

import java.util.ArrayList;
import java.util.List;

/** Menu główne z czterema przyciskami. */
public final class MainMenuScreen extends Screen {

    private static final float BUTTON_X = 80f;
    private static final float BUTTON_WIDTH = 560f;
    private static final float BUTTON_HEIGHT = 120f;
    private static final float BUTTON_GAP = 40f;
    private static final float FIRST_BUTTON_Y = 560f;

    private final CircuitBackground background =
            new CircuitBackground(GameContext.WORLD_WIDTH, GameContext.WORLD_HEIGHT, 42L);
    private final List<UiButton> buttons = new ArrayList<>();
    private final Paint titlePaint = Gfx.textPaint(66f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint subtitlePaint = Gfx.textPaint(30f, Palette.TEXT_SECONDARY, false, Paint.Align.CENTER);
    private final Paint footerPaint = Gfx.textPaint(22f, Palette.TEXT_SECONDARY, false, Paint.Align.CENTER);

    public MainMenuScreen(GameContext ctx) {
        super(ctx);
        // Układanie i Lutowanie / Tylko Lutowanie / Ustawienia otwieramy NAD menu (push),
        // dzięki czemu "Powrót" po prostu zdejmuje ekran ze stosu.
        addButton(Texts.BTN_FULL_MODE, Palette.ACCENT,
                () -> ctx.screens().push(new FullModeScreen(ctx)));
        addButton(Texts.BTN_SOLDER_ONLY, Palette.ACCENT,
                () -> ctx.screens().push(new SolderOnlyScreen(ctx)));
        addButton(Texts.BTN_SETTINGS, Palette.NEUTRAL,
                () -> ctx.screens().push(new SettingsScreen(ctx)));
        addButton(Texts.BTN_EXIT, Palette.DANGER, ctx::exitGame);
    }

    /** Czyści stos ekranów i pokazuje menu (np. po zakończeniu trybu gry). */
    public static void showAsRoot(GameContext ctx) {
        ctx.screens().setRoot(new MainMenuScreen(ctx));
    }

    private void addButton(String label, int color, Runnable action) {
        float y = FIRST_BUTTON_Y + buttons.size() * (BUTTON_HEIGHT + BUTTON_GAP);
        buttons.add(new UiButton(BUTTON_X, y, BUTTON_WIDTH, BUTTON_HEIGHT, label, color, action));
    }

    @Override
    public void render(Canvas canvas) {
        background.draw(canvas);
        Gfx.centeredText(canvas, Texts.MENU_TITLE, GameContext.WORLD_WIDTH / 2f, 270f, titlePaint);
        Gfx.centeredText(canvas, Texts.MENU_SUBTITLE, GameContext.WORLD_WIDTH / 2f, 345f, subtitlePaint);
        for (UiButton button : buttons) {
            button.draw(canvas);
        }
        Gfx.centeredText(canvas, Texts.MENU_FOOTER, GameContext.WORLD_WIDTH / 2f, 1390f, footerPaint);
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
        // Kliknięcie może podmienić ekran, więc iterujemy po kopii listy.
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
