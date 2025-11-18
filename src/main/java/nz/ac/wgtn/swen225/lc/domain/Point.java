package nz.ac.wgtn.swen225.lc.domain;

public record Point(double x, double y){
    public Point add(double x, double y){
        return new Point(x() + x, y() + y);
    }
    public Point add(Point p){
        return add(p.x, p.y);
    }
    public Point times(double x, double y){
        return new Point(x() * x, y() * y);
    }
    public Point times(double v){
        return new Point(x()*v, y()*v);
    }

    public Point distance(Point other){
        return this.add(other.times(-1));
    }

    public double size(){//Pythagoras here!
        return Math.sqrt(x * x + y * y);
    }

    public Coord toCoord(){
        return new Coord((int)(x - 0.5d), (int)(y - 0.5d));
    }

    //added later might need to refactor out
    public double distanceTo(Point other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx*dx + dy*dy);
    }


}
