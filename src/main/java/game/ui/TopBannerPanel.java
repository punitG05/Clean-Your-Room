package game.ui;

import javax.swing.*;
import java.awt.*;

/**
 * The main message display at the top of the game screen.
 * 
 * This banner shows dialogue, game events, and feedback to the player.
 * 
 * @author ethan
 */
public class TopBannerPanel extends JPanel {
    private static final Color TEXT_DARK = new Color(60, 40, 30);
    private static final int PADDING_LEFT = 40;
    private static final int PADDING_RIGHT = 5;
    private static final int DEFAULT_WIDTH = 650;
    private static final int DEFAULT_HEIGHT = 100;
    
    private JLabel bannerText;
    private ImageIcon backgroundImage;
    private String plainText; // Store plain text (emoji-removed) separately
    
    public TopBannerPanel() {
        setLayout(null);
        setOpaque(true);
        setBackground(new Color(0, 0, 0, 0));
        
        backgroundImage = ImageManager.getImage("images/game_frame_and_inventory/text_area_cropped.png");
        
        bannerText = new JLabel("<html><div style='text-align:left;'>Welcome to Clean Your Room!</div></html>");
        bannerText.setForeground(TEXT_DARK);
        bannerText.setHorizontalAlignment(SwingConstants.LEFT);
        bannerText.setVerticalAlignment(SwingConstants.CENTER);
        bannerText.setOpaque(false);
        
        add(bannerText);
        setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        setMinimumSize(new Dimension(100, 60));
        updateFontSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }
    
    /**
     * Figures out how big the background image should be.
     * 
     * The image scales to fill the container width while maintaining
     * its aspect ratio. If it would be too tall, we shrink it down.
     */
    private Dimension calculateImageDimensions(int containerWidth, int containerHeight) {
        int imageWidth = containerWidth;
        int imageHeight = UIAspectRatios.calculateTopBannerHeight(containerWidth);
        
        if (imageHeight > containerHeight) {
            imageHeight = containerHeight;
            double ratio = UIAspectRatios.getTopBannerToFrameRatio();
            imageWidth = (int) (containerHeight / ratio);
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
        
        int imageX = (containerWidth - imageSize.width) / 2;
        int imageY = (containerHeight - imageSize.height) / 2;
        
        updateFontSize(imageSize.width, imageSize.height);
        
        // Component should use full image width, positioned with padding
        int textWidth = imageSize.width;
        int textHeight = imageSize.height;
        bannerText.setBounds(imageX, imageY, textWidth, textHeight);
        
        // Use stored plain text if available, otherwise get from label
        String currentText = plainText;
        if (currentText == null || currentText.isEmpty()) {
            currentText = getText();
        }
        if (currentText != null && !currentText.isEmpty()) {
            // Ensure emojis are removed
            currentText = removeEmoji(currentText);
            // Pass full width - padding will be applied in HTML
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
        // Text area width is full component width, but wrapping should account for padding
        int textAreaWidth = Math.max(100, availableWidth);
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
        
        // Use exact pixel width matching the component width
        // Apply padding within the HTML div - more padding on left, less on right
        int htmlWidth = textAreaWidth;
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
        double baseFontSize = 10.0;
        
        double widthScale = width / baseWidth;
        double heightScale = height / baseHeight;
        double scale = Math.sqrt(widthScale * heightScale);
        
        int fontSize = Math.max(8, (int)(baseFontSize * scale));
        bannerText.setFont(new Font("Monospaced", Font.BOLD, fontSize));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        if (backgroundImage == null) return;
        
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        
        int containerWidth = getWidth();
        int containerHeight = getHeight();
        
        if (containerWidth <= 0 || containerHeight <= 0) {
            Dimension preferred = getPreferredSize();
            if (preferred != null) {
                containerWidth = preferred.width;
                containerHeight = preferred.height;
            }
        }
        
        if (containerWidth > 0 && containerHeight > 0) {
            Dimension imageSize = calculateImageDimensions(containerWidth, containerHeight);
            int x = (containerWidth - imageSize.width) / 2;
            int y = (containerHeight - imageSize.height) / 2;
            
            ImageIcon scaledBg = ImageManager.getScaledImage(
                "images/game_frame_and_inventory/text_area_cropped.png", imageSize.width, imageSize.height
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
        plainText = removeEmoji(text);
        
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
        
        // Update text wrapping with exact width
        if (plainText != null && !plainText.isEmpty()) {
            updateTextWrapping(plainText, availableWidth);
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
    
    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        if (size == null) {
            size = new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        }
        return new Dimension(size.width, UIAspectRatios.calculateTopBannerHeight(size.width));
    }
}

