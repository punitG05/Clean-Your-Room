package game.tutorial;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A cozy pixel art button for menus and title screen.
 * 
 * Standard Swing buttons look way too modern for our retro game.
 * This custom button has a warm beige fill, chunky borders, and
 * a shadow that gives it depth. It brightens on hover and shifts
 * slightly when clicked for satisfying feedback.
 * 
 * Anti aliasing is disabled to keep those pixels crispy.
 * 
 * @author ethan
 * @author isabel
 */
public class StartScreenButton extends JButton {
    
    // Button colors for that cozy pixel art vibe
    private static final Color BUTTON_BG = new Color(232, 198, 150);
    private static final Color BUTTON_BG_HOVER = new Color(245, 215, 170);
    private static final Color BUTTON_BG_PRESSED = new Color(210, 175, 130);
    private static final Color BUTTON_BORDER = new Color(139, 90, 43);
    private static final Color BUTTON_BORDER_DARK = new Color(92, 64, 51);
    private static final Color TEXT_COLOR = new Color(92, 64, 51);
    
    private boolean isHovered = false;
    private boolean isPressed = false;
    
    /**
     * Creates a button with the given label text.
     *
     * @param text what the button says
     */
    public StartScreenButton(String text) {
        super(text);
        
        // Disable default button painting so we can do it ourselves
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        
        setForeground(TEXT_COLOR);
        setFont(new Font("Monospaced", Font.BOLD, 18));
        
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Track mouse for hover and press effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                repaint();
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        
        // No anti-aliasing for that crispy pixel look
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        
        int width = getWidth();
        int height = getHeight();
        int borderWidth = 3;
        int shadowOffset = 2;
        
        // Pick color based on button state
        Color bgColor;
        if (isPressed) {
            bgColor = BUTTON_BG_PRESSED;
        } else if (isHovered) {
            bgColor = BUTTON_BG_HOVER;
        } else {
            bgColor = BUTTON_BG;
        }
        
        // Shadow offset to bottom right
        g2d.setColor(BUTTON_BORDER_DARK);
        g2d.fillRect(shadowOffset, shadowOffset, width - shadowOffset, height - shadowOffset);
        
        // Main border
        g2d.setColor(BUTTON_BORDER);
        g2d.fillRect(0, 0, width - shadowOffset, height - shadowOffset);
        
        // Inner fill
        g2d.setColor(bgColor);
        g2d.fillRect(borderWidth, borderWidth, 
                     width - shadowOffset - (borderWidth * 2), 
                     height - shadowOffset - (borderWidth * 2));
        
        // Highlight at top edge
        g2d.setColor(new Color(255, 235, 200));
        g2d.fillRect(borderWidth, borderWidth, 
                     width - shadowOffset - (borderWidth * 2), 2);
        
        // Draw the label text centered
        g2d.setColor(TEXT_COLOR);
        g2d.setFont(getFont());
        FontMetrics fm = g2d.getFontMetrics();
        String text = getText();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();
        
        int textX = (width - shadowOffset - textWidth) / 2;
        int textY = (height - shadowOffset + textHeight) / 2 - 2;
        
        // Shift text down and right when pressed for click feel
        if (isPressed) {
            textX += 1;
            textY += 1;
        }
        
        g2d.drawString(text, textX, textY);
        
        g2d.dispose();
    }
    
    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int textWidth = fm.stringWidth(getText());
        int textHeight = fm.getHeight();
        
        int paddingX = 60;
        int paddingY = 20;
        
        return new Dimension(textWidth + paddingX, textHeight + paddingY);
    }
    
    @Override
    public Dimension getMinimumSize() {
        return new Dimension(150, 40);
    }
}
