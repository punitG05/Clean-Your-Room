package game.commands;

import game.system.GameState;
import game.model.GameObject;
import game.model.Location;
import game.model.UseRule;

/**
 * Handles using objects in the game.
 * Can use something alone or use one thing on another.
 * Cleans messes with broom, unlocks stuff with key, combines items.
 * Matches rules by object name or attribute.
 *
 * @author ethan
 */
public class UseCommand {

    private final GameState state;

    /**
     * Creates the use command handler.
     *
     * @param state shared game state
     */
    public UseCommand(GameState state) {
        this.state = state;
    }

    /**
     * Executes use X or use X on Y commands.
     *
     * @param objectName the object being used
     * @param targetName optional target, can be null
     * @return feedback message for player
     */
    public String execute(String objectName, String targetName) {

        GameObject main = findObject(objectName);
        if (main == null)
            return "You can't find \"" + objectName + "\" to use.";

        GameObject target = null;
        if (targetName != null) {
            target = findObject(targetName);
            if (target == null)
                return "There is nothing called \"" + targetName + "\" here.";
        }

        UseRule rule = matchRule(main, target);
        if (rule == null)
            return "Nothing happens.";

        return applyRule(main, target, rule);
    }


    /**
     * Finds an object in inventory or current location.
     *
     * @param name object name to find
     * @return the object or null
     */
    private GameObject findObject(String name) {
        GameObject o = state.getInventory().getItem(name);
        if (o != null) return o;
        
        Location loc = state.getCurrentLocationObject();
        if (loc != null) {
            return loc.getObject(name);
        }
        return null;
    }


    /**
     * Finds a matching rule for the given objects.
     * Checks both exact names and attributes.
     *
     * @param main primary object being used
     * @param target secondary target, can be null
     * @return matching rule or null
     */
    private UseRule matchRule(GameObject main, GameObject target) {

        for (UseRule r : state.getUseRules()) {

            if (!matchesKey(r.getPrimary(), main))
                continue;

            if (r.getSecondary() == null || r.getSecondary().isEmpty())
                return r;

            if (target == null)
                continue;

            if (matchesKey(r.getSecondary(), target))
                return r;
        }
        return null;
    }

    /**
     * Checks if a rule key matches an object by name or attribute.
     *
     * @param ruleKey the key to match
     * @param obj object to check
     * @return true if matches
     */
    private boolean matchesKey(String ruleKey, GameObject obj) {
        if (obj == null || ruleKey == null) return false;
        if (obj.getName().equalsIgnoreCase(ruleKey)) return true;
        if (obj.getAttributes() == null) return false;
        return obj.getAttributes().contains(ruleKey.toLowerCase());
    }


    /**
     * Applies a use rule by removing consumed objects, spawning new ones,
     * and updating game state like cleaned item counts.
     *
     * @param main primary object
     * @param target secondary target
     * @param rule the rule to apply
     * @return result message
     */
    private String applyRule(GameObject main, GameObject target, UseRule rule) {

        Location loc = state.getCurrentLocationObject();

        boolean mainInInventory = state.getInventory().contains(main);
        boolean targetInInventory = (target != null && state.getInventory().contains(target));

        // Brooms are reusable and dont get consumed
        boolean isBroom = main.getName().toLowerCase().contains("broom") || 
                         (main.getAttributes() != null && main.getAttributes().contains("broom"));

        // Remove used objects unless its a broom
        if (!isBroom) {
            if (mainInInventory) {
                state.getInventory().removeItem(main.getName());
            } else if (loc != null) {
                loc.removeObjectByName(main.getName());
            }
        }

        // Reveal hidden objects from target before removing it
        if (target != null && !target.getContainedObjects().isEmpty() && loc != null) {
            for (GameObject hidden : target.getContainedObjects()) {
                if (!loc.containsObject(hidden.getName())) {
                    loc.addObject(hidden);
                }
            }
        }

        if (target != null) {
            if (targetInInventory) {
                state.getInventory().removeItem(target.getName());
            } else if (loc != null) {
                loc.removeObjectByName(target.getName());
            }
        }

        // Figure out where produced objects should go
        boolean allInputsFromInventory = mainInInventory && (target == null || targetInInventory);

        // Create and place new objects from the rule
        for (String produced : rule.getProducedObjects()) {
            GameObject template = state.getObjectTemplate(produced);
            if (template != null) {
                GameObject newObj = template.cloneObject();

                if (allInputsFromInventory) {
                    state.getInventory().addItem(newObj);
                } else if (loc != null) {
                    loc.addObject(newObj);
                }
            }
        }
        
        // Cleaning a mess counts toward progress
        if (target != null && target.getAttributes() != null) {
            if (target.getAttributes().contains("mess") || target.getAttributes().contains("dirt") || target.getAttributes().contains("stain")) {
                state.incrementCleanedItems();
            }
        }
        
        // Putting items in the right container also counts
        if (target != null && main != null && target.getAttributes() != null && main.getAttributes() != null) {
            boolean isCorrectPlacement = false;
            
            if (main.getAttributes().contains("clothing") && 
                (target.getAttributes().contains("dresser") || target.getAttributes().contains("wardrobe"))) {
                isCorrectPlacement = true;
            }
            else if (main.getAttributes().contains("toy") && target.getAttributes().contains("toybox")) {
                isCorrectPlacement = true;
            }
            else if (main.getAttributes().contains("dish") && target.getAttributes().contains("cabinet")) {
                isCorrectPlacement = true;
            }
            else if (main.getAttributes().contains("trash") && target.getAttributes().contains("trashcan")) {
                isCorrectPlacement = true;
            }
            
            if (isCorrectPlacement) {
                state.incrementCleanedItems();
            }
        }

        state.nextTurn();

        return rule.getResultDescription();
    }
}
