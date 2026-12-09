package com.example.soldering_game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Poziomy gry: każdy to inna płytka (więcej elementów, różne orientacje). Cały poziom to czysta
 * definicja danych - nie zna Androida ani rysowania. Każde wywołanie {@link LevelDef#createBoard()}
 * tworzy nową, pustą płytkę, więc poziom można powtarzać.
 */
public final class Levels {

    /** Schematy układów pokazywane nad płytką (pliki w assets). */
    public static final String SCHEMATIC_HALF_WAVE = "schematics/half_wave.png";
    public static final String SCHEMATIC_FULL_WAVE = "schematics/full_wave.png";

    private static final List<LevelDef> ALL;

    static {
        List<LevelDef> list = new ArrayList<>();
        list.add(new LevelDef(1, "Pierwsza płytka", PcbBoard::createTutorialBoard, null, true));
        list.add(new LevelDef(2, "Prostownik jednopołówkowy", Levels::createHalfWaveBoard,
                SCHEMATIC_HALF_WAVE, false));
        list.add(new LevelDef(3, "Prostownik dwupołówkowy", Levels::createBridgeBoard,
                SCHEMATIC_FULL_WAVE, false));
        ALL = Collections.unmodifiableList(list);
    }

    private Levels() {
    }

    public static int count() {
        return ALL.size();
    }

    /** @param index numer poziomu liczony od 0 */
    public static LevelDef get(int index) {
        return ALL.get(index);
    }

    public static boolean hasNext(int index) {
        return index + 1 < ALL.size();
    }

    public static List<LevelDef> all() {
        return ALL;
    }

    /** Fabryka płytki (osobny interfejs, żeby model nie zależał od niczego poza Javą). */
    public interface BoardFactory {
        PcbBoard create();
    }

    /** Definicja jednego poziomu. */
    public static final class LevelDef {
        private final int number;
        private final String name;
        private final BoardFactory factory;
        private final String schematicAsset;
        private final boolean markings;

        /**
         * @param schematicAsset ścieżka schematu w assets pokazywanego nad płytką (null = brak)
         * @param markings       czy płytka ma oznaczenia (symbole, strefy, nazwy elementów);
         *                       poziomy ze schematem nie mają - gracz czyta układ ze schematu
         */
        LevelDef(int number, String name, BoardFactory factory, String schematicAsset, boolean markings) {
            this.number = number;
            this.name = name;
            this.factory = factory;
            this.schematicAsset = schematicAsset;
            this.markings = markings;
        }

        /** Schemat układu (ścieżka w assets) albo null, gdy poziom go nie ma. */
        public String getSchematicAsset() {
            return schematicAsset;
        }

        public boolean hasSchematic() {
            return schematicAsset != null;
        }

        /** Czy na płytce rysujemy symbole, strefy upuszczania i nazwy elementów. */
        public boolean hasBoardMarkings() {
            return markings;
        }

        /** Numer poziomu liczony od 1 (do wyświetlania). */
        public int getNumber() {
            return number;
        }

        public String getName() {
            return name;
        }

        /** Pusta płytka do układania. */
        public PcbBoard createBoard() {
            return factory.create();
        }

        /** Płytka z gotowymi elementami (tryb "Tylko Lutowanie"). */
        public PcbBoard createAssembledBoard() {
            return factory.create().fillCorrectly();
        }
    }

    // ---------------------------------------------------------------- płytki

    /**
     * Poziom 2: prostownik jednopołówkowy (transformator, dioda, rezystor obciążenia).
     * Wyprowadzenia wtórne transformatora (stały element) są na lewo; dioda leży na górnej
     * gałęzi (anoda od strony transformatora), rezystor pionowo po prawej.
     */
    private static PcbBoard createHalfWaveBoard() {
        PcbBoard board = new PcbBoard(640f, 420f);
        board.addFixedSlot(new BoardSlot("Tr", ComponentType.TRANSFORMER, 100f, 210f, 90f, 160f, 70f, 90f));
        board.addSlot(new BoardSlot("D", ComponentType.DIODE, 340f, 140f, 200f, 80f, 70f, 0f));
        board.addSlot(new BoardSlot("R", ComponentType.RESISTOR, 565f, 210f, 80f, 200f, 70f, 90f));
        board.addTrace(100f, 140f, 270f, 140f);                  // Tr -> anoda D
        board.addTrace(410f, 140f, 565f, 140f);                  // katoda D -> R
        board.addTrace(565f, 280f, 100f, 280f);                  // R -> Tr (powrót)
        return board;
    }

    /**
     * Poziom 3: prostownik dwupołówkowy (mostek Graetza): transformator, cztery diody i rezystor.
     * Dwie gałęzie po dwie diody (wszystkie katodami do góry, do szyny "+"), transformator
     * między nimi, a rezystor po prawej między szynami "+" (góra) i "-" (dół).
     */
    private static PcbBoard createBridgeBoard() {
        PcbBoard board = new PcbBoard(640f, 640f);
        board.addFixedSlot(new BoardSlot("Tr", ComponentType.TRANSFORMER, 245f, 320f, 160f, 90f, 70f, 0f));
        board.addSlot(new BoardSlot("D1", ComponentType.DIODE, 90f, 170f, 80f, 200f, 70f, 270f));
        board.addSlot(new BoardSlot("D2", ComponentType.DIODE, 400f, 170f, 80f, 200f, 70f, 270f));
        board.addSlot(new BoardSlot("D3", ComponentType.DIODE, 90f, 470f, 80f, 200f, 70f, 270f));
        board.addSlot(new BoardSlot("D4", ComponentType.DIODE, 400f, 470f, 80f, 200f, 70f, 270f));
        board.addSlot(new BoardSlot("R", ComponentType.RESISTOR, 560f, 320f, 80f, 200f, 70f, 90f));
        board.addTrace(90f, 100f, 400f, 100f);                    // szyna "+"
        board.addTrace(400f, 100f, 560f, 100f, 560f, 250f);       // "+" -> R
        board.addTrace(90f, 540f, 400f, 540f);                    // szyna "-"
        board.addTrace(400f, 540f, 560f, 540f, 560f, 390f);       // "-" -> R
        board.addTrace(90f, 240f, 90f, 400f);                     // węzeł lewej gałęzi (D1/D3)
        board.addTrace(400f, 240f, 400f, 400f);                   // węzeł prawej gałęzi (D2/D4)
        board.addTrace(175f, 320f, 90f, 320f, 90f, 240f);         // Tr -> lewa gałąź
        board.addTrace(315f, 320f, 400f, 320f, 400f, 240f);       // Tr -> prawa gałąź
        return board;
    }
}
