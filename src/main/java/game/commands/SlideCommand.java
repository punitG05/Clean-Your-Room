package game.commands;

import game.system.GameState;
import game.model.GameObject;
import game.model.Location;

/**
 * Handles sliding furniture into place.
 * Some furniture like chairs can be pushed to tidy up the room.
 *
 * @author ethan
 */
public class SlideCommand {

    private final GameState state;

    /**
     * Creates the slide command handler.
     *
     * @param state shared game state
     */
    public SlideCommand(GameState state) {
        this.state = state;
    }

    /**
     * Slides the named furniture into place.
     *
     * @param objectName furniture to slide
     * @return result message
     */
    public String execute(String objectName) {
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return "Error: no current location.";

        GameObject obj = loc.getObject(objectName);
        if (obj == null) return "There's no \"" + objectName + "\" here.";

        // Must be slidable furniture
        if (!obj.getAttributes().contains("slidable")) {
            if (obj.getAttributes().contains("furniture")) {
                return "The " + objectName + " is too heavy to move.";
            }
            return "You can't slide that.";
        }

        // Already slid into place
        if (obj.getAttributes().contains("slid-in")) {
            return "The " + objectName + " is already in place.";
        }

        obj.addAttribute("slid-in");
        state.incrementCleanedItems();
        state.nextTurn();
        
        return "You slide the " + objectName + " into place. That's tidier!";
    }
}
