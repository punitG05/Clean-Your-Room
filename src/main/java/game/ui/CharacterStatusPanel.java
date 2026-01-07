package game.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;

/**
 * Shows the player's character portrait and remaining lives.
 * 
 * This panel sits at the top of the right sidebar giving players
 * a quick visual of their status. The heart display changes based
 * on how many lives are left, going from full hearts down to empty.
 * 
 * Everything scales dynamically when the window resizes so the
 * character sprite and hearts stay proportional to the panel size.
 * 
 * @author ethan
 */
public class CharacterStatusPanel extends JPanel {
    private static final Color BG_DARK = new Color(92, 64, 51); // Dark brown
    private static final Color HEART_COLOR = new Color(255, 0, 0);
    
    // Reference dimensions for scaling (based on a reference panel width of 200px)
    private static final int REFERENCE_PANEL_WIDTH = 200;
    private static final int REFERENCE_CHARACTER_WIDTH = 50;
    private static final int REFERENCE_CHARACTER_HEIGHT = 60;
    private static final int REFERENCE_HEART_WIDTH = 80;
    private static final int REFERENCE_PADDING = 5;
    private static final int REFERENCE_SPACING = 5;
    
    private JLabel characterSprite;
    private JPanel lifePanel;
    private int lives = 6; // Default to 6 lives (full health)
    
    public CharacterStatusPanel() {
        setLayout(new FlowLayout(FlowLayout.LEFT, REFERENCE_SPACING, REFERENCE_SPACING));
        setOpaque(false);
        // Initial padding - will be updated by component listener
        setBorder(BorderFactory.createEmptyBorder(REFERENCE_PADDING, REFERENCE_PADDING, REFERENCE_PADDING, REFERENCE_PADDING));
        
        // Character sprite
        ImageIcon characterIcon = ImageManager.getImage("images/game_frame_and_inventory/character.png");
        if (characterIcon != null) {
            // Initial scale - will be updated by component listener
            ImageIcon scaledIcon = ImageManager.getScaledImage(
                "images/game_frame_and_inventory/character.png", REFERENCE_CHARACTER_WIDTH, REFERENCE_CHARACTER_HEIGHT
            );
            characterSprite = new JLabel(scaledIcon);
        } else {
            characterSprite = new JLabel("Character");
            characterSprite.setForeground(Color.WHITE);
        }
        characterSprite.setHorizontalAlignment(SwingConstants.CENTER);
        add(characterSprite);
        
        // Life panel
        lifePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, REFERENCE_SPACING, 0));
        lifePanel.setOpaque(false);
        updateLife();
        add(lifePanel);
        
        setPreferredSize(new Dimension(150, 120));
        
        // Add component listener to scale contents when panel resizes or is first shown
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                SwingUtilities.invokeLater(() -> updateScaling());
            }
            
            @Override
            public void componentShown(ComponentEvent e) {
                // Ensure scaling is applied when component is first shown
                SwingUtilities.invokeLater(() -> updateScaling());
            }
        });
        
        // Add hierarchy listener to catch when component is added to parent
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.PARENT_CHANGED) != 0) {
                if (e.getChangedParent() != null) {
                    SwingUtilities.invokeLater(() -> updateScaling());
                }
            }
        });
        
        // Schedule initial scaling after component is laid out
        SwingUtilities.invokeLater(() -> {
            if (getWidth() > 0 || getParent() != null) {
                updateScaling();
            }
        });
    }
    
    /**
     * Recalculates sizes when the panel changes dimensions.
     * 
     * We scale everything proportionally based on the panel width
     * compared to our reference size. This keeps things looking
     * right whether the window is small or fullscreen.
     */
    private void updateScaling() {
        // Try to get width from this panel, or from parent if available
        int panelWidth = getWidth();
        if (panelWidth <= 0) {
            // Try parent width as fallback
            Container parent = getParent();
            if (parent != null) {
                panelWidth = parent.getWidth();
            }
        }
        
        if (panelWidth <= 0) {
            // If still no width, schedule update for later
            SwingUtilities.invokeLater(() -> updateScaling());
            return;
        }
        
        // Calculate scale factor based on panel width
        double scaleFactor = (double) panelWidth / REFERENCE_PANEL_WIDTH;
        
        // Update padding/margins
        int scaledPadding = (int) (REFERENCE_PADDING * scaleFactor);
        setBorder(BorderFactory.createEmptyBorder(scaledPadding, scaledPadding, scaledPadding, scaledPadding));
        
        // Update FlowLayout spacing
        int scaledSpacing = (int) (REFERENCE_SPACING * scaleFactor);
        if (getLayout() instanceof FlowLayout) {
            FlowLayout flowLayout = (FlowLayout) getLayout();
            flowLayout.setHgap(scaledSpacing);
            flowLayout.setVgap(scaledSpacing);
        }
        
        // Update life panel spacing
        if (lifePanel.getLayout() instanceof FlowLayout) {
            FlowLayout lifeFlowLayout = (FlowLayout) lifePanel.getLayout();
            lifeFlowLayout.setHgap(scaledSpacing);
            lifeFlowLayout.setVgap(0);
        }
        
        // Update character sprite size
        if (characterSprite != null) {
            ImageIcon characterIcon = ImageManager.getImage("images/game_frame_and_inventory/character.png");
            if (characterIcon != null) {
                int scaledCharWidth = (int) (REFERENCE_CHARACTER_WIDTH * scaleFactor);
                int scaledCharHeight = (int) (REFERENCE_CHARACTER_HEIGHT * scaleFactor);
                ImageIcon scaledIcon = ImageManager.getScaledImage(
                    "images/game_frame_and_inventory/character.png", scaledCharWidth, scaledCharHeight
                );
                characterSprite.setIcon(scaledIcon);
            }
        }
        
        // Update life image size
        updateLife(scaleFactor);
        
        // Revalidate to apply layout changes
        revalidate();
    }
    
    /**
     * Refreshes the hearts display at default scale.
     */
    private void updateLife() {
        updateLife(1.0);
    }
    
    /**
     * Refreshes the hearts display at a specific scale.
     * 
     * Maps the current life count (0 to 6) to the matching heart
     * image. More lives show more filled hearts, fewer lives show
     * empty or half hearts.
     * 
     * @param scaleFactor how much to scale the heart image
     */
    private void updateLife(double scaleFactor) {
        lifePanel.removeAll();
        
        // Map lives to image file names
        // 6 lives = 3_life.png, 5 = 2.5_life.png, 4 = 2_lives.png, 3 = 1.5_lives.png, 2 = 1_life.png, 1 = 0.5_life.png, 0 = no_life.png
        String lifeImagePath;
        if (lives >= 6) {
            lifeImagePath = "images/messy_objects/3_life.png";
        } else if (lives >= 5) {
            lifeImagePath = "images/messy_objects/2.5_life.png";
        } else if (lives >= 4) {
            lifeImagePath = "images/messy_objects/2_lives.png";
        } else if (lives >= 3) {
            lifeImagePath = "images/messy_objects/1.5_lives.png";
        } else if (lives >= 2) {
            lifeImagePath = "images/messy_objects/1_life.png";
        } else if (lives >= 1) {
            lifeImagePath = "images/messy_objects/0.5_life.png";
        } else {
            lifeImagePath = "images/messy_objects/no_life.png";
        }
        
        // Try to load life image
        ImageIcon lifeIcon = ImageManager.getImage(lifeImagePath);
        
        JLabel lifeLabel;
        if (lifeIcon != null) {
            // Get original dimensions to maintain aspect ratio
            int originalWidth = lifeIcon.getIconWidth();
            int originalHeight = lifeIcon.getIconHeight();
            
            // Target size - scale based on scale factor
            int targetWidth = (int) (REFERENCE_HEART_WIDTH * scaleFactor);
            int targetHeight;
            
            if (originalWidth > 0 && originalHeight > 0) {
                // Calculate height maintaining aspect ratio
                double aspectRatio = (double) originalHeight / originalWidth;
                targetHeight = (int) (targetWidth * aspectRatio);
            } else {
                // Fallback to square if dimensions unavailable
                targetHeight = targetWidth;
            }
            
            // Scale the life image maintaining aspect ratio
            ImageIcon scaledLife = ImageManager.getScaledImage(lifeImagePath, targetWidth, targetHeight);
            lifeLabel = new JLabel(scaledLife);
        } else {
            // Fallback: Draw simple text if image not found
            int fontSize = (int) (60 * scaleFactor);
            lifeLabel = new JLabel("Lives: " + lives);
            lifeLabel.setForeground(HEART_COLOR);
            lifeLabel.setFont(new Font("Monospaced", Font.BOLD, fontSize));
        }
        
        lifePanel.add(lifeLabel);
        
        lifePanel.revalidate();
        lifePanel.repaint();
    }
    
    /**
     * Sets how many lives to show in the display.
     * 
     * @param lives current life count from 0 to 6
     */
    public void setLives(int lives) {
        this.lives = Math.max(0, Math.min(6, lives));
        // Calculate current scale factor based on panel width
        int panelWidth = getWidth();
        double scaleFactor = panelWidth > 0 ? (double) panelWidth / REFERENCE_PANEL_WIDTH : 1.0;
        updateLife(scaleFactor);
    }
    
    /**
     * Updates the health hearts display (for backward compatibility).
     * @deprecated Use setLives() instead
     * @param health Number of hearts to display (0-4)
     */
    @Deprecated
    public void setHealth(int health) {
        // Convert old health (0-4) to lives (0-6) - approximate mapping
        setLives((int) Math.round(health * 1.5));
    }
}
