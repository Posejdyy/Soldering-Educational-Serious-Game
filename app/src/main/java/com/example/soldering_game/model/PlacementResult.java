package com.example.soldering_game.model;

/** Wynik próby upuszczenia elementu na płytkę (patrz {@link PcbBoard#tryPlace}). */
public enum PlacementResult {
    /** Element trafił we właściwe miejsce, jest dobrze zorientowany i został zamocowany. */
    ACCEPTED,
    /** Upuszczono poza jakimkolwiek polem na element. */
    MISSED,
    /** Pole istnieje, ale jest przeznaczone dla innego rodzaju elementu. */
    WRONG_TYPE,
    /** Pole jest już zajęte. */
    SLOT_OCCUPIED,
    /** Właściwe pole i typ, ale zły obrót lub zła polaryzacja elementu. */
    WRONG_ORIENTATION
}
