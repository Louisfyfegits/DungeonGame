package nz.ac.wgtn.swen225.lc.persistency;

import java.util.List;
import java.util.Map;

/**
 * Author: Benjamin Khokgawe (Student ID: 300665373)
 * Represents the structure of a level loaded from JSON.
 * @param tiles the list of strings representing rows of the map grid,where each character corresponds to a tile symbol (e.g. '#', '.', 'E')
 * @param entities the list of entity descriptors (e.g. keys, doors, treasures, Chap) that define all interactive objects placed on the map
 * @param legend the mapping between characters and their tile meanings (e.g. {"#":"WALL", ".":"FREE", "E":"EXIT"})
 */
public record MapData(List<String> tiles, List<EntityData> entities, Map<String, String> legend) {
    /**
     * Represents a single entity defined within the level JSON.
     * @param type the type of the entity ("KEY", "DOOR", "TREASURE")
     * @param x the X-coordinate of the entity
     * @param y the Y-coordinate of the entity
     * @param color the color associated with the entity (if applicable)
     * @param text the text displayed for INFO entities (if applicable)
     */
    record EntityData(String type, double x, double y, String color, String text) {
    }
}
