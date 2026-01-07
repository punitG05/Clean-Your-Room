package game.commands;

import game.system.GameState;
import game.model.GameObject;
import game.model.Location;
import game.model.Character;

/**
 * Handles examining objects and characters.
 * Shows descriptions and reveals hidden objects inside containers.
 * Examining characters just shows their description.
 *
 * @author ethan
 */
public class ExamineCommand {

    private final GameState state;

    /**
     * Creates the examine command handler.
     *
     * @param state shared game state
     */
    public ExamineCommand(GameState state) {
        this.state = state;
    }

    /**
     * Examines an object or character by name.
     *
     * @param name what to examine
     * @return description text for player
     */
    public String execute(String name) {

        Location current = state.getCurrentLocationObject();
        if (current == null) {
            return "Error: current location not found.";
        }

        boolean itemInRoom = current.containsObject(name);
        boolean itemInInventory = state.getInventory().contains(name);

        // Check if its a character
        Character character = state.getCharacterInCurrentLocation(name);
        if (character != null) {
            state.nextTurn();
            return character.getDescription();
        }

        if (!itemInRoom && !itemInInventory) {
            return "There is no \"" + name + "\" here to examine.";
        }

        // Find the object in room, inventory, or all locations
        GameObject obj = current.getObject(name);
        if (obj == null) {
            obj = state.getInventory().getItem(name);
        }
        if (obj == null) {
            for (Location loc : state.getLocations().values()) {
                if (loc != null) {
                    obj = loc.getObject(name);
                    if (obj != null) break;
                }
            }
        }
        if (obj == null) {
            return "Error: object \"" + name + "\" not found in game data.";
        }

        // Drawer needs to be unlocked first
        if (name.equalsIgnoreCase("bedroom_drawer") || name.equalsIgnoreCase("drawer")) {
            if (current.containsObject("bedroom_lock")) {
                state.nextTurn();
                return "The drawer is locked. You need to unlock it first.";
            }
        }

        // Lock doesnt reveal anything inside
        if (name.equalsIgnoreCase("bedroom_lock") || name.equalsIgnoreCase("lock")) {
            state.nextTurn();
            return obj.getDescription();
        }

        StringBuilder output = new StringBuilder();
        output.append(obj.getDescription());

        // Reveal hidden objects inside, but skip dog mess objects
        if (!obj.getContainedObjects().isEmpty()) {
            for (GameObject hidden : obj.getContainedObjects()) {
                String hiddenName = hidden.getName();
                // Dog mess only gets revealed when dog makes a mess
                if (hiddenName.startsWith("bedroom_dog_trash_") || 
                    hiddenName.startsWith("bedroom_dog_book_") || 
                    hiddenName.startsWith("bedroom_dog_shirt_") || 
                    hiddenName.startsWith("bedroom_dog_floor_stain_")) {
                    continue;
                }

                if (!current.containsObject(hiddenName)) {
                    current.addObject(hidden);
                    output.append("\nYou discover a \"" + hiddenName + "\" inside.");
                }
            }
        }

        state.nextTurn();
        return output.toString();
    }
}
