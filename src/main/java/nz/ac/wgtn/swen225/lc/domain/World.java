package nz.ac.wgtn.swen225.lc.domain;

import java.util.ArrayList;
import java.util.List;


public class World implements Model {
    public Camera camera;
    public List<Entity> entities;
    public Cells cells;
    private final CollisionSystem collision;
    private boolean paused = false;
    private boolean levelCompleted = false;
    private boolean playerDead = false;
    private long lastMonsterMoveTime = 0;
    private static final long MONSTER_MOVE_INTERVAL_MS = 2000;
    private long lastWorldPingTime = 0;
    private static final long WORLD_PING_INTERVAL_MS = 100;
    public GameEvent unlockDoor = new UnlockDoorEvent();
    public GameEvent pickupItem = new ItemPickup();

    /** Creates a default world with camera at (5,5) and 16x16 rock grid. */
    public World(){
        this.camera = new Camera(new Point(5,5));
        this.entities = new ArrayList<>();
        this.cells = new Cells(16,16,TileType.BLACK);
        this.collision = new CollisionSystem(this);
        this.lastMonsterMoveTime = System.currentTimeMillis();
    }
    
    /**
     * Creates a world with specified cells and entities.
     * @param cells The game grid
     * @param entities List of entities including the camera
     */
    public World(Cells cells,List<Entity> entities){
        this.entities = entities;
        this.cells = cells;
        this.camera = (Camera) entities().stream()
                .filter(e -> e instanceof Camera)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No Camera found"));
        this.collision = new CollisionSystem(this);
        this.lastMonsterMoveTime = System.currentTimeMillis();
    }

    /** @return The collision detection system for this world */
    public CollisionSystem collision() {
        return collision;
    }
    
    /** Triggers ping at regular intervals (100ms). */
    public void timedPing() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastWorldPingTime >= WORLD_PING_INTERVAL_MS) {
            ping();
            lastWorldPingTime = currentTime;
        }
    }

    /** Updates all entities, with monsters moving every 2 seconds. */
    @Override
    public void ping(){
        Model.super.ping();
        long currentTime = System.currentTimeMillis();
        boolean shouldMoveMonsters = (currentTime - lastMonsterMoveTime >= MONSTER_MOVE_INTERVAL_MS);
        if (shouldMoveMonsters) {
            lastMonsterMoveTime = currentTime;
        }
        for (Entity entity : entities) {
            if (entity instanceof Monster && !shouldMoveMonsters) {
                continue;
            }
            entity.ping(this);
        }
    }
    
    @Override
    public Camera camera() { return this.camera; }

    @Override
    public List<Entity> entities() {
        return entities;
    }

    /** Removes an entity and sorts to keep camera on top. */
    @Override
    public void remove(Entity e) {
        this.entities.remove(e);
        entities.sort((a, b) -> {
            if (a instanceof Camera) return 1;
            if (b instanceof Camera) return -1;
            return 0;
        });
    }
    
    /** Adds an entity and sorts to keep camera on top. */
    @Override
    public void addEntity(Entity e) {
        this.entities.add(e);
        entities.sort((a, b) -> {
            if (a instanceof Camera) return 1;
            if (b instanceof Camera) return -1;
            return 0;
        });
    }

    @Override
    public Cells cells() { return this.cells; }

    /**
     * Gets the tile type at a position.
     * @param position The world position
     * @return The tile type, or WALL if out of bounds
     */
    public TileType tileTypeAt(Point position) {
        int tileX = (int) Math.floor(position.x() + 0.5);
        int tileY = (int) Math.floor(position.y() + 0.5);
        if (tileX < 0 || tileY < 0 || tileX >= cells.getWidth() || tileY >= cells.getHeight()) {
            return TileType.WALL;
        }
        Cell cell = cells.get(tileX, tileY);
        return cell != null ? cell.tileType() : TileType.BLACK;
    }

    @Override
    public void onGameOver() {
        System.out.println("Game Over!");
    }

    @Override
    public void onNextLevel() {
        System.out.println("Level complete!");
        levelCompleted = true;
    }

    @Override
    public void pauseGame() {
        paused = true;
    }

    @Override
    public void playGame() {
        paused = false;
    }

    @Override
    public boolean isPaused() {
        return paused;
    }
    
    /** @return The player's inventory */
    public List<Entity> getPlayerInventory(){
        return camera.getInventory();
    }
    
    /** @return True if level is completed */
    public boolean isLevelCompleted() {
        return levelCompleted;
    }
    
    /** Resets level completion flag for new level. */
    public void resetLevelCompletion() {
        levelCompleted = false;
    }
    
    /** Marks the player as dead. */
    public void setPlayerDead() {
        playerDead = true;
    }
    
    /** @return True if player is dead */
    public boolean isPlayerDead() {
        return playerDead;
    }
    
    /** Resets player death state for respawn. */
    public void resetPlayerDeath() {
        playerDead = false;
    }
    
    /** @return Number of treasures remaining in the world */
    public int getTreasuresRemaining() {
        return (int) entities.stream().filter(entity -> entity instanceof Treasure).count();
    }
}
