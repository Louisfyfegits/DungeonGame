package nz.ac.wgtn.swen225.lc.domain;

public class Grass implements Entity {
    private final Point location;

    public Grass(Point location) {
        this.location = location;
    }

    @Override
    public Point location() {
        return location;
    }

    @Override
    public void ping(Model m) {
        // Grass don’t act
    }
}
