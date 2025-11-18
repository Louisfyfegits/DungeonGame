package nz.ac.wgtn.swen225.lc.domain;

import java.util.function.Consumer;

/**
 * Represents the game's tile grid.
 * Manages a 2D array of cells that make up the level terrain.
 */
public class Cells {

    private final int width;
    private final int height;
    private final Cell[][] grid;

    /**
     * Creates a grid of cells with the specified dimensions.
     * All cells are initialized with the default tile type.
     * 
     * @param width The width of the grid
     * @param height The height of the grid
     * @param defaultType The initial tile type for all cells
     */
    public Cells(int width, int height, TileType defaultType) {
        this.width = width;
        this.height = height;
        this.grid = new Cell[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = new Cell(x, y, defaultType);
            }
        }
    }

    /** @return The width of the grid */
    public int getWidth() {
        return width;
    }

    /** @return The height of the grid */
    public int getHeight() {
        return height;
    }
    
    /**
     * Sets a cell at the specified position.
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param cell The cell to place at this position
     */
    public void set(int x, int y, Cell cell) {
        grid[x][y] = cell;
    }

    /**
     * Gets the cell at the specified position.
     * Returns a BLACK tile if coordinates are out of bounds.
     * 
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @return The cell at this position, or a BLACK tile if out of bounds
     */
    public Cell get(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return new Cell(x, y, TileType.BLACK);
        }
        return grid[x][y];
    }

    /**
     * Applies an action to all cells within a square range around a point.
     * Useful for area-of-effect operations or viewport rendering.
     * 
     * @param p The center coordinate
     * @param range The distance from center (forms a square)
     * @param action The action to perform on each cell
     */
    public void forAll(Coord p, int range, Consumer<Cell> action) {
        for (int x = p.x() - range; x <= p.x() + range; x++) {
            for (int y = p.y() - range; y <= p.y() + range; y++) {
                action.accept(get(x, y));
            }
        }
    }

}
