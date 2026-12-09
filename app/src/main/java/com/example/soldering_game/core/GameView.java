package com.example.soldering_game.core;

import android.content.Context;
import android.graphics.Canvas;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;

import com.example.soldering_game.ui.Palette;

/**
 * Jedyny widok gry: pętla gry (Choreographer, ~60 FPS), rysowanie i dotyk.
 *
 * <p>Wszystko dzieje się na wątku głównym, więc nie ma problemów z synchronizacją między
 * dotykiem a aktualizacją stanu. Dla gry 2D tego typu (kilka sprite'ów, rysowanie ścieżek)
 * w zupełności wystarcza przyspieszany sprzętowo Canvas.
 */
public final class GameView extends View implements Choreographer.FrameCallback {

    /** Maksymalny krok czasu - chroni logikę przed "skokiem" po wznowieniu aplikacji. */
    private static final float MAX_DELTA_SECONDS = 0.05f;

    private final GameContext ctx;
    private final Viewport viewport = new Viewport(GameContext.WORLD_WIDTH, GameContext.WORLD_HEIGHT);

    private boolean running;
    private long lastFrameNanos;

    public GameView(Context context, GameContext ctx) {
        super(context);
        this.ctx = ctx;
    }

    // ---------------------------------------------------------------- cykl życia pętli


    // Nothing to see on
    // public void test() {}

    public void resume() {
        if (running) {
            return;
        }
        running = true;
        lastFrameNanos = 0L;
        Choreographer.getInstance().postFrameCallback(this);
    }

    public void pause() {
        running = false;
        Choreographer.getInstance().removeFrameCallback(this);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!running) {
            return;
        }
        float delta = lastFrameNanos == 0L ? 0f : (frameTimeNanos - lastFrameNanos) / 1_000_000_000f;
        lastFrameNanos = frameTimeNanos;

        ctx.screens().update(Math.min(delta, MAX_DELTA_SECONDS));
        invalidate();
        Choreographer.getInstance().postFrameCallback(this);
    }

    // ---------------------------------------------------------------- rysowanie

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        viewport.onSurfaceChanged(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(Palette.LETTERBOX);
        canvas.save();
        viewport.apply(canvas);
        ctx.screens().render(canvas);
        canvas.restore();
    }

    // ---------------------------------------------------------------- dotyk

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Gra jest jednodotykowa: używamy tylko pierwszego wskaźnika.
        float x = viewport.toWorldX(event.getX());
        float y = viewport.toWorldY(event.getY());
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                ctx.screens().onTouchDown(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                ctx.screens().onTouchMove(x, y);
                break;
            case MotionEvent.ACTION_UP:
                ctx.screens().onTouchUp(x, y);
                break;
            case MotionEvent.ACTION_CANCEL:
                ctx.screens().onTouchCancel();
                break;
            default:
                break;
        }
        return true;
    }

    /** @return false, gdy żaden ekran nie ma już nic do zamknięcia (wtedy Activity kończy grę) */
    public boolean handleBackPressed() {
        return ctx.screens().handleBack();
    }
}
