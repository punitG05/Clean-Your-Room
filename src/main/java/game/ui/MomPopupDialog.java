package game.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;

/**
 * Custom popup dialog for Mom's inspection messages.
 * Uses the "Frame with angry mom" image as background with text displayed within the frame.
 */
public class MomPopupDialog extends JDialog {
    private static final String FRAME_IMAGE_PATH = "images/mom_pop_up/Frame with angry mom.png";
    private static final Color TEXT_COLOR = new Color(60, 40, 30);
    private static final int DEFAULT_WIDTH = 450; // Smaller frame
    private static final int DEFAULT_HEIGHT = 225; // Smaller frame
    private static final int TEXT_PADDING_LEFT = 220; // Move text more to the right (after mom character)
    private static final int TEXT_PADDING_RIGHT = 30;
    private static final int TEXT_PADDING_TOP = 35; // More padding on top
    private static final int TEXT_PADDING_BOTTOM = 50; // More padding on bottom (room for button)
    
    private ImageIcon frameImage;
    private JLabel textLabel;
    
    public MomPopupDialog(Frame parent, String dialogue) {
        super(parent, "Mom's Inspection", true); // Modal dialog
        
        setUndecorated(true); // Remove default window decorations
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        // Load the frame image
        frameImage = ImageManager.getImage(FRAME_IMAGE_PATH);
        
        // Create main panel with custom painting
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                
                int width = getWidth();
                int height = getHeight();
                
                if (frameImage != null) {
                    Image img = frameImage.getImage();
                    if (img != null) {
                        // Draw the frame image to fill the dialog
                        g2d.drawImage(img, 0, 0, width, height, this);
                    }
                } else {
                    // Fallback: draw a brown background if image not found
                    g2d.setColor(new Color(139, 90, 43)); // Brown color
                    g2d.fillRect(0, 0, width, height);
                }
                
                g2d.dispose();
            }
        };
        
        mainPanel.setLayout(null);
        mainPanel.setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        
        // Create text label for dialogue
        textLabel = new JLabel();
        textLabel.setForeground(TEXT_COLOR);
        textLabel.setFont(new Font("Monospaced", Font.BOLD, 12)); // Slightly smaller font for smaller frame
        textLabel.setVerticalAlignment(SwingConstants.TOP);
        textLabel.setHorizontalAlignment(SwingConstants.LEFT);
        textLabel.setOpaque(false);
        
        // Format and wrap the text
        formatText(dialogue);
        
        // Position text on the right side of the frame (after mom character on left)
        // Mom character takes up approximately the left third, text goes in right two-thirds
        int textX = TEXT_PADDING_LEFT;
        int textY = TEXT_PADDING_TOP;
        int textWidth = DEFAULT_WIDTH - TEXT_PADDING_LEFT - TEXT_PADDING_RIGHT;
        // Ensure text fits within frame with proper padding, leaving room for button at bottom
        int textHeight = DEFAULT_HEIGHT - TEXT_PADDING_TOP - TEXT_PADDING_BOTTOM;
        textLabel.setBounds(textX, textY, textWidth, textHeight);
        
        mainPanel.add(textLabel);
        
        // Add close button (optional - can also close with ESC or click outside)
        JButton closeButton = new JButton("OK");
        closeButton.setFont(new Font("Monospaced", Font.BOLD, 12));
        closeButton.setForeground(TEXT_COLOR);
        closeButton.setBackground(new Color(200, 180, 150));
        closeButton.setBorder(BorderFactory.createRaisedBevelBorder());
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        // Position button at bottom right
        int buttonWidth = 70;
        int buttonHeight = 25;
        int buttonX = DEFAULT_WIDTH - buttonWidth - TEXT_PADDING_RIGHT;
        int buttonY = DEFAULT_HEIGHT - buttonHeight - TEXT_PADDING_BOTTOM;
        closeButton.setBounds(buttonX, buttonY, buttonWidth, buttonHeight);
        mainPanel.add(closeButton);
        
        setContentPane(mainPanel);
        pack();
        
        // Center within the parent game frame
        centerInParent(parent);
        
        // Make ESC key close the dialog
        KeyStroke escapeKeyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escapeKeyStroke, "ESCAPE");
        getRootPane().getActionMap().put("ESCAPE", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    /**
     * Centers the dialog within its parent frame, positioned more to the left.
     */
    private void centerInParent(Frame parent) {
        if (parent != null && parent.isVisible()) {
            // Get actual dialog size after packing
            int dialogWidth = getWidth();
            int dialogHeight = getHeight();
            
            // Get parent frame bounds
            Rectangle parentBounds = parent.getBounds();
            int parentX = parentBounds.x;
            int parentY = parentBounds.y;
            int parentWidth = parentBounds.width;
            int parentHeight = parentBounds.height;
            
            // Calculate position: 30% from left edge (instead of centered at 50%)
            // This positions it more to the left side of the game frame
            int dialogX = parentX + (int)(parentWidth * 0.30) - (dialogWidth / 2);
            int dialogY = parentY + (parentHeight - dialogHeight) / 2;
            
            // Ensure dialog stays within screen bounds
            GraphicsConfiguration gc = parent.getGraphicsConfiguration();
            if (gc != null) {
                Rectangle screenBounds = gc.getBounds();
                if (dialogX < screenBounds.x) dialogX = screenBounds.x;
                if (dialogY < screenBounds.y) dialogY = screenBounds.y;
                if (dialogX + dialogWidth > screenBounds.x + screenBounds.width) {
                    dialogX = screenBounds.x + screenBounds.width - dialogWidth;
                }
                if (dialogY + dialogHeight > screenBounds.y + screenBounds.height) {
                    dialogY = screenBounds.y + screenBounds.height - dialogHeight;
                }
            }
            
            setLocation(dialogX, dialogY);
        } else {
            // Fallback: center on screen
            setLocationRelativeTo(parent);
        }
    }
    
    /**
     * Formats the dialogue text with HTML wrapping for proper display.
     */
    private void formatText(String text) {
        if (text == null || text.isEmpty()) {
            textLabel.setText("");
            return;
        }
        
        // Clean up the text (remove any existing HTML tags)
        String cleanText = text.replaceAll("<[^>]*>", "")
                               .replace("&amp;", "&")
                               .replace("&lt;", "<")
                               .replace("&gt;", ">");
        
        // Split into lines and wrap
        String[] lines = cleanText.split("\n");
        StringBuilder htmlText = new StringBuilder("<html><body style='margin:0; padding:0;'>");
        
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                htmlText.append("<br>");
            }
            // Escape HTML special characters
            String escapedLine = lines[i]
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
            htmlText.append(escapedLine);
        }
        
        htmlText.append("</body></html>");
        textLabel.setText(htmlText.toString());
    }
    
    /**
     * Shows the dialog and waits for user to close it.
     */
    public static void showDialog(Frame parent, String dialogue) {
        MomPopupDialog dialog = new MomPopupDialog(parent, dialogue);
        // Re-center after making visible to ensure accurate positioning
        SwingUtilities.invokeLater(() -> {
            dialog.centerInParent(parent);
        });
        dialog.setVisible(true);
    }
}

