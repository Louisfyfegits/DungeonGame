package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a single tile in the game grid.
 * Each cell has a coordinate and a tile type that determines its behavior.
 */
public class Cell {
    private final int x;
    private final int y;
    private TileType type;

    /**
     * Creates a cell at the specified grid position.
     * @param x The x-coordinate in the grid
     * @param y The y-coordinate in the grid
     * @param type The tile type for this cell
     */
    public Cell(int x, int y, TileType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    /** @return The x-coordinate of this cell */
    public int x() { return x; }
    
    /** @return The y-coordinate of this cell */
    public int y() { return y; }
    
    /** @return The tile type of this cell */
    public TileType tileType() { return type; }

    /**
     * Changes the tile type of this cell.
     * @param newType The new tile type
     */
    public void setType(TileType newType) {
        this.type = newType;
    }
}
