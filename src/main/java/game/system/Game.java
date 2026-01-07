package game.system;

import game.ui.GameUI;

/**
 * The main game engine that ties everything together.
 * 
 * This class handles loading game data from JSON, creating the
 * initial state, and launching the UI window. It also provides
 * restart functionality so players can try again after losing.
 * 
 * The data file path gets saved so restart can reload fresh state
 * without needing to know where the config came from.
 * 
 * @author ethan
 */
public class Game {

    /** Current game state */
    private GameState state;

    /** Game UI window */
    private GameUI ui;

    /** Path to data file for reloading */
    private String dataFilePath;

    /**
     * Starts the game by loading data and launching UI.
     *
     * @param dataFilePath path to the game config JSON
     */
    public void start(String dataFilePath) {
        this.dataFilePath = dataFilePath;

        // Load game data
        GameLoader loader = new GameLoader();

        try {
            state = loader.loadGame(dataFilePath);
        } catch (Exception e) {
            return;
        }

        // Launch UI
        ui = new GameUI(state, this);
        ui.launch();
    }

    /**
     * Returns the current game state.
     */
    public GameState getState() {
        return state;
    }
    
    /**
     * Sets the data file path for restart functionality.
     * Required when GameUI is created directly without start method.
     */
    public void setDataFilePath(String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }

    /**
     * Resets game to initial state by reloading from JSON.
     */
    public void restart() {
        try {
            GameLoader loader = new GameLoader();
            state = loader.loadGame(dataFilePath);
        } catch (Exception e) {
            // Restart failed
        }
    }

    /**
     * Main entry point. Optionally accepts custom data path argument.
     */
    public static void main(String[] args) {

        // Default to modular config format
        String dataPath = "data/game_config.json";
        if (args.length > 0) {
            dataPath = args[0];
        }

        Game game = new Game();
        game.start(dataPath);
    }
}
