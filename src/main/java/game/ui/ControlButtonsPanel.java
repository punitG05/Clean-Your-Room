package game.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel containing the main control buttons for gameplay.
 * 
 * This panel sits at the bottom of the right sidebar and provides
 * quick access to play, pause, settings, and exit functions. It's
 * designed to match the pixel art aesthetic of the game while
 * remaining functional and responsive to different window sizes.
 * 
 * The horizontal layout with flexible spacing ensures buttons
 * stay evenly distributed regardless of panel width.
 * 
 * @author ethan
 */
public class ControlButtonsPanel extends JPanel {

    /** Dark brown matches the game's wooden frame aesthetic */
    private static final Color BG_DARK = new Color(92, 64, 51);
    
    private static final int PADDING = 10;
    private static final int BUTTON_HEIGHT = 40;
    
    private PixelArtButton playButton;
    private PixelArtButton pauseButton;
    private PixelArtButton settingsButton;
    private PixelArtButton exitButton;
    
    private ControlButtonListener listener;
    
    /**
     * Callback interface for handling button clicks.
     * GameUI implements this to respond to player actions.
     */
    public interface ControlButtonListener {
        void onPlay();
        void onPause();
        void onSettings();
        void onExit();
    }
    
    /**
     * Creates the control panel with all four buttons.
     * Buttons are laid out horizontally with flexible spacing
     * so they scale nicely when the window resizes.
     */
    public ControlButtonsPanel() {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setOpaque(false);
        // Reduced padding since parent panel now has border inset
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Create buttons
        playButton = new PixelArtButton("images/game_frame_and_inventory/play_button.png");
        pauseButton = new PixelArtButton("images/game_frame_and_inventory/pause_button.png");
        settingsButton = new PixelArtButton("images/game_frame_and_inventory/settings_button.png");
        exitButton = new PixelArtButton("images/game_frame_and_inventory/exit_button.png");
        
        // Center align buttons vertically
        playButton.setAlignmentY(Component.CENTER_ALIGNMENT);
        pauseButton.setAlignmentY(Component.CENTER_ALIGNMENT);
        settingsButton.setAlignmentY(Component.CENTER_ALIGNMENT);
        exitButton.setAlignmentY(Component.CENTER_ALIGNMENT);
        
        // Set button sizes - all buttons square, can scale up proportionally
        // Buttons start at minimum size but can grow to fill available space
        int buttonSize = BUTTON_HEIGHT; // Minimum size (40x40)
        Dimension minButtonDim = new Dimension(buttonSize, buttonSize);
        
        // Set all buttons to be flexible - can scale up equally
        // Allow growth in both dimensions to maintain square aspect ratio
        playButton.setPreferredSize(new Dimension(buttonSize, buttonSize));
        playButton.setMinimumSize(minButtonDim);
        playButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)); // Can grow in both dimensions
        
        pauseButton.setPreferredSize(new Dimension(buttonSize, buttonSize));
        pauseButton.setMinimumSize(minButtonDim);
        pauseButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        
        settingsButton.setPreferredSize(new Dimension(buttonSize, buttonSize));
        settingsButton.setMinimumSize(minButtonDim);
        settingsButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        
        exitButton.setPreferredSize(new Dimension(buttonSize, buttonSize));
        exitButton.setMinimumSize(minButtonDim);
        exitButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        
        // Add action listeners
        playButton.addActionListener(e -> {
            if (listener != null) listener.onPlay();
        });
        
        pauseButton.addActionListener(e -> {
            if (listener != null) listener.onPause();
        });
        
        settingsButton.addActionListener(e -> {
            if (listener != null) listener.onSettings();
        });
        
        exitButton.addActionListener(e -> {
            if (listener != null) listener.onExit();
        });
        
        // Add components with flexible spacing to center and distribute equally
        add(Box.createHorizontalGlue()); // Left glue to center
        add(playButton);
        add(Box.createHorizontalGlue()); // Flexible spacing
        add(pauseButton);
        add(Box.createHorizontalGlue()); // Flexible spacing
        add(settingsButton);
        add(Box.createHorizontalGlue()); // Flexible spacing
        add(exitButton);
        add(Box.createHorizontalGlue()); // Right glue to center
        
        setPreferredSize(new Dimension(0, 70));
    }
    
    /**
     * Sets the listener that'll receive button click events.
     * 
     * @param listener the callback handler for button actions
     */
    public void setListener(ControlButtonListener listener) {
        this.listener = listener;
    }
}

