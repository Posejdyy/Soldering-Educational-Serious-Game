package com.example.soldering_game.phase;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.Layout;

import com.example.soldering_game.core.Assets;
import com.example.soldering_game.core.GameContext;
import com.example.soldering_game.ui.CircuitBackground;
import com.example.soldering_game.ui.Gfx;
import com.example.soldering_game.ui.ImagePlaceholder;
import com.example.soldering_game.ui.Palette;
import com.example.soldering_game.ui.Texts;
import com.example.soldering_game.ui.UiButton;
import com.example.soldering_game.ui.WrappedText;

/**
 * Krok 1: ekran edukacyjny. Trzy panele (polaryzacja diod, montaż kondensatorów, temperatura
 * lutowania), z których każdy ma miejsce na grafikę - na razie rysowaną jako ramka zastępcza.
 * Docelowe infografiki wystarczy dodać do assets (patrz {@link Assets}).
 */
public final class InfographicPhase extends GamePhase {

    private final CircuitBackground background =
            new CircuitBackground(GameContext.WORLD_WIDTH, GameContext.WORLD_HEIGHT, 7L);

    private final RectF diodePanel = new RectF(30f, 150f, 690f, 540f);
    private final RectF capacitorPanel = new RectF(30f, 560f, 690f, 950f);
    private final RectF temperaturePanel = new RectF(30f, 970f, 690f, 1230f);

    // Miejsca na grafiki (TODO: tu pojawią się infografiki z assets/infographics/)
    private final RectF diodeImage = new RectF(50f, 230f, 290f, 490f);
    private final RectF capacitorImage = new RectF(50f, 640f, 290f, 900f);
    private final RectF temperatureImage = new RectF(50f, 1045f, 250f, 1205f);

    private final Paint titlePaint = Gfx.textPaint(48f, Palette.TEXT_PRIMARY, true, Paint.Align.CENTER);
    private final Paint headerPaint = Gfx.textPaint(32f, Palette.WARNING, true, Paint.Align.LEFT);

    private final WrappedText diodeText = new WrappedText(Texts.INFO_DIODE_BODY,
            Gfx.wrapPaint(24f, Palette.TEXT_PRIMARY), 360, Layout.Alignment.ALIGN_NORMAL);
    private final WrappedText capacitorText = new WrappedText(Texts.INFO_CAPACITOR_BODY,
            Gfx.wrapPaint(24f, Palette.TEXT_PRIMARY), 360, Layout.Alignment.ALIGN_NORMAL);
    private final WrappedText temperatureText = new WrappedText(Texts.INFO_TEMPERATURE_BODY,
            Gfx.wrapPaint(24f, Palette.TEXT_PRIMARY), 400, Layout.Alignment.ALIGN_NORMAL);

    private final UiButton nextButton;

    public InfographicPhase(GameContext ctx, PhaseMachine machine) {
        super(ctx, machine);
        nextButton = new UiButton(110f, 1280f, 500f, 120f, Texts.BTN_UNDERSTOOD, Palette.ACCENT,
                () -> machine.change(new PlacementPhase(ctx, machine, 0)));
    }

    @Override
    public void render(Canvas canvas) {
        background.draw(canvas);
        Gfx.centeredText(canvas, Texts.INFO_TITLE, GameContext.WORLD_WIDTH / 2f, 85f, titlePaint);

        Assets assets = ctx.assets();

        drawPanel(canvas, diodePanel, Texts.INFO_DIODE_HEADER);
        ImagePlaceholder.draw(canvas, assets.getBitmap(Assets.INFO_DIODE), diodeImage, Assets.INFO_DIODE);
        diodeText.draw(canvas, 310f, 232f);

        drawPanel(canvas, capacitorPanel, Texts.INFO_CAPACITOR_HEADER);
        ImagePlaceholder.draw(canvas, assets.getBitmap(Assets.INFO_CAPACITOR), capacitorImage, Assets.INFO_CAPACITOR);
        capacitorText.draw(canvas, 310f, 642f);

        drawPanel(canvas, temperaturePanel, Texts.INFO_TEMPERATURE_HEADER);
        ImagePlaceholder.draw(canvas, assets.getBitmap(Assets.INFO_TEMPERATURE), temperatureImage, Assets.INFO_TEMPERATURE);
        temperatureText.draw(canvas, 270f, 1050f);

        nextButton.draw(canvas);
    }

    private void drawPanel(Canvas canvas, RectF panel, String header) {
        Gfx.roundRect(canvas, panel, 24f, Palette.PANEL, Palette.PANEL_BORDER, 3f);
        Gfx.centeredText(canvas, header, panel.left + 24f, panel.top + 42f, headerPaint);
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
