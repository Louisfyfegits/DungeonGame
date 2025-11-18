package nz.ac.wgtn.swen225.lc.app;

import javax.swing.JLabel;
import javax.swing.Timer;

/**
 * A timer component that displays countdown functionality.
 *
 * @author Louis Fyfe-Gits
 * @student-id 300666062
 */
public class GameTimer extends JLabel {
    private Timer timer;
    private int timeRemaining = 60;

    /**
     * Creates a new GameTimer with the specified initial time.
     *
     * @param time the initial time in seconds
     */
    public GameTimer(int time) {
        super(String.valueOf(time));
        this.timeRemaining = time;
    }

    /**
     * Stops the timer and clears its reference.
     */
    public void stopTimer() {
        if (timer != null) {
            timer.stop();
            timer = null; // Clear the reference
        }
    }

    /**
     * Starts the countdown timer, decrementing every second.
     */
    public void startTimer() {
        // Stop any existing timer first
        stopTimer();

        timer = new Timer(1000, e -> {
            timeRemaining--;
            setText(" " + timeRemaining + " ");

            if (timeRemaining <= 0) {
                timer.stop();
                setText("Game Over");
            }
        });
        timer.start();
    }

    /**
     * Gets the remaining time in seconds.
     *
     * @return the time remaining in seconds
     */
    public int getTimeRemaining() {
        return timeRemaining;
    }

    /**
     * Sets the remaining time.
     *
     * @param timeRemaining the time to set in seconds
     */
    public void setTimeRemaining(int timeRemaining) {
        this.timeRemaining = timeRemaining;
    }

    /**
     * Pauses the countdown timer.
     */
    public void pause() {
        if (timer != null) timer.stop();
    }

    /**
     * Resumes the countdown timer.
     */
    public void resume() {
        if (timer != null) timer.start();
    }
}