package nz.ac.wgtn.swen225.lc.domain;

public class ChipGrassTreasure extends Treasure implements Entity {
    private final Point location;

    public ChipGrassTreasure(Point location) {
        super(location);
        this.location = location;
    }
    @Override
    public Point location() {
        return location;
    }
    @Override
    public void ping(Model model) {
        // Nothing to do on ping, treasure does not change state or move
    }
}
