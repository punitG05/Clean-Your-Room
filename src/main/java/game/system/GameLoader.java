package game.system;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;

import game.model.Location;
import game.model.GameObject;
import game.model.Character;
import game.model.UseRule;
import game.model.GiveRule;

import java.io.FileReader;
import java.io.IOException;
import java.io.File;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Reads JSON files and builds the game state from them.
 * 
 * The loader supports two formats. The modern modular format uses
 * a config file pointing to separate JSON files for locations,
 * rules, and characters. The legacy format has everything in one
 * big file, which still works for backwards compatibility.
 * 
 * After loading, character positions get initialized so Mom and
 * the dog start in the right places according to game rules.
 * 
 * @author ethan
 */
public class GameLoader {

    /** JSON parser instance */
    private final Gson gson;

    /**
     * Creates a new GameLoader with default configuration.
     */
    public GameLoader() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * Loads game from JSON file. Automatically detects modular or single file format.
     *
     * @param filePath path to the config file
     * @return fully populated GameState
     * @throws IOException if file cannot be read
     */
    public GameState loadGame(String filePath) throws IOException {
        FileReader reader = new FileReader(filePath);
        Type dataType = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, Object> data = gson.fromJson(reader, dataType);
        reader.close();

        GameState state = new GameState();

        // Check for modular format
        if (data.containsKey("dataFiles")) {
            @SuppressWarnings("unchecked")
            Map<String, String> dataFiles = (Map<String, String>) data.get("dataFiles");
            String basePath = filePath.substring(0, filePath.lastIndexOf('/') + 1);
            loadModularFiles(state, basePath, dataFiles, data);
        } else {
            // Legacy single file format
            loadSingleFile(state, data);
        }

        // Initialize dynamic character positions
        state.initializeCharacterPositions();

        return state;
    }

    /**
     * Loads from modular file structure with separate JSON files.
     */
    private void loadModularFiles(GameState state, String basePath, Map<String, String> dataFiles, Map<String, Object> config) throws IOException {
        // Load starting configuration
        if (config.containsKey("startingLocation")) {
            state.setCurrentLocation((String) config.get("startingLocation"));
        }
        if (config.containsKey("startingMessage")) {
            state.setStartingMessage((String) config.get("startingMessage"));
        }
        if (config.containsKey("maxTurns")) {
            Number max = (Number) config.get("maxTurns");
            state.setMaxTurns(max.intValue());
        }

        // Load locations
        if (dataFiles.containsKey("locations")) {
            String locationsPath = basePath + dataFiles.get("locations");
            Map<String, Location> locations = loadLocations(locationsPath);
            if (locations != null && !locations.isEmpty()) {
                state.setLocations(locations);
            }
        }

        // Load starting inventory after locations are available
        @SuppressWarnings("unchecked")
        List<String> startingInventory = (List<String>) config.get("startingInventory");
        if (startingInventory != null && state.getLocations() != null) {
            for (String itemName : startingInventory) {
                GameObject obj = findObjectInLocations(state.getLocations(), itemName);
                if (obj != null) {
                    state.getInventory().addItem(obj);
                }
            }
        }

        // Load characters
        if (dataFiles.containsKey("characters")) {
            String charactersPath = basePath + dataFiles.get("characters");
            FileReader reader = new FileReader(charactersPath);
            Map<String, Character> characters = gson.fromJson(reader, new TypeToken<Map<String, Character>>() {}.getType());
            reader.close();
            if (characters != null) {
                state.setCharacters(characters);
            }
        }

        // Load rules
        if (dataFiles.containsKey("rules")) {
            String rulesPath = basePath + dataFiles.get("rules");
            FileReader reader = new FileReader(rulesPath);
            Map<String, Object> rulesData = gson.fromJson(reader, new TypeToken<Map<String, Object>>() {}.getType());
            reader.close();
            
            if (rulesData.containsKey("useRules")) {
                List<UseRule> useRules = parseFromMap(rulesData.get("useRules"), new TypeToken<List<UseRule>>() {});
                if (useRules != null) {
                    state.setUseRules(useRules);
                }
            }
            if (rulesData.containsKey("giveRules")) {
                List<GiveRule> giveRules = parseFromMap(rulesData.get("giveRules"), new TypeToken<List<GiveRule>>() {});
                if (giveRules != null) {
                    state.setGiveRules(giveRules);
                }
            }
        }
    }

    /**
     * Loads from legacy single file format.
     */
    private void loadSingleFile(GameState state, Map<String, Object> data) throws IOException {

        // Locations
        if (data.containsKey("locations")) {
            Map<String, Location> locations = parseFromMap(data.get("locations"), new TypeToken<Map<String, Location>>() {});
            if (locations != null) {
                state.setLocations(locations);
            }
        }

        // Characters
        if (data.containsKey("characters")) {
            Map<String, Character> characters = parseFromMap(data.get("characters"), new TypeToken<Map<String, Character>>() {});
            if (characters != null) {
                state.setCharacters(characters);
            }
        }

        // Use rules
        if (data.containsKey("useRules")) {
            List<UseRule> useRules = parseFromMap(data.get("useRules"), new TypeToken<List<UseRule>>() {});
            if (useRules != null) {
                state.setUseRules(useRules);
            }
        }

        // Give rules
        if (data.containsKey("giveRules")) {
            List<GiveRule> giveRules = parseFromMap(data.get("giveRules"), new TypeToken<List<GiveRule>>() {});
            if (giveRules != null) {
                state.setGiveRules(giveRules);
            }
        }

        // Starting location
        if (data.containsKey("startingLocation")) {
            String startingLocation = (String) data.get("startingLocation");
            state.setCurrentLocation(startingLocation);
        }

        // Starting message
        if (data.containsKey("startingMessage")) {
            String startingMessage = (String) data.get("startingMessage");
            state.setStartingMessage(startingMessage);
        }

        // Starting inventory
        if (data.containsKey("startingInventory")) {
            List<String> startingInventory = parseFromMap(data.get("startingInventory"), new TypeToken<List<String>>() {});
            if (startingInventory != null) {
                for (String itemName : startingInventory) {
                    GameObject obj = findObjectInLocations(state.getLocations(), itemName);
                    if (obj != null) {
                        state.getInventory().addItem(obj);
                    }
                }
            }
        }

        // Max turns
        if (data.containsKey("maxTurns")) {
            Number max = (Number) data.get("maxTurns");
            state.setMaxTurns(max.intValue());
        }
    }

    /**
     * Loads locations from file or directory.
     * Supports both single file and folder of JSON files.
     */
    private Map<String, Location> loadLocations(String locationsPath) throws IOException {
        Map<String, Location> locations = new HashMap<>();
        File path = new File(locationsPath);
        
        if (path.isDirectory()) {
            // Load from folder with one JSON per room
            File[] files = path.listFiles((dir, name) -> name.endsWith(".json"));
            if (files != null) {
                for (File file : files) {
                    FileReader reader = new FileReader(file);
                    Location location = gson.fromJson(reader, Location.class);
                    reader.close();
                    
                    if (location != null && location.getName() != null) {
                        locations.put(location.getName(), location);
                    }
                }
            }
        } else {
            // Load from single file
            FileReader reader = new FileReader(locationsPath);
            Map<String, Location> locationsMap = gson.fromJson(reader, new TypeToken<Map<String, Location>>() {}.getType());
            reader.close();
            if (locationsMap != null) {
                locations.putAll(locationsMap);
            }
        }
        
        return locations;
    }

    /**
     * Converts nested map data to typed objects using JsonElement.
     * More efficient than string serialization round trip.
     */
    private <T> T parseFromMap(Object data, TypeToken<T> typeToken) {
        if (data == null) {
            return null;
        }
        JsonElement jsonElement = gson.toJsonTree(data);
        Type type = typeToken.getType();
        return gson.fromJson(jsonElement, type);
    }

    /**
     * Finds an object by name across all locations.
     */
    private GameObject findObjectInLocations(Map<String, Location> locations, String objectName) {
        if (locations == null || objectName == null) {
            return null;
        }
        
        for (Location location : locations.values()) {
            if (location != null) {
                GameObject obj = location.getObject(objectName);
                if (obj != null) {
                    return obj;
                }
            }
        }
        return null;
    }
}
