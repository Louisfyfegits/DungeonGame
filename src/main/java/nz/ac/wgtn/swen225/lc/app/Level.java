package nz.ac.wgtn.swen225.lc.app;

/**
 * Represents a game level with a name, time limit, and runnable level logic.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public record Level(String name, int time, Runnable r) {

    /**
     * Executes the level's logic.
     */
    public void run() {
        r.run();
    }

    /**
     * Returns the name of the level
     */
    public String toString(){
        return name();
    }
}
