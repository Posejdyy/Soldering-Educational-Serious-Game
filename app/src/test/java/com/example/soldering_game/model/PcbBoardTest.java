package com.example.soldering_game.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

/** Testy logiki układania - zwykły JUnit, bez emulatora (model nie zależy od Androida). */
public class PcbBoardTest {

    private PcbBoard board;
    private BoardSlot diodeSlot;
    private BoardSlot resistorSlot;
    private BoardSlot capacitorSlot;
    private BoardSlot inductorSlot;

    @Before
    public void setUp() {
        board = PcbBoard.createTutorialBoard();
        diodeSlot = slot("D1");
        resistorSlot = slot("R1");
        capacitorSlot = slot("C1");
        inductorSlot = slot("L1");
    }

    private BoardSlot slot(String label) {
        for (BoardSlot slot : board.getSlots()) {
            if (slot.getLabel().equals(label)) {
                return slot;
            }
        }
        throw new AssertionError("brak pola " + label);
    }

    /** Element ustawiony DOKŁADNIE tak, jak wymaga pole, upuszczony w środku pola. */
    private PlacementResult drop(ComponentType type, BoardSlot target) {
        Component component = new Component(type);
        component.setRotationDeg(target.getRequiredRotationDeg());
        return board.tryPlace(component, target.getCenterX(), target.getCenterY());
    }

    private PlacementResult dropRotated(ComponentType type, BoardSlot target, float rotationDeg) {
        Component component = new Component(type);
        component.setRotationDeg(rotationDeg);
        return board.tryPlace(component, target.getCenterX(), target.getCenterY());
    }

    @Test
    public void boardHasOneSlotForEveryComponentType() {
        assertEquals(4, board.getSlots().size());
        assertEquals(ComponentType.DIODE, diodeSlot.getAcceptedType());
        assertEquals(ComponentType.RESISTOR, resistorSlot.getAcceptedType());
        assertEquals(ComponentType.CAPACITOR, capacitorSlot.getAcceptedType());
        assertEquals(ComponentType.INDUCTOR, inductorSlot.getAcceptedType());
    }

    @Test
    public void inventoryHasOneComponentPerSlot() {
        List<Component> inventory = board.createInventory();
        assertEquals(4, inventory.size());
        assertEquals(ComponentType.DIODE, inventory.get(0).getType());
        assertEquals(ComponentType.RESISTOR, inventory.get(1).getType());
        assertEquals(ComponentType.CAPACITOR, inventory.get(2).getType());
        assertEquals(ComponentType.INDUCTOR, inventory.get(3).getType());
    }

    @Test
    public void slotsDoNotOverlapIncludingSnapMargin() {
        // Środek każdego pola musi być jednoznacznie przypisany właśnie do niego.
        for (BoardSlot slot : board.getSlots()) {
            assertSame(slot, board.findSlotAt(slot.getCenterX(), slot.getCenterY()));
        }
        // Żadne pole nie może wchodzić w tolerancję drugiego (inaczej drop byłby niejednoznaczny).
        for (BoardSlot a : board.getSlots()) {
            for (BoardSlot b : board.getSlots()) {
                if (a == b) {
                    continue;
                }
                boolean overlapX = Math.abs(a.getCenterX() - b.getCenterX())
                        < (a.getWidth() + b.getWidth()) / 2f + 2f * PcbBoard.SNAP_MARGIN;
                boolean overlapY = Math.abs(a.getCenterY() - b.getCenterY())
                        < (a.getHeight() + b.getHeight()) / 2f + 2f * PcbBoard.SNAP_MARGIN;
                assertFalse(a.getLabel() + " nakłada się na " + b.getLabel(), overlapX && overlapY);
            }
        }
    }

    @Test
    public void everySlotAcceptsItsOwnType() {
        for (BoardSlot slot : board.getSlots()) {
            Component component = new Component(slot.getAcceptedType());
            component.setRotationDeg(slot.getRequiredRotationDeg());
            assertEquals(PlacementResult.ACCEPTED,
                    board.tryPlace(component, slot.getCenterX(), slot.getCenterY()));
            assertSame(slot, component.getSlot());
        }
    }

    @Test
    public void everyWrongTypeIsRejectedOnEverySlot() {
        for (BoardSlot slot : board.getSlots()) {
            for (ComponentType type : ComponentType.values()) {
                if (type == slot.getAcceptedType()) {
                    continue;
                }
                Component wrong = new Component(type);
                assertEquals(PlacementResult.WRONG_TYPE,
                        board.tryPlace(wrong, slot.getCenterX(), slot.getCenterY()));
                assertFalse(wrong.isPlaced());
            }
        }
        assertFalse(board.isComplete());
    }

    @Test
    public void dropOutsideAnySlotIsMissed() {
        Component capacitor = new Component(ComponentType.CAPACITOR);
        assertEquals(PlacementResult.MISSED, board.tryPlace(capacitor, 320f, 380f));
        assertFalse(capacitor.isPlaced());
    }

    @Test
    public void occupiedSlotRejectsSecondComponent() {
        assertEquals(PlacementResult.ACCEPTED, drop(ComponentType.INDUCTOR, inductorSlot));

        Component second = new Component(ComponentType.INDUCTOR);
        second.setRotationDeg(inductorSlot.getRequiredRotationDeg());
        assertEquals(PlacementResult.SLOT_OCCUPIED,
                board.tryPlace(second, inductorSlot.getCenterX(), inductorSlot.getCenterY()));
        assertFalse(second.isPlaced());
    }

    @Test
    public void snapMarginDecidesWhetherNearbyDropCounts() {
        float edge = resistorSlot.getCenterX() + resistorSlot.getWidth() / 2f;

        Component near = new Component(ComponentType.RESISTOR);
        near.setRotationDeg(resistorSlot.getRequiredRotationDeg());
        assertEquals(PlacementResult.ACCEPTED,
                board.tryPlace(near, edge + PcbBoard.SNAP_MARGIN - 1f, resistorSlot.getCenterY()));

        Component far = new Component(ComponentType.RESISTOR);
        far.setRotationDeg(resistorSlot.getRequiredRotationDeg());
        assertEquals(PlacementResult.MISSED,
                board.tryPlace(far, edge + PcbBoard.SNAP_MARGIN + 1f, resistorSlot.getCenterY()));
    }

    @Test
    public void boardIsCompleteOnlyWhenEverySlotIsFilled() {
        assertFalse(board.isComplete());
        drop(ComponentType.DIODE, diodeSlot);
        drop(ComponentType.RESISTOR, resistorSlot);
        drop(ComponentType.CAPACITOR, capacitorSlot);
        assertFalse(board.isComplete());

        drop(ComponentType.INDUCTOR, inductorSlot);
        assertTrue(board.isComplete());
    }

    @Test
    public void emptyBoardIsNotComplete() {
        assertFalse(new PcbBoard(100f, 100f).isComplete());
    }

    @Test
    public void findSlotAtReturnsNullAwayFromSlots() {
        assertNull(board.findSlotAt(320f, 380f));
    }

    @Test
    public void padsSitSymmetricallyAroundSlotCenter() {
        // D1 leży poziomo (0°): pady na lewo i prawo od środka.
        assertEquals(diodeSlot.getCenterX() - 70f, diodeSlot.getPadX(0), 0.001f);
        assertEquals(diodeSlot.getCenterX() + 70f, diodeSlot.getPadX(1), 0.001f);
        assertEquals(diodeSlot.getCenterY(), diodeSlot.getPadY(0), 0.001f);
        assertEquals(diodeSlot.getCenterY(), diodeSlot.getPadY(1), 0.001f);
        // C1 ma wymagany obrót 180°, ale oba pady nadal są symetrycznie 30 od środka.
        assertEquals(30f, Math.abs(capacitorSlot.getPadX(0) - capacitorSlot.getCenterX()), 0.001f);
        assertEquals(30f, Math.abs(capacitorSlot.getPadX(1) - capacitorSlot.getCenterX()), 0.001f);
    }

    @Test
    public void verticalInductorHasPadsAboveAndBelowCenter() {
        assertEquals(inductorSlot.getPadX(0), inductorSlot.getPadX(1), 0.001f);
        assertEquals(inductorSlot.getCenterX(), inductorSlot.getPadX(0), 0.001f);
        assertTrue(inductorSlot.getPadY(0) < inductorSlot.getCenterY());
        assertTrue(inductorSlot.getPadY(1) > inductorSlot.getCenterY());
        assertEquals(140f, inductorSlot.getPadY(1) - inductorSlot.getPadY(0), 0.001f);
    }

    @Test
    public void everyPadIsInsideTheBoard() {
        for (BoardSlot slot : board.getSlots()) {
            for (int i = 0; i < 2; i++) {
                assertTrue(slot.getLabel(), slot.getPadX(i) > 0f && slot.getPadX(i) < board.getWidth());
                assertTrue(slot.getLabel(), slot.getPadY(i) > 0f && slot.getPadY(i) < board.getHeight());
            }
        }
    }

    // ---------------------------------------------------------------- obrót i orientacja

    @Test
    public void rotateClockwiseAddsNinetyDegreesAndWraps() {
        Component component = new Component(ComponentType.DIODE);
        assertEquals(0f, component.getRotationDeg(), 0.001f);
        component.rotateClockwise();
        assertEquals(90f, component.getRotationDeg(), 0.001f);
        component.rotateClockwise();
        component.rotateClockwise();
        assertEquals(270f, component.getRotationDeg(), 0.001f);
        component.rotateClockwise();
        assertEquals(0f, component.getRotationDeg(), 0.001f);
    }

    @Test
    public void setRotationIsNormalizedToZeroTo360() {
        Component component = new Component(ComponentType.RESISTOR);
        component.setRotationDeg(450f);
        assertEquals(90f, component.getRotationDeg(), 0.001f);
        component.setRotationDeg(-90f);
        assertEquals(270f, component.getRotationDeg(), 0.001f);
    }

    @Test
    public void diodeAcceptsOnlyTheRequiredPolarity() {
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.DIODE, diodeSlot, 180f));
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.DIODE, diodeSlot, 90f));
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.DIODE, diodeSlot, 270f));
        assertFalse(diodeSlot.isOccupied());
        assertEquals(PlacementResult.ACCEPTED, dropRotated(ComponentType.DIODE, diodeSlot, 0f));
    }

    @Test
    public void capacitorRequiresPlusOnTheLeft() {
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.CAPACITOR, capacitorSlot, 0f));
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.CAPACITOR, capacitorSlot, 90f));
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.CAPACITOR, capacitorSlot, 270f));
        assertFalse(capacitorSlot.isOccupied());
        assertEquals(PlacementResult.ACCEPTED, dropRotated(ComponentType.CAPACITOR, capacitorSlot, 180f));
    }

    @Test
    public void resistorWorksInBothHorizontalDirectionsButNotVertically() {
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.RESISTOR, resistorSlot, 90f));
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.RESISTOR, resistorSlot, 270f));
        assertEquals(PlacementResult.ACCEPTED, dropRotated(ComponentType.RESISTOR, resistorSlot, 180f));
    }

    @Test
    public void verticalInductorAcceptsOnly90And270() {
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.INDUCTOR, inductorSlot, 0f));
        assertEquals(PlacementResult.WRONG_ORIENTATION, dropRotated(ComponentType.INDUCTOR, inductorSlot, 180f));
        assertEquals(PlacementResult.ACCEPTED, dropRotated(ComponentType.INDUCTOR, inductorSlot, 270f));
    }

    @Test
    public void typeIsCheckedBeforeOrientation() {
        // Zły typ ma pierwszeństwo przed złą orientacją (komunikat o miejscu jest ważniejszy).
        assertEquals(PlacementResult.WRONG_TYPE, dropRotated(ComponentType.DIODE, capacitorSlot, 90f));
    }

    @Test
    public void inventoryStartsMisorientedSoEveryComponentMustBeRotated() {
        List<Component> inventory = board.createInventory();
        for (int i = 0; i < inventory.size(); i++) {
            Component component = inventory.get(i);
            BoardSlot target = board.getSlots().get(i);
            assertFalse(target.getLabel() + " nie powinien startować poprawnie",
                    board.isOrientationCorrect(component, target));
            assertEquals(PlacementResult.WRONG_ORIENTATION,
                    board.tryPlace(component, target.getCenterX(), target.getCenterY()));
            assertFalse(component.isPlaced());
        }
    }

    @Test
    public void everyInventoryComponentCanBeFixedWithAtMostThreeRotations() {
        List<Component> inventory = board.createInventory();
        for (int i = 0; i < inventory.size(); i++) {
            Component component = inventory.get(i);
            BoardSlot target = board.getSlots().get(i);
            int taps = 0;
            while (!board.isOrientationCorrect(component, target)) {
                component.rotateClockwise();
                taps++;
                assertTrue(target.getLabel() + " nie da się obrócić poprawnie", taps <= 3);
            }
            assertEquals(PlacementResult.ACCEPTED,
                    board.tryPlace(component, target.getCenterX(), target.getCenterY()));
        }
        assertTrue(board.isComplete());
    }
}
