package com.example.soldering_game.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Testy poziomów: spójność każdej płytki (bez emulatora). */
public class LevelsTest {

    /** Pola, na które gracz układa elementy (bez stałych, np. transformatora). */
    private static List<BoardSlot> placeable(PcbBoard board) {
        List<BoardSlot> result = new ArrayList<>();
        for (BoardSlot slot : board.getSlots()) {
            if (!slot.isFixed()) {
                result.add(slot);
            }
        }
        return result;
    }

    @Test
    public void hasThreeLevelsWithGrowingComponentCount() {
        assertEquals(3, Levels.count());
        assertEquals(4, placeable(Levels.get(0).createBoard()).size());
        assertEquals(2, placeable(Levels.get(1).createBoard()).size());   // prostownik 1-połówkowy: D, R
        assertEquals(5, placeable(Levels.get(2).createBoard()).size());   // mostek: D1-D4, R
        assertEquals(4, Levels.get(0).createBoard().getSlots().size());
        assertEquals(3, Levels.get(1).createBoard().getSlots().size());   // + transformator
        assertEquals(6, Levels.get(2).createBoard().getSlots().size());
        assertTrue(Levels.hasNext(0));
        assertTrue(Levels.hasNext(1));
        assertFalse(Levels.hasNext(2));
    }

    @Test
    public void everyCallCreatesAFreshEmptyBoard() {
        PcbBoard first = Levels.get(1).createBoard();
        first.fillCorrectly();
        assertTrue(first.isComplete());
        assertFalse(Levels.get(1).createBoard().isComplete());
    }

    @Test
    public void slotLabelsAreUniqueOnEveryBoard() {
        for (Levels.LevelDef level : Levels.all()) {
            Set<String> labels = new HashSet<>();
            for (BoardSlot slot : level.createBoard().getSlots()) {
                assertTrue(level.getName() + ": powtórzona etykieta " + slot.getLabel(),
                        labels.add(slot.getLabel()));
            }
        }
    }

    @Test
    public void slotsNeverOverlapIncludingSnapMargin() {
        for (Levels.LevelDef level : Levels.all()) {
            PcbBoard board = level.createBoard();
            for (BoardSlot a : placeable(board)) {
                assertSame(a, board.findSlotAt(a.getCenterX(), a.getCenterY()));
                for (BoardSlot b : placeable(board)) {
                    if (a == b) {
                        continue;
                    }
                    boolean overlapX = Math.abs(a.getCenterX() - b.getCenterX())
                            < (a.getWidth() + b.getWidth()) / 2f + 2f * PcbBoard.SNAP_MARGIN;
                    boolean overlapY = Math.abs(a.getCenterY() - b.getCenterY())
                            < (a.getHeight() + b.getHeight()) / 2f + 2f * PcbBoard.SNAP_MARGIN;
                    assertFalse(level.getName() + ": " + a.getLabel() + " nakłada się na " + b.getLabel(),
                            overlapX && overlapY);
                }
            }
        }
    }

    @Test
    public void fixedSlotsDoNotTouchOtherSlotsAndCannotBeDroppedOn() {
        for (Levels.LevelDef level : Levels.all()) {
            PcbBoard board = level.createBoard();
            for (BoardSlot fixed : board.getSlots()) {
                if (!fixed.isFixed()) {
                    continue;
                }
                assertTrue(fixed.isOccupied());
                assertEquals(PlacementResult.MISSED, board.tryPlace(new Component(fixed.getAcceptedType()),
                        fixed.getCenterX(), fixed.getCenterY()));
                for (BoardSlot other : board.getSlots()) {
                    if (other == fixed) {
                        continue;
                    }
                    boolean overlapX = Math.abs(fixed.getCenterX() - other.getCenterX())
                            < (fixed.getWidth() + other.getWidth()) / 2f;
                    boolean overlapY = Math.abs(fixed.getCenterY() - other.getCenterY())
                            < (fixed.getHeight() + other.getHeight()) / 2f;
                    assertFalse(level.getName() + ": " + fixed.getLabel() + " nakłada się na " + other.getLabel(),
                            overlapX && overlapY);
                }
            }
        }
    }

    @Test
    public void onlyTheRectifierLevelsHaveSchematicsAndNoBoardMarkings() {
        assertFalse(Levels.get(0).hasSchematic());
        assertTrue(Levels.get(0).hasBoardMarkings());
        assertEquals(Levels.SCHEMATIC_HALF_WAVE, Levels.get(1).getSchematicAsset());
        assertEquals(Levels.SCHEMATIC_FULL_WAVE, Levels.get(2).getSchematicAsset());
        assertFalse(Levels.get(1).hasBoardMarkings());
        assertFalse(Levels.get(2).hasBoardMarkings());
    }

    /** Numer sieci elektrycznej dla każdego pada (pady połączone ścieżkami mają ten sam numer). */
    private static Map<String, Integer> nets(PcbBoard board) {
        Map<String, Integer> id = new HashMap<>();
        for (BoardSlot slot : board.getSlots()) {
            for (int i = 0; i < 2; i++) {
                id.put(slot.getLabel() + i, id.size());
            }
        }
        for (float[] trace : board.getTraces()) {
            int a = id.get(padKeyAt(board, trace[0], trace[1]));
            int b = id.get(padKeyAt(board, trace[trace.length - 2], trace[trace.length - 1]));
            for (Map.Entry<String, Integer> entry : id.entrySet()) {
                if (entry.getValue() == b) {
                    entry.setValue(a);
                }
            }
        }
        return id;
    }

    private static String padKeyAt(PcbBoard board, float x, float y) {
        for (BoardSlot slot : board.getSlots()) {
            for (int i = 0; i < 2; i++) {
                if (Math.abs(slot.getPadX(i) - x) < 0.5f && Math.abs(slot.getPadY(i) - y) < 0.5f) {
                    return slot.getLabel() + i;
                }
            }
        }
        throw new AssertionError("brak pada w (" + x + ", " + y + ")");
    }

    private static void assertAllEqual(Map<String, Integer> nets, String... pads) {
        for (String pad : pads) {
            assertEquals(pad, nets.get(pads[0]), nets.get(pad));
        }
    }

    private static void assertAllDifferent(Map<String, Integer> nets, String... pads) {
        Set<Integer> seen = new HashSet<>();
        for (String pad : pads) {
            assertTrue(pad + " jest zwarty z inną siecią", seen.add(nets.get(pad)));
        }
    }

    /** Dioda wlutowana w wymaganej orientacji: pad 0 = anoda, pad 1 = katoda. */
    @Test
    public void halfWaveBoardIsElectricallyAHalfWaveRectifier() {
        Map<String, Integer> n = nets(Levels.get(1).createBoard());
        assertAllEqual(n, "Tr0", "D0");          // koniec uzwojenia -> anoda diody
        assertAllEqual(n, "D1", "R0");           // katoda diody -> rezystor
        assertAllEqual(n, "R1", "Tr1");          // powrót do transformatora
        assertAllDifferent(n, "Tr0", "D1", "R1");
    }

    @Test
    public void bridgeBoardIsElectricallyAGraetzBridge() {
        Map<String, Integer> n = nets(Levels.get(2).createBoard());
        assertAllEqual(n, "Tr0", "D10", "D31");          // węzeł AC "A": anoda D1 i katoda D3
        assertAllEqual(n, "Tr1", "D20", "D41");          // węzeł AC "B": anoda D2 i katoda D4
        assertAllEqual(n, "D11", "D21", "R0");           // szyna "+": katody D1, D2 i rezystor
        assertAllEqual(n, "D30", "D40", "R1");           // szyna "-": anody D3, D4 i rezystor
        assertAllDifferent(n, "Tr0", "Tr1", "D11", "D30");
    }

    @Test
    public void padsAndSlotsStayInsideTheBoard() {
        for (Levels.LevelDef level : Levels.all()) {
            PcbBoard board = level.createBoard();
            for (BoardSlot slot : board.getSlots()) {
                assertTrue(level.getName() + " " + slot.getLabel(),
                        slot.getCenterX() - slot.getWidth() / 2f >= 0f
                                && slot.getCenterX() + slot.getWidth() / 2f <= board.getWidth()
                                && slot.getCenterY() - slot.getHeight() / 2f >= 0f
                                && slot.getCenterY() + slot.getHeight() / 2f <= board.getHeight());
                for (int i = 0; i < 2; i++) {
                    assertTrue(slot.getPadX(i) > 0f && slot.getPadX(i) < board.getWidth());
                    assertTrue(slot.getPadY(i) > 0f && slot.getPadY(i) < board.getHeight());
                }
            }
        }
    }

    @Test
    public void everyTraceStartsAndEndsOnAPad() {
        for (Levels.LevelDef level : Levels.all()) {
            PcbBoard board = level.createBoard();
            for (float[] trace : board.getTraces()) {
                assertTrue(level.getName() + ": ścieżka nie zaczyna się na padzie",
                        isPad(board, trace[0], trace[1]));
                assertTrue(level.getName() + ": ścieżka nie kończy się na padzie",
                        isPad(board, trace[trace.length - 2], trace[trace.length - 1]));
            }
        }
    }

    private static boolean isPad(PcbBoard board, float x, float y) {
        for (BoardSlot slot : board.getSlots()) {
            for (int i = 0; i < 2; i++) {
                if (Math.abs(slot.getPadX(i) - x) < 0.5f && Math.abs(slot.getPadY(i) - y) < 0.5f) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    public void everyPadIsReachableAndPadsNeverShareATouchZone() {
        for (Levels.LevelDef level : Levels.all()) {
            SolderingJob job = new SolderingJob(level.createAssembledBoard());
            assertEquals(level.getName(), job.totalCount(),
                    2 * level.createBoard().getSlots().size());
            for (SolderJoint joint : job.getJoints()) {
                assertSame(level.getName(), joint, job.findJointAt(joint.getX(), joint.getY()));
            }
        }
    }

    @Test
    public void everyLevelIsSolvableByRotatingInventoryAndEachComponentNeedsARotation() {
        for (Levels.LevelDef level : Levels.all()) {
            PcbBoard board = level.createBoard();
            List<Component> inventory = board.createInventory();
            assertEquals(placeable(board).size(), inventory.size());
            for (Component component : inventory) {
                // Element wymaga obrotu na wszystkich polach swojego typu, zanim ułożymy go poprawnie.
                for (BoardSlot slot : placeable(board)) {
                    if (slot.getAcceptedType() == component.getType()) {
                        assertFalse(level.getName() + " " + slot.getLabel() + " startuje poprawnie",
                                board.isOrientationCorrect(component, slot));
                    }
                }
            }
            // Dopasowanie "każdy do pola swojego typu po kolei": rotacje <= 3 i układ się domyka.
            for (int i = 0; i < inventory.size(); i++) {
                Component component = inventory.get(i);
                BoardSlot target = placeable(board).get(i);
                int taps = 0;
                while (!board.isOrientationCorrect(component, target)) {
                    component.rotateClockwise();
                    assertTrue(++taps <= 3);
                }
                assertEquals(PlacementResult.ACCEPTED,
                        board.tryPlace(component, target.getCenterX(), target.getCenterY()));
            }
            assertTrue(level.getName(), board.isComplete());
        }
    }
}
