package nz.ac.wgtn.swen225.lc.persistency;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import nz.ac.wgtn.swen225.lc.domain.*;

import java.io.*;
import java.util.List;

/**
 * Author: Benjamin Khokgawe (Student ID: 300665373)
 * Takes a snapshot of the current world and serializes it to JSON as {SaveData,
 * including level, time remaining, entities present in the world (entities left), and Chap’s inventory.
 */
public class GameStateSaver {
    private static final Gson GSON =  new GsonBuilder().setPrettyPrinting().create();

    /**
     * Creates a serializable snapshot of the current game state.
     *
     * @param w the current world
     * @param level the current game level
     * @param timeRemaining seconds remaining
     * @return a SaveData representing the snapshot
     */
    public static SaveData snapshot(World w, int level, int timeRemaining) {
        List<MapData.EntityData> entitiesLeft = w.entities().stream()
                .map(GameStateSaver::toEntityData)
                .toList();

        List<MapData.EntityData> inventory = w.camera().getInventory().stream()
                .map(GameStateSaver::toEntityData)
                .toList();

        return new SaveData(level, timeRemaining, inventory, entitiesLeft);
    }

    /**
     * Converts a domain Entity into a serializable MapData.EntityData.
     * Each entity type like (KEY, DOOR, MONSTER) is matched to its string type and optional color or text field for saving.
     *
     * @param entity the Entity to be converted
     * @return a MapData.EntityData object containing type, position, and attributes
     */
    private static MapData.EntityData toEntityData(Entity entity) {
        Point p = entity.location();
        String type;
        String color = null;
        String text = null;

        switch (entity) {
            case Camera camera -> type = "CHAP";
            case Key k -> {
                type = "KEY";
                color = k.color().name();
            }
            case LockedDoor door -> {
                type = "DOOR";
                color = door.color().name();
            }
            case ChipGrassTreasure chipGrassTreasure -> type = "CHIP_GRASS";
            case Treasure treasure -> type = "TREASURE";
            case ExitLock exitLock -> type = "EXIT_LOCK";
            case Monster monster -> type = "MONSTER";
            case Pushable pushable -> type = "PUSHABLE";
            case Lava lava -> type = "LAVA";
            case InfoField info -> {
                type = "INFO";
                text = info.text();
            }
            default -> throw new IllegalArgumentException("Unknown entity class: " + entity.getClass());
        }
        return new MapData.EntityData(type, p.x(), p.y(), color, text);
    }

    /**
     * Writes (saves) the current game state to a JSON file.
     *
     * @param w the current world
     * @param level the current level
     * @param file the destination file to write
     * @param timeRemaining seconds remaining on the in the game
     */
    public static void save(World w, int level, File file, int timeRemaining) {
        saveJson(snapshot(w,level, timeRemaining),file);
    }

    /**
     * Used internally to save the SaveData snapshot
     *
     * @param toSave the object to be serialized into JSON
     * @param file the file to write to
     */
    public static void saveJson(Object toSave,File file) {
        try (Writer writer = new FileWriter(file)) {
            GSON.toJson(toSave, writer);
        } catch (IOException e) { // if the file cannot be written
            throw new UncheckedIOException("Failed to save game", e);
        }
    }
}



