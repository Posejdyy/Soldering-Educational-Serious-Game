package com.example.soldering_game.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/** Testy mechaniki lutowania - czas symulujemy krokami po 10 ms, bez Androida. */
public class SolderingJobTest {

    private static final float STEP = 0.01f;

    private PcbBoard board;
    private SolderingJob job;

    @Before
    public void setUp() {
        board = PcbBoard.createTutorialBoard();
        for (BoardSlot slot : board.getSlots()) {
            Component component = new Component(slot.getAcceptedType());
            component.setRotationDeg(slot.getRequiredRotationDeg());
            assertEquals(PlacementResult.ACCEPTED,
                    board.tryPlace(component, slot.getCenterX(), slot.getCenterY()));
        }
        job = new SolderingJob(board);
    }

    private void run(float seconds, boolean feeding) {
        int steps = Math.round(seconds / STEP);
        for (int i = 0; i < steps; i++) {
            job.update(STEP, feeding);
        }
    }

    /** Pełny, poprawny lut: grzanie, podawanie cyny, zdjęcie grota. */
    private SolderJoint solder(SolderJoint joint, float heatFirst, float feed) {
        SolderJoint touched = job.touchPad(joint.getX(), joint.getY());
        assertSame(joint, touched);
        run(heatFirst, false);
        run(feed, true);
        return job.liftIron();
    }

    @Test
    public void jobHasTwoJointsPerPlacedComponent() {
        assertEquals(8, job.totalCount());
        assertEquals(0, job.goodCount());
        assertFalse(job.isDone());
    }

    @Test
    public void assembledTutorialBoardIsReadyToSolder() {
        PcbBoard assembled = PcbBoard.createAssembledTutorialBoard();
        assertTrue(assembled.isComplete());
        for (BoardSlot slot : assembled.getSlots()) {
            assertTrue(slot.getLabel(), assembled.isOrientationCorrect(slot.getOccupant(), slot));
        }
        assertEquals(8, new SolderingJob(assembled).totalCount());
    }

    @Test
    public void emptyBoardHasNothingToSolder() {
        SolderingJob empty = new SolderingJob(PcbBoard.createTutorialBoard());
        assertEquals(0, empty.totalCount());
        assertFalse(empty.isDone());
    }

    @Test
    public void touchOutsideAnyPadDoesNothing() {
        assertNull(job.touchPad(320f, 380f));
        assertNull(job.getActive());
    }

    @Test
    public void touchNearPadSelectsNearestPad() {
        BoardSlot capacitor = null;
        for (BoardSlot slot : board.getSlots()) {
            if (slot.getLabel().equals("C1")) {
                capacitor = slot;
            }
        }
        // Pady C1 są tylko 60 od siebie - dotyk tuż przy jednym wybiera właśnie ten.
        SolderJoint joint = job.touchPad(capacitor.getPadX(1) + 5f, capacitor.getPadY(1));
        assertNotNull(joint);
        assertEquals(1, joint.getPadIndex());
        assertEquals("C1", joint.getSlot().getLabel());
    }

    @Test
    public void goodJointNeedsHeatThenRightAmountOfSolder() {
        SolderJoint joint = job.getJoints().get(0);
        assertEquals(JointQuality.GOOD, solder(joint, 1.2f, 1.5f).getQuality());
        assertEquals(1, job.goodCount());
        assertFalse(joint.isIronOn());
    }

    @Test
    public void tooLittleSolderGivesWeakJoint() {
        SolderJoint joint = job.getJoints().get(0);
        assertEquals(JointQuality.TOO_LITTLE, solder(joint, 1.2f, 0.4f).getQuality());
        assertEquals(0, job.goodCount());
    }

    @Test
    public void tooMuchSolderGivesBlob() {
        SolderJoint joint = job.getJoints().get(0);
        assertEquals(JointQuality.TOO_MUCH, solder(joint, 1.1f, 1.8f).getQuality());
    }

    @Test
    public void solderFedOnColdPadDoesNotMelt() {
        SolderJoint joint = job.touchPad(job.getJoints().get(0).getX(), job.getJoints().get(0).getY());
        run(0.5f, true);                       // za zimno - cyna się nie topi
        assertEquals(0f, joint.getSolderSeconds(), 0.001f);
        assertTrue(joint.hadColdFeedAttempt());
        assertFalse(joint.isHotEnough());
        run(0.7f, false);                      // pad dochodzi do temperatury
        assertTrue(joint.isHotEnough());
        run(1.5f, true);
        assertEquals(1.5f, joint.getSolderSeconds(), 0.05f);
        assertEquals(JointQuality.GOOD, job.liftIron().getQuality());
    }

    @Test
    public void liftingWithoutSolderLeavesPadUntouched() {
        SolderJoint joint = job.getJoints().get(0);
        job.touchPad(joint.getX(), joint.getY());
        run(1.5f, false);
        assertSame(joint, job.liftIron());
        assertEquals(JointQuality.NONE, joint.getQuality());
        assertNull(job.getActive());
    }

    @Test
    public void tooLongHeatingBurnsThePadAndLiftsIron() {
        SolderJoint joint = job.getJoints().get(0);
        job.touchPad(joint.getX(), joint.getY());
        SolderJoint burned = null;
        for (int i = 0; i < Math.round((SolderJoint.HEAT_BURN_SECONDS + 0.5f) / STEP) && burned == null; i++) {
            burned = job.update(STEP, false);
        }
        assertSame(joint, burned);
        assertEquals(JointQuality.BURNED, joint.getQuality());
        assertFalse(joint.isIronOn());
        assertNull(job.getActive());
    }

    @Test
    public void enteringOverheatZoneRuinsTheJointEvenWithPerfectSolder() {
        SolderJoint joint = job.getJoints().get(0);
        job.touchPad(joint.getX(), joint.getY());
        run(1.1f, false);
        run(1.0f, true);                                  // dobra ilość cyny (1,0 s)...
        assertEquals(SolderJoint.SOLDER_GOOD_MIN <= joint.getSolderSeconds()
                && joint.getSolderSeconds() <= SolderJoint.SOLDER_GOOD_MAX, true);
        SolderJoint burned = null;
        for (int i = 0; i < 100 && burned == null; i++) { // ...ale grot nie został zdjęty na czas
            burned = job.update(STEP, false);
        }
        assertSame(joint, burned);
        assertEquals(JointQuality.BURNED, joint.getQuality());
        assertTrue(joint.getHeatSeconds() >= SolderJoint.HEAT_BURN_SECONDS);
    }

    @Test
    public void justBeforeOverheatingTheJointIsStillGood() {
        SolderJoint joint = job.getJoints().get(0);
        assertEquals(JointQuality.GOOD, solder(joint, 1.2f, 1.6f).getQuality()); // łącznie 2,8 s < 3,0 s
    }

    @Test
    public void onlyOneJointCanBeHeatedAtATime() {
        SolderJoint first = job.getJoints().get(0);
        SolderJoint second = job.getJoints().get(2);
        assertNotNull(job.touchPad(first.getX(), first.getY()));
        assertNull(job.touchPad(second.getX(), second.getY()));
        assertFalse(second.isIronOn());
    }

    @Test
    public void badJointCanBeRedoneButGoodJointIsLocked() {
        SolderJoint joint = job.getJoints().get(0);
        solder(joint, 1.2f, 0.4f);                                   // za mało cyny
        assertEquals(JointQuality.GOOD, solder(joint, 1.2f, 1.5f).getQuality());
        assertEquals(2, joint.getAttempts());

        assertNull(job.touchPad(joint.getX(), joint.getY()));        // dobry lut zostaje
        assertEquals(JointQuality.GOOD, joint.getQuality());
    }

    @Test
    public void jobIsDoneOnlyWhenEveryJointIsGood() {
        for (SolderJoint joint : job.getJoints()) {
            assertFalse(job.isDone());
            solder(joint, 1.2f, 1.5f);
        }
        assertTrue(job.isDone());
        assertEquals(8, job.goodCount());
        assertEquals(8, job.totalAttempts());
    }

    @Test
    public void everyPadIsReachableByItsOwnTouch() {
        // Dotyk w środek pada zawsze wybiera właśnie ten pad (brak nakładających się stref).
        for (SolderJoint joint : job.getJoints()) {
            assertSame(joint, job.findJointAt(joint.getX(), joint.getY()));
        }
    }

    @Test
    public void liftWithNoActiveIronDoesNothing() {
        assertNull(job.liftIron());
        assertNull(job.update(1f, true));
    }
}
