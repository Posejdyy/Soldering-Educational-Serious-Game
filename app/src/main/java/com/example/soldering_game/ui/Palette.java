package com.example.soldering_game.ui;

/** Kolory gry w jednym miejscu (łatwa zmiana motywu graficznego). */
public final class Palette {

    private Palette() {
    }

    // Tła i panele
    public static final int LETTERBOX = 0xFF050B08;
    public static final int BACKGROUND = 0xFF0B1F17;
    public static final int PANEL = 0xFF12332A;
    public static final int PANEL_BORDER = 0xFF2E6B57;

    // Tekst
    public static final int TEXT_PRIMARY = 0xFFF1F5F2;
    public static final int TEXT_SECONDARY = 0xFFA9C4B8;

    // Przyciski i komunikaty
    public static final int ACCENT = 0xFF2A9D63;
    public static final int NEUTRAL = 0xFF3B5B7A;
    public static final int DANGER = 0xFFC8473F;
    public static final int GOOD = 0xFF4ADE80;
    public static final int WARNING = 0xFFE0A526;

    // Płytka PCB
    public static final int PCB_GREEN = 0xFF146B3A;
    public static final int PCB_GREEN_DARK = 0xFF0C4A28;
    public static final int COPPER = 0xFFC9A24B;
    public static final int COPPER_DARK = 0xFF7A5F22;
    public static final int SILKSCREEN = 0xFFEFEFE6;

    /** Przyciemnia kolor (factor 0..1), zachowując kanał alfa. */
    public static int darken(int color, float factor) {
        int a = color & 0xFF000000;
        int r = (int) (((color >> 16) & 0xFF) * factor);
        int g = (int) (((color >> 8) & 0xFF) * factor);
        int b = (int) ((color & 0xFF) * factor);
        return a | (r << 16) | (g << 8) | b;
    }
}
