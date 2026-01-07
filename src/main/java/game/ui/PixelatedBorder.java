package game.ui;

import javax.swing.border.Border;
import java.awt.*;

/**
 * Pixelated border
 * 
 * @author ethan
 */
public class PixelatedBorder implements Border {

    private final int thickness;
    private final Color borderColor;
    private final Color backgroundColor;
    
    /**
     * Creates a pixelated border with an optional background fill.
     * 
     * @param thickness how many pixels wide the border should be
     * @param borderColor what color to draw the border
     * @param backgroundColor fill color for inside, or null for transparent
     */
    public PixelatedBorder(int thickness, Color borderColor, Color backgroundColor) {
        this.thickness = thickness;
        this.borderColor = borderColor;
        this.backgroundColor = backgroundColor;
    }
    
    /**
     * Creates a pixelated border without a background fill.
     * 
     * @param thickness how many pixels wide the border should be
     * @param borderColor what color to draw the border
     */
    public PixelatedBorder(int thickness, Color borderColor) {
        this(thickness, borderColor, null);
    }
    
    /**
     * Draws the border around the component.
     * 
     * We disable anti aliasing to keep those pixels crisp, then draw
     * four rectangles for each side of the border.
     */
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        // Draw background if specified
        if (backgroundColor != null) {
            g2d.setColor(backgroundColor);
            g2d.fillRect(x, y, width, height);
        }
        
        // Draw border
        g2d.setColor(borderColor);
        
        // Top border
        g2d.fillRect(x, y, width, thickness);
        // Bottom border
        g2d.fillRect(x, y + height - thickness, width, thickness);
        // Left border
        g2d.fillRect(x, y, thickness, height);
        // Right border
        g2d.fillRect(x + width - thickness, y, thickness, height);
        
        g2d.dispose();
    }
    
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(thickness, thickness, thickness, thickness);
    }
    
    @Override
    public boolean isBorderOpaque() {
        return backgroundColor != null;
    }
}

