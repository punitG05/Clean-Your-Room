package game.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Defines what happens when giving items to characters.
 * Used for giving the dog a bone, giving sibling their stuff, etc.
 * Can show dialogue, give rewards back, or even end the game.
 *
 * @author ethan
 */
public class GiveRule {

    /** Name of the character receiving the item */
    private String characterName;

    /** Item name or attribute being given */
    private String givenItem;

    /** Message shown after giving */
    private String responseText;

    /** Items given back to player as reward */
    private List<String> rewardObjects;

    /** Whether this give action ends the game */
    private boolean endsGame;

    /**
     * Default constructor for JSON loading.
     */
    public GiveRule() {
        this.rewardObjects = new ArrayList<>();
    }

    /**
     * Creates a complete give rule.
     *
     * @param characterName who receives the item
     * @param givenItem what gets given
     * @param responseText dialogue response
     * @param rewardObjects items given back
     * @param endsGame true if this ends the game
     */
    public GiveRule(String characterName, String givenItem,
                    String responseText, List<String> rewardObjects,
                    boolean endsGame) {

        this.characterName = characterName;
        this.givenItem = givenItem;
        this.responseText = responseText;
        this.rewardObjects = (rewardObjects != null) ? rewardObjects : new ArrayList<>();
        this.endsGame = endsGame;
    }

    /**
     * Gets the character name.
     *
     * @return character name
     */
    public String getCharacterName() {
        return characterName;
    }

    /**
     * Sets the character name.
     *
     * @param characterName new name
     */
    public void setCharacterName(String characterName) {
        this.characterName = characterName;
    }

    /**
     * Gets the given item name or attribute.
     *
     * @return given item key
     */
    public String getGivenItem() {
        return givenItem;
    }

    /**
     * Sets the given item.
     *
     * @param givenItem new item key
     */
    public void setGivenItem(String givenItem) {
        this.givenItem = givenItem;
    }

    /**
     * Gets the response text shown after giving.
     *
     * @return response text
     */
    public String getResponseText() {
        return responseText;
    }

    /**
     * Sets the response text.
     *
     * @param responseText new text
     */
    public void setResponseText(String responseText) {
        this.responseText = responseText;
    }

    /**
     * Gets the list of reward items.
     *
     * @return reward object names
     */
    public List<String> getRewardObjects() {
        return rewardObjects;
    }

    /**
     * Sets the reward items list.
     *
     * @param rewardObjects new list
     */
    public void setRewardObjects(List<String> rewardObjects) {
        this.rewardObjects = rewardObjects;
    }

    /**
     * Returns true if this give action ends the game.
     *
     * @return ends game flag
     */
    public boolean endsGame() {
        return endsGame;
    }

    /**
     * Sets whether this action ends the game.
     *
     * @param endsGame new value
     */
    public void setEndsGame(boolean endsGame) {
        this.endsGame = endsGame;
    }

    @Override
    public String toString() {
        return "GiveRule{" +
                "characterName='" + characterName + '\'' +
                ", givenItem='" + givenItem + '\'' +
                ", endsGame=" + endsGame +
                ", rewardObjects=" + rewardObjects +
                '}';
    }
}
