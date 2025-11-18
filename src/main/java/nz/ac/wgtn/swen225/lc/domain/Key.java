package nz.ac.wgtn.swen225.lc.domain;

public final class Key implements Entity {
    private final Point location; private final KeyColor color;
    public Key(Point p, KeyColor c){ location=p; color=c; }
    @Override public Point location(){ return location; }
    @Override public void ping(Model m) {}
    public KeyColor color(){ return color;}
}