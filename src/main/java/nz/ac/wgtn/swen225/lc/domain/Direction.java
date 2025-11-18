package nz.ac.wgtn.swen225.lc.domain;

public enum Direction {
  None(0d, 0d){},
  Up(0d, -1d){},
  Right(+1d, 0d){},
  Down(0d, +1d){},
  Left(-1d, 0d){};
  public final Point arrow;
  Point arrow(Double speed){ return arrow.times(speed, speed); }
  Direction(double x, double y){ arrow= new Point(x,y); }
}