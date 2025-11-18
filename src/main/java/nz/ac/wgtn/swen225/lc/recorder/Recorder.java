package nz.ac.wgtn.swen225.lc.recorder; 

import java.util.*;
import nz.ac.wgtn.swen225.lc.persistency.*;

/**
 * The Recorder class is responsible for recording a game after the record button is pressed.
 * 	It saves the initial state of the game, then records all subsequent player movements.
 */
public class Recorder {
    private List<Event> events = new ArrayList<>();
    private SaveData start;
    private boolean recording;

    /**
     * Records a provided event if the Recorder is currently in recording mode.
     * @param e is the event to be recorded.
     */
    public void recordEvent(Event e) {
    	if(recording) events.add(e);
    }
    
    /**
     * Starts the recording, saving the initial state of the game as a SaveData object
     * @param initial is the initial state
     */
    public void startRecording(SaveData initial) {
        start = initial;
        recording = true;
    }
    
    /**
     * Stops the recording, prompts the user to save it in a file, and then resets the Recorder
     */
    public void stopRecording() {
    	ReplayIO.save(new RecorderData(events,start));
    	clear();
    }

    public List<Event> getEvents() {
        return events;
    }

    public SaveData getStart() {
        return start;
    }

    public void clear() {
        events.clear();
        start = null;
        recording = false;
    }
}