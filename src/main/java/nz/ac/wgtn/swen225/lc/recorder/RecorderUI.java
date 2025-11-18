package nz.ac.wgtn.swen225.lc.recorder;

import nz.ac.wgtn.swen225.lc.app.GameStateCoordinator;
import nz.ac.wgtn.swen225.lc.persistency.*;

/**
 * The RecorderUI class contains methods which control the Recorder and Replayer, to be accessed by the App module
 */
public class RecorderUI {
	private static Recorder recorder = new Recorder();
	private static Replayer replayer = new Replayer();
	
	/**
	 * Starts the Recorder, using the current GameApplication state as the starting point
	 * @param current is the current state of the game
	 */
	public static void start(SaveData current) {
		recorder.startRecording(current);
	}
	
	/**
	 * Stops the recording, prompting the user to save it in a chosen file (in json format)
	 */
	public static void stop() {
		recorder.stopRecording();
	}
	
	/**
	 * Prompts the user to select a recording from their file system, then loads it into the Replayer
	 */
	public static void load(GameStateCoordinator control) {
		replayer.initialize(control);
	}
	
	/**
	 * Plays the next event saved in the Replayer (if available)
	 */
	public static void step() {
		replayer.step();
	}
	
	/**
	 * Automatically plays all the remaining events in the Replayer, using the speed given
	 */
	public static void auto() {
		replayer.startReplay();
	}
	
	/**
	 * Sets the speed at which events will be replayed
	 * @param speed is the speed given by the user
	 */
	public static void setSpeed(int speed) {
		replayer.setSpeed(speed);
	}


    public static void recordEvent(Event e){
        recorder.recordEvent(e);
    }
}