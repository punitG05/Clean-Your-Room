package game.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Non-player characters like Mom, the Dog, and Sibling.
 * You cant pick these up, but you can talk to them or give them stuff.
 * Each character has dialogue lines and a list of items they want.
 *
 * @author ethan
 * @author punit
 */
public class Character extends GameObject {

    /** Dialogue lines cycled through when talking */
    private final List<String> phrases;

    /** Tracks which line were on */
    private int phraseIndex = 0;

    /** Items or attributes this character wants */
    private final List<String> wantedKeys;

    /**
     * Creates a new character with name and description.
     *
     * @param name characters name
     * @param description what you see when examining
     */
    public Character(String name, String description) {
        super(name, description, false);
        this.phrases = new ArrayList<>();
        this.wantedKeys = new ArrayList<>();
    }

    /**
     * Returns the next dialogue line from this character.
     * Cycles through phrases, then says nothing more.
     *
     * @return dialogue text
     */
    public String speak() {
        if (phrases.isEmpty())
            return getName() + " has nothing to say.";

        if (phraseIndex >= phrases.size())
            return getName() + " has nothing more to say.";

        return phrases.get(phraseIndex++);
    }

    /**
     * Adds a dialogue phrase to the characters script.
     *
     * @param phrase line to add
     */
    public void addPhrase(String phrase) {
        phrases.add(phrase);
    }

    /**
     * Gets all the dialogue phrases.
     *
     * @return phrase list
     */
    public List<String> getPhrases() {
        return phrases;
    }

    /**
     * Adds an item name or attribute to the wanted list.
     *
     * @param key what they want
     */
    public void addWantedKey(String key) {
        wantedKeys.add(key.toLowerCase());
    }

    /**
     * Gets the list of wanted item names and attributes.
     *
     * @return wanted keys
     */
    public List<String> getWantedKeys() {
        return wantedKeys;
    }

    /**
     * Checks if this character wants the given object.
     * Matches by name or attribute.
     *
     * @param obj object to check
     * @return true if they want it
     */
    public boolean wants(GameObject obj) {
        String itemName = obj.getName().toLowerCase();

        if (wantedKeys.contains(itemName))
            return true;

        for (String attr : obj.getAttributes()) {
            if (wantedKeys.contains(attr.toLowerCase()))
                return true;
        }

        return false;
    }

}
