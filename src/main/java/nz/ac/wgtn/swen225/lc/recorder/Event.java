package nz.ac.wgtn.swen225.lc.recorder; 

/**
 * Class dedicated to storing player movement events, using the direction and the time since last movement
 */
public class Event {
    private String direction;
    private long timeGap;

    public Event(String direction, long timeGap) {
        this.direction = direction;
        this.timeGap = timeGap;
    }
    
    public String direction() {
    	return direction;
    }
    
    public long timeGap() {
    	return timeGap;
    }
}