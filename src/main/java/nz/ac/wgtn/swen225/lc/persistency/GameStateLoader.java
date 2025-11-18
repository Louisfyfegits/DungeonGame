package nz.ac.wgtn.swen225.lc.persistency;

import com.google.gson.Gson;
import nz.ac.wgtn.swen225.lc.domain.Camera;
import nz.ac.wgtn.swen225.lc.domain.Cells;
import nz.ac.wgtn.swen225.lc.domain.Entity;
import nz.ac.wgtn.swen225.lc.domain.World;

import java.io.*;
import java.util.List;

/**
 * Author: Benjamin Khokgawe (Student ID: 300665373)
 * Loads SaveData from JSON and reconstructs a playable WorldCapture
 * including world entities, Chap's inventory, and remaining time to enabling game resume.
 */
public class GameStateLoader {
    private static final Gson GSON = new Gson();

    /**
     * Reads a JSON file and deserializes it into the specified class.
     * @param file is the JSON file to read from
     * @param outputClass is the target class to deserialize into
     * @return an instance of outputClass from JSON
     * @param <T> the type parameter for the output object
     */
    public static <T> T read(File file, Class<T> outputClass) {
        try (Reader r = new FileReader(file)) {
            return GSON.fromJson(r, outputClass);
        } catch (IOException e) { // if the file cannot be read
            throw new UncheckedIOException("Failed to read file", e);
        }
    }

    /**
     * Loads a saved game from file and converts it to a WorldCapture.
     * @param file is the save file to load
     * @return a WorldCapture containing a reconstructed world, time remaining, and level
     */
    public static WorldCapture load(File file){
        SaveData data = read(file, SaveData.class);
        return toWorldCapture(data);
    }

    /**
     * Converts a deserialized SaveData into a playable WorldCapture.
     * @param data the saved game Data Transfer Object (DTO) previously read from JSON
     * @return WorldCapture ready to be handed back to the app
     */
    public static WorldCapture toWorldCapture(SaveData data) {
        int level = data.level();
        int time = data.timeRemaining();
        MapData mapData = LevelLoader.readMapData(level);
        Cells cells = MapConverter.cellsFromJson(mapData);
        List<Entity> entities = EntityFactory.fromJson(data.entitiesLeft());
        restoreInventory(entities,data);

        return new WorldCapture(new World(cells, entities), time, level);
    }

    static void restoreInventory(List<Entity> entities, SaveData data){
        Camera c = entities.stream()
                .filter(entity -> entity instanceof Camera)
                .map(Camera.class::cast)
                .findAny().orElseThrow(()-> new IllegalStateException("entities has to include chap"));
        List<Entity> inventory = EntityFactory.fromJson(data.inventory());
        inventory.forEach(c::addToInventory);
    }

}

