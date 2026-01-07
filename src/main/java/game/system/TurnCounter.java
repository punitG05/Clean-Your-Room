package game.system;

/**
 * Tracks how many turns have passed in the game.
 * 
 * Each command the player enters counts as a turn. If the game
 * config sets a turn limit, reaching zero means game over. Without
 * a limit it's just a counter for display purposes.
 * 
 * Two display modes handle this: COUNT_UP shows total turns taken,
 * COUNT_DOWN shows how many remain before time runs out.
 * 
 * @author ethan
 */
public class TurnCounter {

    /** How many turns the player has used so far */
    private int turnsTaken;

    /** Turns remaining if there's a limit, otherwise unused */
    private int turnLimit;

    /** Whether we're counting up or down for display */
    private final Mode mode;

    /**
     * The two ways to show turn count in the UI.
     */
    public enum Mode {
        COUNT_UP,
        COUNT_DOWN
    }

    /**
     * Creates a turn counter with optional limit.
     * 
     * Pass zero for unlimited turns, or a positive number for
     * a countdown style game where time pressure matters.
     *
     * @param turnLimit max turns, or 0 for no limit
     */
    public TurnCounter(int turnLimit) {
        this.turnsTaken = 0;
        this.turnLimit = turnLimit;
        this.mode = (turnLimit > 0 ? Mode.COUNT_DOWN : Mode.COUNT_UP);
    }


    /** Core Methods */

    /**
     * Bumps the turn count after a command executes.
     * 
     * If there's a limit, it decrements too so we know when time's up.
     */
    public void increment() {
        turnsTaken++;
        if (turnLimit > 0) {
            turnLimit--;
        }
    }

    /**
     * Checks if the player ran out of turns.
     * 
     * Only applies when playing with a turn limit. Returns false
     * for unlimited games since you can't run out of infinite turns.
     */
    public boolean isOutOfTurns() {
        return (turnLimit == 0 && mode == Mode.COUNT_DOWN);
    }


    /** Getters */

    /** Returns how many turns the player has taken so far */
    public int getTurnsTaken() {
        return turnsTaken;
    }

    /** Returns turns remaining (important if COUNT_DOWN) */
    public int getTurnsRemaining() {
        return turnLimit;
    }

    /** Returns a string appropriate for UI display */
    public String getDisplayText() {
        if (mode == Mode.COUNT_UP) {
            return "Turns: " + turnsTaken;
        } else {
            return "Turns Remaining: " + turnLimit;
        }
    }

    /** Whether this game is using a turn limit */
    public boolean hasTurnLimit() {
        return mode == Mode.COUNT_DOWN;
    }

    /** Resets the counter (used when restarting game) */
    public void reset(int newLimit) {
        this.turnsTaken = 0;
        this.turnLimit = newLimit;
    }
}
