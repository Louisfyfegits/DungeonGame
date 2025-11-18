package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * Author: Benjamin Khokgawe (Student ID: 300665373)
 * For converting MapData loaded from JSON into Cells object
 * Handles translating tile characters and legend mappings into Cell objects with the correct TileType.
 */
public class MapConverter {

    /**
     * Converts a MapData object into a  Cells structure.
     * This method reads each row of characters from the map's tiles,
     * matches them to the corresponding tile types in the legend,
     * and constructs the complete grid of Cell objects.
     *
     * @param data the MapData object containing the tile grid and legend
     * @return a Cells object representing the game board for the level
     */
    public static Cells cellsFromJson(MapData data) {
        int height = data.tiles().size();
        int width  = data.tiles().get(0).length();

        Cells cells = new Cells(width, height, TileType.BLACK);

        for (int y = 0; y < height; y++) {
            String row = data.tiles().get(y);
            for (int x = 0; x < width; x++) {
                String key = String.valueOf(row.charAt(x)); //  "#",".", "E"

                String name = data.legend().getOrDefault(key, "FREE");
                TileType tileType = TileType.valueOf(name);

                cells.set(x, y, new Cell(x, y, tileType));
            }
        }
        return cells;
    }

}

