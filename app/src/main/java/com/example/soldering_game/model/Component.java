package com.example.soldering_game.model;

/** Pojedynczy element elektroniczny, który gracz przenosi z ekwipunku na płytkę. */
public final class Component {

    private final ComponentType type;

    /**
     * Obrót elementu w stopniach zgodnie z ruchem wskazówek zegara, zawsze w zakresie [0, 360).
     * 0 = orientacja domyślna: katoda diody (pasek) po prawej, minus kondensatora po lewej.
     */
    private float rotationDeg;

    private BoardSlot slot;

    public Component(ComponentType type) {
        this.type = type;
    }

    public ComponentType getType() {
        return type;
    }

    public float getRotationDeg() {
        return rotationDeg;
    }

    public void setRotationDeg(float degrees) {
        float normalized = degrees % 360f;
        this.rotationDeg = normalized < 0f ? normalized + 360f : normalized;
    }

    /** Obraca element o 90° zgodnie z ruchem wskazówek zegara. */
    public void rotateClockwise() {
        setRotationDeg(rotationDeg + 90f);
    }

    public boolean isPlaced() {
        return slot != null;
    }

    /** Pole, w którym element leży (null, jeśli wciąż jest w ekwipunku). */
    public BoardSlot getSlot() {
        return slot;
    }

    void attachTo(BoardSlot slot) {
        this.slot = slot;
    }
}
