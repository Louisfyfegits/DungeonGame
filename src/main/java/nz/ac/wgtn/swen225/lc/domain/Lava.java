package nz.ac.wgtn.swen225.lc.domain;

public class Lava implements Entity {
    private Point location;
    private boolean covered = false;

//    @Override
//    public double radius() { return 0.0; }

    public Lava(Point location) {
        this.location = location;
    }

    @Override
    public Point location() { return location; }

    @Override
    public void ping(Model m) { }

    public boolean isCovered() { return covered; }
    public void cover() { this.covered = true; }
}
