package com.example.soldering_game.screens;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Layout;

import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.core.Screen;
import com.example.soldering_game.ui.CircuitBackground;
import com.example.soldering_game.ui.Gfx;
import com.example.soldering_game.ui.Palette;
import com.example.soldering_game.ui.Texts;
import com.example.soldering_game.ui.UiButton;
import com.example.soldering_game.ui.WrappedText;

/** Pusty ekran z tytułem, krótkim opisem i przyciskiem "Powrót" (baza dla ekranów "w budowie"). */
public class PlaceholderScreen extends Screen {

    private final CircuitBackground background =
            new CircuitBackground(GameContext.WORLD_WIDTH, GameContext.WORLD_HEIGHT, 99L);
    private final String title;
    private final Paint titlePaint = Gfx.textPaint(58f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final WrappedText body;
    private final UiButton backButton;

    protected PlaceholderScreen(GameContext ctx, String title, String bodyText) {
        super(ctx);
        this.title = title;
        this.body = new WrappedText(bodyText, Gfx.wrapPaint(30f, Palette.TEXT_SECONDARY), 560,
                Layout.Alignment.ALIGN_CENTER);
        this.backButton = new UiButton(110f, 1240f, 500f, 120f, Texts.BTN_BACK, Palette.NEUTRAL,
                () -> ctx.screens().pop());
    }

    @Override
    public void render(Canvas canvas) {
        background.draw(canvas);
        Gfx.centeredText(canvas, title, GameContext.WORLD_WIDTH / 2f, 420f, titlePaint);
        body.draw(canvas, 80f, 500f);
        backButton.draw(canvas);
    }

    @Override
    public void onTouchDown(float x, float y) {
        backButton.onTouchDown(x, y);
    }

    @Override
    public void onTouchMove(float x, float y) {
        backButton.onTouchMove(x, y);
    }

    @Override
    public void onTouchUp(float x, float y) {
        backButton.onTouchUp(x, y);
    }

    @Override
    public void onTouchCancel() {
        backButton.onTouchCancel();
    }
}
