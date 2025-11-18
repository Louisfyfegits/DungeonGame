package nz.ac.wgtn.swen225.lc.domain;

public class Treasure implements Entity {
    private final Point location;
    public Treasure(Point p){ location=p; }
    @Override public Point location(){ return location; }
    @Override public void ping(Model m) {}
}
