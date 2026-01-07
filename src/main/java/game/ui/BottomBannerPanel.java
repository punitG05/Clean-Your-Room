package game.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Shows interaction prompts at the bottom of the game screen.
 * 
 * When the player walks near something they can interact with,
 * this banner displays helpful prompts about available actions.
 * It also shows a counter of remaining items to clean.
 * 
 * The prompt image is centered and sized to 60% of the panel width,
 * with text that wraps to fit. Like the top banner, emojis get
 * filtered out and everything scales with window size.
 * 
 * @author ethan
 */
public class BottomBannerPanel extends JPanel {
    private static final Color TEXT_DARK = new Color(60, 40, 30);
    private static final Color LIGHT_BROWN = new Color(251, 208, 168); // #FBD0A8 for counter
    private static final int PADDING_LEFT = 17; // Minimal left padding
    private static final int PADDING_RIGHT = 0; // No right padding - text extends to edge
    private static final int DEFAULT_WIDTH = 650;
    private static final int DEFAULT_HEIGHT = 100;
    
    private JLabel bannerText;
    private JLabel counterLabel; // Counter for remaining items to clean
    private ImageIcon backgroundImage;
    private String plainText; // Store plain text (emoji-removed) separately
    
    public BottomBannerPanel() {
        setLayout(null);
        setOpaque(true);
        setBackground(new Color(0, 0, 0, 0));
        
        backgroundImage = ImageManager.getImage("images/game_frame_and_inventory/prompt.png");
        
        bannerText = new JLabel("<html><div style='text-align:left;'></div></html>");
        bannerText.setForeground(TEXT_DARK);
        bannerText.setHorizontalAlignment(SwingConstants.LEFT);
        bannerText.setVerticalAlignment(SwingConstants.CENTER);
        bannerText.setOpaque(false);
        
        // Counter label for remaining items to clean (top left)
        counterLabel = new JLabel("");
        counterLabel.setForeground(LIGHT_BROWN);
        counterLabel.setHorizontalAlignment(SwingConstants.LEFT);
        counterLabel.setVerticalAlignment(SwingConstants.TOP);
        counterLabel.setOpaque(false);
        counterLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        
        add(bannerText);
        add(counterLabel);
        setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        setMinimumSize(new Dimension(100, 60));
        updateFontSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        
        // Add component listener to handle resizing and update text wrapping
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                // Recalculate layout when resized
                doLayout();
                // Update text if we have any
                if (plainText != null && !plainText.isEmpty()) {
                    int containerWidth = getWidth();
                    if (containerWidth > 0) {
                        Dimension imageSize = calculateImageDimensions(containerWidth, getHeight());
                        updateTextWrapping(plainText, imageSize.width);
                    }
                }
            }
        });
    }
    
    /**
     * Works out the prompt image dimensions for the current container size.
     * 
     * The prompt takes up 60% of the container width and scales its
     * height to match. If that would be too tall, we shrink both
     * dimensions proportionally.
     */
    private Dimension calculateImageDimensions(int containerWidth, int containerHeight) {
        // Make banner 60% of container width (slightly bigger than before)
        int imageWidth = (int)(containerWidth * 0.6);
        int imageHeight = UIAspectRatios.calculateTopBannerHeight(imageWidth);
        
        // Ensure the image fits within the container height with some padding
        // Reduced top padding (10px top, 20px bottom = 30px total)
        int maxHeight = containerHeight - 30;
        if (imageHeight > maxHeight && maxHeight > 0) {
            // Scale down to fit, maintaining aspect ratio
            double scale = (double) maxHeight / imageHeight;
            imageHeight = maxHeight;
            imageWidth = (int) (imageWidth * scale);
        }
        
        return new Dimension(imageWidth, imageHeight);
    }
    
    @Override
    public void doLayout() {
        super.doLayout();
        
        if (bannerText == null) return;
        
        int containerWidth = getWidth();
        int containerHeight = getHeight();
        Dimension imageSize = calculateImageDimensions(containerWidth, containerHeight);
        
        // Center the banner horizontally
        int imageX = (containerWidth - imageSize.width) / 2;
        // Center vertically, but ensure it doesn't go below container bounds
        int imageY = Math.max(0, (containerHeight - imageSize.height) / 2);
        // Ensure image doesn't exceed container bounds
        if (imageY + imageSize.height > containerHeight) {
            imageY = containerHeight - imageSize.height;
        }
        
        updateFontSize(imageSize.width, imageSize.height);
        
        // Component should be wider than image to allow text to extend to edge
        // Make text component extend beyond image width to reach the right edge
        int textWidth = (int)(containerWidth * 0.9); // Use 90% of container width
        int textHeight = imageSize.height;
        // Position text component to align with left edge of image
        bannerText.setBounds(imageX, imageY, textWidth, textHeight);
        
        // Position counter label at top left of container
        if (counterLabel != null) {
            int counterHeight = 20;
            int counterY = 5; // 5px from top
            int counterX = 10; // 10px from left edge
            int counterWidth = 200; // Enough width for counter text
            counterLabel.setBounds(counterX, counterY, counterWidth, counterHeight);
        }
        
        // Use stored plain text if available, otherwise get from label
        String currentText = plainText;
        if (currentText == null || currentText.isEmpty()) {
            currentText = getText();
        }
        if (currentText != null && !currentText.isEmpty()) {
            // Ensure emojis are removed
            currentText = removeEmoji(currentText);
            // Pass the wider text width for text wrapping - padding will be applied in HTML
            updateTextWrapping(currentText, textWidth);
        }
    }
    
    /**
     * Updates text wrapping based on available width.
     */
    private void updateTextWrapping(String text, int availableWidth) {
        if (bannerText == null) return;
        
        // Remove HTML tags and ensure emojis are removed
        String processedText = text.replaceAll("<[^>]*>", "").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">");
        processedText = removeEmoji(processedText);
        // Use more of the available width - extend beyond image width to reach edge
        // The image is 60% of container, but text can use more space
        int textAreaWidth = Math.max(100, (int)(availableWidth * 1.1)); // Use 110% of available width to extend further
        int wrappingWidth = textAreaWidth - PADDING_LEFT - PADDING_RIGHT; // Account for padding when wrapping
        
        Font currentFont = bannerText.getFont();
        if (currentFont == null) {
            currentFont = new Font("Monospaced", Font.BOLD, 10);
        }
        FontMetrics fm = getFontMetrics(currentFont);
        
        String[] parts = processedText.split("(?<=\\s)|(?=\\s)");
        StringBuilder wrappedText = new StringBuilder();
        StringBuilder currentLine = new StringBuilder();
        
        for (String part : parts) {
            if (part.trim().isEmpty()) {
                if (currentLine.length() > 0) {
                    currentLine.append(part);
                }
                continue;
            }
            
            String word = part.trim();
            String testLine = currentLine.length() > 0 ? currentLine.toString() + " " + word : word;
            int testWidth = fm.stringWidth(testLine);
            
            if (testWidth > wrappingWidth - 2 && currentLine.length() > 0) {
                if (wrappedText.length() > 0) {
                    wrappedText.append("<br>");
                }
                wrappedText.append(currentLine.toString());
                currentLine = new StringBuilder(word);
            } else {
                if (currentLine.length() > 0) {
                    currentLine.append(" ");
                }
                currentLine.append(word);
            }
        }
        
        if (currentLine.length() > 0) {
            if (wrappedText.length() > 0) {
                wrappedText.append("<br>");
            }
            wrappedText.append(currentLine.toString());
        }
        
        String escapedText = wrappedText.toString()
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("&lt;br&gt;", "<br>");
        
        // Use full width and extend significantly to allow text to reach the right edge
        // Apply padding within the HTML div - minimal left padding, no right padding
        int htmlWidth = textAreaWidth; // Extend significantly beyond to reach edge
        String htmlText = String.format(
            "<html><body style='margin:0; padding:0; width:%dpx;'><div style='text-align:left; width:%dpx; padding-left:%dpx; padding-right:%dpx; display:block; word-wrap:break-word; overflow-wrap:break-word; box-sizing:border-box;'>%s</div></body></html>",
            htmlWidth, htmlWidth, PADDING_LEFT, PADDING_RIGHT, escapedText
        );
        bannerText.setText(htmlText);
    }
    
    private void updateFontSize(int width, int height) {
        if (bannerText == null) return;
        
        double baseWidth = 550.0;
        double baseHeight = 60.0;
        double baseFontSize = 14.0; // Increased from 10.0 to 14.0 for better readability
        
        double widthScale = width / baseWidth;
        double heightScale = height / baseHeight;
        double scale = Math.sqrt(widthScale * heightScale);
        
        int fontSize = Math.max(10, (int)(baseFontSize * scale)); // Increased minimum from 8 to 10
        bannerText.setFont(new Font("Monospaced", Font.BOLD, fontSize));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        int containerWidth = getWidth();
        int containerHeight = getHeight();
        
        if (backgroundImage == null) {
            g2d.dispose();
            return;
        }
        
        if (containerWidth <= 0 || containerHeight <= 0) {
            Dimension preferred = getPreferredSize();
            if (preferred != null) {
                containerWidth = preferred.width;
                containerHeight = preferred.height;
            }
        }
        
        if (containerWidth > 0 && containerHeight > 0) {
            Dimension imageSize = calculateImageDimensions(containerWidth, containerHeight);
            // Center horizontally and vertically, but ensure it stays within bounds
            int x = (containerWidth - imageSize.width) / 2;
            int y = (containerHeight - imageSize.height) / 2;
            // Ensure image doesn't go below container bounds
            if (y + imageSize.height > containerHeight) {
                y = containerHeight - imageSize.height;
            }
            // Ensure image doesn't go above container bounds
            if (y < 0) {
                y = 0;
            }
            
            ImageIcon scaledBg = ImageManager.getScaledImage(
                "images/game_frame_and_inventory/prompt.png", imageSize.width, imageSize.height
            );
            
            Image img = (scaledBg != null) ? scaledBg.getImage() : backgroundImage.getImage();
            if (img != null) {
                g2d.drawImage(img, x, y, imageSize.width, imageSize.height, this);
            }
        }
        
        g2d.dispose();
    }
    
    private String removeEmoji(String text) {
        if (text == null) return null;
        return text.replaceAll("[\uD83C-\uDBFF][\uDC00-\uDFFF]", "")
                   .replaceAll("[\u2600-\u27BF]", "")
                   .replaceAll("[\uFE00-\uFE0F]", "")
                   .replaceAll("[\u200D\u200C]", "")
                   .trim();
    }
    
    public void setText(String text) {
        if (bannerText == null) return;
        
        // Store plain text with emojis removed
        plainText = text != null ? removeEmoji(text) : "";
        
        // Get the actual component width - this will be accurate after layout
        int availableWidth = bannerText.getWidth();
        
        // If component not laid out yet, use container width
        if (availableWidth <= 0) {
            int containerWidth = getWidth();
            if (containerWidth > 0) {
                Dimension imageSize = calculateImageDimensions(containerWidth, getHeight());
                availableWidth = imageSize.width;
            }
        }
        
        // Final fallback
        if (availableWidth <= 0) {
            availableWidth = DEFAULT_WIDTH;
        }
        
        // Ensure minimum width
        availableWidth = Math.max(100, availableWidth);
        
        // Calculate prompt width (60% of container)
        int promptWidth = (int)(availableWidth * 0.6);
        
        // Update text wrapping with prompt width
        if (plainText != null && !plainText.isEmpty()) {
            updateTextWrapping(plainText, promptWidth);
        } else {
            bannerText.setText("");
        }
    }
    
    public String getText() {
        if (bannerText == null) return "";
        
        String text = bannerText.getText();
        if (text != null && text.startsWith("<html>")) {
            text = text.replaceAll("<[^>]*>", "").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">");
        }
        return text != null ? text : "";
    }
    
    /**
     * Updates the counter showing remaining items to clean.
     * @param remainingCount Number of items remaining to clean
     */
    public void setRemainingCount(int remainingCount) {
        if (counterLabel == null) return;
        counterLabel.setText("Items left: " + remainingCount);
    }
    
    @Override
    public Dimension getPreferredSize() {
        // Get container size if available
        Container parent = getParent();
        int containerWidth = DEFAULT_WIDTH;
        
        if (parent != null && parent.getWidth() > 0) {
            containerWidth = parent.getWidth();
        } else {
            Dimension size = super.getPreferredSize();
            if (size != null && size.width > 0) {
                containerWidth = size.width;
            }
        }
        
        // Calculate prompt size (60% of container width)
        int promptWidth = (int)(containerWidth * 0.6);
        int promptHeight = UIAspectRatios.calculateTopBannerHeight(promptWidth);
        
        // Add padding to ensure nothing gets cut off (50px total: 20px top + 30px bottom)
        int containerHeight = promptHeight + 50;
        
        // Return size that allows the prompt to be centered with padding
        return new Dimension(containerWidth, containerHeight);
    }
}

