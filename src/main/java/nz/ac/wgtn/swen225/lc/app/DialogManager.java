package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.renderer.SoundManager;

import javax.swing.*;

/**
 * Handles all dialogs and pop-ups in the game.
 * Includes pause, victory, game over, help dialogs, and status alerts.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class DialogManager {

    private JFrame parentFrame; // Changed from GameApplication
    private StatusPanel statusPanel;

    /** Creates a new DialogManager. Parent frame set later via setParent(). */
    public DialogManager() {
        // Empty constructor
    }

    /** Sets the parent frame for dialogs. */
    public void setParent(JFrame parent) {
        this.parentFrame = parent;
    }

    /** Sets the status panel for displaying alerts. */
    public void setStatusPanel(StatusPanel statusPanel) {
        this.statusPanel = statusPanel;
    }

    /**
     * Shows a pause dialog and runs a callback when closed.
     *
     * @param onClose action to run when dismissed
     */
    public void showPauseDialog(Runnable onClose) {
        JOptionPane.showMessageDialog(parentFrame, "Game Paused!");
        onClose.run();
    }

    /** Shows the victory dialog. */
    public void showVictoryDialog() {
        //Play victory music
        SoundManager.INSTANCE.playVictory();

        JOptionPane.showMessageDialog(
                parentFrame,
                UI.createVictoryPanel(),
                "Victory!",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    /**
     * Shows a game over dialog with a custom message.
     *
     * @param message reason for game over
     */
    public void showGameOverDialog(String message) {
        //Play gameover music
        SoundManager.INSTANCE.playGameOver();

        JOptionPane.showMessageDialog(
                parentFrame,
                UI.createGameOverPanel(message),
                "Game Over",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    /** Shows the help dialog with instructions. */
    public void showHelpDialog() {
        JOptionPane.showMessageDialog(
                parentFrame,
                UI.createHelpPanel(),
                "Game Help",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    /**
     * Shows the info dialog with a message.
     *
     * @param message the message to display
     */
    public void showInfoDialog(String message) {
        JOptionPane.showMessageDialog(
                parentFrame,
                UI.createInfoPanel(message),
                "Hint:",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    /**
     * Adds an alert message to the status panel log if available.
     *
     * @param message message to display
     */
    public void showAlert(String message) {
        if (statusPanel != null) {
            statusPanel.addLog(message);
        }
    }
}