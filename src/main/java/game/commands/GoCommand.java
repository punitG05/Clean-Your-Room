package game.commands;

import game.system.GameState;
import game.model.Location;

import java.util.Map;

/**
 * Handles moving between rooms.
 * Takes a connection label and moves player to that destination.
 * If the new location is an ending, the game ends.
 *
 * @author ethan
 */
public class GoCommand {

    private final GameState state;

    /**
     * Creates the go command handler.
     *
     * @param state shared game state
     */
    public GoCommand(GameState state) {
        this.state = state;
    }

    /**
     * Moves to the specified location by connection label.
     *
     * @param targetLabel the connection to take like Closet or Bathroom
     * @return result message showing new location description
     */
    public String execute(String targetLabel) {

        Location current = state.getCurrentLocationObject();
        if (current == null) {
            return "Error: current location is invalid.";
        }

        Map<String, String> connections = current.getConnectionsMap();

        if (!connections.containsKey(targetLabel)) {
            return "You can't go to \"" + targetLabel + "\" from here.";
        }

        String newLocationName = connections.get(targetLabel);

        if (!state.getLocations().containsKey(newLocationName)) {
            return "The path to \"" + newLocationName + "\" seems blocked.";
        }

        state.setCurrentLocation(newLocationName);
        state.nextTurn();

        Location newLoc = state.getLocations().get(newLocationName);

        StringBuilder response = new StringBuilder();
        response.append("You go to the ").append(newLoc.getName()).append(".\n\n");
        response.append(newLoc.getDescription());

        if (newLoc.isEndingLocation()) {
            state.setGameOver(true, newLoc.getDescription());
        }

        return response.toString();
    }
}
