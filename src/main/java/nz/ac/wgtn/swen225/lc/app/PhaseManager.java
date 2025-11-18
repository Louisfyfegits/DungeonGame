package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import nz.ac.wgtn.swen225.lc.domain.World;
import nz.ac.wgtn.swen225.lc.persistency.LevelLoader;
import nz.ac.wgtn.swen225.lc.renderer.SoundManager;
import nz.ac.wgtn.swen225.lc.renderer.Viewport;

import java.util.ArrayList;

/**
 * Manages game phases and level transitions.
 * Coordinates between different game states (home screen, gameplay, level completion).
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class PhaseManager {
    private final DomainManager domainManager;
    private final GameStateCoordinator gameStateCoordinator;

    private GameWindow gameWindow;
    private Viewport viewport;
    private World currentWorld;
    private int currentLevel;

    /**
     * Creates a new PhaseManager.
     *
     * @param domainManager manages domain operations
     * @param gameStateCoordinator coordinates game state
     */
    public PhaseManager(DomainManager domainManager, GameStateCoordinator gameStateCoordinator) {
        this.domainManager = domainManager;
        this.gameStateCoordinator = gameStateCoordinator;
    }

    /**
     * Creates the home screen UI panel.
     *
     * @param levels available levels to display
     * @return home screen panel
     */
    public JPanel createHomeUI(ArrayList<Level> levels) {
        return new HomeScreenWindow().createHomeScreenPanel(levels);
    }

    /**
     * Starts a level by number, loading world data and initializing game state.
     *
     * @param levelNumber the level to start (1-based)
     */
    public void startLevel(int levelNumber) {
        Level level = gameStateCoordinator.getLevels().get(levelNumber - 1);

        currentWorld = LevelLoader.load(levelNumber);
        currentLevel = levelNumber;

        gameStateCoordinator.createGameTimer(level.time());
        SoundManager.INSTANCE.playLevelBgm(levelNumber);

        // Attach sound effects to world events
        currentWorld.unlockDoor.attach(SoundManager.INSTANCE::doorSound);
        currentWorld.pickupItem.attach(SoundManager.INSTANCE::itemPickup);

        initializeAndStartGame(level.time());
    }

    /**
     * Starts game from a previously loaded world state.
     *
     * @param world the world to start from
     * @param timeRemaining remaining time in seconds
     */
    public void startFromLoadedWorld(World world, int timeRemaining) {
        this.currentWorld = world;
        initializeAndStartGame(timeRemaining);
    }

    /** Checks if the current level is completed and handles transition. */
    public void checkLevelCompletion() {
        if (currentWorld != null && currentWorld.isLevelCompleted()) {
            handleLevelComplete();
        }
    }

    // Handles complete game initialization: cleanup, UI creation, and system startup
    private void initializeAndStartGame(int timeRemaining) {
        cleanupPreviousGame();

        JPanel gameUI = createGameUI();
        gameStateCoordinator.showGameUI(gameUI);

        SwingUtilities.invokeLater(() -> {
            gameStateCoordinator.switchInputToViewport();
            if (viewport != null) {
                viewport.requestFocusInWindow();
            }
        });

        gameStateCoordinator.startGameLoop();
        gameStateCoordinator.getGameTimer().setTimeRemaining(timeRemaining);
        gameStateCoordinator.getGameTimer().startTimer();
    }

    // Stops running game systems before starting new game
    private void cleanupPreviousGame() {
        if (gameStateCoordinator.getGameTimer() != null) {
            gameStateCoordinator.stopGameLoop();
            gameStateCoordinator.getGameTimer().stopTimer();
        }
    }

    // Creates the main game UI with all components
    private JPanel createGameUI() {
        domainManager.setWorld(currentWorld);

        gameWindow = new GameWindow(gameStateCoordinator, currentWorld);
        JPanel gameUI = gameWindow.createGamePanel();

        StatusPanel statusPanel = gameWindow.getStatusPanel();
        gameStateCoordinator.getDialogManager().setStatusPanel(statusPanel);

        viewport = gameWindow.getViewport();
        return gameUI;
    }

    // Handles level completion: progress to next level or show victory
    private void handleLevelComplete() {
        gameStateCoordinator.stopGameLoop();

        int nextLevel = currentLevel + 1;

        if (nextLevel <= 2) {
            startLevel(nextLevel);
        } else {
            gameStateCoordinator.getDialogManager().showVictoryDialog();
            gameStateCoordinator.setUpGame();
        }
    }

    /** @return true if on home screen, false if in game */
    public boolean isOnHomeScreen() {
        return viewport == null;
    }

    /** @return the current viewport */
    public Viewport getViewport() {
        return viewport;
    }

    /** @return the game window */
    public GameWindow getGameWindow() {
        return gameWindow;
    }

    /** @return the current world */
    public World getCurrentWorld() {
        return currentWorld;
    }

    /** @return the current level number */
    public int getCurrentLevel() {
        return currentLevel;
    }

    /** @param level the level number to set */
    public void setCurrentLevel(int level) {
        currentLevel = level;
    }
}