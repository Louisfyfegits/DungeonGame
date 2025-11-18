package nz.ac.wgtn.swen225.lc.app;

import java.util.List;
import java.util.ArrayList;

import nz.ac.wgtn.swen225.lc.domain.Camera;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.Entity;
import nz.ac.wgtn.swen225.lc.domain.World;

/**
 * Manages the interface between the App module and the Domain module.
 * Acts as a facade for domain operations, handling pause state and
 * delegating player actions to the world's camera (player avatar).
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class DomainManager {
    private boolean isPaused = false;
    private World world;
    private Camera player;


    /** Pauses the game and stops any ice sliding in progress. */
    public void pauseGame() {
        isPaused = true;
        player.pauseIceSliding();
    }

    /** Resumes the game and restarts ice sliding if on ice. */
    public void resumeGame() {
        isPaused = false;
        player.resumeIceSliding();
    }

    /**
     * Moves the player in the specified direction if not paused.
     * Triggers ice sliding if the player lands on an ice tile.
     *
     * @param dir the direction to move
     */
    public void move(Direction dir) {
        if (dir == null || isPaused) return;

        player.move(dir, world);

        if (player.isOnIceTile()) {
            player.startIceSliding();
        }
    }

    /** @return true if the player is currently sliding on ice */
    public boolean isPlayerSliding() {
        if (world != null && player != null) {
            return player.isOnIceTile() && player.getIceDirection() != null;
        }
        return false;
    }

    /** @return true if the player is dead in the current world */
    public boolean isPlayerDead() {
        return world != null && world.isPlayerDead();
    }

    /** @return true if player is currently on an info tile */
    public boolean isOnInfoTile() {
        if (player == null || world == null) return false;
        return player.isOnInfoTile(world);
    }

    /** @return message if on info tile, null otherwise */
    public String getInfoTileMessage() {
        if (player == null || world == null) return null;
        return player.getInfoTileMessage(world);
    }


    /**
     * Sets the current game world and initializes the player camera.
     *
     * @param world the world to manage
     */
    public void setWorld(World world) {
        if (world == null || world.camera() == null) {
            throw new IllegalArgumentException("World and camera must not be null");
        }
        this.world = world;
        this.player = world.camera();
    }

    /**
     * Gets the player's current inventory.
     *
     * @return list of entities in the inventory, or empty list if none
     */
    public List<Entity> getInventory() {
        return player.getInventory() != null ? player.getInventory() : new ArrayList<>();
    }
}
