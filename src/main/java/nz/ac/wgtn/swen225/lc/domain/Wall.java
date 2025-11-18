package nz.ac.wgtn.swen225.lc.domain;

public class Wall implements Entity {
    private final Point location;

    public Wall(Point location) {
        this.location = location;
    }

    public double radius() { return 0.5; }

    @Override
    public Point location() {
        return location;
    }

    @Override
    public void ping(Model m) {
        // Walls don’t act, they just exist
    }
}
