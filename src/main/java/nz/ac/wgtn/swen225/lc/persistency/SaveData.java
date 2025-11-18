package nz.ac.wgtn.swen225.lc.persistency;

import java.util.List;

/**
 * Author: Benjamin Khokgawe (Student ID: 300665373)
 * @param level the level number to resume on load.
 * @param timeRemaining the time left
 * @param inventory Chap’s collected items (keys, treasures, etc.).
 * @param entitiesLeft all entities still present in the world at save time.
 */
public record SaveData(int level,
                       int timeRemaining,
                       List<MapData.EntityData> inventory,
                       List<MapData.EntityData> entitiesLeft) {
}