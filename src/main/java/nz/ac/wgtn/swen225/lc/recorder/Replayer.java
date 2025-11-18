package nz.ac.wgtn.swen225.lc.recorder;

import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;
import nz.ac.wgtn.swen225.lc.app.*;
import nz.ac.wgtn.swen225.lc.persistency.*;

/**
 * The Replayer class is in charge of replaying a given recording. It sets the start point, 
 * 	then allows the user to replay events either step-by-step, or automatically at a given speed
 */
public class Replayer {
	private RecorderData history;
	private SaveData startPoint;
	private List<Event> events = new ArrayList<>();
	private int speed = 10;
	private GameStateCoordinator stateControl;
	private Timer renderTimer;
	private boolean setup = false;
	private boolean stepping = false;
	
	private void setHistory(RecorderData newHistory) {
		history = newHistory;
		startPoint = history.data();
		events = history.events();
	}
	
	public void setSpeed(int speed) {
		this.speed = speed;
	}
	
	/**
	 * Calls ReplayIO.load() to prompt the user to select a recording file, 
	 * 	and sets up the world and replayer using this recording
	 */
	public void initialize(GameStateCoordinator stateControl) {
		this.stateControl = stateControl;
		renderTimer = stateControl.getRenderTimer();
		renderTimer.stop();
		setHistory(ReplayIO.load());
		setWorld(startPoint);
		setup = true;
	}
	
	/**
	 * Loops through the List of remaining Events, then clears it once done.
	 * 	throws an error if there are no more Events to replay or the Replayer has not been set up
	 */
	public void startReplay() {
		if(!setup) throw new IllegalStateException("Recording has not been loaded");
		if(events.isEmpty()) throw new IllegalStateException("Reached the end of current recording");
		
		int delay = 0;
		renderTimer.setDelay(stateControl.getTickInterval()*10/speed);
		renderTimer.start();
		stateControl.disableKeys();
		for(Event event : events) {
			delay = delay + (int) event.timeGap()*10/speed;
			Event copy = event;
			Timer timer = new Timer(delay,e -> handleEvent(copy));
			timer.setRepeats(false);
			timer.start();
		}
		Timer cleanUp = new Timer(delay + 500, e -> reset());
		cleanUp.setRepeats(false);
		cleanUp.start();
	}
	
	/**
	 * Executes the next Event in the List, then removes it
	 * 	throws an error if there are no more events to replay or the Replayer has not been set up
	 */
	public void step() {
		if(!setup) throw new IllegalStateException("Recording has not been loaded");
		if(events.isEmpty()) throw new IllegalStateException("Reached the end of current recording");
		
		if(!stepping) {
			stepping = true;
			stateControl.disableKeys();
			Event nextMove = events.get(0);
			new Timer((int) nextMove.timeGap(), e -> {
	            renderTimer.stop();
	            handleEvent(nextMove);
	    		events.remove(nextMove);
	    		stepping = false;
	    		if(events.isEmpty()) reset();
	            ((Timer)e.getSource()).stop();
	        }).start();
		}
	}
	
	private void setWorld(SaveData state) {
		stateControl.loadGameFromRecorder(GameStateLoader.toWorldCapture(state));
	}
	
	private void handleEvent(Event e) {
		stateControl.handlePlayerMoveRecorder(e.direction());
	}
	
	private void reset() {
		history = null;
		startPoint = null;
		events.clear();
		renderTimer.setDelay(stateControl.getTickInterval());
		stateControl.enableKeys();
		stateControl = null;
		renderTimer = null;
		setup = false;
	}
}