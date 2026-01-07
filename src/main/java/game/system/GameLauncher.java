package game.system;

import game.tutorial.TitleScreen;
import game.tutorial.TutorialSequence;
import game.ui.GameUI;

import javax.swing.*;
import java.awt.*;

/**
 * Orchestrates the startup flow and screen transitions.
 * 
 * When the game launches, this class shows the title screen first.
 * From there players can jump into the tutorial, change settings,
 * or start playing. It handles swapping between these different
 * panels in the main window.
 * 
 * The launcher also provides a way back to the main menu after
 * the game ends, whether the player wins, loses, or quits.
 * 
 * @author ethan
 */
public class GameLauncher {
    
    /** Singleton instance for accessing from GameUI */
    private static GameLauncher instance;
    
    private JFrame mainFrame;
    private Game game;
    private String dataFilePath;
    
    private TitleScreen titleScreen;
    private TutorialSequence tutorialSequence;
    private GameUI gameUI;
    
    public GameLauncher(String dataFilePath) {
        this.dataFilePath = dataFilePath;
        this.game = new Game();
        // Set the data file path so restart() works properly
        this.game.setDataFilePath(dataFilePath);
        
        // Store singleton instance
        instance = this;
    }
    
    /**
     * Gets the singleton instance of GameLauncher.
     * @return the GameLauncher instance, or null if not initialized
     */
    public static GameLauncher getInstance() {
        return instance;
    }
    
    /**
     * Starts the launcher and shows the title screen.
     */
    public void start() {
        // Ensure we're on the EDT
        if (SwingUtilities.isEventDispatchThread()) {
            initializeAndShow();
        } else {
            SwingUtilities.invokeLater(this::initializeAndShow);
        }
    }
    
    /**
     * Initializes and shows the title screen (must be called on EDT).
     */
    private void initializeAndShow() {
        try {
            createMainFrame();
            showTitleScreen();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error showing title screen: " + e.getMessage() + "\n" + e.getClass().getName(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Creates the main application window.
     */
    private void createMainFrame() {
        mainFrame = new JFrame("Clean Your Room");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setMinimumSize(new Dimension(1200, 800));
        mainFrame.setSize(1200, 800);
        mainFrame.setLocationRelativeTo(null);
    }
    
    /**
     * Shows the title screen.
     */
    private void showTitleScreen() {
        if (titleScreen == null) {
            titleScreen = new TitleScreen();
            
            // Set up button listeners
            titleScreen.setStartGameListener(e -> startGame());
            titleScreen.setTutorialListener(e -> showTutorial());
            titleScreen.setSettingsListener(e -> showSettings());
        }
        
        switchToPanel(titleScreen);
        // Ensure frame is visible and on top
        mainFrame.setVisible(true);
        mainFrame.toFront();
        mainFrame.requestFocus();
    }
    
    /**
     * Shows the tutorial sequence.
     */
    private void showTutorial() {
        if (tutorialSequence == null) {
            tutorialSequence = new TutorialSequence(mainFrame);
            
            // When tutorial completes (user clicks back or closes), return to title
            tutorialSequence.setCompletionListener(e -> showTitleScreen());
            
            // When "GOT IT, LET'S START!" is clicked, start the game
            tutorialSequence.setStartGameListener(e -> startGame());
        } else {
            tutorialSequence.restart();
        }
        
        switchToPanel(tutorialSequence);
    }
    
    /**
     * Starts the actual game.
     */
    private void startGame() {
        try {
            // Load game data
            GameLoader loader = new GameLoader();
            GameState state = loader.loadGame(dataFilePath);
            
            // Create GameUI with the loaded state
            gameUI = new GameUI(state, game);
            gameUI.launch();
            
            // Hide the launcher frame
            mainFrame.setVisible(false);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainFrame,
                "Error loading game data: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Returns to the main menu (title screen) from the game.
     * Called by GameUI when the player chooses to return to main menu.
     */
    public void returnToMainMenu() {
        SwingUtilities.invokeLater(() -> {
            // Dispose the GameUI frame
            if (gameUI != null) {
                gameUI.dispose();
                gameUI = null;
            }
            
            // Show the title screen
            showTitleScreen();
        });
    }
    
    /**
     * Gets the main frame.
     * @return the main JFrame
     */
    public JFrame getMainFrame() {
        return mainFrame;
    }
    
    /**
     * Shows settings - displays the commands help dialog.
     */
    private void showSettings() {
        String help = "Available Commands:\n\n" +
            "GO <location>     - Move to a connected location\n" +
            "PICK UP <object>  - Pick up an object\n" +
            "DROP <object>     - Drop an object from inventory\n" +
            "EXAMINE <target>  - Examine an object or character\n" +
            "USE <object>      - Use an object (alone or with another)\n" +
            "GIVE <object> TO <character> - Give an item to a character\n" +
            "TALK TO <character> - Talk to a character\n" +
            "TALK TO phone     - Talk to phone for hints from Mom\n\n" +
            "Keyboard Shortcuts:\n" +
            "WASD/Arrow Keys - Move\n" +
            "E - Examine object or talk to character\n" +
            "T - Talk to phone (when nearby) or talk to character\n" +
            "P - Pick up object\n" +
            "H - Drop item\n" +
            "U - Use object\n" +
            "SPACE - Enter/exit rooms\n\n" +
            "Tips:\n" +
            "- Click on the command buttons for quick actions\n" +
            "- Select from the lists to interact with items\n" +
            "- Check your inventory on the right side\n" +
            "- Press T near the phone to get hints from Mom!";
        JOptionPane.showMessageDialog(mainFrame, help, "Commands Help", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Switches the main frame to show a different panel.
     */
    private void switchToPanel(JPanel panel) {
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().setLayout(new BorderLayout());
        mainFrame.getContentPane().add(panel, BorderLayout.CENTER);
        mainFrame.getContentPane().revalidate();
        mainFrame.getContentPane().repaint();
        // Pack to preferred size, but ensure minimum
        mainFrame.pack();
        Dimension size = mainFrame.getSize();
        if (size.width < 1200 || size.height < 800) {
            mainFrame.setSize(Math.max(1200, size.width), Math.max(800, size.height));
        }
        mainFrame.setLocationRelativeTo(null);
    }
}

