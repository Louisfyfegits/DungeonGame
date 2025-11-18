package nz.ac.wgtn.swen225.lc.domain;

import java.util.Iterator;

/**
 * Handles collision detection and entity interactions in the game world.
 * Manages movement validation, entity overlaps, pickups, and game state changes.
 */
public class CollisionSystem {
    private final World world;

    /**
     * Creates a collision system for the specified world.
     * @param world The game world to handle collisions for
     */
    public CollisionSystem(World world) {
        this.world = world;
    }

    /**
     * Checks if an entity can move in a direction and handles collision interactions.
     * Processes tile collisions, entity overlaps, pickups, door unlocking, and pushable blocks.
     * 
     * @param e The entity attempting to move
     * @param dir The direction of movement
     * @param step The distance to move
     * @return True if movement is allowed, false if blocked
     */
    public boolean canMove(Entity e, Direction dir, double step) {
        // Calculate the entity's bounding box at the next position
        Point next = e.location().add(dir.arrow(step));
        double halfSize = e.radius();
        double eLeft = next.x() - halfSize;
        double eRight = next.x() + halfSize;
        double eTop = next.y() - halfSize;
        double eBottom = next.y() + halfSize;

        // Determine which tiles the entity will occupy
        int minX = (int) Math.floor(eLeft + 0.5);
        int maxX = (int) Math.floor(eRight + 0.5 - 1e-9);
        int minY = (int) Math.floor(eTop + 0.5);
        int maxY = (int) Math.floor(eBottom + 0.5 - 1e-9);

        // Check if entity would move out of bounds
        if (minX < 0 || minY < 0 || maxX >= world.cells().getWidth() || maxY >= world.cells().getHeight()) {
            return false;
        }

        // Check tile-based collisions
        for (int tx = minX; tx <= maxX; tx++) {
            for (int ty = minY; ty <= maxY; ty++) {
                Cell c = world.cells().get(tx, ty);
                // Block movement on walls (unless there's a door entity there)
                if (c != null && c.tileType() == TileType.WALL && !hasDoorAt(tx, ty)) {
                    return false;
                }
                
                // Trigger level completion when camera reaches exit tile
                if (c != null && c.tileType() == TileType.EXIT && e instanceof Camera) {
                    world.onNextLevel();
                    return true; 
                }
                
                // Allow movement onto info tiles
                if (c != null && c.tileType() == TileType.INFO && e instanceof Camera) {
                    return true;
                }
            }
        }

        // Check entity-based collisions using iterator for safe removal
        Iterator<Entity> it = world.entities().iterator();
        while (it.hasNext()) {
            Entity other = it.next();
            if (other == e) continue; // Skip self

            // Calculate overlap using AABB collision detection
            Point loc = other.location();
            double halfOther = other.radius();
            boolean overlap = eRight > loc.x() - halfOther && eLeft < loc.x() + halfOther &&
                    eBottom > loc.y() - halfOther && eTop < loc.y() + halfOther;

            if (overlap) {
                // Walls block all movement
                if (other instanceof Wall) return false;
                
                // ExitLock blocks movement until all treasures collected
                if (other instanceof ExitLock) return false;
                
                // Exit entity triggers level completion
                if (other instanceof Exit && e instanceof Camera) {
                    world.onNextLevel();
                    return true;
                }
                
                // Info field displays message to player
                if (other instanceof InfoField infoField && e instanceof Camera) {
                    System.out.println("Info: " + infoField.text());
                    return true;
                }
                
                // Camera picks up keys and adds to inventory
                if (other instanceof Key key && e instanceof Camera cam) {
                    world.pickupItem.onChange();
                    cam.addToInventory(key);
                    it.remove(); // Remove key from world
                }

                // Camera picks up treasures; unlock exit when all collected
                if (other instanceof Treasure treasure && e instanceof Camera cam) {
                    world.pickupItem.onChange();
                    cam.addToInventory(treasure);
                    it.remove(); // Remove treasure from world
                    if (allTreasuresCollected()) {
                        removeAllExitLocks();
                    }
                }
                
                // Lava kills the player
                if (other instanceof Lava && e instanceof Camera) {
                    world.setPlayerDead();
                    return true; // Allow movement onto lava
                }
                
                // Monster collision kills the player
                if (other instanceof Monster && e instanceof Camera) {
                    world.setPlayerDead();
                    return false; // Block movement
                }
                
                // Monster moving into player also kills
                if (other instanceof Camera && e instanceof Monster) {
                    world.setPlayerDead();
                    return false; // Block monster movement
                }
                
                // Check if camera has matching key for locked door
                if (other instanceof LockedDoor door && e instanceof Camera cam) {
                    Key matchingKey = cam.getInventory().stream()
                            .filter(item -> item instanceof Key)
                            .map(item -> (Key) item)
                            .filter(key -> key.color() == door.color())
                            .findFirst()
                            .orElse(null);
                    
                    if (matchingKey != null) {
                        world.unlockDoor.onChange();
                        it.remove(); // Remove door from world
                        cam.removeFromInventory(matchingKey); // Consume key
                        return true;
                    } else {
                        return false; // Door is locked, block movement
                    }
                }

                // Handle pushable block interactions
                if (other instanceof Pushable block) {
                    Point blockNext = block.location().add(dir.arrow(step));
                    
                    // Check if pushing block into lava (removes both)
                    boolean lavaFound = world.entities().stream()
                            .filter(h -> h instanceof Lava)
                            .anyMatch(h -> h.location().toCoord().equals(blockNext.toCoord()));
                    
                    if (lavaFound) {
                        // Remove both lava and block when pushed together
                        world.entities().stream()
                                .filter(h -> h instanceof Lava)
                                .filter(l -> l.location().toCoord().equals(blockNext.toCoord()))
                                .findFirst()
                                .ifPresent(lava -> {
                                    world.remove(lava);
                                    world.remove(other);
                                });
                    } else {
                        // Normal push - check if path is clear
                        boolean blocked = world.entities().stream()
                                .filter(o -> o != block && o != e && !(o instanceof Lava) && !(o instanceof Obsidian) && !(o instanceof Pushable))
                                .anyMatch(o -> o.location().toCoord().equals(blockNext.toCoord()));
                        if (!blocked) {
                            block.move(dir, step, world); // Move the block
                        }
                    }
                    
                    // Allow player movement if block path is clear
                    return !world.entities().stream()
                            .filter(o -> o != block && o != e && !(o instanceof Lava) && !(o instanceof Obsidian) && !(o instanceof Pushable))
                            .anyMatch(o -> o.location().toCoord().equals(blockNext.toCoord()));
                }
            }
        }
        return true; // No collisions, movement allowed
    }

    /**
     * Checks if there's a locked door at the specified tile coordinates.
     * @param tx Tile X coordinate
     * @param ty Tile Y coordinate
     * @return True if a locked door exists at this tile
     */
    private boolean hasDoorAt(int tx, int ty) {
        return world.entities().stream()
                .filter(ent -> ent instanceof LockedDoor)
                .anyMatch(ent -> {
                    int doorTileX = (int) Math.floor(ent.location().x() + 0.5);
                    int doorTileY = (int) Math.floor(ent.location().y() + 0.5);
                    return doorTileX == tx && doorTileY == ty;
                });
    }

    /**
     * Checks if all treasures have been collected from the world.
     * @return True if no treasures remain
     */
    private boolean allTreasuresCollected() {
        return world.entities().stream().noneMatch(entity -> entity instanceof Treasure);
    }

    /**
     * Removes all exit locks from the world (called when all treasures are collected).
     */
    private void removeAllExitLocks() {
        world.entities().removeIf(entity -> entity instanceof ExitLock);
    }
}
