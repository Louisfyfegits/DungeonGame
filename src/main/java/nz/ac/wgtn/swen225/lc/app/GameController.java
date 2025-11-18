package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import nz.ac.wgtn.swen225.lc.domain.Direction;

/**
 * Handles key input for the player and game actions.
 * Works with GameStateCoordinator to delegate game actions.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class GameController extends Keys {

    private final GameStateCoordinator gameStateCoordinator;
    private boolean keysEnabled = true;

    /**
     * Creates a new GameController with the given coordinator.
     *
     * @param coordinator the game state coordinator
     */
    public GameController(GameStateCoordinator coordinator) {
        this.gameStateCoordinator = coordinator;
        setUpKeys();
    }

    /** Attaches this controller to the game viewport for input handling. */
    public void attachToViewport() {
        var viewport = gameStateCoordinator.getPhaseManager().getViewport();
        if (viewport != null) {
            viewport.addKeyListener(this);
            viewport.setFocusable(true);
        }
    }

    /** Enables keyboard input. */
    public void enableKeys() {
        keysEnabled = true;
    }

    /** Disables keyboard input. */
    public void disableKeys() {
        keysEnabled = false;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (!keysEnabled) return;
        super.keyPressed(e);
    }

    // Configures all keyboard shortcuts and movement bindings.
    private void setUpKeys() {
        // Movement keys
        setAction(KeyEvent.VK_UP,
                () -> gameStateCoordinator.handlePlayerMove(Direction.Up),
                () -> {});

        setAction(KeyEvent.VK_DOWN,
                () -> gameStateCoordinator.handlePlayerMove(Direction.Down),
                () -> {});

        setAction(KeyEvent.VK_LEFT,
                () -> gameStateCoordinator.handlePlayerMove(Direction.Left),
                () -> {});

        setAction(KeyEvent.VK_RIGHT,
                () -> gameStateCoordinator.handlePlayerMove(Direction.Right),
                () -> {});

        // Pause/Resume
        setAction(KeyEvent.VK_SPACE,
                () -> gameStateCoordinator.pauseGame(),
                () -> {});

        setAction(KeyEvent.VK_ESCAPE,
                () -> gameStateCoordinator.resumeGame(),
                () -> {});

        // CTRL-S: Save and exit
        setMultiAction(new KeyCombo(KeyEvent.VK_CONTROL, KeyEvent.VK_S),
                () -> gameStateCoordinator.saveAndExit(),
                () -> {});

        // CTRL-R: Resume saved game
        setMultiAction(new KeyCombo(KeyEvent.VK_CONTROL, KeyEvent.VK_R),
                () -> gameStateCoordinator.loadGame(),
                () -> {});

        // CTRL-X: Exit with auto-save
        setMultiAction(new KeyCombo(KeyEvent.VK_CONTROL, KeyEvent.VK_X),
                () -> gameStateCoordinator.exitWithAutoSave(),
                () -> {});

        // CTRL-1: Start level 1
        setMultiAction(new KeyCombo(KeyEvent.VK_CONTROL, KeyEvent.VK_1),
                () -> gameStateCoordinator.getPhaseManager().startLevel(1),
                () -> {});

        // CTRL-2: Start level 2
        setMultiAction(new KeyCombo(KeyEvent.VK_CONTROL, KeyEvent.VK_2),
                () -> gameStateCoordinator.getPhaseManager().startLevel(2),
                () -> {});
    }
}