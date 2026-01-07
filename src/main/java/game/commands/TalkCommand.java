package game.commands;

import game.system.GameState;
import game.model.Character;
import game.model.GameObject;
import game.model.Location;

/**
 * Handles talking to characters and the phone.
 * Talking to Mom gives warnings and hints.
 * Talking to sibling gives hints.
 * Talking to the phone gives tips from Mom.
 *
 * @author ethan
 */
public class TalkCommand {

    private final GameState state;

    /**
     * Creates the talk command handler.
     *
     * @param state shared game state
     */
    public TalkCommand(GameState state) {
        this.state = state;
    }

    /**
     * Talks to the named character or phone.
     *
     * @param characterName who to talk to
     * @return dialogue line or error message
     */
    public String execute(String characterName) {
        
        // Phone gives hints from Mom - check for exact match first, then partial match
        String nameLower = characterName.toLowerCase();
        if (nameLower.equals("phone") || nameLower.endsWith("_phone") || nameLower.contains("phone")) {
            Location currentLoc = state.getCurrentLocationObject();
            if (currentLoc != null) {
                // Try exact match first (e.g., "bedroom_phone")
                GameObject phoneObj = currentLoc.getObject(characterName);
                
                // If not found, search for any object with "phone" in the name
                if (phoneObj == null) {
                    for (GameObject obj : currentLoc.getObjects()) {
                        String objName = obj.getName().toLowerCase();
                        if (objName.equals("phone") || objName.equals("bedroom_phone") || 
                            objName.endsWith("_phone") || objName.contains("phone")) {
                            phoneObj = obj;
                            break;
                        }
                    }
                }
                
                if (phoneObj != null) {
                    String hint = state.getPhoneHint();
                    state.nextTurn();
                    return hint;
                }
            }
            return "There's no phone here.";
        }

        Character character = state.getCharacterInCurrentLocation(characterName);
        if (character == null) {
            return "You can't talk to \"" + characterName + "\" right now.";
        }

        String dialogue = character.speak();
        state.nextTurn();
        return dialogue;
    }
}
