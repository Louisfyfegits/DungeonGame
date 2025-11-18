package nz.ac.wgtn.swen225.lc.domain;

public class Monster implements Entity {
    private Point location;
    private Direction currentDirection = Direction.Up;
    private final double speed = 1.0; // Back to 1.0 for normal tile movement
    private boolean isFrozen = false; // Monster stops moving when touching player
    private int stepsInDirection = 0; // Count steps in current direction
    private final int maxStepsPerSide = 2; // Turn after 4 steps (larger squares)

    public Monster(Point location){
        this.location = location;
    }
    
    @Override
    public void ping(Model m) {
        // Don't move if game is paused
        if (m.isPaused()) {
            return;
        }
        
        // Check if monster is touching player
        World world = (World) m;
        if (isTouchingPlayer(world)) {
            isFrozen = true;
            return; // Stop moving when touching player
        } else {
            isFrozen = false; // Unfreeze if no longer touching player
        }
        
       
        if (!isFrozen) {
            moveInLoop(m);
        }
    }
    
    /**
     * Method to check if the monster is touching the player (on the same tile)
     */
    private boolean isTouchingPlayer(World world) {
        Camera player = world.camera();
        Point playerPos = player.location();
        
        // Check if positions are on the same tile
        int monsterTileX = (int) Math.floor(location.x() + 0.5);
        int monsterTileY = (int) Math.floor(location.y() + 0.5);
        int playerTileX = (int) Math.floor(playerPos.x() + 0.5);
        int playerTileY = (int) Math.floor(playerPos.y() + 0.5);
        
        return monsterTileX == playerTileX && monsterTileY == playerTileY;
    }
    
    private void moveInLoop(Model m) {
        // If we've reached maximum steps or can't move forward, turn and DON'T move this ping
        if (stepsInDirection >= maxStepsPerSide || !canMoveInDirection(currentDirection, m)) {
            turnClockwise();
            stepsInDirection = 0;
            return; 
        }
        
        // Only move if we didn't turn above
        move(currentDirection, m);
        stepsInDirection++; 
    }
    
    /**
     * Turn to the next direction clockwise: Up → Right → Down → Left → Up
     */
    private void turnClockwise() {
        switch (currentDirection) {
            case Up -> currentDirection = Direction.Right;
            case Right -> currentDirection = Direction.Down;
            case Down -> currentDirection = Direction.Left;
            case Left -> currentDirection = Direction.Up;
            default -> currentDirection = Direction.Up;
        }
    }
    
    private boolean canMoveInDirection(Direction dir, Model m) {
        World world = (World) m;
        Point nextPos = location.add(dir.arrow(speed));
        
        // First check normal collision (walls, boundaries, etc.)
        if (!world.collision().canMove(this, dir, speed)) {
            return false;
        }
        
        // Also check if there's lava at the target position
        return !hasLavaAt(nextPos, world);
    }
    
    private boolean hasLavaAt(Point pos, World world) {
        return world.entities().stream()
                .filter(entity -> entity instanceof Lava)
                .anyMatch(lava -> {
                    Point lavaPos = lava.location();
                    // Check if positions are on the same tile
                    int targetTileX = (int) Math.floor(pos.x() + 0.5);
                    int targetTileY = (int) Math.floor(pos.y() + 0.5);
                    int lavaTileX = (int) Math.floor(lavaPos.x() + 0.5);
                    int lavaTileY = (int) Math.floor(lavaPos.y() + 0.5);
                    return targetTileX == lavaTileX && targetTileY == lavaTileY;
                });
    }
    
    private void move(Direction dir, Model m) {
        currentDirection = dir;
        Point newLoc = location.add(dir.arrow(speed));
        
        World world = (World) m;
        if (world.collision().canMove(this, dir, speed)) {
            location = newLoc;
        }
    }

    @Override
    public Point location() {
        return location;
    }

    /**
     * Public getter for monster direction.
     * @return Direction
     */
    public Direction currentDirection() { return currentDirection; }
}



