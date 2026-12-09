package com.example.soldering_game.model;

/**
 * Jeden punkt lutowniczy (pad) i przebieg jego lutowania. Czysta logika bez Androida.
 *
 * <p>Przebieg zgodny z "Pigułką wiedzy": najpierw grzejemy pad grotem, gdy jest dość gorący
 * dodajemy cynę, potem zabieramy cynę (przestajemy podawać) i dopiero wtedy zdejmujemy grot.
 * Czas liczymy w sekundach, a klasa dostaje tylko kolejne kroki czasu ({@link #update}),
 * więc zachowanie nie zależy od zegara i da się je dokładnie testować.
 */
public final class SolderJoint {

    /** Po tylu sekundach grzania pad jest dość gorący, by topić cynę. */
    public static final float HEAT_READY_SECONDS = 1.0f;
    /** Od tego czasu pad jest na granicy przegrzania - ostrzeżenie, jeszcze bez szkód. */
    public static final float HEAT_WARNING_SECONDS = 2.5f;
    /**
     * Po tylu sekundach grzania pad jest przegrzany i lut jest zepsuty (pad się pali, a grot
     * zdejmuje się automatycznie). Wejście w strefę przegrzania = zepsuty lut.
     */
    public static final float HEAT_BURN_SECONDS = 3.0f;
    /** Skala wskaźnika temperatury (za granicą spalenia pokazujemy strefę "spalony"). */
    public static final float HEAT_GAUGE_MAX = 3.5f;

    /** Ilość cyny (w sekundach podawania) uznawana za dobrą: dolna i górna granica. */
    public static final float SOLDER_GOOD_MIN = 0.8f;
    public static final float SOLDER_GOOD_MAX = 1.6f;
    /** Maksymalna ilość cyny, jaką da się nałożyć na jeden pad (skala wskaźnika cyny). */
    public static final float SOLDER_MAX = 2.4f;
    /** Mniej cyny niż to jest traktowane jak brak cyny (lut się nie liczy). */
    private static final float SOLDER_NONE = 0.05f;

    private final BoardSlot slot;
    private final int padIndex;
    private SolderingConditions conditions = SolderingConditions.STANDARD;

    private boolean ironOn;
    private float heatSeconds;
    private float solderSeconds;
    private boolean coldFeedAttempt;
    private JointQuality quality = JointQuality.NONE;
    private int attempts;

    public SolderJoint(BoardSlot slot, int padIndex) {
        this.slot = slot;
        this.padIndex = padIndex;
    }

    /** Zmienia warunki (rodzaj cyny, temperatura grota); sensowne, gdy grot nie jest przyłożony. */
    public void setConditions(SolderingConditions conditions) {
        this.conditions = conditions;
    }

    public SolderingConditions getConditions() {
        return conditions;
    }

    // ---------------------------------------------------------------- przebieg lutowania

    /** Przykłada grot do pada. Nieudany lut (nie "dobry") można w ten sposób poprawić od nowa. */
    public void startHeating() {
        if (quality == JointQuality.GOOD) {
            return;
        }
        quality = JointQuality.NONE;
        heatSeconds = 0f;
        solderSeconds = 0f;
        coldFeedAttempt = false;
        ironOn = true;
        attempts++;
    }

    /**
     * @param feeding czy gracz w tej chwili podaje cynę
     * @return true, jeśli pad właśnie się spalił (grot został zdjęty automatycznie)
     */
    public boolean update(float deltaSeconds, boolean feeding) {
        if (!ironOn) {
            return false;
        }
        // heatSeconds to "efektywne" sekundy grzania: zimny grot nagrzewa wolniej, gorący szybciej.
        heatSeconds += deltaSeconds * conditions.getHeatRate();
        if (heatSeconds >= HEAT_BURN_SECONDS) {
            ironOn = false;
            quality = JointQuality.BURNED;
            return true;
        }
        if (feeding) {
            if (heatSeconds >= HEAT_READY_SECONDS && conditions.meltsSolder()) {
                solderSeconds = Math.min(SOLDER_MAX, solderSeconds + deltaSeconds);
            } else {
                // Za zimno: cyna nie topi się na padzie.
                coldFeedAttempt = true;
            }
        }
        return false;
    }

    /** Zdejmuje grot i ocenia lut. @return ocena (NONE, jeśli nie dodano cyny) */
    public JointQuality liftIron() {
        if (!ironOn) {
            return quality;
        }
        ironOn = false;
        if (solderSeconds < SOLDER_NONE) {
            quality = JointQuality.NONE;
        } else if (solderSeconds < SOLDER_GOOD_MIN) {
            quality = JointQuality.TOO_LITTLE;
        } else if (solderSeconds > SOLDER_GOOD_MAX) {
            quality = JointQuality.TOO_MUCH;
        } else {
            quality = JointQuality.GOOD;
        }
        return quality;
    }

    // ---------------------------------------------------------------- dostęp do danych

    /** Czy grot jest teraz przyłożony do tego pada. */
    public boolean isIronOn() {
        return ironOn;
    }

    /** Czy pad jest już dość gorący, by topić cynę. */
    public boolean isHotEnough() {
        return ironOn && heatSeconds >= HEAT_READY_SECONDS && conditions.meltsSolder();
    }

    /** Pad jest nagrzany, ale cyna przy tej temperaturze grota w ogóle się nie topi. */
    public boolean isHotButSolderWontMelt() {
        return ironOn && heatSeconds >= HEAT_READY_SECONDS && !conditions.meltsSolder();
    }

    /** Gracz próbował podawać cynę na zbyt zimny pad (do komunikatu "Za zimno"). */
    public boolean hadColdFeedAttempt() {
        return coldFeedAttempt;
    }

    public float getHeatSeconds() {
        return heatSeconds;
    }

    public float getSolderSeconds() {
        return solderSeconds;
    }

    public JointQuality getQuality() {
        return quality;
    }

    /** Ile razy przyłożono grot do tego pada (do podsumowania). */
    public int getAttempts() {
        return attempts;
    }

    public BoardSlot getSlot() {
        return slot;
    }

    public int getPadIndex() {
        return padIndex;
    }

    /** Pozycja pada w układzie płytki. */
    public float getX() {
        return slot.getPadX(padIndex);
    }

    public float getY() {
        return slot.getPadY(padIndex);
    }
}
