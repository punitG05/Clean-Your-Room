package game.commands;

import game.system.GameState;
import game.model.Character;
import game.model.GameObject;
import game.model.GiveRule;

/**
 * Handles giving items to characters.
 * Give the bone to the dog to calm it down.
 * Give stuff to sibling for hints or rewards.
 * Rules match by item name or attributes.
 *
 * @author ethan
 */
public class GiveCommand {

    private final GameState state;

    /**
     * Creates the give command handler.
     *
     * @param state shared game state
     */
    public GiveCommand(GameState state) {
        this.state = state;
    }

    /**
     * Gives an item to a character.
     *
     * @param objectName item to give
     * @param characterName who to give it to
     * @return result message for player
     */
    public String execute(String objectName, String characterName) {

        GameObject item = state.getInventory().getItem(objectName);
        if (item == null)
            return "You don't have \"" + objectName + "\" to give.";

        Character character = findCharacter(characterName);
        if (character == null)
            return characterName + " is not here.";

        GiveRule rule = matchRule(character, item);
        if (rule == null) {
            return character.getName() + " doesn't want that.";
        }

        return applyRule(character, item, rule);
    }


    /**
     * Finds a character in the current location.
     *
     * @param name character name
     * @return character or null
     */
    private Character findCharacter(String name) {
        return state.getCharacterInCurrentLocation(name);
    }


    /**
     * Checks if a rule key matches an object by name or attribute.
     *
     * @param key rule key
     * @param obj object to check
     * @return true if matches
     */
    private boolean matchesKey(String key, GameObject obj) {
        return obj.getName().equalsIgnoreCase(key)
                || obj.getAttributes().contains(key.toLowerCase());
    }

    /**
     * Finds a matching give rule for character and item.
     *
     * @param character who receives
     * @param item what gets given
     * @return matching rule or null
     */
    private GiveRule matchRule(Character character, GameObject item) {
        for (GiveRule rule : state.getGiveRules()) {

            if (!character.getName().equalsIgnoreCase(rule.getCharacterName()))
                continue;

            if (matchesKey(rule.getGivenItem(), item))
                return rule;
        }
        return null;
    }


    /**
     * Applies the give rule by removing item, giving rewards, and updating state.
     *
     * @param character who receives
     * @param item what gets given
     * @param rule the rule to apply
     * @return result message
     */
    private String applyRule(Character character, GameObject item, GiveRule rule) {

        state.getInventory().removeItem(item.getName());

        // Give reward items if any
        for (String produced : rule.getRewardObjects()) {
            GameObject template = state.getObjectTemplate(produced);
            if (template != null) {
                GameObject newObj = template.cloneObject();
                state.getInventory().addItem(newObj);
            }
        }

        // Giving bone or treat to dog calms it down
        if (character.getName().equalsIgnoreCase("Dog") && 
            (item.getAttributes().contains("treat") || item.getAttributes().contains("bone"))) {
            state.setDogCalm(true);
        }

        String text = rule.getResponseText();

        state.nextTurn();

        if (rule.endsGame()) {
            state.setGameOver(true, text);
            return text;
        }

        return text;
    }
}
