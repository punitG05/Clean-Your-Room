package game.commands;

import game.system.GameState;
import game.model.GameObject;
import game.model.Location;

/**
 * Handles dropping items from inventory back into the room.
 * Removes from inventory, adds to current location, advances turn.
 * Tools like key, bone, and broom cant be dropped.
 *
 * @author ethan
 */
public class DropCommand {

    private final GameState state;

    /**
     * Creates the drop command handler.
     *
     * @param state shared game state
     */
    public DropCommand(GameState state) {
        this.state = state;
    }

    /**
     * Drops an item from inventory into the room.
     *
     * @param itemName item to drop
     * @return result message for player
     */
    public String execute(String itemName) {

        if (!state.getInventory().contains(itemName)) {
            return "You don't have a \"" + itemName + "\" to drop.";
        }

        GameObject obj = state.getInventory().getItem(itemName);
        if (obj == null) {
            return "Error: the object \"" + itemName + "\" is not defined in game data.";
        }

        // Tools cant be dropped
        if (isTool(itemName)) {
            return "You cannot drop the " + itemName + ". Tools cannot be dropped once picked up.";
        }

        if (obj.isNonDroppable()) {
            return "You cannot drop the " + itemName + ".";
        }

        Location current = state.getCurrentLocationObject();
        if (current == null) {
            return "Error: current location is invalid.";
        }

        state.getInventory().removeItem(itemName);

        current.addObject(obj);

        state.nextTurn();

        return "You drop the " + itemName + ".";
    }
    
    /**
     * Checks if item is a tool that cant be dropped.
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
