package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Author: Benjamin Khokgawe (Student ID: 300665373)
 * Factory for constructing domain (Entity) instances from MapData.EntityData parsed from level/save JSON.
 * Ensures that keys, doors, treasures, Chap, and other entities are created with correct positions and attributes.
 */
public class EntityFactory {

    /**
     * Creates runtime Entity objects from a list of serialized (MapData.EntityData)
     * Used when loading a level (level1.json, level2.json) or resuming a game from a save file.
     * Converts JSON into concrete entities placed at the given positions.
     *
     * @param entities serialized entity descriptors parsed from JSON
     * @return a list of instantiated domain entities
     */
    public static List<Entity> fromJson(List<MapData.EntityData> entities) {
        List<Entity> out = new ArrayList<>();
        for (MapData.EntityData e : entities) {
            Point p = new Point(e.x() , e.y());
            String t = e.type();
            switch (t) {
                case "KEY" -> out.add(new Key(p, KeyColor.valueOf(e.color())));
                case "DOOR" -> out.add(new LockedDoor(p, KeyColor.valueOf(e.color())));
                case "TREASURE" -> out.add(new Treasure(p));
                case "CHAP" -> out.add(new Camera(p));
                case "EXIT_LOCK" -> out.add(new ExitLock(p));
                case "MONSTER" -> out.add(new Monster(p));
                case "PUSHABLE" -> out.add(new Pushable(p));
                case "LAVA" -> out.add(new Lava(p));
                case "CHIP_GRASS" -> out.add(new ChipGrassTreasure(p));
                case "INFO" -> out.add(new InfoField(p,e.text()));
                default -> throw new IllegalArgumentException("Unknown entity type: " + e.type());
            }
        }
        return out;
    }
}
