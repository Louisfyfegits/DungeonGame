package nz.ac.wgtn.swen225.lc.app;

import javax.swing.JPanel;

/**
 * Callback interface that allows GameStateCoordinator to control UI operations
 * without holding a direct reference to GameApplication.
 *
 * @author Louis Fyfe-Gits
 * @student-id 300666062
 */
public interface InputCallback {
    
    /**
     * Displays the given UI panel in the main application window.
     * @param panel the panel to display
     */
    void showUI(JPanel panel);

    /** Attaches keyboard input listeners to the game viewport. */
    void attachToViewport();

    /** Disables all keyboard input. */
    void disableKeys();

    /** Re-enables keyboard input. */
    void enableKeys();
}