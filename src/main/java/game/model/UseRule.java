package game.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Defines what happens when using objects in the game.
 * Can be a single object use or using one thing on another.
 * Rules show text, can consume objects, and produce new ones.
 * Matching works on both object names and attributes.
 *
 * @author ethan
 */
public class UseRule {

    /** Name or attribute of the object being used */
    private String primary;

    /** Name or attribute of target, null for single object rules */
    private String secondary;

    /** Text shown when the rule fires */
    private String resultDescription;

    /** New objects created by this rule */
    private List<String> producedObjects;

    /**
     * Default constructor for JSON loading.
     */
    public UseRule() {
        this.producedObjects = new ArrayList<>();
    }

    /**
     * Creates a complete rule with all fields set.
     *
     * @param primary what gets used
     * @param secondary what its used on, can be null
     * @param resultDescription feedback text
     * @param producedObjects new items spawned
     */
    public UseRule(String primary, String secondary,
                   String resultDescription, List<String> producedObjects) {

        this.primary = primary;
        this.secondary = secondary;
        this.resultDescription = resultDescription;

        this.producedObjects = (producedObjects != null)
                ? producedObjects
                : new ArrayList<>();
    }

    /**
     * Gets the primary object or attribute.
     *
     * @return primary key
     */
    public String getPrimary() {
        return primary;
    }

    /**
     * Sets the primary object or attribute.
     *
     * @param primary new value
     */
    public void setPrimary(String primary) {
        this.primary = primary;
    }

    /**
     * Gets the secondary target.
     *
     * @return secondary key or null
     */
    public String getSecondary() {
        return secondary;
    }

    /**
     * Sets the secondary target.
     *
     * @param secondary new value
     */
    public void setSecondary(String secondary) {
        this.secondary = secondary;
    }

    /**
     * Gets the result message shown to player.
     *
     * @return result text
     */
    public String getResultDescription() {
        return resultDescription;
    }

    /**
     * Sets the result message.
     *
     * @param resultDescription new text
     */
    public void setResultDescription(String resultDescription) {
        this.resultDescription = resultDescription;
    }

    /**
     * Gets the list of objects produced by this rule.
     *
     * @return produced object names
     */
    public List<String> getProducedObjects() {
        return producedObjects;
    }

    /**
     * Sets the list of produced objects.
     *
     * @param producedObjects new list
     */
    public void setProducedObjects(List<String> producedObjects) {
        this.producedObjects = producedObjects;
    }

    /**
     * Returns true if this rule only needs one object to trigger.
     *
     * @return true if no secondary needed
     */
    public boolean isSingleObjectRule() {
        return secondary == null || secondary.isEmpty();
    }

    @Override
    public String toString() {
        return "UseRule{" +
                "primary='" + primary + '\'' +
                ", secondary='" + secondary + '\'' +
                ", producedObjects=" + producedObjects +
                '}';
    }
}
