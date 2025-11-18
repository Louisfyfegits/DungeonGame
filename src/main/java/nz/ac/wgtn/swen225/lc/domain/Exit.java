package nz.ac.wgtn.swen225.lc.domain;

public final class Exit implements Entity {
    private final Point location;
    public Exit(Point p){ location=p; }
    @Override public Point location(){ return location; }
    @Override public void ping(Model m) {}
}