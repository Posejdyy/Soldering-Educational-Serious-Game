package com.example.soldering_game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Zadanie lutowania całej płytki: po jednym {@link SolderJoint} na każdy pad ułożonego elementu.
 * W danej chwili grot może być przyłożony tylko do jednego pada. Czysta logika bez Androida.
 */
public final class SolderingJob {

    /** Promień, w którym dotyk "łapie" pad (w jednostkach płytki). */
    public static final float PAD_TOUCH_RADIUS = 40f;

    private final List<SolderJoint> joints = new ArrayList<>();
    private SolderJoint active;

    /** Zadanie w idealnych warunkach (cyna ołowiowa, 330°C). */
    public SolderingJob(PcbBoard board) {
        this(board, SolderingConditions.STANDARD);
    }

    /** Tworzy pady do zlutowania dla wszystkich zajętych pól płytki. */
    public SolderingJob(PcbBoard board, SolderingConditions conditions) {
        for (BoardSlot slot : board.getSlots()) {
            if (!slot.isOccupied()) {
                continue;
            }
            for (int pad = 0; pad < 2; pad++) {
                SolderJoint joint = new SolderJoint(slot, pad);
                joint.setConditions(conditions);
                joints.add(joint);
            }
        }
    }

    /** Zmienia warunki dla wszystkich padów (np. po zmianie grota między lutami). */
    public void setConditions(SolderingConditions conditions) {
        for (SolderJoint joint : joints) {
            joint.setConditions(conditions);
        }
    }

    /** Pad najbliżej punktu (w układzie płytki), o ile mieści się w promieniu dotyku. */
    public SolderJoint findJointAt(float x, float y) {
        SolderJoint best = null;
        float bestDistance = PAD_TOUCH_RADIUS;
        for (SolderJoint joint : joints) {
            float dx = joint.getX() - x;
            float dy = joint.getY() - y;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if (distance <= bestDistance) {
                best = joint;
                bestDistance = distance;
            }
        }
        return best;
    }

    /**
     * Przykłada grot do pada w danym punkcie.
     *
     * @return przyłożony pad albo null (nic w pobliżu, pad już dobry lub grot jest już gdzieś przyłożony)
     */
    public SolderJoint touchPad(float x, float y) {
        if (active != null) {
            return null;
        }
        SolderJoint joint = findJointAt(x, y);
        if (joint == null || joint.getQuality().isGood()) {
            return null;
        }
        joint.startHeating();
        active = joint;
        return joint;
    }

    /**
     * Krok czasu.
     *
     * @return pad, który właśnie się spalił (grot zdjęty automatycznie), albo null
     */
    public SolderJoint update(float deltaSeconds, boolean feeding) {
        if (active == null) {
            return null;
        }
        if (active.update(deltaSeconds, feeding)) {
            SolderJoint burned = active;
            active = null;
            return burned;
        }
        return null;
    }

    /** Zdejmuje grot z aktywnego pada. @return oceniany pad albo null, gdy grot nie był przyłożony */
    public SolderJoint liftIron() {
        if (active == null) {
            return null;
        }
        SolderJoint joint = active;
        joint.liftIron();
        active = null;
        return joint;
    }

    /** Pad, do którego przyłożono grot (lub null). */
    public SolderJoint getActive() {
        return active;
    }

    /** Wszystkie pady zlutowane dobrze. */
    public boolean isDone() {
        for (SolderJoint joint : joints) {
            if (!joint.getQuality().isGood()) {
                return false;
            }
        }
        return !joints.isEmpty();
    }

    public int goodCount() {
        int count = 0;
        for (SolderJoint joint : joints) {
            if (joint.getQuality().isGood()) {
                count++;
            }
        }
        return count;
    }

    public int totalCount() {
        return joints.size();
    }

    /** Łączna liczba przyłożeń grota (idealnie tyle, ile padów). */
    public int totalAttempts() {
        int sum = 0;
        for (SolderJoint joint : joints) {
            sum += joint.getAttempts();
        }
        return sum;
    }

    public List<SolderJoint> getJoints() {
        return Collections.unmodifiableList(joints);
    }
}
