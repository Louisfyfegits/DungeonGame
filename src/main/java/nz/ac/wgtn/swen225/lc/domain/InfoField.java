package nz.ac.wgtn.swen225.lc.domain;

public final class InfoField implements Entity {
    private final Point location; private final String text;
    public InfoField(Point p, String t){ location=p; text=t; }
    @Override public Point location(){ return location; }
    @Override public void ping(Model m) {}
    public String text(){ return text; }
}