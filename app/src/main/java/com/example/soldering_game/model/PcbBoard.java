package com.example.soldering_game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Model płytki PCB: rozmiar, pola na elementy i ścieżki miedzi. Zawiera całą logikę weryfikacji
 * układania (miejsce, typ i orientacja), ale nie zna Androida ani rysowania - dzięki temu można ją
 * testować zwykłym JUnit i ponownie wykorzystać w etapie lutowania (pady z {@link BoardSlot}).
 *
 * <p>Współrzędne w układzie płytki: (0,0) to lewy górny róg płytki.
 */
public final class PcbBoard {

    /** Tolerancja trafienia: pole na element jest "powiększone" o tyle z każdej strony. */
    public static final float SNAP_MARGIN = 40f;

    /** Dopuszczalne odchylenie obrotu od wymaganego (obroty są co 90°, więc to tylko zapas). */
    public static final float ORIENTATION_TOLERANCE_DEG = 10f;

    /**
     * Rotacje, z których wybieramy początkowy obrót elementu w ekwipunku (w tej kolejności, więc
     * pierwsze wybory wymagają najmniej obrotów). Wybieramy tylko takie, które są ZŁE dla
     * każdego pola danego typu - dzięki temu KAŻDY element trzeba obrócić przynajmniej raz,
     * niezależnie od tego, w które pole tego typu go włożymy.
     */
    private static final float[] INITIAL_ROTATION_CANDIDATES = {270f, 180f, 90f, 0f};

    private final float width;
    private final float height;
    private final List<BoardSlot> slots = new ArrayList<>();
    private final List<float[]> traces = new ArrayList<>();

    public PcbBoard(float width, float height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Płytka z pierwszego poziomu, połączona w pętlę D1 → R1 → L1 → C1 → D1:
     * <ul>
     *   <li>D1 - dioda, katoda (pasek) po prawej (0°),</li>
     *   <li>R1 - rezystor, poziomo (0° lub 180°),</li>
     *   <li>C1 - kondensator elektrolityczny, plus po LEWEJ (180°),</li>
     *   <li>L1 - cewka, leży PIONOWO (90° lub 270°).</li>
     * </ul>
     */
    public static PcbBoard createTutorialBoard() {
        PcbBoard board = new PcbBoard(640f, 760f);
        board.addSlot(new BoardSlot("D1", ComponentType.DIODE, 170f, 210f, 200f, 80f, 70f, 0f));
        board.addSlot(new BoardSlot("R1", ComponentType.RESISTOR, 470f, 210f, 200f, 80f, 70f, 0f));
        board.addSlot(new BoardSlot("C1", ComponentType.CAPACITOR, 170f, 520f, 160f, 120f, 30f, 180f));
        board.addSlot(new BoardSlot("L1", ComponentType.INDUCTOR, 470f, 520f, 80f, 200f, 70f, 90f));
        // Ścieżki łączą pady (x0,y0,x1,y1,...):
        board.addTrace(240f, 210f, 400f, 210f);                                   // D1 -> R1
        board.addTrace(540f, 210f, 600f, 210f, 600f, 450f, 470f, 450f);           // R1 -> L1 (górny pad)
        board.addTrace(470f, 590f, 470f, 620f, 200f, 620f, 200f, 520f);           // L1 (dolny pad) -> C1
        board.addTrace(140f, 520f, 140f, 570f, 50f, 570f, 50f, 210f, 100f, 210f); // C1 -> D1
        return board;
    }

    /**
     * Ta sama płytka, ale ze wszystkimi elementami już poprawnie ułożonymi - start trybu
     * "Tylko Lutowanie" (pomija układanie i od razu przechodzi do lutowania).
     */
    public static PcbBoard createAssembledTutorialBoard() {
        return createTutorialBoard().fillCorrectly();
    }

    /** Układa w każdym polu element właściwego typu i w wymaganej orientacji. @return ta płytka */
    public PcbBoard fillCorrectly() {
        for (BoardSlot slot : slots) {
            if (slot.isOccupied()) {
                continue;
            }
            Component component = new Component(slot.getAcceptedType());
            component.setRotationDeg(slot.getRequiredRotationDeg());
            slot.place(component);
        }
        return this;
    }

    // ---------------------------------------------------------------- budowa płytki

    public void addSlot(BoardSlot slot) {
        slots.add(slot);
    }

    /**
     * Dodaje pole ze stałym elementem, który jest już ułożony (np. transformator w układzie
     * prostownika). Takiego elementu nie ma w ekwipunku i nie da się go podmienić.
     */
    public void addFixedSlot(BoardSlot slot) {
        slot.markFixed();
        slots.add(slot);
        Component component = new Component(slot.getAcceptedType());
        component.setRotationDeg(slot.getRequiredRotationDeg());
        slot.place(component);
    }

    /** Dodaje ścieżkę miedzi jako łamaną: x0, y0, x1, y1, ... */
    public void addTrace(float... points) {
        traces.add(points);
    }

    /**
     * Tworzy ekwipunek: po jednym elemencie na każde pole, więc poziom zawsze da się ukończyć.
     * Elementy zaczynają w złej orientacji - gracz musi je obrócić.
     */
    public List<Component> createInventory() {
        List<Component> inventory = new ArrayList<>();
        int[] pickedPerType = new int[ComponentType.values().length];
        for (BoardSlot slot : slots) {
            if (slot.isFixed()) {
                continue;
            }
            ComponentType type = slot.getAcceptedType();
            List<Float> wrongForAll = rotationsWrongForAllSlotsOf(type);
            float rotation;
            if (wrongForAll.isEmpty()) {
                rotation = slot.getRequiredRotationDeg() + 90f;   // awaryjnie (nie zdarza się na poziomach)
            } else {
                rotation = wrongForAll.get(pickedPerType[type.ordinal()]++ % wrongForAll.size());
            }
            Component component = new Component(type);
            component.setRotationDeg(rotation);
            inventory.add(component);
        }
        return inventory;
    }

    private List<Float> rotationsWrongForAllSlotsOf(ComponentType type) {
        List<Float> result = new ArrayList<>();
        for (float rotation : INITIAL_ROTATION_CANDIDATES) {
            Component probe = new Component(type);
            probe.setRotationDeg(rotation);
            boolean wrongEverywhere = true;
            for (BoardSlot slot : slots) {
                if (!slot.isFixed() && slot.getAcceptedType() == type && isOrientationCorrect(probe, slot)) {
                    wrongEverywhere = false;
                    break;
                }
            }
            if (wrongEverywhere) {
                result.add(rotation);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- logika układania

    /** Pole, nad którym znajduje się punkt (najbliższe środkiem, gdy tolerancje się nakładają). */
    public BoardSlot findSlotAt(float x, float y) {
        BoardSlot best = null;
        float bestDistance = Float.MAX_VALUE;
        for (BoardSlot slot : slots) {
            if (!slot.isFixed() && slot.contains(x, y, SNAP_MARGIN)) {
                float distance = slot.distanceTo(x, y);
                if (distance < bestDistance) {
                    best = slot;
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    /**
     * Próbuje ułożyć element w miejscu upuszczenia. Sprawdza kolejno: czy trafiono w pole,
     * czy to pole na ten typ elementu, czy jest wolne i czy element ma właściwą orientację.
     * Przy sukcesie element zostaje przypięty do pola.
     *
     * @param x,y punkt upuszczenia w układzie płytki
     */
    public PlacementResult tryPlace(Component component, float x, float y) {
        BoardSlot target = findSlotAt(x, y);
        if (target == null) {
            return PlacementResult.MISSED;
        }
        if (target.getAcceptedType() != component.getType()) {
            return PlacementResult.WRONG_TYPE;
        }
        if (target.isOccupied()) {
            return PlacementResult.SLOT_OCCUPIED;
        }
        if (!isOrientationCorrect(component, target)) {
            return PlacementResult.WRONG_ORIENTATION;
        }
        target.place(component);
        return PlacementResult.ACCEPTED;
    }

    /**
     * Czy obrót elementu pasuje do pola.
     * <ul>
     *   <li>Element spolaryzowany (dioda, kondensator) musi mieć obrót równy wymaganemu.</li>
     *   <li>Element niespolaryzowany (rezystor, cewka) może być też obrócony o 180°
     *       (działa tak samo), ale nie o 90° - wtedy jego wyprowadzenia nie trafiają w pady.</li>
     * </ul>
     */
    public boolean isOrientationCorrect(Component component, BoardSlot slot) {
        float diff = Math.abs(component.getRotationDeg() - slot.getRequiredRotationDeg()) % 360f;
        if (diff > 180f) {
            diff = 360f - diff;
        }
        if (!component.getType().isPolarized()) {
            diff = Math.min(diff, 180f - diff);
        }
        return diff <= ORIENTATION_TOLERANCE_DEG;
    }

    public boolean isComplete() {
        for (BoardSlot slot : slots) {
            if (!slot.isOccupied()) {
                return false;
            }
        }
        return !slots.isEmpty();
    }

    // ---------------------------------------------------------------- dostęp do danych

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public List<BoardSlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }

    public List<float[]> getTraces() {
        return Collections.unmodifiableList(traces);
    }
}
