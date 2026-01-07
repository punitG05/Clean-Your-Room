package game.ui;

import javax.swing.*;
import java.awt.*;

/**
 * A button styled for pixel art games.
 * The button scales its icon to fit the given space, while maintaining aspect ratio.
 * 
 * @author ethan
 */
public class PixelArtButton extends JButton {
    
    /**
     * Creates a new pixel art button with the given icon.
     * 
     * The button starts transparent with no borders or focus indicators.
     * Parent panels control the sizing so buttons can scale with the window.
     * 
     * @param iconPath where to find the button's image
     */
    public PixelArtButton(String iconPath) {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        
        // Load icon
        ImageIcon icon = ImageManager.getImage(iconPath);
        if (icon != null) {
            setIcon(icon);
        }
        
        // Don't set fixed size here - let parent panel control sizing
        // This allows buttons to scale up and fit within their allocated squares
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        // Transparent background - don't draw anything
        // Only draw the icon
        
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw icon if present - scale to fit within button bounds with padding
        if (getIcon() != null) {
            int iconWidth = getIcon().getIconWidth();
            int iconHeight = getIcon().getIconHeight();
            
            // Calculate padding to leave space around the icon
            int padding = 6;
            int availableWidth = Math.max(1, width - (padding * 2));
            int availableHeight = Math.max(1, height - (padding * 2));
            
            // Calculate scale to fit icon within available space while maintaining aspect ratio
            // Allow scaling up as well as down
            double scaleX = (double) availableWidth / iconWidth;
            double scaleY = (double) availableHeight / iconHeight;
            double scale = Math.min(scaleX, scaleY); // Use minimum to maintain aspect ratio
            
            int scaledWidth = (int) (iconWidth * scale);
            int scaledHeight = (int) (iconHeight * scale);
            
            // Center the icon
            int iconX = (width - scaledWidth) / 2;
            int iconY = (height - scaledHeight) / 2;
            
            // Draw scaled icon with nearest neighbor for pixel art
            Image img = ((ImageIcon) getIcon()).getImage();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.drawImage(img, iconX, iconY, scaledWidth, scaledHeight, null);
        }
        
        g2d.dispose();
    }
}

