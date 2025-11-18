package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.World;
import nz.ac.wgtn.swen225.lc.persistency.GameStateSaver;
import nz.ac.wgtn.swen225.lc.recorder.RecorderUI;

/**
 * Handles recording and replay features for the game.
 * Connects the game state to {@link RecorderUI}, managing when to start or stop
 * recordings, load replays, and play them automatically or step-by-step.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class RecordReplayManager {

    private final GameStateCoordinator gameStateCoordinator;
    private boolean replayLoaded = false;
    private boolean isReplaying;

    /**
     * Creates a new RecordReplayManager linked to the given GameStateCoordinator.
     *
     * @param gameStateCoordinator the game state coordinator managing the current game
     */
    public RecordReplayManager(GameStateCoordinator gameStateCoordinator) {
        this.gameStateCoordinator = gameStateCoordinator;
    }

    /**
     * Starts recording the current game state.
     *
     * @param level the current level number
     * @param world the current world
     * @param timeRemaining remaining time for the level
     */
    public void startRecording(int level, World world, int timeRemaining) {
        RecorderUI.start(GameStateSaver.snapshot(world, level, timeRemaining));
    }

    /**
     * Stops the current recording.
     */
    public void stopRecordingGame() {
        RecorderUI.stop();
    }

    /**
     * Starts automatic replay playback if a replay is loaded.
     *
     * @return true if the replay started, false if no replay is loaded
     */
    public boolean replay() {
        if (!replayLoaded) return false;
        RecorderUI.auto();
        isReplaying = true;
        return true;
    }

    /**
     * Loads a replay file using the file chooser.
     */
    public void selectReplay() {
        RecorderUI.load(gameStateCoordinator);
        replayLoaded = true;
    }

    /**
     * Plays the next step in the replay if one is loaded.
     *
     * @return true if a replay step was executed, false if no replay is loaded
     */
    public boolean stepReplay() {
        if (!replayLoaded) return false;
        RecorderUI.step();
        return true;
    }

    /**
     * Returns whether a replay is currently active.
     *
     * @return true if replaying, false otherwise
     */
    public boolean isReplaying() {
        return isReplaying;
    }

    /**
     * Marks the replay state as active.
     */
    public void setReplaying() {
        isReplaying = true;
    }

    /**
     * Stops the current replay.
     */
    public void stopReplaying() {
        isReplaying = false;
    }

    /**
     * Sets the speed for automatic replay mode.
     * Speed is clamped between 1 (minimum) and 20 (maximum).
     *
     * @param speed the desired replay speed multiplier
     */
    public void setSpeed(int speed) {
        int clampedSpeed = Math.max(1, Math.min(20, speed));
        RecorderUI.setSpeed(clampedSpeed);
        gameStateCoordinator.getDialogManager().showAlert("Replay speed set to " + clampedSpeed);
    }
}
