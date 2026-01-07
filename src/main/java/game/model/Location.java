package game.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A room or area in the game world.
 * Contains objects, characters, and connections to other locations.
 * Has a description shown when entering and an image path for display.
 *
 * @author ethan
 */
public class Location {

    /** Unique name of this location */
    private String name;

    /** Description shown when player enters */
    private String description;

    /** Objects currently in this location */
    private List<GameObject> objects;

    /** Character names present here */
    private List<String> characters;

    /** Connections to other locations like doors and stairs */
    private List<LocationConnection> connections;

    /** Path to background image */
    private String imagePath;

    /** True if this is where the game starts */
    private boolean isStartingLocation;

    /** True if reaching here ends the game */
    private boolean isEndingLocation;

    /**
     * Default constructor for JSON loading.
     */
    public Location() {
        this.objects = new ArrayList<>();
        this.connections = new ArrayList<>();
        this.characters = new ArrayList<>();
    }

    /**
     * Creates a location with all main properties.
     *
     * @param name location name
     * @param description enter description
     * @param imagePath background image
     * @param isStartingLocation is starting point
     * @param isEndingLocation is ending point
     */
    public Location(String name, String description, String imagePath,
                    boolean isStartingLocation, boolean isEndingLocation) {
        this.name = name;
        this.description = description;
        this.imagePath = imagePath;
        this.isStartingLocation = isStartingLocation;
        this.isEndingLocation = isEndingLocation;
        this.objects = new ArrayList<>();
        this.connections = new ArrayList<>();
        this.characters = new ArrayList<>();
    }

    /**
     * Gets the location name.
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the location name.
     *
     * @param name new name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the description shown when entering.
     *
     * @return description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description.
     *
     * @param description new text
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets all objects in this location.
     *
     * @return object list
     */
    public List<GameObject> getObjects() {
        return objects;
    }

    /**
     * Sets the objects list.
     *
     * @param objects new list
     */
    public void setObjects(List<GameObject> objects) {
        this.objects = objects;
    }

    /**
     * Gets connections to other locations.
     *
     * @return connection list
     */
    public List<LocationConnection> getConnections() {
        return connections;
    }

    /**
     * Sets the connections list.
     *
     * @param connections new list
     */
    public void setConnections(List<LocationConnection> connections) {
        this.connections = connections;
    }

    /**
     * Gets the background image path.
     *
     * @return image path
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Sets the background image path.
     *
     * @param imagePath new path
     */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Returns true if this is the starting location.
     *
     * @return starting location flag
     */
    public boolean isStartingLocation() {
        return isStartingLocation;
    }

    /**
     * Sets the starting location flag.
     *
     * @param startingLocation new value
     */
    public void setStartingLocation(boolean startingLocation) {
        isStartingLocation = startingLocation;
    }

    /**
     * Returns true if this is an ending location.
     *
     * @return ending location flag
     */
    public boolean isEndingLocation() {
        return isEndingLocation;
    }

    /**
     * Sets the ending location flag.
     *
     * @param endingLocation new value
     */
    public void setEndingLocation(boolean endingLocation) {
        isEndingLocation = endingLocation;
    }

    /**
     * Adds an object to this location.
     *
     * @param obj object to add
     */
    public void addObject(GameObject obj) {
        objects.add(obj);
    }

    /**
     * Removes an object from this location.
     *
     * @param obj object to remove
     */
    public void removeObject(GameObject obj) {
        objects.remove(obj);
    }

    /**
     * Adds a labeled connection to another location.
     *
     * @param label what player clicks like door or stairs
     * @param targetLocationName destination location name
     */
    public void addConnection(String label, String targetLocationName) {
        connections.add(new LocationConnection(label, targetLocationName));
    }

    /**
     * Gets connections as a map for easy lookup.
     *
     * @return map of label to destination
     */
    public Map<String, String> getConnectionsMap() {
        Map<String, String> map = new HashMap<>();
        for (LocationConnection conn : connections) {
            map.put(conn.getLabel(), conn.getTargetLocation());
        }
        return map;
    }

    /**
     * Finds an object in this location by name.
     *
     * @param name object name to find
     * @return the object or null
     */
    public GameObject getObject(String name) {
        for (GameObject obj : objects) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return obj;
            }
        }
        return null;
    }

    /**
     * Checks if an object with the given name is here.
     *
     * @param name object name
     * @return true if found
     */
    public boolean containsObject(String name) {
        return getObject(name) != null;
    }

    /**
     * Removes an object by name.
     *
     * @param name object name to remove
     * @return true if removed
     */
    public boolean removeObjectByName(String name) {
        GameObject obj = getObject(name);
        if (obj != null) {
            objects.remove(obj);
            return true;
        }
        return false;
    }

    /**
     * Adds an object if not already present.
     *
     * @param name object name
     * @param obj object to add
     */
    public void addObjectByName(String name, GameObject obj) {
        if (!containsObject(name)) {
            objects.add(obj);
        }
    }

    /**
     * Gets the list of character names in this location.
     *
     * @return character names
     */
    public List<String> getCharacters() {
        return characters;
    }

    /**
     * Sets the character list.
     *
     * @param characters new list
     */
    public void setCharacters(List<String> characters) {
        this.characters = characters;
    }

    /**
     * Adds a character to this location.
     *
     * @param characterName character to add
     */
    public void addCharacter(String characterName) {
        if (!characters.contains(characterName)) {
            characters.add(characterName);
        }
    }

    /**
     * Removes a character from this location.
     *
     * @param characterName character to remove
     * @return true if removed
     */
    public boolean removeCharacter(String characterName) {
        return characters.remove(characterName);
    }

    /**
     * Checks if a character is in this location.
     *
     * @param characterName character to look for
     * @return true if present
     */
    public boolean hasCharacter(String characterName) {
        return characters.contains(characterName);
    }

    @Override
    public String toString() {
        return "Location{name='" + name + "', description='" + description + "'}";
    }
}
