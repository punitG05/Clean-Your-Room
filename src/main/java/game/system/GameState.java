package game.system;

import game.model.Character;
import game.model.GameObject;
import game.model.GiveRule;
import game.model.Inventory;
import game.model.Location;
import game.model.UseRule;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds all the dynamic data that changes during gameplay.
 * 
 * This is basically the save state of the game. It tracks where
 * the player is, what's in their inventory, how many turns have
 * passed, whether the dog has been dealt with, and so on.
 * 
 * The UI and command handlers read from here to know what to show
 * and write back here when the player does things. Everything
 * about the current game session lives in this class.
 * 
 * @author ethan
 */
public class GameState {

    /** Current location name */
    private String currentLocation;

    /** Player inventory */
    private Inventory inventory;

    /** Turn counter */
    private int turnCount;

    /** Maximum turns before blackout (0 means no limit) */
    private int maxTurns;

    /** True if the dog has been given the bone and stops messing up the room */
    private boolean dogCalm;

    /** True if the game has ended */
    private boolean gameOver;


    /** Character Appearance System */
    
    /** How often Mom appears for inspection (in turns) */
    private static final int MOM_INSPECTION_INTERVAL = 12;
    
    /** Last turn when Mom appeared */
    private int lastMomInspection = 0;
    
    /** Whether Mom is currently present */
    private boolean momPresent = false;
    
    /** The location where Mom currently is (null if not present) */
    private String momCurrentLocation = null;
    
    /** Messages from character events this turn */
    private List<String> turnMessages = new ArrayList<>();
    
    /** Minimum turn count before dog can appear (earliest after turn 10) */
    private static final int DOG_MIN_TURN = 10;
    
    /** Number of turns since the dog last left (or since game start) */
    private int turnsSinceDogLeft = 0;
    
    /** Number of turns between dog appearances */
    private static final int DOG_APPEAR_INTERVAL = 2;
    
    /** Whether dog is currently in the room */
    private boolean dogPresent = false;
    
    /** The location where the dog currently is (null if not present) */
    private String dogCurrentLocation = null;
    
    /** Whether the dog has been counted in totalItemsToClean */
    private boolean dogCountedInCleaning = false;
    
    /** Whether the dog has already appeared and left (dog only appears once per game) */
    private boolean dogHasAppeared = false;
    

    /** Cleaning Progress Tracking */
    
    /** Number of items correctly placed in containers */
    private int itemsCleanedCorrectly = 0;
    
    /** Total items that need to be cleaned (dynamic - calculated from room + increases when dog makes mess) */
    private int totalItemsToClean = 0;
    
    /** Base items to clean (calculated at game start from actual objects) */
    private int baseItemsToClean = 0;
    
    

    /** Life System */
    
    /** Number of lives the player has (out of 6) */
    private int lives = 6;
    
    /** Maximum lives */
    private static final int MAX_LIVES = 6;
    
    /** Items cleaned at last Mom inspection (for progress tracking) */
    private int itemsCleanedAtLastInspection = 0;
    

    /** Phone Hint System */
    
    /** Number of hints remaining */
    private int hintsRemaining = 5;
    
    /** Current hint index */
    private int currentHintIndex = 0;
    
    /** Available hints */
    private static final String[] HINTS = {
        "Mom texts: 'Toys go in the toy bin in the closet!'",
        "Mom texts: 'Dirty clothes belong in the laundry bin by the wardrobe.'",
        "Mom texts: 'Check your backpack - there might be something useful inside!'",
        "Mom texts: 'The dog loves bones. Check under the bed or in drawers.'",
        "Mom texts: 'There's a key hidden somewhere... check drawers and containers!'",
        "Mom texts: 'Use the broom on dust piles to clean them up!'",
        "Mom texts: 'The locked drawer might have something useful inside.'"
    };

    /** Message to display when game ends */
    private String gameOverMessage;

    /** Starting message to display */
    private String startingMessage;

    /** All locations indexed by name */
    private Map<String, Location> locations;

    /** All characters indexed by name */
    private Map<String, Character> characters;

    /** All use rules */
    private List<UseRule> useRules;

    /** All give rules */
    private List<GiveRule> giveRules;

    /**
     * Creates a new, empty game state.
     * Populated later by GameLoader.
     */
    public GameState() {
        this.inventory = new Inventory();
        this.locations = new HashMap<>();
        this.characters = new HashMap<>();
        this.dogCalm = false;
        this.turnCount = 0;
        this.maxTurns = 0;
        this.gameOver = false;
    }


    /** Game Lifecycle Controls */

    public void nextTurn() {
        turnCount++;
        // No turn limit - game ends only when lives reach 0
        
        // Character appearances are now processed after the turn completes
        // Call processCharacterEvents() after nextTurn() to update character presence
    }
    
    /**
     * Processes character events after a turn completes.
     * This should be called after nextTurn() to make characters appear after the turn.
     */
    public void processCharacterEvents() {
        updateCharacterPresence();
    }
    
    /**
     * Updates which characters are present based on turn count and randomness.
     * - Mom appears periodically for inspection (in player's current location)
     * - Dog appears in bedroom after turn 10 (counts as one object to clean)
     * - Dog only leaves when given a bone
     */
    public void updateCharacterPresence() {
        turnMessages.clear();
        Location bedroom = locations.get("bedroom");
        Location playerLocation = getCurrentLocationObject();
        if (bedroom == null) return;
        
        // Ensure we're using the player's current location (not a stale value)
        String playerCurrentRoom = getCurrentLocation();
        
        // --- Mom Logic: Appears every MOM_INSPECTION_INTERVAL turns (cutscene handles visuals) ---
        if (turnCount - lastMomInspection >= MOM_INSPECTION_INTERVAL) {
            // Time for inspection!
            if (!momPresent && playerLocation != null) {
                momPresent = true;
                momCurrentLocation = currentLocation;
                lastMomInspection = turnCount;
                // Don't add Mom to location - cutscene will animate her
                
                // Mom evaluates progress and gives dialogue
                String momDialogue = getMomEvaluation();
                turnMessages.add(momDialogue);
            }
        } else if (momPresent && turnCount - lastMomInspection >= 2) {
            // Mom leaves after 2 turns (cutscene handles this)
            momPresent = false;
            momCurrentLocation = null;
            // Don't add leave message - cutscene handles it
        }
        
        // --- Dog Logic: Appears in bedroom after turn 10, only leaves when given a bone ---
        // Dog cutscene is triggered when dog first appears
        if (dogPresent) {
            // Only process dog if player is in the same room as the dog
            // Use playerCurrentRoom to check if player is with the dog
            boolean playerWithDog = playerCurrentRoom != null && playerCurrentRoom.equals(dogCurrentLocation);
            
            // Check if dog is calm (was given a bone) - it leaves immediately
            if (dogCalm) {
                // Dog was fed - it leaves happy (cutscene handles exit)
                // IMPORTANT: Set dogPresent to false immediately to prevent any further processing
                dogPresent = false;
                dogCurrentLocation = null;
                turnsSinceDogLeft = 0; // Reset counter when dog leaves
                dogCalm = false; // Reset calm state
                dogHasAppeared = true; // Mark that dog has appeared and left (only appears once per game)
                
                // Count the dog as "cleaned" when it leaves (player successfully got rid of it)
                if (dogCountedInCleaning) {
                    incrementCleanedItems();
                    dogCountedInCleaning = false;
                }
                
                turnMessages.add("DOG_LEAVES"); // Special marker for cutscene
                turnMessages.add("The dog happily trots off with its treat!");
                // Return early to prevent any further processing this turn
                return;
            }
            
            // Dog is still here - remind player to give it a bone
                    if (playerWithDog) {
                turnMessages.add("The dog is still here! Give it a bone to make it leave!");
            }
        } else if (!dogPresent && playerLocation != null && playerCurrentRoom != null) {
            // Dog is not present - check if it should appear
            // Dog only appears once per game, in bedroom after turn 10
            if (!dogHasAppeared && playerCurrentRoom.equalsIgnoreCase("bedroom") && turnCount >= DOG_MIN_TURN) {
            turnsSinceDogLeft++;
            
            // Dog appears every 2 turns (deterministic, not random)
                if (turnsSinceDogLeft >= DOG_APPEAR_INTERVAL) {
                    // Dog appears in bedroom! (cutscene handles visuals)
                dogPresent = true;
                    dogCurrentLocation = "bedroom";
                turnsSinceDogLeft = 0; // Reset counter when dog appears
                    
                    // Count dog as an object to clean (increment totalItemsToClean by 1)
                    if (!dogCountedInCleaning) {
                        totalItemsToClean++;
                        dogCountedInCleaning = true;
                    }
                    
                    turnMessages.add("DOG_ENTERS"); // Special marker for cutscene
                    turnMessages.add("The dog runs into the bedroom excitedly!");
                }
            }
        }
        
        // --- Sibling Logic removed (hallway no longer exists) ---
    }
    
    
    /**
     * Evaluates cleaning progress and returns Mom's dialogue.
     * Simplified to two versions: Bad (lose half lives) or Good (nothing happens).
     */
    private String getMomEvaluation() {
        int cleanedItems = countCleanedItems();
        
        // Check if progress was made since last inspection (need 3+ items cleaned)
        int itemsCleanedSinceLastInspection = cleanedItems - itemsCleanedAtLastInspection;
        boolean madeProgress = itemsCleanedSinceLastInspection >= 3;
        
        // Update last inspection count
        itemsCleanedAtLastInspection = cleanedItems;
        
        StringBuilder dialogue = new StringBuilder();
        dialogue.append("Mom says: ");
        
        if (madeProgress) {
            // Good version - nothing happens
            dialogue.append("\"Good job! Keep up the good work!\"");
        } else {
            // Bad version - lose 1 life
            lives--;
            
            dialogue.append("\"This room is still a mess! You haven't cleaned enough!\"");
            dialogue.append("\n\n💔 Mom is disappointed! You lost 1 life!");
            dialogue.append("\n💔 Lives remaining: ").append(lives).append("/").append(MAX_LIVES);
            
            if (lives <= 0) {
                dialogue.append("\n\nYou've lost all your lives! Game Over!");
                setGameOver(true, "GAME OVER\n\n" +
                    "Mom has had enough! You've lost all your lives.\n\n" +
                    "\"I've given you plenty of chances! You're grounded, and NO dessert!\"\n\n" +
                    "You collapse onto your messy bed in defeat...");
            }
        }
        
        return dialogue.toString();
    }
    
    /**
     * Counts items that have been placed in correct containers.
     * Uses the tracked itemsCleanedCorrectly value which is incremented
     * when items are placed in the correct container.
     */
    private int countCleanedItems() {
        return itemsCleanedCorrectly;
    }
    
    /**
     * Counts mess objects in the bedroom.
     */
    private int countMessInRoom() {
        int count = 0;
        Location bedroom = locations.get("bedroom");
        if (bedroom != null) {
            for (GameObject obj : bedroom.getObjects()) {
                if (obj.getAttributes().contains("mess") || 
                    obj.getAttributes().contains("dog-mess")) {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Increments the count of correctly cleaned items.
     * Called when an item is placed in the correct container.
     */
    public void incrementCleanedItems() {
        itemsCleanedCorrectly++;
    }
    
    /**
     * Gets the number of items cleaned correctly.
     */
    public int getItemsCleanedCorrectly() {
        return itemsCleanedCorrectly;
    }
    

    /** Victory Detection */
    
    /**
     * Checks if the player has won the game.
     * Victory condition: All items cleaned AND no mess in room AND dog is gone (not present).
     * @return true if player has won
     */
    public boolean checkVictoryCondition() {
        if (itemsCleanedCorrectly >= totalItemsToClean && 
            countMessInRoom() == 0 && 
            !dogPresent) {
            setGameOver(true, "CONGRATULATIONS!\n\n" +
                "The room is spotless! Mom walks in and beams with pride.\n\n" +
                "\"Wonderful job! The room looks amazing! You've definitely earned dessert tonight!\"\n\n" +
                "YOU WIN!");
            return true;
        }
        return false;
    }
    
    /**
     * Gets the total items needed to clean.
     */
    public int getTotalItemsToClean() {
        return totalItemsToClean;
    }
    
    /**
     * Gets the number of items remaining to clean.
     */
    public int getItemsRemaining() {
        return Math.max(0, totalItemsToClean - itemsCleanedCorrectly);
    }
    

    /** Life System Methods */
    
    /**
     * Gets how many lives the player has left.
     */
    public int getLives() {
        return lives;
    }
    
    /**
     * Gets the maximum lives.
     */
    public int getMaxLives() {
        return MAX_LIVES;
    }
    
    /**
     * Removes a life (for backward compatibility, but lives are now managed in getMomEvaluation).
     * @return true if player still has lives, false if game over
     */
    @Deprecated
    public boolean loseBroomLife() {
        lives--;
        if (lives <= 0) {
            setGameOver(true, "GAME OVER\n\n" +
                "Mom has had enough! You've lost all your lives.\n\n" +
                "\"I've given you plenty of chances! You're grounded, and NO dessert!\"\n\n" +
                "You collapse onto your messy bed in defeat...");
            return false;
        }
        return true;
    }
    
    /**
     * Gets the current number of broom lives (for backward compatibility).
     * @deprecated Use getLives() instead
     */
    @Deprecated
    public int getBroomLives() {
        return lives;
    }
    
    /**
     * Gets the maximum broom lives (for backward compatibility).
     * @deprecated Use getMaxLives() instead
     */
    @Deprecated
    public int getMaxBroomLives() {
        return MAX_LIVES;
    }
    

    /** Phone Hint System Methods */
    
    /**
     * Gets a hint from Mom via phone.
     * @return the hint message, or null if no hints remaining
     */
    public String getPhoneHint() {
        if (hintsRemaining <= 0) {
            return "📱 Mom texts: 'Stop texting me and get to work! No more hints!'";
        }
        
        hintsRemaining--;
        String hint = HINTS[currentHintIndex % HINTS.length];
        currentHintIndex++;
        
        return "📱 " + hint + "\n(Hints remaining: " + hintsRemaining + ")";
    }
    
    /**
     * Gets the number of hints remaining.
     */
    public int getHintsRemaining() {
        return hintsRemaining;
    }
    
    /**
     * Gets messages from character events this turn.
     * @return list of event messages
     */
    public List<String> getTurnMessages() {
        return turnMessages;
    }
    
    /**
     * Clears turn messages after they've been displayed.
     */
    public void clearTurnMessages() {
        turnMessages.clear();
    }
    
    /**
     * Check if Mom is currently present.
     */
    public boolean isMomPresent() {
        return momPresent;
    }

    public void resetState() {
        inventory.clear();
        turnCount = 0;
        dogCalm = false;
        gameOver = false;
        momPresent = false;
        momCurrentLocation = null;
        lastMomInspection = 0;
        turnMessages.clear();
        dogPresent = false;
        dogCurrentLocation = null;
        turnsSinceDogLeft = 0;
        dogCountedInCleaning = false;
        dogHasAppeared = false;
        itemsCleanedCorrectly = 0;
        // totalItemsToClean will be recalculated in initializeCleaningCount()
        itemsCleanedAtLastInspection = 0;
        lives = MAX_LIVES;
        hintsRemaining = 5;
        currentHintIndex = 0;
    }
    
    /**
     * Initializes dynamic character positions after game data is loaded.
     * Called by GameLoader after all data is set.
     * - Mom starts absent (appears on first inspection in player's location)
     * - Dog starts absent (appears randomly)
     */
    public void initializeCharacterPositions() {
        // Remove Dog initially - it will appear in bedroom after turn 10
        Location bedroom = locations.get("bedroom");
        if (bedroom != null) {
            bedroom.removeCharacter("Dog");
            bedroom.removeCharacter("Mom"); // Mom will appear on inspection
        }
        
        // Mom starts absent - will appear on first inspection
        momPresent = false;
        momCurrentLocation = null;
        
        // Calculate initial cleaning count
        initializeCleaningCount();
    }
    
    /**
     * Calculates the initial number of items to clean based on actual
     * pickable objects in the Bedroom (including hidden/contained objects).
     */
    private void initializeCleaningCount() {
        baseItemsToClean = 0;
        Location bedroom = locations.get("bedroom");
        if (bedroom != null) {
            baseItemsToClean = countCleanableObjects(bedroom.getObjects());
        }
        totalItemsToClean = baseItemsToClean;
    }
    
    /**
     * Counts both pickable items AND non-pickable items that need cleaning (like dust pile).
     */
    private int countCleanableObjects(List<GameObject> objects) {
        int count = 0;
        for (GameObject obj : objects) {
            // Skip hidden objects
            if (obj.getAttributes() != null && obj.getAttributes().contains("hidden")) {
                continue;
            }
            
            // Count if it's pickable (items to put away)
            if (obj.isPickable()) {
                count++;
            }
            // Also count non-pickable items that need cleaning (mess, dirt)
            // These are cleaned with tools like broom, not picked up
            if (!obj.isPickable() && obj.getAttributes() != null) {
                if (obj.getAttributes().contains("mess") || obj.getAttributes().contains("dirt")) {
                    count++;
                }
            }
            // Also count hidden/contained objects
            if (obj.getContainedObjects() != null && !obj.getContainedObjects().isEmpty()) {
                count += countCleanableObjects(obj.getContainedObjects());
            }
        }
        return count;
    }


    /** Getters and Setters */

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public int getTurnCount() {
        return turnCount;
    }

    public int getMaxTurns() {
        return maxTurns;
    }

    public void setMaxTurns(int maxTurns) {
        this.maxTurns = maxTurns;
    }

    public boolean isDogCalm() {
        return dogCalm;
    }

    public void setDogCalm(boolean dogCalm) {
        this.dogCalm = dogCalm;
    }
    
    public boolean isDogPresent() {
        return dogPresent;
    }
    
    public String getDogCurrentLocation() {
        return dogCurrentLocation;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public Map<String, Location> getLocations() {
        return locations;
    }

    public void setLocations(Map<String, Location> locations) {
        this.locations = locations;
    }


    public Map<String, Character> getCharacters() {
        return characters;
    }

    public void setCharacters(Map<String, Character> characters) {
        this.characters = characters;
    }

    public List<UseRule> getUseRules() {
        return useRules;
    }

    public void setUseRules(List<UseRule> useRules) {
        this.useRules = useRules;
    }

    public List<GiveRule> getGiveRules() {
        return giveRules;
    }

    public void setGiveRules(List<GiveRule> giveRules) {
        this.giveRules = giveRules;
    }


    /** Helper Methods */

    /**
     * Gets the current location as a Location object.
     * @return the current Location, or null if not found
     */
    public Location getCurrentLocationObject() {
        return locations.get(currentLocation);
    }

    /**
     * Gets an object template by name for cloning.
     * Searches all locations for the object.
     * @param name the object name
     * @return the GameObject template, or null if not found
     */
    public GameObject getObjectTemplate(String name) {
        if (locations == null || name == null) {
            return null;
        }
        
        for (Location location : locations.values()) {
            if (location != null) {
                GameObject obj = location.getObject(name);
                if (obj != null) {
                    return obj;
                }
            }
        }
        return null;
    }

    /**
     * Sets the game over state with a message.
     * @param gameOver whether the game is over
     * @param message the message to display
     */
    public void setGameOver(boolean gameOver, String message) {
        this.gameOver = gameOver;
        this.gameOverMessage = message;
    }

    /**
     * Gets the game over message.
     * @return the game over message
     */
    public String getGameOverMessage() {
        return gameOverMessage;
    }

    /**
     * Gets the starting message.
     * @return the starting message
     */
    public String getStartingMessage() {
        return startingMessage != null ? startingMessage : "Welcome to the game!";
    }

    /**
     * Sets the starting message.
     * @param message the starting message
     */
    public void setStartingMessage(String message) {
        this.startingMessage = message;
    }

    /**
     * Finds a character in the current location.
     * Characters must be assigned to locations in the game data.
     *
     * @param name the character name
     * @return the Character, or null if not found in current location
     */
    public Character getCharacterInCurrentLocation(String name) {
        Location loc = getCurrentLocationObject();
        if (loc == null) return null;

        // Check if the location has this character
        boolean characterInLocation = false;
        for (String charName : loc.getCharacters()) {
            if (charName.equalsIgnoreCase(name)) {
                characterInLocation = true;
                break;
            }
        }

        // If no characters defined in location, fall back to checking all characters
        // (for backward compatibility with data files that don't specify character locations)
        if (loc.getCharacters().isEmpty()) {
            characterInLocation = true;
        }

        if (!characterInLocation) {
            return null;
        }

        // Find the character by name (case-insensitive)
        Character character = characters.get(name);
        if (character == null) {
            for (Map.Entry<String, Character> entry : characters.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(name)) {
                    return entry.getValue();
                }
            }
        }
        return character;
    }

    /**
     * Gets a list of all characters in the current location.
     *
     * @return list of characters in the current location
     */
    public List<Character> getCharactersInCurrentLocation() {
        List<Character> result = new java.util.ArrayList<>();
        Location loc = getCurrentLocationObject();
        if (loc == null) return result;

        for (String charName : loc.getCharacters()) {
            Character c = characters.get(charName);
            if (c != null) {
                result.add(c);
            }
        }
        return result;
    }
}
