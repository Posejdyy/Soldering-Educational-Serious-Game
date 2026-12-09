package com.example.soldering_game.model;

/** Rodzaje elementów elektronicznych, które gracz układa na płytce. */
public enum ComponentType {
    DIODE("Dioda", "diody", true),
    RESISTOR("Rezystor", "rezystora", false),
    CAPACITOR("Kondensator", "kondensatora", true),
    INDUCTOR("Cewka", "cewki", false),
    /** Stały element płytek-układów (źródło napięcia): jest już na płytce, gracz go nie układa. */
    TRANSFORMER("Transformator", "transformatora", false);

    private final String displayName;
    private final String genitiveName;
    private final boolean polarized;

    ComponentType(String displayName, String genitiveName, boolean polarized) {
        this.displayName = displayName;
        this.genitiveName = genitiveName;
        this.polarized = polarized;
    }

    /** Nazwa w mianowniku, np. "Dioda". */
    public String getDisplayName() {
        return displayName;
    }

    /** Nazwa w dopełniaczu, np. "diody" (do komunikatów typu "miejsce dla diody"). */
    public String getGenitiveName() {
        return genitiveName;
    }

    /**
     * Czy element ma biegunowość. Spolaryzowany (dioda, kondensator elektrolityczny) trzeba
     * wlutować dokładnie w jedną stronę; niespolaryzowany (rezystor, cewka) działa tak samo
     * po obróceniu o 180°, ale nadal musi leżeć wzdłuż swoich padów.
     */
    public boolean isPolarized() {
        return polarized;
    }
}
