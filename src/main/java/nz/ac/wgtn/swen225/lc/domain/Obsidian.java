package nz.ac.wgtn.swen225.lc.domain;

public class Obsidian implements Entity {
    private final Point location;

    public Obsidian(Point location) {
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
