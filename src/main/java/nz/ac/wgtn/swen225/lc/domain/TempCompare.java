package nz.ac.wgtn.swen225.lc.domain;

/**
 * Helper class for comparing entity bounding boxes in collision detection.
 * Calculates and stores the AABB (Axis-Aligned Bounding Box) of an entity at a given position.
 */
record TempCompare(Entity e, Direction dir, double step) {
    private static Point next;
    private static double halfSize;
    private static double eLeft;
    private static double eRight;
    private static double eTop;
    private static double eBottom;

    /**
     * Creates a bounding box for an entity moving in a direction.
     * Calculates the entity's position and edges after the movement.
     */
    public TempCompare {
        this.next = e.location().add(dir.arrow(step));
        this.halfSize = e.radius();
        this.eLeft   = next.x() - halfSize;
        this.eRight  = next.x() + halfSize;
        this.eTop    = next.y() - halfSize;
        this.eBottom = next.y() + halfSize;
    }

    /**
     * Convenience constructor for stationary entities.
     * Uses Direction.None with zero movement.
     * 
     * @param other The stationary entity
     */
    public TempCompare(Entity other) {
        this(other, Direction.None, 0);
    }

    /**
     * Tests if this bounding box overlaps with another.
     * Uses AABB collision detection algorithm.
     * 
     * @param t The other bounding box to test against
     * @return True if the boxes overlap, false otherwise
     */
    boolean testOverlap(TempCompare t) {
        return eRight > t.eLeft &&
                eLeft  < t.eRight &&
                eBottom > t.eTop &&
                eTop   < t.eBottom;
    }
}
