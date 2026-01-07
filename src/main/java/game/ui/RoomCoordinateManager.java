package game.ui;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages coordinate data for rooms that use coordinate-based positioning.
 * This class eliminates duplication between Bedroom and Kitchen coordinate handling.
 * 
 * Usage:
 *   RoomCoordinateManager.loadCoordinates("Bedroom");
 *   Point coords = RoomCoordinateManager.getCoordinates("Bedroom", "desk", scaleX, scaleY);
 */
public class RoomCoordinateManager {
    
    /** Cache of loaded coordinate data per room */
    private static Map<String, Map<String, Map<String, Object>>> roomCoordinates = new HashMap<>();
    
    /** Cache of room dimensions per room */
    private static Map<String, Integer> roomOriginalWidths = new HashMap<>();
    
    /** Cache of exit zones per room */
    private static Map<String, Map<String, Rectangle>> roomExitZones = new HashMap<>();
    
    /** Cache of background image paths per room */
    private static Map<String, String> roomBackgroundImagePaths = new HashMap<>();
    
    /**
     * Loads coordinates for a room from locations.json (modular format) or fallback to separate coordinate file.
     * First tries: data/locations.json -> locations[roomName].coordinates
     * Fallback: data/{roomName}_coordinates.json
     * 
     * @param roomName The name of the room (e.g., "Bedroom", "Kitchen")
     * @return The original width from roomDimensions, or -1 if not found
     */
    public static int loadCoordinates(String roomName) {
        // Normalize room name to standardized format (lowercase with underscores)
        String normalizedName = roomName.toLowerCase().replace(" ", "_");
        
        // Check if already loaded (using normalized name)
        if (roomCoordinates.containsKey(normalizedName)) {
            Integer width = roomOriginalWidths.get(normalizedName);
            return width != null ? width : -1;
        }
        
        try {
            // First try: load from locations folder (individual location files)
            JsonObject json = null;
            try {
                // Try individual location file first (using normalized name)
                String locationFilePath = "data/locations/" + normalizedName + ".json";
                FileReader reader = new FileReader(locationFilePath);
                Gson gson = new Gson();
                JsonObject location = gson.fromJson(reader, JsonObject.class);
                reader.close();
                
                // Extract coordinates from location
                if (location.has("coordinates")) {
                    json = location.getAsJsonObject("coordinates");
                }
            } catch (Exception e) {
                // Fall through to try locations.json (backward compatibility)
                try {
                    String locationsPath = "data/locations.json";
                    FileReader reader = new FileReader(locationsPath);
                    Gson gson = new Gson();
                    JsonObject locationsFile = gson.fromJson(reader, JsonObject.class);
                    reader.close();
                    
                    // Extract coordinates for this room (try both original and normalized name)
                    JsonObject location = null;
                    if (locationsFile.has(roomName)) {
                        location = locationsFile.getAsJsonObject(roomName);
                    } else if (locationsFile.has(normalizedName)) {
                        location = locationsFile.getAsJsonObject(normalizedName);
                    }
                    if (location != null) {
                        if (location.has("coordinates")) {
                            json = location.getAsJsonObject("coordinates");
                        }
                    }
                } catch (Exception e2) {
                    // Fall through to try separate file
                }
            }
            
            // Fallback: try separate coordinate file (backward compatibility)
            if (json == null) {
                String filePath = "data/" + roomName.toLowerCase().replace(" ", "_") + "_coordinates.json";
                FileReader reader = new FileReader(filePath);
                Gson gson = new Gson();
                json = gson.fromJson(reader, JsonObject.class);
                reader.close();
            }
            
            if (json == null) {
                throw new IOException("Could not load coordinates for " + roomName);
            }
            
            int originalWidth = -1;
            
            // Load room dimensions if available
            if (json.has("roomDimensions")) {
                JsonObject roomDims = json.getAsJsonObject("roomDimensions");
                if (roomDims.has("width")) {
                    originalWidth = roomDims.get("width").getAsInt();
                    roomOriginalWidths.put(normalizedName, originalWidth);
                }
                if (roomDims.has("imagePath")) {
                    String imagePath = roomDims.get("imagePath").getAsString();
                    roomBackgroundImagePaths.put(normalizedName, imagePath);
                }
            }
            
            Map<String, Map<String, Object>> coordinates = new HashMap<>();
            
            // Load furniture items
            if (json.has("furniture")) {
                JsonObject furniture = json.getAsJsonObject("furniture");
                for (Map.Entry<String, JsonElement> entry : furniture.entrySet()) {
                    JsonElement element = entry.getValue();
                    if (!element.isJsonObject()) {
                        continue;
                    }
                    JsonObject item = element.getAsJsonObject();
                    
                    if (!item.has("x") || !item.has("y")) {
                        continue;
                    }
                    
                    Map<String, Object> coords = new HashMap<>();
                    coords.put("x", item.get("x").getAsInt());
                    coords.put("y", item.get("y").getAsInt());
                    coords.put("name", item.get("name").getAsString());
                    
                    if (item.has("displayWidth")) {
                        coords.put("displayWidth", item.get("displayWidth").getAsInt());
                    } else if (item.has("width")) {
                        coords.put("displayWidth", item.get("width").getAsInt());
                    }
                    
                    if (item.has("imagePath")) {
                        coords.put("imagePath", item.get("imagePath").getAsString());
                    }
                    
                    if (item.has("z")) {
                        coords.put("z", item.get("z").getAsInt());
                    }
                    
                    if (item.has("rotation")) {
                        coords.put("rotation", item.get("rotation").getAsInt());
                    }
                    
                    coordinates.put(entry.getKey(), coords);
                }
            }
            
            // Load scattered items
            if (json.has("scatteredItems")) {
                JsonObject scatteredItems = json.getAsJsonObject("scatteredItems");
                for (Map.Entry<String, JsonElement> entry : scatteredItems.entrySet()) {
                    JsonElement element = entry.getValue();
                    if (!element.isJsonObject()) {
                        continue;
                    }
                    JsonObject item = element.getAsJsonObject();
                    
                    if (!item.has("x") || !item.has("y")) {
                        continue;
                    }
                    
                    Map<String, Object> coords = new HashMap<>();
                    coords.put("x", item.get("x").getAsInt());
                    coords.put("y", item.get("y").getAsInt());
                    coords.put("name", item.get("name").getAsString());
                    
                    if (item.has("displayWidth")) {
                        coords.put("displayWidth", item.get("displayWidth").getAsInt());
                    } else if (item.has("width")) {
                        coords.put("displayWidth", item.get("width").getAsInt());
                    }
                    
                    if (item.has("imagePath")) {
                        coords.put("imagePath", item.get("imagePath").getAsString());
                    }
                    
                    if (item.has("z")) {
                        coords.put("z", item.get("z").getAsInt());
                    }
                    
                    if (item.has("rotation")) {
                        coords.put("rotation", item.get("rotation").getAsInt());
                    }
                    
                    coordinates.put(entry.getKey(), coords);
                }
            }
            
            // Load exit zones if defined
            Map<String, Rectangle> exitZones = new HashMap<>();
            if (json.has("exitZones")) {
                JsonObject exitZonesObj = json.getAsJsonObject("exitZones");
                for (Map.Entry<String, JsonElement> entry : exitZonesObj.entrySet()) {
                    JsonElement element = entry.getValue();
                    if (!element.isJsonObject()) {
                        continue;
                    }
                    JsonObject zone = element.getAsJsonObject();
                    
                    if (zone.has("x") && zone.has("y") && zone.has("width") && zone.has("height")) {
                        int x = zone.get("x").getAsInt();
                        int y = zone.get("y").getAsInt();
                        int width = zone.get("width").getAsInt();
                        int height = zone.get("height").getAsInt();
                        exitZones.put(entry.getKey(), new Rectangle(x, y, width, height));
                    }
                }
            }
            roomExitZones.put(normalizedName, exitZones);
            
            roomCoordinates.put(normalizedName, coordinates);
            return originalWidth;
            
        } catch (Exception e) {
            roomCoordinates.put(normalizedName, new HashMap<>()); // Empty map to avoid repeated attempts
            return -1;
        }
    }
    
    /**
     * Checks if a room has coordinate data loaded.
     * If not loaded yet, attempts to load it first.
     */
    public static boolean hasCoordinates(String roomName) {
        // Normalize room name to standardized format
        String normalizedName = roomName.toLowerCase().replace(" ", "_");
        // If not loaded, try loading it
        if (!roomCoordinates.containsKey(normalizedName)) {
            loadCoordinates(roomName);
        }
        return roomCoordinates.containsKey(normalizedName) && 
               roomCoordinates.get(normalizedName) != null && 
               !roomCoordinates.get(normalizedName).isEmpty();
    }
    
    /**
     * Gets the original width for a room from its coordinates file.
     */
    public static int getOriginalWidth(String roomName) {
        String normalizedName = roomName.toLowerCase().replace(" ", "_");
        Integer width = roomOriginalWidths.get(normalizedName);
        return width != null ? width : -1;
    }
    
    /**
     * Gets the background image path for a room from its coordinates.
     * 
     * @param roomName The name of the room
     * @return The image path, or null if not found
     */
    public static String getBackgroundImagePath(String roomName) {
        String normalizedName = roomName.toLowerCase().replace(" ", "_");
        // Ensure coordinates are loaded
        if (!roomCoordinates.containsKey(normalizedName)) {
            loadCoordinates(roomName);
        }
        return roomBackgroundImagePaths.get(normalizedName);
    }
    
    /**
     * Finds coordinate data for an object by matching its name.
     * Uses the same matching logic as the original methods.
     */
    private static Map<String, Object> findObjectCoordinates(String roomName, String objectName) {
        String normalizedName = roomName.toLowerCase().replace(" ", "_");
        if (!hasCoordinates(roomName)) {
            loadCoordinates(roomName);
        }
        
        Map<String, Map<String, Object>> coords = roomCoordinates.get(normalizedName);
        if (coords == null || coords.isEmpty()) {
            return null;
        }
        
        String objNameLower = objectName.toLowerCase().trim();
        
        // Try exact key match first (e.g., "desk" -> "desk", "toy car" -> "toy_car")
        String key = objNameLower.replace(" ", "_");
        if (coords.containsKey(key)) {
            return coords.get(key);
        }
        
        // Try matching by the "name" field in coordinates (exact match)
        for (Map.Entry<String, Map<String, Object>> entry : coords.entrySet()) {
            Map<String, Object> coordData = entry.getValue();
            if (coordData.containsKey("name")) {
                String coordName = ((String) coordData.get("name")).toLowerCase().trim();
                if (coordName.equals(objNameLower)) {
                    return coordData;
                }
            }
        }
        
        // Try partial matches (e.g., "tall dresser" matches "tall_dresser")
        String normalizedObjName = objNameLower.replace(" ", "_");
        for (Map.Entry<String, Map<String, Object>> entry : coords.entrySet()) {
            String coordKey = entry.getKey().toLowerCase();
            Map<String, Object> coordData = entry.getValue();
            String coordName = coordData.containsKey("name") ? 
                ((String) coordData.get("name")).toLowerCase().replace(" ", "_") : "";
            
            if (coordKey.equals(normalizedObjName) || 
                normalizedObjName.equals(coordName) ||
                (normalizedObjName.contains(coordKey) && coordKey.length() > 3) ||
                (coordKey.contains(normalizedObjName) && normalizedObjName.length() > 3)) {
                return coordData;
            }
        }
        
        return null; // Not found
    }
    
    /**
     * Gets scaled coordinates for an object.
     * 
     * @param roomName The room name
     * @param objectName The object name
     * @param scaleX The X scale factor
     * @param scaleY The Y scale factor
     * @return Scaled coordinates, or null if not found
     */
    public static Point getCoordinates(String roomName, String objectName, double scaleX, double scaleY) {
        Map<String, Object> coords = findObjectCoordinates(roomName, objectName);
        if (coords != null && coords.containsKey("x") && coords.containsKey("y")) {
            int x = ((Number) coords.get("x")).intValue();
            int y = ((Number) coords.get("y")).intValue();
            return new Point((int)(x * scaleX), (int)(y * scaleY));
        }
        return null;
    }
    
    /**
     * Gets unscaled coordinates for an object.
     * 
     * @param roomName The room name
     * @param objectName The object name
     * @return Unscaled coordinates, or null if not found
     */
    public static Point getCoordinatesUnscaled(String roomName, String objectName) {
        Map<String, Object> coords = findObjectCoordinates(roomName, objectName);
        if (coords != null && coords.containsKey("x") && coords.containsKey("y")) {
            int x = ((Number) coords.get("x")).intValue();
            int y = ((Number) coords.get("y")).intValue();
            return new Point(x, y);
        }
        return null;
    }
    
    /**
     * Gets the image path for an object from coordinates.
     * 
     * @param roomName The room name
     * @param objectName The object name
     * @return Image path, or null if not found
     */
    public static String getObjectImagePath(String roomName, String objectName) {
        Map<String, Object> coords = findObjectCoordinates(roomName, objectName);
        if (coords != null && coords.containsKey("imagePath")) {
            return (String) coords.get("imagePath");
        }
        return null;
    }
    
    /**
     * Gets the scaled display width for an object.
     * 
     * @param roomName The room name
     * @param objectName The object name
     * @param scaleX The X scale factor
     * @return Scaled width, or -1 if not found
     */
    public static int getObjectWidth(String roomName, String objectName, double scaleX) {
        Map<String, Object> coords = findObjectCoordinates(roomName, objectName);
        if (coords != null && coords.containsKey("displayWidth")) {
            int width = ((Number) coords.get("displayWidth")).intValue();
            return (int)(width * scaleX);
        }
        return -1;
    }
    
    /**
     * Gets the z-coordinate for an object (rendering order).
     * 
     * @param roomName The room name
     * @param objectName The object name
     * @return Z-coordinate, or 0 if not found
     */
    public static Integer getObjectZ(String roomName, String objectName) {
        Map<String, Object> coords = findObjectCoordinates(roomName, objectName);
        if (coords != null && coords.containsKey("z")) {
            return ((Number) coords.get("z")).intValue();
        }
        return 0; // Default to 0 if z-coordinate not specified
    }
    
    /**
     * Gets the rotation angle for an object (in degrees).
     * 
     * @param roomName The room name
     * @param objectName The object name
     * @return Rotation angle in degrees, or 0 if not found
     */
    public static Integer getObjectRotation(String roomName, String objectName) {
        Map<String, Object> coords = findObjectCoordinates(roomName, objectName);
        if (coords != null && coords.containsKey("rotation")) {
            return ((Number) coords.get("rotation")).intValue();
        }
        return 0; // Default to 0 if rotation not specified
    }
    
    /**
     * Gets exit zones for a room, scaled to current window size.
     * 
     * @param roomName The room name
     * @param scaleX The X scale factor
     * @param scaleY The Y scale factor
     * @return Map of exit label to scaled Rectangle, or empty map if not found
     */
    public static Map<String, Rectangle> getExitZones(String roomName, double scaleX, double scaleY) {
        String normalizedName = roomName.toLowerCase().replace(" ", "_");
        if (!hasCoordinates(roomName)) {
            return new HashMap<>();
        }
        
        Map<String, Rectangle> exitZones = roomExitZones.get(normalizedName);
        if (exitZones == null || exitZones.isEmpty()) {
            return new HashMap<>();
        }
        
        // Scale the exit zones
        Map<String, Rectangle> scaledZones = new HashMap<>();
        for (Map.Entry<String, Rectangle> entry : exitZones.entrySet()) {
            Rectangle zone = entry.getValue();
            scaledZones.put(entry.getKey(), new Rectangle(
                (int)(zone.x * scaleX),
                (int)(zone.y * scaleY),
                (int)(zone.width * scaleX),
                (int)(zone.height * scaleY)
            ));
        }
        return scaledZones;
    }
}

