package nz.ac.wgtn.swen225.lc.domain;

public class Pushable implements Entity {
    private Point location;

    public Pushable(Point location) {
        this.location = location;
    }

    @Override
    public Point location() {
        return location;
    }

    @Override
    public void ping(Model m) {
        // Pushable blocks don’t act on their own
    }

public void move(Direction dir, double step, World world) {
    Point newLoc = location.add(dir.arrow(step));
    if (world.collision().canMove(this, dir,step)) {
        location = newLoc;
        System.out.println(newLoc);
    } else {
        System.out.println("Blocked at " + newLoc);
    }
}

}

