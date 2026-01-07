package game.commands;

import game.system.GameState;
import game.model.GameObject;
import game.model.Location;

/**
 * Convenience command for using a key on a lock.
 * Automatically finds a key in inventory and uses it on the target lock.
 *
 * @author ethan
 */
public class UnlockCommand {

    private final GameState state;
    private final UseCommand useCommand;

    /**
     * Creates the unlock command handler.
     *
     * @param state shared game state
     */
    public UnlockCommand(GameState state) {
        this.state = state;
        this.useCommand = new UseCommand(state);
    }

    /**
     * Unlocks the specified target or finds a lock automatically.
     *
     * @param targetName optional lock name, defaults to looking for lock
     * @return result message
     */
    public String execute(String targetName) {
        Location current = state.getCurrentLocationObject();
        if (current == null) {
            return "Error: current location not found.";
        }

        // Find a key in inventory
        GameObject key = null;
        for (String itemName : state.getInventory().getItems()) {
            if (itemName.toLowerCase().contains("key")) {
                key = state.getInventory().getItem(itemName);
                break;
            }
        }

        if (key == null) {
            return "You don't have a key to unlock anything.";
        }

        // Find the lock to unlock
        String lockName = (targetName != null && !targetName.isEmpty()) ? targetName : "lock";
        GameObject lock = current.getObject(lockName);
        
        // Also try bedroom_lock if just lock was specified
        if (lock == null && lockName.equalsIgnoreCase("lock")) {
            lock = current.getObject("bedroom_lock");
        }

        if (lock == null) {
            return "There is no lock here to unlock.";
        }

        if (lock.getAttributes() == null || !lock.getAttributes().contains("lock")) {
            return "You can't unlock that.";
        }

        return useCommand.execute(key.getName(), lock.getName());
    }
}
