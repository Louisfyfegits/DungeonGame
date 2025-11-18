package nz.ac.wgtn.swen225.lc.domain;

public class ExitLock implements Entity{
    private final Point location;
    public ExitLock(Point p){ location=p; }
    @Override public Point location(){ return location; }
    @Override public void ping(Model m) {}
}
