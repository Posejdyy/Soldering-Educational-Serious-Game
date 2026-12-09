package com.example.soldering_game.ui;

import android.graphics.Canvas;

import com.example.soldering_game.model.PcbBoard;

/**
 * Gdzie na ekranie (w świecie gry 720 x 1440) stoi płytka i w jakiej skali. Model płytki zna
 * tylko własny układ współrzędnych, a ta klasa tłumaczy go na ekran i z powrotem
 * (do dotyku), dzięki czemu każda płytka - także większa niż wolne miejsce - mieści się na ekranie.
 *
 * <p>Dwa układy: <b>układanie</b> (nad płytką może być schemat, więc płytka dostaje mniej
 * miejsca i bywa pomniejszona) oraz <b>lutowanie</b> (zawsze skala 1, płytka wycentrowana
 * w pionie nad panelem sterowania).
 */
public final class BoardLayout {

    // Ekran układania bez schematu (poziom 1) - płytka 640 x 760 tuż pod tytułem.
    private static final float PLAIN_X = 40f;
    private static final float PLAIN_Y = 190f;

    // Ekran układania ze schematem: wolny obszar na płytkę pod schematem i nad ekwipunkiem.
    private static final float SCHEMATIC_AREA_X = 40f;
    private static final float SCHEMATIC_AREA_Y = 420f;
    private static final float SCHEMATIC_AREA_W = 640f;
    private static final float SCHEMATIC_AREA_H = 560f;

    // Ekran lutowania: obszar nad panelem sterowania.
    private static final float SOLDER_AREA_X = 40f;
    private static final float SOLDER_AREA_Y = 190f;
    private static final float SOLDER_AREA_W = 640f;
    private static final float SOLDER_AREA_H = 760f;

    private final float offsetX;
    private final float offsetY;
    private final float scale;
    private final float height;

    private BoardLayout(float offsetX, float offsetY, float scale, float boardHeight) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.scale = scale;
        this.height = boardHeight * scale;
    }

    /** Układanie: {@code withSchematic} - czy nad płytką jest panel ze schematem. */
    public static BoardLayout forPlacement(PcbBoard board, boolean withSchematic) {
        if (!withSchematic) {
            return fit(board, PLAIN_X, PLAIN_Y, SOLDER_AREA_W, SOLDER_AREA_H, false);
        }
        return fit(board, SCHEMATIC_AREA_X, SCHEMATIC_AREA_Y, SCHEMATIC_AREA_W, SCHEMATIC_AREA_H, true);
    }

    /** Lutowanie: ta sama skala co na ekranie układania poziomu bez schematu (1:1). */
    public static BoardLayout forSoldering(PcbBoard board) {
        return fit(board, SOLDER_AREA_X, SOLDER_AREA_Y, SOLDER_AREA_W, SOLDER_AREA_H, true);
    }

    /**
     * Wpasowuje płytkę w obszar (bez powiększania). {@code center} = wyśrodkuj w obszarze,
     * w przeciwnym razie płytka dotyka lewego górnego rogu obszaru.
     */
    private static BoardLayout fit(PcbBoard board, float areaX, float areaY, float areaW, float areaH,
                                   boolean center) {
        float scale = Math.min(1f, Math.min(areaW / board.getWidth(), areaH / board.getHeight()));
        float x = areaX;
        float y = areaY;
        if (center) {
            x += (areaW - board.getWidth() * scale) / 2f;
            y += (areaH - board.getHeight() * scale) / 2f;
        }
        return new BoardLayout(x, y, scale, board.getHeight());
    }

    /** Przesuwa i skaluje canvas tak, by rysować w układzie płytki. Parą do {@code canvas.restore()}. */
    public void apply(Canvas canvas) {
        canvas.translate(offsetX, offsetY);
        canvas.scale(scale, scale);
    }

    /** Punkt ekranu -> współrzędna X w układzie płytki. */
    public float toBoardX(float screenX) {
        return (screenX - offsetX) / scale;
    }

    /** Punkt ekranu -> współrzędna Y w układzie płytki. */
    public float toBoardY(float screenY) {
        return (screenY - offsetY) / scale;
    }

    public float toScreenX(float boardX) {
        return offsetX + boardX * scale;
    }

    public float toScreenY(float boardY) {
        return offsetY + boardY * scale;
    }

    public float getScale() {
        return scale;
    }

    /** Dolna krawędź płytki na ekranie. */
    public float getBottom() {
        return offsetY + height;
    }
}
