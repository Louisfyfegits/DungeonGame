package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.World;
import nz.ac.wgtn.swen225.lc.persistency.WorldCapture;
import nz.ac.wgtn.swen225.lc.recorder.Event;
import nz.ac.wgtn.swen225.lc.recorder.RecorderUI;
import nz.ac.wgtn.swen225.lc.renderer.Animation;
import nz.ac.wgtn.swen225.lc.renderer.AnimationSubject;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates game state changes between different managers and modules.
 * Handles the logic of coordinating actions across the application.
 * Acts as the central hub connecting UI, domain, persistence, and replay classes and modules.
 *
 * @author Louis Fyfe-Gits
 * @student-id 300666062
 */
public class GameStateCoordinator {

    // Constants
    private static final int DEFAULT_TICK_INTERVAL_MS = 16;
    private static final int DEATH_ANIMATION_DURATION_MS = 1300;

    // Core managers
    private final DomainManager domainManager;
    private final SaveLoadManager saveLoadManager;
    private final PhaseManager phaseManager;
    private final DialogManager dialogManager;
    private final RecordReplayManager recordReplayManager;

    // Game state
    private ArrayList<Level> levels;
    private Timer renderTimer;
    private GameTimer gameTimer;
    private long lastMoveTime = 0;

    // State flags
    private boolean isRecording = false;
    private boolean isPaused = false;
    private boolean previouslyOnInfoTile = false;

    // Callback for delegating UI operations to GameApplication
    private InputCallback inputCallback;

    /**
     * Creates a new GameStateCoordinator with the given domain manager.
     *
     * @param domainManager handles domain model operations
     */
    public GameStateCoordinator(DomainManager domainManager) {
        this.domainManager = domainManager;
        this.phaseManager = new PhaseManager(domainManager, this);
        this.saveLoadManager = new SaveLoadManager();
        this.dialogManager = new DialogManager();
        this.recordReplayManager = new RecordReplayManager(this);

        initLevels();
    }

    // ============================================
    // INITIALIZATION & SETUP
    // ============================================

    /**
     * Sets the input callback for UI control.
     * Must be called after construction by GameApplication.
     *
     * @param callback the input callback implementation
     */
    public void setInputCallback(InputCallback callback) {
        this.inputCallback = callback;
    }

    /**
     * Sets the parent window for dialogs.
     *
     * @param parent the parent frame for modal dialogs
     */
    public void setDialogParent(JFrame parent) {
        dialogManager.setParent(parent);
    }

    // Initializes the list of available game levels.
    private void initLevels() {
        levels = new ArrayList<>();
        levels.add(new Level("Level 1", 60, () -> phaseManager.startLevel(1)));
        levels.add(new Level("Level 2", 120, () -> phaseManager.startLevel(2)));
    }

    /** Sets up and displays the home screen. */
    public void setUpGame() {
        JPanel homeUI = phaseManager.createHomeUI(levels);
        showUI(homeUI);
    }

    /**
     * Shows the given UI panel through the callback.
     *
     * @param panel the panel to display
     */
    public void showGameUI(JPanel panel) {
        showUI(panel);
    }

    // Shows the given UI panel through the input callback.
    private void showUI(JPanel panel) {
        if (inputCallback != null) {
            inputCallback.showUI(panel);
        }
    }

    // ============================================
    // GAME LOOP & TIMING
    // ============================================

    /**
     * Creates a new game timer with the specified duration.
     *
     * @param startTime initial time in seconds
     */
    public void createGameTimer(int startTime) {
        if (gameTimer != null) {
            gameTimer.stopTimer();
        }
        gameTimer = new GameTimer(startTime);
    }

    /** Starts the main game loop. */
    public void startGameLoop() {
        if (renderTimer != null) {
            renderTimer.stop();
        }
        renderTimer = new Timer(DEFAULT_TICK_INTERVAL_MS, e -> gameTick());
        renderTimer.start();
    }

    /** Stops the main game loop. */
    public void stopGameLoop() {
        if (renderTimer != null) {
            renderTimer.stop();
        }
    }

    // Main game loop tick - updates all game systems.
    private void gameTick() {
        updateMenuPanel();

        // No world updates if paused
        if (isPaused) return;

        World world = phaseManager.getCurrentWorld();
        if (world != null) {
            world.timedPing();
        }

        // Repaint on tick
        if (phaseManager.getViewport() != null) {
            phaseManager.getViewport().repaint();
        }

        // Checkers
        updateStatusPanel();
        checkPlayerDeath();
        checkTimeUp();
        checkInfoTile();
        phaseManager.checkLevelCompletion();
    }

    // ============================================
    // UI UPDATES
    // ============================================

    // Updates the status panel with current game info.
    private void updateStatusPanel() {
        World world = phaseManager.getCurrentWorld();
        if (world == null) return;

        GameWindow gameWindow = phaseManager.getGameWindow();
        if (gameWindow == null) return;

        StatusPanel statusPanel = gameWindow.getStatusPanel();
        if (statusPanel == null) return;

        statusPanel.updateChipsRemaining(world.getTreasuresRemaining());
        statusPanel.updateInventory(domainManager.getInventory());
    }

    // Updates the menu panel pause button state.
    private void updateMenuPanel() {
        GameWindow gameWindow = phaseManager.getGameWindow();
        if (gameWindow == null) return;

        MenuPanel menuPanel = gameWindow.getMenuPanel();
        if (menuPanel != null) {
            menuPanel.updatePauseButtonState(isPaused);
        }
    }

    // ============================================
    // EVENT CHECKING
    // ============================================

    // Check if player is on info tile
    private void checkInfoTile() {
        boolean onInfoTile = domainManager.isOnInfoTile();

        if (onInfoTile && !previouslyOnInfoTile) {
            String message = domainManager.getInfoTileMessage();
            dialogManager.showInfoDialog(message);
        }
        previouslyOnInfoTile = onInfoTile;
    }

    // Check if player is dead
    private void checkPlayerDeath() {
        if (domainManager.isPlayerDead()) {
            handlePlayerDeath();
        }
    }

    // Check if time has run out.
    private void checkTimeUp() {
        if (gameTimer != null && gameTimer.getTimeRemaining() <= 0) {
            handleTimeUp();
        }
    }

    // ============================================
    // PLAYER INPUT
    // ============================================

    /**
     * Handles player movement in the specified direction.
     *
     * @param direction the direction to move
     */
    public void handlePlayerMove(Direction direction) {
        if (phaseManager.isOnHomeScreen()) return;  // ignore on home screen
        if (domainManager.isPlayerSliding()) return; // ignore if sliding

        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - lastMoveTime;

        domainManager.move(direction);               // move player
        AnimationSubject.HERO.onChange(direction);  // update animation

        lastMoveTime = currentTime;
        RecorderUI.recordEvent(new Event(direction.name(), elapsedTime)); // record move along with time since last move
    }

    /**
     * Handles player movement from recorder replay.
     *
     * @param direction the direction as a string
     */
    public void handlePlayerMoveRecorder(String direction) {
        handlePlayerMove(Direction.valueOf(direction));
    }

    // ============================================
    // EVENT HANDLERS
    // ============================================

    // Handles player death with animation and level restart.
    private void handlePlayerDeath() {
        stopGameLoop(); // stop game
        if (gameTimer != null) gameTimer.stopTimer();

        Animation.INSTANCE.heroDeathSequence(phaseManager.getViewport()); // play death animation

        disableKeys();

        // Timer to wait until animation finishes, then show dialog and restart level
        Timer death = new Timer(DEATH_ANIMATION_DURATION_MS, e -> {
            dialogManager.showGameOverDialog("You Died!");
            phaseManager.startLevel(phaseManager.getCurrentLevel());
            enableKeys();
        });
        death.setRepeats(false); // run only once
        death.start();
    }

    // Handles time running out.
    private void handleTimeUp() {
        stopGameLoop();
        if (gameTimer != null) {
            gameTimer.stopTimer();
        }
        dialogManager.showGameOverDialog("Time's Up!");
        phaseManager.startLevel(phaseManager.getCurrentLevel());
    }

    // ============================================
    // PAUSE / RESUME
    // ============================================

    /** Pauses the game. */
    public void pauseGame() {
        isPaused = true;
        domainManager.pauseGame();
        if (gameTimer != null) {
            gameTimer.pause();
        }
        dialogManager.showAlert("Game paused");
        dialogManager.showPauseDialog(this::resumeGame);
    }

    /** Resumes the game. */
    public void resumeGame() {
        isPaused = false;
        domainManager.resumeGame();
        if (gameTimer != null) {
            gameTimer.resume();
        }
        dialogManager.showAlert("Game resumed");
    }

    // ============================================
    // SAVE / LOAD
    // ============================================

    /** Saves the current game state. */
    public void saveGame() {
        domainManager.pauseGame();
        boolean success = saveLoadManager.saveGame(
                phaseManager.getCurrentLevel(),
                phaseManager.getCurrentWorld(),
                gameTimer != null ? gameTimer.getTimeRemaining() : 0
        );
        if (success) {
            dialogManager.showAlert("Game saved successfully");
        }
        domainManager.resumeGame();
    }

    /** Loads a saved game state. */
    public void loadGame() {
        WorldCapture worldCapture = saveLoadManager.loadGame();
        if (worldCapture == null) {
            domainManager.resumeGame();
            return;
        }
        phaseManager.setCurrentLevel(worldCapture.level());
        phaseManager.startFromLoadedWorld(worldCapture.world(), worldCapture.timeRemaining());
        dialogManager.showAlert("Game loaded from save successfully");
    }

    /**
     * Loads game state from a recorder file.
     *
     * @param data the world capture data
     */
    public void loadGameFromRecorder(WorldCapture data) {
        phaseManager.setCurrentLevel(data.level());
        phaseManager.startFromLoadedWorld(data.world(), data.timeRemaining());
        if (gameTimer != null) {
            gameTimer.pause();
        }
        dialogManager.showAlert("Recording loaded from save successfully");
    }

    // ============================================
    // RECORDING / REPLAY
    // ============================================

    /** Starts recording gameplay. */
    public void recordGame() {
        isRecording = true;
        recordReplayManager.startRecording(
                phaseManager.getCurrentLevel(),
                phaseManager.getCurrentWorld(),
                gameTimer != null ? gameTimer.getTimeRemaining() : 0
        );
        dialogManager.showAlert("Recording started...");
    }

    /** Stops the current recording. */
    public void stopRecording() {
        isRecording = false;
        recordReplayManager.stopRecordingGame();
        dialogManager.showAlert("Recording stopped");
    }

    /** Starts automatic replay of the loaded recording. */
    public void replayGame() {
        if (!recordReplayManager.replay()) {
            dialogManager.showAlert("No replay available to play");
            return;
        }
        dialogManager.showAlert("Replaying last recording...");
    }

    /** Steps through one action in the replay. */
    public void stepReplay() {
        if (!recordReplayManager.stepReplay()) {
            dialogManager.showAlert("No replay available to step");
        } else {
            dialogManager.showAlert("1 Step Replayed...");
        }
    }

    /** Opens file chooser to select a replay file. */
    public void selectReplay() {
        recordReplayManager.selectReplay();
        dialogManager.showAlert("Replay loaded successfully");
        dialogManager.showAlert("Please reach end of recording");
        dialogManager.showAlert("before continuing to play");
    }

    /**
     * Sets the replay speed.
     *
     * @param speed the replay speed multiplier
     */
    public void setReplaySpeed(int speed) {
        recordReplayManager.setSpeed(speed);
    }

    // ============================================
    // EXIT
    // ============================================

    /** Saves game and exits. */
    public void saveAndExit() {
        saveLoadManager.saveGame(
                phaseManager.getCurrentLevel(),
                phaseManager.getCurrentWorld(),
                gameTimer != null ? gameTimer.getTimeRemaining() : 0
        );
        exitGame();
    }

    /** Auto-saves and exits. */
    public void exitWithAutoSave() {
        saveLoadManager.autoSave(
                phaseManager.getCurrentLevel(),
                phaseManager.getCurrentWorld(),
                gameTimer != null ? gameTimer.getTimeRemaining() : 0
        );
        exitGame();
    }

    /** Exits the game application. */
    public void exitGame() {
        stopGameLoop();
        if (gameTimer != null) {
            gameTimer.stopTimer();
        }
        System.exit(0);
    }

    // ============================================
    // INPUT CONTROL
    // ============================================

    /** Switches keyboard input focus to the game viewport. */
    public void switchInputToViewport() {
        if (inputCallback != null) {
            inputCallback.attachToViewport();
        }
    }

    /** Disables keyboard input during replay. */
    public void disableKeys() {
        if (inputCallback != null) {
            inputCallback.disableKeys();
        }
    }

    /** Re-enables keyboard input after replay. */
    public void enableKeys() {
        if (inputCallback != null) {
            inputCallback.enableKeys();
        }
    }

    /** Shows the help dialog. */
    public void showHelp() {
        dialogManager.showHelpDialog();
    }

    // ============================================
    // GETTERS
    // ============================================

    /** @return immutable copy of available levels */
    public List<Level> getLevels() {
        return List.copyOf(levels);
    }

    /** @return the phase manager */
    public PhaseManager getPhaseManager() {
        return phaseManager;
    }

    /** @return the dialog manager */
    public DialogManager getDialogManager() {
        return dialogManager;
    }

    /** @return the game timer */
    public GameTimer getGameTimer() {
        return gameTimer;
    }

    /** @return the render timer */
    public Timer getRenderTimer() {
        return renderTimer;
    }

    /** @return true if game is paused */
    public boolean isPaused() {
        return isPaused;
    }

    /** @return true if currently recording */
    public boolean isRecording() {
        return isRecording;
    }

    /** @return default tick interval in milliseconds */
    public int getTickInterval() {
        return DEFAULT_TICK_INTERVAL_MS;
    }
}