package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents any object in the game world that can be interacted with.
 * All game objects (camera, monsters, items, obstacles) implement this interface.
 */
public interface Entity{
    /**
     * Updates this entity's state. Called every game tick.
     * @param m The game model
     */
    void ping(Model m);
    
    /**
     * Gets the current location of this entity in world coordinates.
     * @return The entity's position
     */
    Point location();
    
    /**
     * Gets the collision radius of this entity for overlap detection.
     * @return The radius (default 0.4, which is half a tile)
     */
    default double radius() { return 0.4; }

    /**
     * Sets the location of this entity. Not all entities can be moved.
     * @param p The new position
     * @throws Error if this entity cannot be moved
     */
    default void location(Point p){
        throw new Error("This entity can not move");
    }

    /**
     * Checks if this entity blocks movement.
     * @return True if solid (blocks movement), false otherwise
     */
    default boolean isSolid() { return true; }
}
