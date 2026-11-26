package net.kindling.monsoon.impl.game;

public enum Role {
    COMMANDER(1, true, Integer.MAX_VALUE),
    LOOKOUT(1, false, 1),
    GUNNER(2, false, 1),
    MEDIC(1, true, 1),
    ENGINEER(2, false, 1);

    private final int ideal;
    private final boolean max;
    private final int priority;

    Role(int ideal, boolean max, int priority) {
        this.ideal = ideal;
        this.max = max;
        this.priority = priority;
    }

    public int getIdeal() {
        return ideal;
    }

    public boolean isMax() {
        return max;
    }

    public int getPriority() {
        return priority;
    }
}
