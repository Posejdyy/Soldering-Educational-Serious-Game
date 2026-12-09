package com.example.soldering_game.model;

/** Ocena pojedynczego luta (pada). */
public enum JointQuality {
    /** Pad jeszcze nie zlutowany (albo zdjęto grot, zanim dodano cynę). */
    NONE,
    /** Gładki, błyszczący "wulkanik": właściwa ilość cyny na dobrze nagrzanym padzie. */
    GOOD,
    /** Za mało cyny - lut nie obejmuje całego styku, połączenie jest słabe. */
    TOO_LITTLE,
    /** Za dużo cyny - kulka, która może zewrzeć sąsiednie ścieżki. */
    TOO_MUCH,
    /** Zbyt długie grzanie - pad się spalił i odkleja od laminatu. */
    BURNED;

    public boolean isGood() {
        return this == GOOD;
    }
}
