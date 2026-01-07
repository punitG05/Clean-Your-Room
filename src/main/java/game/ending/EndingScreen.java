package game.ending;

import game.tutorial.StartScreenButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * Ending screen displayed when the game ends.
 *
 * Shows win or lose message overlaid on the final game state.
 * Provides buttons to restart or return to main menu.
 * Uses pixel-art styling consistent with game theme.
 *
 * @author stephan
 * @author isabel
 * @see game.tutorial.StartScreenButton
 * @see game.ui.GameUI
 */
public class EndingScreen extends JPanel {
    
    /** Win or lose state */
    private boolean isWin;
    
    /** Semi-transparent overlay color */
    private static final Color OVERLAY_COLOR = new Color(0, 0, 0, 150);
    
    /** Title text color */
    private static final Color TITLE_COLOR = Color.WHITE;
    
    /** Subtitle text color */
    private static final Color SUBTITLE_COLOR = new Color(230, 230, 230);
    
    /** Background showing current game state */
    private Image backgroundImage;
    
    /** Restart button */
    private StartScreenButton startOverButton;
    
    /** Main menu button */
    private StartScreenButton returnToMenuButton;
    
    /** Restart action listener */
    private ActionListener startOverListener;
    
    /** Main menu action listener */
    private ActionListener returnToMenuListener;
    
    /** Title text displayed on screen */
    private String titleText;
    
    /** Subtitle text below title */
    private String subtitleText;
    
    /**
     * Creates ending screen with specified win/lose state.
     * Initializes title, subtitle, and buttons.
     *
     * @param isWin true for win screen, false for lose screen
     */
    public EndingScreen(boolean isWin) {
        this.isWin = isWin;
        
        // Set default text based on outcome
        if (isWin) {
            titleText = "You Won";
            subtitleText = "Congratulations! The house is fully clean and\nyou've managed to avoid death for another day.";
        } else {
            titleText = "You Lose";
            subtitleText = "Mom has had enough! You've lost all your lives.\nBetter luck next time!";
        }
        
        setLayout(null);
        setOpaque(true);
        setBackground(Color.BLACK);
        
        createButtons();
        
        // Handle resizing
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutComponents();
            }
        });
    }
    
    /**
     * Creates and initializes the menu buttons.
     */
    private void createButtons() {
        startOverButton = new StartScreenButton("START OVER");
        returnToMenuButton = new StartScreenButton("MAIN MENU");
        
        startOverButton.addActionListener(e -> {
            if (startOverListener != null) {
                startOverListener.actionPerformed(e);
            }
        });
        
        returnToMenuButton.addActionListener(e -> {
            if (returnToMenuListener != null) {
                returnToMenuListener.actionPerformed(e);
            }
        });
        
        add(startOverButton);
        add(returnToMenuButton);
    }
    
    /**
     * Positions components based on current panel size.
     */
    private void layoutComponents() {
        int width = getWidth();
        int height = getHeight();
        
        if (width <= 0 || height <= 0) return;
        
        // Calculate responsive button sizes
        int buttonWidth = Math.min(220, width / 4);
        int buttonHeight = Math.min(50, height / 12);
        int buttonSpacing = 15;
        
        // Minimum sizes
        buttonWidth = Math.max(150, buttonWidth);
        buttonHeight = Math.max(40, buttonHeight);
        
        // Update button fonts
        int fontSize = Math.max(14, buttonHeight / 3);
        Font buttonFont = new Font("Monospaced", Font.BOLD, fontSize);
        startOverButton.setFont(buttonFont);
        returnToMenuButton.setFont(buttonFont);
        
        // Center horizontally
        int buttonX = (width - buttonWidth) / 2;
        
        // Position from 50% down
        int startY = (int) (height * 0.50);
        
        startOverButton.setBounds(buttonX, startY, buttonWidth, buttonHeight);
        returnToMenuButton.setBounds(buttonX, startY + buttonHeight + buttonSpacing, buttonWidth, buttonHeight);
    }
    
    /**
     * Paints background, overlay, and text.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g.create();
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw background scaled to cover
        if (backgroundImage != null) {
            int imgWidth = backgroundImage.getWidth(null);
            int imgHeight = backgroundImage.getHeight(null);
            
            if (imgWidth > 0 && imgHeight > 0) {
                double scaleX = (double) width / imgWidth;
                double scaleY = (double) height / imgHeight;
                double scale = Math.max(scaleX, scaleY);
                
                int scaledWidth = (int) (imgWidth * scale);
                int scaledHeight = (int) (imgHeight * scale);
                
                int x = (width - scaledWidth) / 2;
                int y = (height - scaledHeight) / 2;
                
                // Pixel art rendering
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                                     RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g2d.drawImage(backgroundImage, x, y, scaledWidth, scaledHeight, null);
            }
        }
        
        // Draw overlay
        g2d.setColor(OVERLAY_COLOR);
        g2d.fillRect(0, 0, width, height);
        
        // Draw text
        drawTitleAndSubtitle(g2d, width, height);
        
        g2d.dispose();
    }
    
    /**
     * Draws title and subtitle text with shadow effect.
     */
    private void drawTitleAndSubtitle(Graphics2D g2d, int width, int height) {
        int titleFontSize = Math.max(48, width / 20);
        int subtitleFontSize = Math.max(14, width / 70);
        
        // Draw title
        Font titleFont = new Font("Monospaced", Font.BOLD, titleFontSize);
        g2d.setFont(titleFont);
        g2d.setColor(TITLE_COLOR);
        
        FontMetrics titleFm = g2d.getFontMetrics();
        int titleWidth = titleFm.stringWidth(titleText);
        int titleX = (width - titleWidth) / 2;
        int titleY = (int) (height * 0.22);
        
        // Shadow
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.drawString(titleText, titleX + 3, titleY + 3);
        
        // Main title
        g2d.setColor(TITLE_COLOR);
        g2d.drawString(titleText, titleX, titleY);
        
        // Draw subtitle
        Font subtitleFont = new Font("Monospaced", Font.PLAIN, subtitleFontSize);
        g2d.setFont(subtitleFont);
        g2d.setColor(SUBTITLE_COLOR);
        
        FontMetrics subtitleFm = g2d.getFontMetrics();
        int lineHeight = subtitleFm.getHeight() + 5;
        int subtitleY = titleY + titleFm.getHeight() + 20;
        
        // Multi-line support
        String[] lines = subtitleText.split("\n");
        for (String line : lines) {
            int lineWidth = subtitleFm.stringWidth(line);
            int lineX = (width - lineWidth) / 2;
            g2d.drawString(line, lineX, subtitleY);
            subtitleY += lineHeight;
        }
    }
    
    /**
     * Sets win or lose state and updates text accordingly.
     */
    public void setIsWin(boolean isWin) {
        this.isWin = isWin;
        
        if (isWin) {
            titleText = "You Won";
            subtitleText = "Congratulations! The house is fully clean and\nyou've managed to avoid death for another day.";
        } else {
            titleText = "You Lose";
            subtitleText = "Mom has had enough! You've lost all your lives.\nBetter luck next time!";
        }
        
        repaint();
    }
    
    /**
     * Sets background image showing game state.
     */
    public void setBackgroundImage(Image image) {
        this.backgroundImage = image;
        repaint();
    }
    
    /**
     * Sets title text displayed on screen.
     */
    public void setTitleText(String title) {
        this.titleText = title;
        repaint();
    }
    
    /**
     * Sets subtitle text. Supports newlines for multi-line.
     */
    public void setSubtitleText(String subtitle) {
        this.subtitleText = subtitle;
        repaint();
    }
    
    /**
     * Sets listener for Start Over button.
     */
    public void setStartOverListener(ActionListener listener) {
        this.startOverListener = listener;
    }
    
    /**
     * Sets listener for Return to Menu button.
     */
    public void setReturnToMenuListener(ActionListener listener) {
        this.returnToMenuListener = listener;
    }
    
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1200, 800);
    }
}
