package com.example.soldering_game.model;

/** Rodzaj cyny do wyboru przed lutowaniem. Zakresy temperatur jak w "Pigułce wiedzy". */
public enum SolderType {
    LEADED("Cyna ołowiowa (Sn60Pb40)", "ołowiowa", 315, 340),
    LEAD_FREE("Cyna bezołowiowa (SAC305)", "bezołowiowa", 350, 380);

    private final String displayName;
    private final String shortName;
    private final int idealMinC;
    private final int idealMaxC;

    SolderType(String displayName, String shortName, int idealMinC, int idealMaxC) {
        this.displayName = displayName;
        this.shortName = shortName;
        this.idealMinC = idealMinC;
        this.idealMaxC = idealMaxC;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Krótka nazwa do przymiotnika: "cyna ołowiowa". */
    public String getShortName() {
        return shortName;
    }

    /** Zalecany zakres temperatury grota dla tej cyny (°C). */
    public int getIdealMinC() {
        return idealMinC;
    }

    public int getIdealMaxC() {
        return idealMaxC;
    }
}
