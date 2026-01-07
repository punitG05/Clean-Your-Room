package game.tutorial;

import game.ui.ImageManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * The first thing players see when launching the game.
 * 
 * This screen sets the mood with a bedroom background, scattered
 * messy objects, and a dark overlay making the title readable.
 * Players can start a new game, view the tutorial, or open settings.
 * 
 * The messy objects aren't interactive here, they're just for
 * atmosphere. They scale with window size to stay proportional.
 * 
 * @author ethan
 * @author isabel
 */
public class TitleScreen extends JPanel {
    
    // Colors matching the pixel art style
    private static final Color OVERLAY_COLOR = new Color(0, 0, 0, 150);
    private static final Color TITLE_COLOR = Color.WHITE;
    private static final Color SUBTITLE_COLOR = new Color(230, 230, 230);
    
    // Background image
    private static final String BACKGROUND_PATH = "images/bedroom/bedroom_clean.png";
    
    // UI Components
    private ImageIcon backgroundImage;
    private StartScreenButton startGameButton;
    private StartScreenButton tutorialButton;
    private StartScreenButton settingsButton;
    
    // Button callbacks
    private ActionListener startGameListener;
    private ActionListener tutorialListener;
    private ActionListener settingsListener;
    
    // Whether to show messy objects on background
    private boolean drawMessyObjects = true;
    
    /**
     * Creates the title screen with background and menu buttons.
     */
    public TitleScreen() {
        setLayout(null);
        setOpaque(true);
        setBackground(Color.BLACK);
        
        backgroundImage = ImageManager.getImage(BACKGROUND_PATH);
        
        createButtons();
        
        // Re-layout when window resizes
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutComponents();
            }
        });
    }
    
    /**
     * Creates the three menu buttons and hooks up their listeners.
     */
    private void createButtons() {
        startGameButton = new StartScreenButton("START GAME");
        tutorialButton = new StartScreenButton("TUTORIAL");
        settingsButton = new StartScreenButton("SETTINGS");
        
        startGameButton.addActionListener(e -> {
            if (startGameListener != null) {
                startGameListener.actionPerformed(e);
            }
        });
        
        tutorialButton.addActionListener(e -> {
            if (tutorialListener != null) {
                tutorialListener.actionPerformed(e);
            }
        });
        
        settingsButton.addActionListener(e -> {
            if (settingsListener != null) {
                settingsListener.actionPerformed(e);
            }
        });
        
        add(startGameButton);
        add(tutorialButton);
        add(settingsButton);
    }
    
    /**
     * Positions buttons based on current panel size.
     * Keeps them centered and properly sized.
     */
    private void layoutComponents() {
        int width = getWidth();
        int height = getHeight();
        
        if (width <= 0 || height <= 0) return;
        
        // Scale button size with window
        int buttonWidth = Math.min(220, width / 4);
        int buttonHeight = Math.min(50, height / 12);
        int buttonSpacing = 15;
        
        // Enforce minimum sizes
        buttonWidth = Math.max(150, buttonWidth);
        buttonHeight = Math.max(40, buttonHeight);
        
        // Scale font too
        int fontSize = Math.max(14, buttonHeight / 3);
        Font buttonFont = new Font("Monospaced", Font.BOLD, fontSize);
        startGameButton.setFont(buttonFont);
        tutorialButton.setFont(buttonFont);
        settingsButton.setFont(buttonFont);
        
        // Center buttons horizontally, place in lower half
        int buttonX = (width - buttonWidth) / 2;
        int startY = (int) (height * 0.50);
        
        startGameButton.setBounds(buttonX, startY, buttonWidth, buttonHeight);
        tutorialButton.setBounds(buttonX, startY + buttonHeight + buttonSpacing, buttonWidth, buttonHeight);
        settingsButton.setBounds(buttonX, startY + (buttonHeight + buttonSpacing) * 2, buttonWidth, buttonHeight);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g.create();
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw background scaled to cover panel
        if (backgroundImage != null) {
            int imgWidth = backgroundImage.getIconWidth();
            int imgHeight = backgroundImage.getIconHeight();
            
            double scaleX = (double) width / imgWidth;
            double scaleY = (double) height / imgHeight;
            double scale = Math.max(scaleX, scaleY);
            
            int scaledWidth = (int) (imgWidth * scale);
            int scaledHeight = (int) (imgHeight * scale);
            
            int x = (width - scaledWidth) / 2;
            int y = (height - scaledHeight) / 2;
            
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                                 RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(backgroundImage.getImage(), x, y, scaledWidth, scaledHeight, null);
        }
        
        // Scatter messy objects on top
        if (drawMessyObjects) {
            drawMessyObjectsOverlay(g2d, width, height);
        }
        
        // Dark overlay makes text readable
        g2d.setColor(OVERLAY_COLOR);
        g2d.fillRect(0, 0, width, height);
        
        drawTitleAndSubtitle(g2d, width, height);
        
        g2d.dispose();
    }
    
    /**
     * Draws scattered messy objects across the floor to set the scene.
     *
     * @param g2d graphics context
     * @param width panel width
     * @param height panel height
     */
    private void drawMessyObjectsOverlay(Graphics2D g2d, int width, int height) {
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                             RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        
        double baseWidth = 1200.0;
        double scale = width / baseWidth;
        
        // Left side clutter
        drawMessyObject(g2d, "images/messy_objects/green_car_toy.png", 
                       (int)(150 * scale), (int)(height * 0.65), scale);
        drawMessyObject(g2d, "images/messy_objects/blue_shirt_dirty.png", 
                       (int)(200 * scale), (int)(height * 0.55), scale);
        drawMessyObject(g2d, "images/messy_objects/red_car_toy.png", 
                       (int)(280 * scale), (int)(height * 0.70), scale);
        
        // Center clutter
        drawMessyObject(g2d, "images/messy_objects/book_1.png", 
                       (int)(400 * scale), (int)(height * 0.60), scale);
        drawMessyObject(g2d, "images/messy_objects/trash_1.png", 
                       (int)(350 * scale), (int)(height * 0.75), scale);
        drawMessyObject(g2d, "images/messy_objects/green_lego_toy.png", 
                       (int)(500 * scale), (int)(height * 0.72), scale);
        drawMessyObject(g2d, "images/messy_objects/plate.png", 
                       (int)(450 * scale), (int)(height * 0.68), scale);
        
        // Right side clutter
        drawMessyObject(g2d, "images/messy_objects/yellow_car_toy.png", 
                       (int)(800 * scale), (int)(height * 0.65), scale);
        drawMessyObject(g2d, "images/messy_objects/purple_shirt_dirty.png", 
                       (int)(900 * scale), (int)(height * 0.58), scale);
        drawMessyObject(g2d, "images/messy_objects/jeans_dirty.png", 
                       (int)(950 * scale), (int)(height * 0.72), scale);
        drawMessyObject(g2d, "images/messy_objects/blue_lego_toy.png", 
                       (int)(850 * scale), (int)(height * 0.78), scale);
        
        // Extra scattered stuff
        drawMessyObject(g2d, "images/messy_objects/brown_stain_1.png", 
                       (int)(600 * scale), (int)(height * 0.75), scale * 0.8);
        drawMessyObject(g2d, "images/messy_objects/shorts_dirty.png", 
                       (int)(700 * scale), (int)(height * 0.70), scale);
    }
    
    /**
     * Draws one messy object at the given position.
     *
     * @param g2d graphics context
     * @param imagePath sprite path
     * @param x x position
     * @param y y position
     * @param scale size multiplier
     */
    private void drawMessyObject(Graphics2D g2d, String imagePath, int x, int y, double scale) {
        ImageIcon icon = ImageManager.getImage(imagePath);
        if (icon != null) {
            int objWidth = (int) (icon.getIconWidth() * scale * 0.8);
            int objHeight = (int) (icon.getIconHeight() * scale * 0.8);
            
            objWidth = Math.max(20, objWidth);
            objHeight = Math.max(20, objHeight);
            
            g2d.drawImage(icon.getImage(), x, y, objWidth, objHeight, null);
        }
    }
    
    /**
     * Draws the game title and description text.
     *
     * @param g2d graphics context
     * @param width panel width
     * @param height panel height
     */
    private void drawTitleAndSubtitle(Graphics2D g2d, int width, int height) {
        int titleFontSize = Math.max(48, width / 30);
        int subtitleFontSize = Math.max(14, width / 60);
        
        // Big title at top
        Font titleFont = new Font("Monospaced", Font.BOLD, titleFontSize);
        g2d.setFont(titleFont);
        g2d.setColor(TITLE_COLOR);
        
        String title = "Clean Your Room";
        FontMetrics titleFm = g2d.getFontMetrics();
        int titleWidth = titleFm.stringWidth(title);
        int titleX = (width - titleWidth) / 2;
        int titleY = (int) (height * 0.25);
        
        // Drop shadow for depth
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.drawString(title, titleX + 3, titleY + 3);
        
        g2d.setColor(TITLE_COLOR);
        g2d.drawString(title, titleX, titleY);
        
        // Subtitle lines below
        Font subtitleFont = new Font("Monospaced", Font.PLAIN, subtitleFontSize);
        g2d.setFont(subtitleFont);
        g2d.setColor(SUBTITLE_COLOR);
        
        String subtitle1 = "A point-and-click adventure where you bring";
        String subtitle2 = "order to chaos. Explore rooms and clean the";
        String subtitle3 = "house before mom gets mad!";
        
        FontMetrics subtitleFm = g2d.getFontMetrics();
        
        int lineHeight = subtitleFm.getHeight() + 5;
        int subtitleY = titleY + titleFm.getHeight() + 20;
        
        int sub1Width = subtitleFm.stringWidth(subtitle1);
        int sub2Width = subtitleFm.stringWidth(subtitle2);
        int sub3Width = subtitleFm.stringWidth(subtitle3);
        
        g2d.drawString(subtitle1, (width - sub1Width) / 2, subtitleY);
        g2d.drawString(subtitle2, (width - sub2Width) / 2, subtitleY + lineHeight);
        g2d.drawString(subtitle3, (width - sub3Width) / 2, subtitleY + lineHeight * 2);
    }
    
    /**
     * Sets callback for when Start Game is clicked.
     *
     * @param listener action to perform
     */
    public void setStartGameListener(ActionListener listener) {
        this.startGameListener = listener;
    }
    
    /**
     * Sets callback for when Tutorial is clicked.
     *
     * @param listener action to perform
     */
    public void setTutorialListener(ActionListener listener) {
        this.tutorialListener = listener;
    }
    
    /**
     * Sets callback for when Settings is clicked.
     *
     * @param listener action to perform
     */
    public void setSettingsListener(ActionListener listener) {
        this.settingsListener = listener;
    }
    
    /**
     * Toggles whether to show the scattered mess on the background.
     *
     * @param draw true to show messy objects
     */
    public void setDrawMessyObjects(boolean draw) {
        this.drawMessyObjects = draw;
        repaint();
    }
    
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1200, 800);
    }
}
