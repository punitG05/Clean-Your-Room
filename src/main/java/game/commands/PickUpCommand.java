package game.commands;

import game.system.GameState;
import game.model.GameObject;
import game.model.Location;
import game.ui.RoomCoordinateManager;

/**
 * Handles picking up items from the room into inventory.
 * Removes item from location, adds to inventory, advances turn.
 * Regular items limited to 9, tools get their own slots.
 *
 * @author ethan
 */
public class PickUpCommand {

    private final GameState state;

    /**
     * Creates the pick up command handler.
     *
     * @param state shared game state
     */
    public PickUpCommand(GameState state) {
        this.state = state;
    }

    /**
     * Tries to pick up the named object.
     *
     * @param objectName item to grab
     * @return result message for player
     */
    public String execute(String objectName) {

        Location current = state.getCurrentLocationObject();
        if (current == null) {
            return "Error: current location not found.";
        }

        // Find object with exact match first
        GameObject obj = null;
        for (GameObject o : current.getObjects()) {
            if (o.getName().equals(objectName)) {
                obj = o;
                break;
            }
        }
        // Fall back to case insensitive
        if (obj == null) {
            obj = current.getObject(objectName);
        }
        
        if (obj == null) {
            return "There is no \"" + objectName + "\" here.";
        }
        
        // Double check the name matches
        if (!obj.getName().equals(objectName) && !obj.getName().equalsIgnoreCase(objectName)) {
            return "There is no \"" + objectName + "\" here.";
        }

        if (!obj.isPickable()) {
            return "You can't pick up the " + objectName + ".";
        }

        boolean isTool = isTool(objectName);
        
        // Check inventory space for regular items
        if (!isTool && state.getInventory().isFull()) {
            return "Your hands are full! (Inventory: " + state.getInventory().getRegularItemCount() + "/9) Drop something first.";
        }

        // Copy image path from coordinates if object doesnt have one
        if ((obj.getImagePath() == null || obj.getImagePath().isEmpty()) && current != null) {
            String locationName = current.getName();
            String imagePath = RoomCoordinateManager.getObjectImagePath(locationName, obj.getName());
            if (imagePath != null && !imagePath.isEmpty()) {
                obj.setImagePath(imagePath);
            }
        }
        
        // Add to inventory
        boolean added = state.getInventory().addItem(obj);
        if (!added) {
            return "Your hands are full! (Inventory: " + state.getInventory().getRegularItemCount() + "/9) Drop something first.";
        }
        
        // Remove from room
        current.removeObjectByName(obj.getName());

        state.nextTurn();

        return "You pick up the " + objectName + ".";
    }
    
    /**
     * Checks if item is a tool with its own dedicated slot.
     *
     * @param itemName name to check
     * @return true if its key, bone, or broom
     */
    private boolean isTool(String itemName) {
        if (itemName == null) return false;
        String lowerName = itemName.toLowerCase();
        return lowerName.contains("key") || lowerName.contains("bone") || lowerName.contains("broom");
    }
}
