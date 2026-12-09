package com.example.soldering_game.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Testy wpływu rodzaju cyny i temperatury grota na lutowanie (czas symulujemy krokami po 10 ms). */
public class SolderingConditionsTest {

    private static final float STEP = 0.01f;

    private static SolderJoint joint(SolderingConditions conditions) {
        PcbBoard board = PcbBoard.createAssembledTutorialBoard();
        SolderingJob job = new SolderingJob(board, conditions);
        SolderJoint joint = job.getJoints().get(0);
        job.touchPad(joint.getX(), joint.getY());
        return joint;
    }

    private static void run(SolderJoint joint, float seconds, boolean feeding) {
        for (int i = 0; i < Math.round(seconds / STEP); i++) {
            joint.update(STEP, feeding);
        }
    }

    @Test
    public void everySolderTypeHasExactlyOneIdealTemperatureOption() {
        for (SolderType type : SolderType.values()) {
            int count = 0;
            for (int temperature : SolderingConditions.TIP_TEMPERATURES) {
                if (temperature >= type.getIdealMinC() && temperature <= type.getIdealMaxC()) {
                    count++;
                }
            }
            assertEquals(type.name(), 1, count);
        }
        assertEquals(330, SolderingConditions.idealTemperature(SolderType.LEADED));
        assertEquals(360, SolderingConditions.idealTemperature(SolderType.LEAD_FREE));
    }

    @Test
    public void idealConditionsAreTheOriginalMechanics() {
        for (SolderType type : SolderType.values()) {
            SolderingConditions ideal = SolderingConditions.of(type, SolderingConditions.idealTemperature(type));
            assertEquals(type.name(), 1.0f, ideal.getHeatRate(), 0.0001f);
            assertTrue(ideal.meltsSolder());
        }
        assertEquals(1.0f, SolderingConditions.STANDARD.getHeatRate(), 0.0001f);
    }

    @Test
    public void hotterTipHeatsFasterForBothSolders() {
        for (SolderType type : SolderType.values()) {
            float previous = 0f;
            for (int temperature : SolderingConditions.TIP_TEMPERATURES) {
                float rate = SolderingConditions.of(type, temperature).getHeatRate();
                assertTrue(type + " " + temperature, rate >= previous);
                previous = rate;
            }
        }
    }

    @Test
    public void leadFreeDoesNotMeltOnTheColdestTipButLeadedDoes() {
        assertFalse(SolderingConditions.of(SolderType.LEAD_FREE, 250).meltsSolder());
        assertTrue(SolderingConditions.of(SolderType.LEADED, 250).meltsSolder());
        assertTrue(SolderingConditions.of(SolderType.LEAD_FREE, 300).meltsSolder());
    }

    @Test
    public void unknownTemperatureSnapsToNearestOption() {
        assertEquals(330, SolderingConditions.of(SolderType.LEADED, 335).getTemperatureC());
        assertEquals(420, SolderingConditions.of(SolderType.LEADED, 999).getTemperatureC());
    }

    @Test
    public void coldTipHeatsSlowerButStillMakesAGoodJoint() {
        SolderJoint joint = joint(SolderingConditions.of(SolderType.LEADED, 250));   // tempo 0,5
        run(joint, 1.5f, false);
        assertFalse("po 1,5 s jeszcze za zimno", joint.isHotEnough());
        run(joint, 0.6f, false);                                                      // razem 2,1 s
        assertTrue(joint.isHotEnough());
        run(joint, 1.2f, true);
        assertEquals(JointQuality.GOOD, joint.liftIron());
    }

    @Test
    public void tooHotTipBurnsThePadMuchSooner() {
        SolderJoint joint = joint(SolderingConditions.of(SolderType.LEADED, 420));   // tempo 1,9
        boolean burned = false;
        for (int i = 0; i < 150 && !burned; i++) {                                   // 1,5 s
            burned = joint.update(STEP, false);
        }
        assertFalse("po 1,5 s jeszcze nie", burned);
        for (int i = 0; i < 20 && !burned; i++) {
            burned = joint.update(STEP, false);
        }
        assertTrue("przy ok. 1,6 s pad spalony", burned);
        assertEquals(JointQuality.BURNED, joint.getQuality());
        assertTrue(SolderingConditions.of(SolderType.LEADED, 420).isTooHot());
        assertFalse(SolderingConditions.STANDARD.isTooHot());
    }

    @Test
    public void nonMeltingSolderNeverAddsAndExplainsWhy() {
        SolderJoint joint = joint(SolderingConditions.of(SolderType.LEAD_FREE, 250));
        run(joint, 2.0f, false);
        assertFalse(joint.isHotEnough());
        assertTrue(joint.isHotButSolderWontMelt());
        run(joint, 1.0f, true);
        assertEquals(0f, joint.getSolderSeconds(), 0.0001f);
        assertTrue(joint.hadColdFeedAttempt());
        assertEquals(JointQuality.NONE, joint.liftIron());
    }

    @Test
    public void jobConditionsCanBeChangedBetweenJoints() {
        PcbBoard board = PcbBoard.createAssembledTutorialBoard();
        SolderingJob job = new SolderingJob(board, SolderingConditions.of(SolderType.LEAD_FREE, 250));
        SolderingConditions better = SolderingConditions.of(SolderType.LEAD_FREE, 360);
        job.setConditions(better);
        for (SolderJoint joint : job.getJoints()) {
            assertSame(better, joint.getConditions());
        }
    }
}
