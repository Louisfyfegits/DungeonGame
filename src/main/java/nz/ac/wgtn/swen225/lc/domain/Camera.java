package nz.ac.wgtn.swen225.lc.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the player character with inventory and ice sliding mechanics.
 */
public class Camera implements Entity {
    private Point location;
    double speed = 1;
    private final List<Entity> inventory = new ArrayList<>();
    private boolean onIceTile = false;
    private Direction iceDirection = null;
    private World world;
    private javax.swing.Timer iceSlideTimer;

    /** @return Number of keys in inventory */
    public int howManyKeys() {
        return (int) inventory.stream().filter(s -> s instanceof Key).count();
    }

    /** @return The first key from inventory */
    public Key useKey() {
        return (Key) inventory.stream()
                .filter(e -> e instanceof Key)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No keys left"));
    }

    /** @return The player's inventory */
    public List<Entity> getInventory() {
        return inventory;
    }

    /** Adds an item to inventory, converting ChipGrassTreasure to Treasure. */
    public void addToInventory(Entity item) {
        if (item instanceof ChipGrassTreasure chipGrass) {
            inventory.add(new Treasure(chipGrass.location()));
        } else {
            inventory.add(item);
        }
    }

    /** Removes an item from inventory. */
    public void removeFromInventory(Entity e) {
        inventory.remove(e);
    }

    /** Creates a camera at the specified starting position. */
    public Camera(Point start) {
        this.location = start;
    }

    @Override
    public Point location() {
        return location;
    }

    @Override
    public double radius() {
        return 0.4;
    }

    /**
     * Moves the camera in the specified direction.
     * Handles ice tile detection and sliding initialization.
     */
    public void move(Direction dir, World world) {
        if (world.isPaused() || world.isPlayerDead()) {
            return;
        }
        this.world = world;
        Point newLoc = location.add(dir.arrow(speed));
        if (world.collision().canMove(this, dir, speed)) {
            location = newLoc;
            System.out.println(newLoc);
            onIceTile = (world.tileTypeAt(location) == TileType.ICE);
            iceDirection = onIceTile ? dir : null;
        } else {
            System.out.println("Blocked at " + newLoc);
            onIceTile = false;
            iceDirection = null;
        }
    }

    /** @return True if currently on an ice tile */
    public boolean isOnIceTile() {
        return onIceTile;
    }

    /** @return The direction of ice sliding, or null */
    public Direction getIceDirection() {
        return iceDirection;
    }

    /** Continues sliding on ice in the current direction. */
    public void continueSliding(World world) {
        if (iceDirection != null) {
            try {
                Point nextLoc = location.add(iceDirection.arrow(speed));
                if (world.collision().canMove(this, iceDirection, speed)) {
                    location = nextLoc;
                    System.out.println(location + " (sliding)");
                    onIceTile = (world.tileTypeAt(location) == TileType.ICE);
                    if (!onIceTile) {
                        iceDirection = null;
                    }
                } else {
                    onIceTile = false;
                    iceDirection = null;
                }
            } catch (NullPointerException ex) {
                onIceTile = false;
                iceDirection = null;
            }
        }
    }

    /** Starts the ice sliding timer. */
    public void startIceSliding() {
        if (iceSlideTimer != null) {
            iceSlideTimer.stop();
        }
        iceSlideTimer = new javax.swing.Timer(200, e -> {
            try {
                if (world != null && iceDirection != null && onIceTile) {
                    continueSliding(world);
                } else if (iceSlideTimer != null) {
                    iceSlideTimer.stop();
                }
            } catch (Exception ex) {
                if (iceSlideTimer != null) {
                    iceSlideTimer.stop();
                }
            }
        });
        iceSlideTimer.start();
    }

    /** Pauses ice sliding. */
    public void pauseIceSliding() {
        if (iceSlideTimer != null) {
            iceSlideTimer.stop();
        }
    }

    /** Resumes ice sliding if conditions are met. */
    public void resumeIceSliding() {
        if (onIceTile && iceDirection != null && iceSlideTimer != null) {
            iceSlideTimer.start();
        }
    }

    @Override
    public void ping(Model m) {
    }

    /**
     * Checks if the camera is on an info tile and returns its message.
     * @param world The game world
     * @return The info message if on InfoField, null otherwise
     */
    public String getInfoTileMessage(World world) {
        return world.entities().stream()
                .filter(entity -> entity instanceof InfoField)
                .map(entity -> (InfoField) entity)
                .filter(infoField -> {
                    Point infoPos = infoField.location();
                    int cameraTileX = (int) Math.floor(location.x() + 0.5);
                    int cameraTileY = (int) Math.floor(location.y() + 0.5);
                    int infoTileX = (int) Math.floor(infoPos.x() + 0.5);
                    int infoTileY = (int) Math.floor(infoPos.y() + 0.5);
                    return cameraTileX == infoTileX && cameraTileY == infoTileY;
                })
                .map(InfoField::text)
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks if currently on an info tile.
     * @param world The game world
     * @return True if on an InfoField, false otherwise
     */
    public boolean isOnInfoTile(World world) {
        return getInfoTileMessage(world) != null;
    }
}
