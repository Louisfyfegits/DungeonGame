package nz.ac.wgtn.swen225.lc.app;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.*;

/**
 * Main application window, focused only on window management and coordination.
 * Delegates specific responsibilities to other classes.
 * Implements InputCallback to break circular dependency with GameStateCoordinator.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class GameApplication extends JFrame implements InputCallback {

    private final DomainManager playerManager = new DomainManager();
    private final GameStateCoordinator gameStateCoordinator;
    private final GameController gameController;

    private static final int GAME_WIDTH = 1350;
    private static final int GAME_HEIGHT = 550;

    /**
     * Creates and initializes the main game application window.
     * Sets up all core managers and displays the home screen.
     */
    public GameApplication() {
        assert SwingUtilities.isEventDispatchThread();

        // Create coordinator without passing 'this'
        gameStateCoordinator = new GameStateCoordinator(playerManager);
        gameStateCoordinator.setInputCallback(this);
        gameStateCoordinator.setDialogParent(this);

        // Create controller without passing 'this'
        gameController = new GameController(gameStateCoordinator);

        // Setup window
        initializeWindow();
        setup();

        // Show window
        setVisible(true);
        requestFocusInWindow();
    }

    // Initializes the JFrame window with title, size, and close behavior.
    private void initializeWindow() {
        setTitle("Chap's Challenge");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setFocusable(true);
        setMinimumSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));
        setLocationRelativeTo(null);
    }

    // Sets up the initial game state and attaches the key controller.
    private void setup() {
        gameStateCoordinator.setUpGame();
        addKeyListener(gameController);
    }

    // InputCallback Implementation

    /** Displays the given panel as the main content. */
    @Override
    public void showUI(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }

    /** Attaches keyboard input to the game viewport. */
    @Override
    public void attachToViewport() {
        gameController.attachToViewport();
    }

    /** Disables keyboard input. */
    @Override
    public void disableKeys() {
        gameController.disableKeys();
    }

    /** Re-enables keyboard input. */
    @Override
    public void enableKeys() {
        gameController.enableKeys();
    }
}