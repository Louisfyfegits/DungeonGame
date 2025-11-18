package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Generic key listener for handling keyboard input with support for single keys and key combinations.
 * Provides key repeat delay functionality to prevent rapid-fire inputs.
 *
 * @author Louis Fyfe-Gits
 * @student-id 300666062
 */
public class Keys implements KeyListener {
    // single-key actions
    private final Map<Integer, Runnable> actionsPressed = new HashMap<>();
    private final Map<Integer, Runnable> actionsReleased = new HashMap<>();

    // multi-key actions
    private final Map<KeyCombo, Runnable> multiPressed = new HashMap<>();
    private final Map<KeyCombo, Runnable> multiReleased = new HashMap<>();

    // track currently pressed keys
    private final Set<Integer> currentlyPressed = new HashSet<>();

    // timing control for held keys
    private final Map<Integer, Long> lastActionTime = new HashMap<>();
    private static final long KEY_REPEAT_DELAY_MS = 200;

    /**
     * Registers an action for a single key press and release.
     *
     * @param keyCode the key code to bind
     * @param onPressed action to run when key is pressed
     * @param onReleased action to run when key is released
     */
    public void setAction(int keyCode, Runnable onPressed, Runnable onReleased) {
        actionsPressed.put(keyCode, onPressed);
        actionsReleased.put(keyCode, onReleased);
    }

    /**
     * Registers an action for a key combination press and release.
     *
     * @param combo the key combination to bind
     * @param onPressed action to run when combo is pressed
     * @param onReleased action to run when combo is released
     */
    public void setMultiAction(KeyCombo combo, Runnable onPressed, Runnable onReleased) {
        multiPressed.put(combo, onPressed);
        multiReleased.put(combo, onReleased);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        long now = System.currentTimeMillis();

        // Only act if enough time passed since last trigger
        if (now - lastActionTime.getOrDefault(key, 0L) < KEY_REPEAT_DELAY_MS) return;

        lastActionTime.put(key, now);
        currentlyPressed.add(key);

        // Run single-key press action
        actionsPressed.getOrDefault(key, () -> {}).run();

        // Run multi-key press actions if both keys are down
        multiPressed.forEach((combo, action) -> {
            if (currentlyPressed.contains(combo.keyCode1()) &&
                    currentlyPressed.contains(combo.keyCode2())) {
                action.run();
            }
        });
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        // Run single-key release action
        actionsReleased.getOrDefault(key, () -> {}).run();

        // Run multi-key release actions if both keys were pressed
        multiReleased.forEach((combo, action) -> {
            if (currentlyPressed.contains(combo.keyCode1()) &&
                    currentlyPressed.contains(combo.keyCode2())) {
                action.run();
            }
        });

        currentlyPressed.remove(key);
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used
    }
}

/**
 * Represents a two-key combination for keyboard shortcuts.
 *
 * @param keyCode1 First key code in the combination
 * @param keyCode2 Second key code in the combination
 *
 * @author Louis Fyfe-Gits
 * @student-id 300666062
 */
record KeyCombo(int keyCode1, int keyCode2) {}