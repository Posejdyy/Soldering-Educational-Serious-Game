package com.example.soldering_game.model;

/**
 * Miejsce na płytce przeznaczone na jeden element (np. "D1" na diodę).
 *
 * <p>Współrzędne są podane w układzie płytki (lewy górny róg płytki = 0,0). Każde pole ma dwa
 * punkty lutownicze ("pady") - z nich skorzysta mechanika lutowania w następnym etapie.
 *
 * <p>Pole ma też wymaganą orientację ({@code requiredRotationDeg}). Przy obrocie 0° pady leżą
 * w poziomie (pad 0 po lewej, pad 1 po prawej); obrót o 90° układa je w pionie (pad 0 u góry),
 * a o 180° zamienia je stronami. Wymiary pola ({@code width} x {@code height}) podaje się już
 * dla tej orientacji.
 */
public final class BoardSlot {

    private final String label;
    private final ComponentType acceptedType;
    private final float centerX;
    private final float centerY;
    private final float width;
    private final float height;
    private final float padOffset;
    private final float requiredRotationDeg;

    private Component occupant;
    private boolean fixed;

    /**
     * @param padOffset           odległość każdego z dwóch padów od środka pola
     * @param requiredRotationDeg obrót (zgodnie z ruchem wskazówek zegara), który element musi
     *                            mieć, by pasował do tego pola i był poprawnie spolaryzowany
     */
    public BoardSlot(String label, ComponentType acceptedType,
                     float centerX, float centerY, float width, float height,
                     float padOffset, float requiredRotationDeg) {
        this.label = label;
        this.acceptedType = acceptedType;
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;
        this.padOffset = padOffset;
        this.requiredRotationDeg = requiredRotationDeg;
    }

    /** Czy punkt leży w polu powiększonym z każdej strony o {@code margin} (tolerancja palca). */
    public boolean contains(float x, float y, float margin) {
        return Math.abs(x - centerX) <= width / 2f + margin
                && Math.abs(y - centerY) <= height / 2f + margin;
    }

    public float distanceTo(float x, float y) {
        float dx = x - centerX;
        float dy = y - centerY;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    public String getLabel() {
        return label;
    }

    public ComponentType getAcceptedType() {
        return acceptedType;
    }

    public float getCenterX() {
        return centerX;
    }

    public float getCenterY() {
        return centerY;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getRequiredRotationDeg() {
        return requiredRotationDeg;
    }

    /** Odległość każdego z padów od środka pola (wzdłuż osi elementu). */
    public float getPadOffset() {
        return padOffset;
    }

    /** Pozycja X punktu lutowniczego (index 0 lub 1) z uwzględnieniem wymaganej orientacji. */
    public float getPadX(int index) {
        return centerX + padSign(index) * padOffset * (float) Math.cos(Math.toRadians(requiredRotationDeg));
    }

    /** Pozycja Y punktu lutowniczego (index 0 lub 1) z uwzględnieniem wymaganej orientacji. */
    public float getPadY(int index) {
        return centerY + padSign(index) * padOffset * (float) Math.sin(Math.toRadians(requiredRotationDeg));
    }

    private static float padSign(int index) {
        return index == 0 ? -1f : 1f;
    }

    /**
     * Pole ze stałym elementem (np. transformator): element jest od początku na płytce, nie ma go
     * w ekwipunku i nie można na nim niczego upuścić, ale jego pady też trzeba przylutować.
     */
    public boolean isFixed() {
        return fixed;
    }

    public boolean isOccupied() {
        return occupant != null;
    }

    public Component getOccupant() {
        return occupant;
    }

    void markFixed() {
        fixed = true;
    }

    void place(Component component) {
        occupant = component;
        component.attachTo(this);
    }
}
