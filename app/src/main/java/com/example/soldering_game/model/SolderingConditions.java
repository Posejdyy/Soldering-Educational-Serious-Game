package com.example.soldering_game.model;

/**
 * Warunki lutowania: rodzaj cyny i temperatura grota. Zamieniają się na dwie liczby, które
 * wpływają na mechanikę {@link SolderJoint}:
 * <ul>
 *   <li>{@code heatRate} - jak szybko nagrzewa się pad (1,0 = idealnie; mniej = wolniej,
 *       więcej = szybciej, a pad szybciej się pali),</li>
 *   <li>{@code meltsSolder} - czy cyna w ogóle topi się przy tej temperaturze.</li>
 * </ul>
 * Czysta logika bez Androida.
 */
public final class SolderingConditions {

    /** Temperatury grota do wyboru (°C). */
    public static final int[] TIP_TEMPERATURES = {250, 300, 330, 360, 420};

    /** Szybkość nagrzewania pada dla kolejnych temperatur z {@link #TIP_TEMPERATURES}. */
    private static final float[] RATE_LEADED = {0.5f, 0.85f, 1.0f, 1.25f, 1.9f};
    private static final float[] RATE_LEAD_FREE = {0.6f, 0.6f, 0.85f, 1.0f, 1.6f};

    /** Ołowiowa 330°C - warunki "idealne" (domyślne, gdy gracz niczego nie wybiera). */
    public static final SolderingConditions STANDARD = of(SolderType.LEADED, 330);

    private final SolderType type;
    private final int temperatureC;
    private final float heatRate;
    private final boolean meltsSolder;

    private SolderingConditions(SolderType type, int temperatureC, float heatRate, boolean meltsSolder) {
        this.type = type;
        this.temperatureC = temperatureC;
        this.heatRate = heatRate;
        this.meltsSolder = meltsSolder;
    }

    /** @param temperatureC jedna z wartości {@link #TIP_TEMPERATURES} (inne dostają najbliższą) */
    public static SolderingConditions of(SolderType type, int temperatureC) {
        int index = nearestIndex(temperatureC);
        float[] rates = type == SolderType.LEADED ? RATE_LEADED : RATE_LEAD_FREE;
        // Cyna bezołowiowa nie topi się na najzimniejszym grocie (250°C).
        boolean melts = !(type == SolderType.LEAD_FREE && index == 0);
        return new SolderingConditions(type, TIP_TEMPERATURES[index], rates[index], melts);
    }

    /** Temperatura z listy mieszcząca się w zalecanym zakresie cyny (dokładnie jedna). */
    public static int idealTemperature(SolderType type) {
        for (int temperature : TIP_TEMPERATURES) {
            if (temperature >= type.getIdealMinC() && temperature <= type.getIdealMaxC()) {
                return temperature;
            }
        }
        return TIP_TEMPERATURES[2];
    }

    private static int nearestIndex(int temperatureC) {
        int best = 0;
        for (int i = 1; i < TIP_TEMPERATURES.length; i++) {
            if (Math.abs(TIP_TEMPERATURES[i] - temperatureC) < Math.abs(TIP_TEMPERATURES[best] - temperatureC)) {
                best = i;
            }
        }
        return best;
    }

    public SolderType getType() {
        return type;
    }

    public int getTemperatureC() {
        return temperatureC;
    }

    public float getHeatRate() {
        return heatRate;
    }

    public boolean meltsSolder() {
        return meltsSolder;
    }

    /** Czy grot jest wyraźnie za gorący (pad pali się dużo szybciej). */
    public boolean isTooHot() {
        return heatRate > 1.4f;
    }
}
