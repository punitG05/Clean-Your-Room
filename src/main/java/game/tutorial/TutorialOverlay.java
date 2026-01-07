package game.tutorial;

import game.ui.ImageManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;

/**
 * Shows tutorial steps with highlighted UI elements.
 * 
 * This overlay draws the game UI layout and highlights whichever
 * element the current step is explaining. Text appears in the
 * dialogue box with a typewriter effect for that classic game feel.
 * 
 * Players can click anywhere to skip the typing animation, then
 * click the NEXT button to advance. The final step shows a
 * GOT IT button that launches the game.
 * 
 * @author ethan
 * @author isabel
 */
public class TutorialOverlay extends JPanel {
    
    /**
     * Types of UI elements that can be highlighted during tutorial.
     */
    public enum HighlightType {
        NONE,
        DIALOGUE_BOX,
        STAIRS,
        DOOR,
        STAIRS_AND_DOOR,
        HEARTS,
        BROOM,
        BONE,
        KEY,
        INVENTORY,
        INVENTORY_HIGHLIGHTED
    }
    
    // Colors
    private static final Color OVERLAY_COLOR = new Color(0, 0, 0, 140);
    private static final Color TEXT_COLOR = new Color(60, 40, 30);
    private static final Color NEXT_BUTTON_COLOR = new Color(240, 230, 210);
    private static final Color NEXT_BUTTON_HOVER = new Color(255, 250, 230);  // Brighter on hover
    private static final Color NEXT_BUTTON_GLOW = new Color(255, 220, 150);   // Glow color
    
    // Typewriter animation state
    private String fullText = "";
    private String displayedText = "";
    private int charIndex = 0;
    private Timer typewriterTimer;
    private boolean typewriterComplete = false;
    
    // Button state
    private boolean showNextButton = false;
    private boolean nextButtonHovered = false;
    private boolean showFinalButton = false;
    private String finalButtonText = "GOT IT, LET'S START!";
    
    // Current highlight
    private HighlightType highlightType = HighlightType.NONE;
    
    // Callback
    private ActionListener nextListener;
    
    // Background
    private Image backgroundImage;
    
    // Layout bounds for positioning everything
    private Rectangle dialogueBoxBounds;
    private Rectangle gameFrameBounds;
    private Rectangle rightPanelBounds;
    private Rectangle stairsBounds;
    private Rectangle doorBounds;
    private Rectangle heartsBounds;
    private Rectangle broomBounds;
    private Rectangle boneBounds;
    private Rectangle keyBounds;
    private Rectangle inventoryBounds;
    private Rectangle nextButtonBounds;
    private Rectangle actualRoomBounds;
    
    /**
     * Creates the tutorial overlay with typewriter effect and click handlers.
     */
    public TutorialOverlay() {
        setOpaque(false);
        setLayout(null);
        
        // 35ms per character gives a nice readable pace
        typewriterTimer = new Timer(35, e -> {
            if (charIndex < fullText.length()) {
                charIndex++;
                displayedText = fullText.substring(0, charIndex);
                repaint();
            } else {
                typewriterTimer.stop();
                typewriterComplete = true;
                showNextButton = true;
                repaint();
            }
        });
        
        // Track mouse for hover effects on the NEXT button
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                boolean wasHovered = nextButtonHovered;
                nextButtonHovered = showNextButton && nextButtonBounds != null && 
                                   nextButtonBounds.contains(e.getX(), e.getY());
                if (wasHovered != nextButtonHovered) {
                    setCursor(nextButtonHovered ? new Cursor(Cursor.HAND_CURSOR) : new Cursor(Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }
        });
        
        // Click anywhere to skip typewriter, or click NEXT to advance
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
            
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (!typewriterComplete && typewriterTimer.isRunning()) {
                    skipTypewriter();
                }
            }
        });
    }
    
    /**
     * Skips the typewriter animation and shows full text immediately.
     */
    private void skipTypewriter() {
        if (typewriterTimer.isRunning()) {
            typewriterTimer.stop();
        }
        displayedText = fullText;
        charIndex = fullText.length();
        typewriterComplete = true;
        showNextButton = true;
        repaint();
    }
    
    /**
     * Sets the current tutorial step with text and highlight type.
     * Resets typewriter animation and starts displaying the new text.
     *
     * @param text the tutorial message to show
     * @param highlight which UI element to highlight
     */
    public void setStep(String text, HighlightType highlight) {
        this.fullText = text;
        this.displayedText = "";
        this.charIndex = 0;
        this.showNextButton = false;
        this.showFinalButton = false;
        this.typewriterComplete = false;
        this.nextButtonHovered = false;
        this.highlightType = highlight;
        
        if (typewriterTimer.isRunning()) typewriterTimer.stop();
        typewriterTimer.start();
        
        repaint();
    }
    
    /**
     * Sets this as the final tutorial step with a custom start button.
     * Shows GOT IT, LETS START or whatever text you pass in.
     *
     * @param text the final message
     * @param buttonText what the start button should say
     */
    public void setFinalStep(String text, String buttonText) {
        this.fullText = text;
        this.displayedText = "";
        this.charIndex = 0;
        this.showNextButton = false;
        this.showFinalButton = true;
        this.typewriterComplete = false;
        this.nextButtonHovered = false;
        this.finalButtonText = buttonText;
        this.highlightType = HighlightType.NONE;
        
        if (typewriterTimer.isRunning()) typewriterTimer.stop();
        typewriterTimer.start();
        
        repaint();
    }
    
    /**
     * Sets the callback fired when player clicks NEXT.
     *
     * @param listener action to perform on click
     */
    public void setNextListener(ActionListener listener) {
        this.nextListener = listener;
    }
    
    /**
     * Sets the background image shown behind the overlay.
     *
     * @param bg the bedroom background image
     */
    public void setBackgroundImage(Image bg) {
        this.backgroundImage = bg;
        repaint();
    }
    
    /**
     * Calculates all the layout bounds based on current panel size.
     * Keeps proportions consistent with the actual game UI.
     *
     * @param width panel width
     * @param height panel height
     */
    private void calculateBounds(int width, int height) {
        int padding = 20;
        int rightPanelWidth = (int)(width * 0.22);
        int gameAreaWidth = width - rightPanelWidth - padding * 3;
        
        // Dialogue box sits at top of game area
        int dialogueHeight = (int)(height * 0.09);
        dialogueBoxBounds = new Rectangle(padding, padding, gameAreaWidth, dialogueHeight);
        
        // Game frame fills rest of left side
        int gameFrameY = padding + dialogueHeight + 10;
        int gameFrameHeight = height - gameFrameY - padding;
        gameFrameBounds = new Rectangle(padding, gameFrameY, gameAreaWidth, gameFrameHeight);
        
        calculateActualRoomBounds();
        
        // Right panel for character, tools, inventory
        int rightPanelX = padding + gameAreaWidth + padding;
        rightPanelBounds = new Rectangle(rightPanelX, padding, rightPanelWidth, height - padding * 2);
        
        // Scale everything based on panel width
        int panelInnerWidth = rightPanelWidth - 70;
        double scaleFactor = panelInnerWidth / 130.0;
        int characterY = padding + 35;
        
        // Hearts sit next to character sprite
        heartsBounds = new Rectangle(
            rightPanelX + (int)(95 * scaleFactor),
            characterY + (int)(10 * scaleFactor),
            (int)(80 * scaleFactor),
            (int)(40 * scaleFactor)
        );
        
        // Tool slots below character
        int toolSlotY = characterY + (int)(70 * scaleFactor);
        int itemSize = (int)(28 * scaleFactor);
        int itemSpacing = (int)(36 * scaleFactor);
        int itemStartX = rightPanelX + 35;
        
        keyBounds = new Rectangle(itemStartX, toolSlotY, itemSize, itemSize);
        boneBounds = new Rectangle(itemStartX + itemSpacing, toolSlotY, itemSize, itemSize);
        broomBounds = new Rectangle(itemStartX + itemSpacing * 2, toolSlotY, itemSize, itemSize);
        
        // Inventory grid below tools
        inventoryBounds = new Rectangle(
            rightPanelX + 35,
            toolSlotY + itemSize + (int)(15 * scaleFactor),
            rightPanelWidth - 70,
            (int)(rightPanelBounds.height * 0.40)
        );
    }
    
    /**
     * Calculates the actual room bounds keeping image aspect ratio intact.
     * Also figures out where the stairs and door are for highlighting.
     */
    private void calculateActualRoomBounds() {
        if (gameFrameBounds == null || backgroundImage == null) {
            actualRoomBounds = gameFrameBounds;
            return;
        }
        
        int imgWidth = backgroundImage.getWidth(null);
        int imgHeight = backgroundImage.getHeight(null);
        if (imgWidth <= 0 || imgHeight <= 0) {
            imgWidth = 480;
            imgHeight = 320;
        }
        
        float imgAspect = (float) imgWidth / imgHeight;
        float frameAspect = (float) gameFrameBounds.width / gameFrameBounds.height;
        
        int roomWidth, roomHeight, roomX, roomY;
        
        if (frameAspect > imgAspect) {
            roomHeight = gameFrameBounds.height;
            roomWidth = (int)(roomHeight * imgAspect);
            roomX = gameFrameBounds.x + (gameFrameBounds.width - roomWidth) / 2;
            roomY = gameFrameBounds.y;
        } else {
            roomWidth = gameFrameBounds.width;
            roomHeight = (int)(roomWidth / imgAspect);
            roomX = gameFrameBounds.x;
            roomY = gameFrameBounds.y + (gameFrameBounds.height - roomHeight) / 2;
        }
        
        actualRoomBounds = new Rectangle(roomX, roomY, roomWidth, roomHeight);
        
        // Stairs on the left side of room
        stairsBounds = new Rectangle(
            actualRoomBounds.x + (int)(actualRoomBounds.width * 0.08),
            actualRoomBounds.y + (int)(actualRoomBounds.height * 0.63),
            (int)(actualRoomBounds.width * 0.15),
            (int)(actualRoomBounds.height * 0.15)
        );
        
        // Door on the right side
        doorBounds = new Rectangle(
            actualRoomBounds.x + (int)(actualRoomBounds.width * 0.86),
            actualRoomBounds.y + (int)(actualRoomBounds.height * 0.36),
            (int)(actualRoomBounds.width * 0.08),
            (int)(actualRoomBounds.height * 0.12)
        );
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        
        int width = getWidth();
        int height = getHeight();
        
        calculateBounds(width, height);
        
        // Black background fills everything
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, width, height);
        
        // Draw the room with pixel-art scaling
        if (backgroundImage != null && actualRoomBounds != null) {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                                 RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(backgroundImage, 
                         actualRoomBounds.x, actualRoomBounds.y,
                         actualRoomBounds.width, actualRoomBounds.height, null);
        }
        
        // Semi-transparent overlay dims the room
        g2d.setColor(OVERLAY_COLOR);
        if (actualRoomBounds != null) {
            g2d.fillRect(actualRoomBounds.x, actualRoomBounds.y, 
                        actualRoomBounds.width, actualRoomBounds.height);
        }
        
        drawDialogueBox(g2d);
        drawRightPanel(g2d);
        drawHighlights(g2d);
        
        if (showNextButton) {
            if (showFinalButton) {
                drawFinalButton(g2d, width, height);
            } else {
                drawNextButton(g2d, width, height);
            }
        }
        
        g2d.dispose();
    }
    
    /**
     * Draws the dialogue box with the typewriter animated text inside.
     *
     * @param g2d graphics context
     */
    private void drawDialogueBox(Graphics2D g2d) {
        if (dialogueBoxBounds == null) return;
        
        // Try to load the actual text area background
        ImageIcon textAreaBg = ImageManager.getImage("images/game_frame_and_inventory/text_area_cropped.png");
        if (textAreaBg != null) {
            g2d.drawImage(textAreaBg.getImage(), 
                         dialogueBoxBounds.x, dialogueBoxBounds.y,
                         dialogueBoxBounds.width, dialogueBoxBounds.height, null);
        } else {
            // Fallback to plain beige box
            g2d.setColor(new Color(232, 210, 175));
            g2d.fill(new RoundRectangle2D.Float(
                dialogueBoxBounds.x, dialogueBoxBounds.y,
                dialogueBoxBounds.width, dialogueBoxBounds.height, 15, 15));
        }
        
        // Draw the text with word wrapping
        g2d.setColor(TEXT_COLOR);
        int fontSize = Math.max(10, dialogueBoxBounds.height / 5);
        g2d.setFont(new Font("Monospaced", Font.BOLD, fontSize));
        
        FontMetrics fm = g2d.getFontMetrics();
        int textPadding = 30;
        int maxWidth = dialogueBoxBounds.width - textPadding * 2;
        java.util.List<String> lines = wrapText(displayedText, fm, maxWidth);
        
        int lineHeight = fm.getHeight();
        int totalTextHeight = lines.size() * lineHeight;
        int startY = dialogueBoxBounds.y + (dialogueBoxBounds.height - totalTextHeight) / 2 + fm.getAscent();
        
        for (String line : lines) {
            g2d.drawString(line, dialogueBoxBounds.x + textPadding, startY);
            startY += lineHeight;
        }
    }
    
    /**
     * Draws the right panel using the Health_inventory_panel.png image.
     * Calculates highlight bounds for broom, bone, key based on their positions in the image.
     *
     * @param g2d graphics context
     */
    private void drawRightPanel(Graphics2D g2d) {
        if (rightPanelBounds == null) return;
        
        // Draw the complete inventory panel image
        ImageIcon panelImage = ImageManager.getImage("images/game_frame_and_inventory/Health_inventory_panel.png");
        if (panelImage != null) {
            // Get original image dimensions to calculate aspect ratio
            int imgWidth = panelImage.getIconWidth();
            int imgHeight = panelImage.getIconHeight();
            
            // Calculate scaled size to fit in right panel while maintaining aspect ratio
            double scale = Math.min(
                (double) rightPanelBounds.width / imgWidth,
                (double) rightPanelBounds.height / imgHeight
            );
            
            int scaledWidth = (int)(imgWidth * scale);
            int scaledHeight = (int)(imgHeight * scale);
            
            // Center the image in the right panel
            int panelX = rightPanelBounds.x + (rightPanelBounds.width - scaledWidth) / 2;
            int panelY = rightPanelBounds.y + (rightPanelBounds.height - scaledHeight) / 2;
            
            // Draw with pixel-art scaling
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                                 RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(panelImage.getImage(), panelX, panelY, scaledWidth, scaledHeight, null);
            
            // Calculate tool positions based on the image layout
            // The tools are positioned in a row below the character and hearts
            // Looking at the image: broom is LEFT, bone is CENTER, key is RIGHT
            // Tool row is roughly at 23% from top, tools span from about 12% to 88% width
            double toolRowY = 0.23;
            double toolHeight = 0.10;
            double toolWidth = 0.22;
            double toolStartX = 0.12;
            double toolGap = 0.11;
            
            int toolY = panelY + (int)(scaledHeight * toolRowY);
            int toolH = (int)(scaledHeight * toolHeight);
            int toolW = (int)(scaledWidth * toolWidth);
            
            // Broom is on the LEFT
            broomBounds = new Rectangle(
                panelX + (int)(scaledWidth * toolStartX),
                toolY,
                toolW,
                toolH
            );
            
            // Bone is in CENTER  
            boneBounds = new Rectangle(
                panelX + (int)(scaledWidth * (toolStartX + toolWidth + toolGap)),
                toolY,
                toolW,
                toolH
            );
            
            // Key is on the RIGHT
            keyBounds = new Rectangle(
                panelX + (int)(scaledWidth * (toolStartX + 2 * (toolWidth + toolGap))) - 14,
                toolY,
                toolW - 15,
                toolH
            );
            
            // Hearts are at top right, roughly 45-90% width, 3-12% height
            heartsBounds = new Rectangle(
                panelX + (int)(scaledWidth * 0.45) - 23,
                panelY + (int)(scaledHeight * 0.03) + 26,
                (int)(scaledWidth * 0.45) - 8,
                (int)(scaledHeight * 0.09) - 10
            );
            
            // Inventory grid is below tools, roughly 35-85% height
            inventoryBounds = new Rectangle(
                panelX + (int)(scaledWidth * 0.10),
                panelY + (int)(scaledHeight * 0.35),
                (int)(scaledWidth * 0.80),
                (int)(scaledHeight * 0.50)
            );
        }
    }
    
    /**
     * Draws highlight boxes around the UI element for current step.
     *
     * @param g2d graphics context
     */
    private void drawHighlights(Graphics2D g2d) {
        g2d.setStroke(new BasicStroke(3));
        Color glowColor = new Color(255, 255, 180, 150);
        Color borderColor = new Color(255, 255, 200, 220);
        
        switch (highlightType) {
            case STAIRS:
                drawHighlightBox(g2d, stairsBounds, glowColor, borderColor);
                break;
            case DOOR:
                drawHighlightBox(g2d, doorBounds, glowColor, borderColor);
                break;
            case STAIRS_AND_DOOR:
                drawHighlightBox(g2d, stairsBounds, glowColor, borderColor);
                drawHighlightBox(g2d, doorBounds, glowColor, borderColor);
                break;
            case HEARTS:
                drawHighlightBox(g2d, heartsBounds, new Color(255, 150, 150, 100), new Color(255, 200, 200, 200));
                break;
            case BROOM:
                drawHighlightBox(g2d, broomBounds, glowColor, borderColor);
                break;
            case BONE:
                drawHighlightBox(g2d, boneBounds, glowColor, borderColor);
                break;
            case KEY:
                drawHighlightBox(g2d, keyBounds, glowColor, borderColor);
                break;
            default:
                break;
        }
    }
    
    /**
     * Draws a glowing highlight box around an area.
     *
     * @param g2d graphics context
     * @param bounds rectangle to highlight
     * @param fill inner glow color
     * @param border outer border color
     */
    private void drawHighlightBox(Graphics2D g2d, Rectangle bounds, Color fill, Color border) {
        if (bounds == null) return;
        
        Rectangle expanded = new Rectangle(bounds.x - 5, bounds.y - 5, 
                                          bounds.width + 10, bounds.height + 10);
        g2d.setColor(fill);
        g2d.fill(expanded);
        g2d.setColor(border);
        g2d.draw(expanded);
    }
    
    /**
     * Draws the NEXT button below the dialogue box.
     *
     * @param g2d graphics context
     * @param width panel width
     * @param height panel height
     */
    private void drawNextButton(Graphics2D g2d, int width, int height) {
        String text = "NEXT";
        int fontSize = Math.max(15, width / 65);
        g2d.setFont(new Font("Monospaced", Font.BOLD, fontSize));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        
        int btnX = dialogueBoxBounds.x + dialogueBoxBounds.width - textWidth - 15;
        int btnY = dialogueBoxBounds.y + dialogueBoxBounds.height + 22;
        
        nextButtonBounds = new Rectangle(btnX - 12, btnY - 20, textWidth + 24, 30);
        
        // Glow effect on hover
        if (nextButtonHovered) {
            g2d.setColor(new Color(255, 220, 150, 100));
            g2d.fillRoundRect(nextButtonBounds.x, nextButtonBounds.y, 
                             nextButtonBounds.width, nextButtonBounds.height, 8, 8);
            g2d.setColor(NEXT_BUTTON_GLOW);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(nextButtonBounds.x, nextButtonBounds.y, 
                             nextButtonBounds.width, nextButtonBounds.height, 8, 8);
        }
        
        // Shadow then text
        g2d.setColor(new Color(0, 0, 0, 60));
        g2d.drawString(text, btnX + 1, btnY + 1);
        
        g2d.setColor(nextButtonHovered ? NEXT_BUTTON_HOVER : NEXT_BUTTON_COLOR);
        g2d.drawString(text, btnX, btnY);
    }
    
    /**
     * Draws the final GOT IT button that starts the game.
     *
     * @param g2d graphics context
     * @param width panel width
     * @param height panel height
     */
    private void drawFinalButton(Graphics2D g2d, int width, int height) {
        int fontSize = Math.max(13, width / 75);
        g2d.setFont(new Font("Monospaced", Font.BOLD, fontSize));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(finalButtonText);
        
        int btnX = dialogueBoxBounds.x + dialogueBoxBounds.width - textWidth - 15;
        int btnY = dialogueBoxBounds.y + dialogueBoxBounds.height + 22;
        
        nextButtonBounds = new Rectangle(btnX - 12, btnY - 20, textWidth + 24, 30);
        
        if (nextButtonHovered) {
            g2d.setColor(new Color(255, 220, 150, 100));
            g2d.fillRoundRect(nextButtonBounds.x, nextButtonBounds.y, 
                             nextButtonBounds.width, nextButtonBounds.height, 8, 8);
            g2d.setColor(NEXT_BUTTON_GLOW);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(nextButtonBounds.x, nextButtonBounds.y, 
                             nextButtonBounds.width, nextButtonBounds.height, 8, 8);
        }
        
        g2d.setColor(new Color(0, 0, 0, 60));
        g2d.drawString(finalButtonText, btnX + 1, btnY + 1);
        
        g2d.setColor(nextButtonHovered ? NEXT_BUTTON_HOVER : NEXT_BUTTON_COLOR);
        g2d.drawString(finalButtonText, btnX, btnY);
    }
    
    /**
     * Wraps text to fit within the given width.
     *
     * @param text the text to wrap
     * @param fm font metrics for measuring
     * @param maxWidth maximum line width in pixels
     * @return list of wrapped lines
     */
    private java.util.List<String> wrapText(String text, FontMetrics fm, int maxWidth) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();
        
        for (String word : words) {
            String testLine = currentLine.length() > 0 ? currentLine + " " + word : word;
            if (fm.stringWidth(testLine) > maxWidth && currentLine.length() > 0) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder(word);
            } else {
                if (currentLine.length() > 0) currentLine.append(" ");
                currentLine.append(word);
            }
        }
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        return lines;
    }
    
    /**
     * Handles clicks on the NEXT button to advance tutorial.
     *
     * @param mouseX click x position
     * @param mouseY click y position
     */
    public void handleClick(int mouseX, int mouseY) {
        if (showNextButton && nextButtonBounds != null && nextButtonBounds.contains(mouseX, mouseY)) {
            if (nextListener != null) {
                nextListener.actionPerformed(null);
            }
        }
    }
    
    /**
     * Stops all timers when tutorial is done.
     */
    public void cleanup() {
        if (typewriterTimer != null) typewriterTimer.stop();
    }
}
