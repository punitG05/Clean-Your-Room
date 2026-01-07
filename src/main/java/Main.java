import game.system.GameLauncher;

/**
 * Main entry point for the adventure game application.
 * 
 * This class serves as the launcher that shows the title screen and tutorial.
 */
public class Main {

    /**
     * Main entry point.
     *
     * @param args command line arguments (optional: path to game data file)
     */
    public static void main(String[] args) {
        // Default path to game data (modular format)
        String dataPath = "data/game_config.json";
        if (args.length > 0) {
            dataPath = args[0];
        }

        // Launch the game with title screen and tutorial support
        GameLauncher launcher = new GameLauncher(dataPath);
        launcher.start();
    }
}