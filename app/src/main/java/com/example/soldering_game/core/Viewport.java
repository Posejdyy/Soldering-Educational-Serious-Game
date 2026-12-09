package com.example.soldering_game.core;

import android.graphics.Canvas;

/**
 * Wirtualny viewport (odpowiednik FitViewport z LibGDX).
 *
 * <p>Cała gra jest układana we stałych "współrzędnych świata" (np. 720 x 1440), niezależnie
 * od rozdzielczości telefonu. Viewport skaluje ten świat do ekranu z zachowaniem proporcji
 * (puste pasy po bokach) i przelicza współrzędne dotyku z pikseli ekranu na współrzędne świata.
 */
public final class Viewport {

    private final float worldWidth;
    private final float worldHeight;

    private float scale = 1f;
    private float offsetX;
    private float offsetY;

    public Viewport(float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
    }

    /** Wywołać po każdej zmianie rozmiaru widoku. */
    public void onSurfaceChanged(int surfaceWidth, int surfaceHeight) {
        scale = Math.min(surfaceWidth / worldWidth, surfaceHeight / worldHeight);
        offsetX = (surfaceWidth - worldWidth * scale) * 0.5f;
        offsetY = (surfaceHeight - worldHeight * scale) * 0.5f;
    }

    /** Ustawia transformację i przycięcie Canvasa tak, aby rysować we współrzędnych świata. */
    public void apply(Canvas canvas) {
        canvas.translate(offsetX, offsetY);
        canvas.scale(scale, scale);
        canvas.clipRect(0f, 0f, worldWidth, worldHeight);
    }

    public float toWorldX(float screenX) {
        return (screenX - offsetX) / scale;
    }

    public float toWorldY(float screenY) {
        return (screenY - offsetY) / scale;
    }
}
