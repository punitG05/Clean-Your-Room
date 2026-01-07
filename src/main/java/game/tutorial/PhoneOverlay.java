package game.tutorial;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Shows an animated phone with text messages from Mom.
 * 
 * This gives the tutorial a personal touch by having Mom text
 * the player about cleaning up. The phone slides up from the
 * bottom with smooth animation and displays messages in iMessage
 * style bubbles.
 * 
 * Players click the send button to show their reply, then click
 * again to dismiss the phone and continue the tutorial.
 * 
 * @author ethan
 */
public class PhoneOverlay extends JPanel {
    
    // Phone dimensions and colors
    private static final int PHONE_WIDTH = 320;
    private static final int PHONE_HEIGHT = 520;
    private static final int PHONE_CORNER_RADIUS = 30;
    private static final Color PHONE_BEZEL = new Color(30, 30, 35);
    private static final Color PHONE_SCREEN = new Color(255, 255, 255);
    private static final Color PHONE_SCREEN_DIM = new Color(220, 220, 220);
    private static final Color MESSAGE_BG = new Color(229, 229, 234);
    private static final Color RESPONSE_BG = new Color(0, 122, 255);
    private static final Color HEADER_BG = new Color(247, 247, 247);
    private static final Color TEXT_COLOR = new Color(0, 0, 0);
    
    // Send button colors
    private static final Color SEND_BUTTON_NORMAL = new Color(60, 60, 180);
    private static final Color SEND_BUTTON_HOVER = new Color(0, 122, 255);
    
    // Animation state
    private float phoneY = 1.0f;
    private boolean animatingIn = false;
    private boolean animatingOut = false;
    private Timer animationTimer;
    
    // Message content
    private String senderName = "Mom";
    private List<String> messages = new ArrayList<>();
    private int visibleMessageCount = 0;
    private String playerResponse = null;
    private boolean showPlayerResponse = false;
    private boolean screenDimmed = false;
    
    // Send button state
    private boolean sendButtonHovered = false;
    private Rectangle sendButtonBounds;
    private int mouseX, mouseY;
    
    // Callback when phone dismisses
    private ActionListener completionListener;
    
    // Background image behind the phone
    private Image backgroundImage;
    
    /**
     * Creates the phone overlay with animation and click handling.
     */
    public PhoneOverlay() {
        setOpaque(false);
        setLayout(null);
        
        // 60fps animation timer for smooth sliding
        animationTimer = new Timer(16, e -> {
            if (animatingIn) {
                phoneY -= 0.06f;
                if (phoneY <= 0) {
                    phoneY = 0;
                    animatingIn = false;
                }
            } else if (animatingOut) {
                phoneY += 0.06f;
                if (phoneY >= 1) {
                    phoneY = 1;
                    animatingOut = false;
                    animationTimer.stop();
                    if (completionListener != null) {
                        completionListener.actionPerformed(null);
                    }
                }
            }
            repaint();
        });
        
        // Track hover on send button
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                boolean wasHovered = sendButtonHovered;
                sendButtonHovered = sendButtonBounds != null && sendButtonBounds.contains(mouseX, mouseY);
                if (wasHovered != sendButtonHovered) {
                    setCursor(sendButtonHovered ? new Cursor(Cursor.HAND_CURSOR) : new Cursor(Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }
        });
        
        // Handle send button clicks
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                if (sendButtonBounds != null && sendButtonBounds.contains(e.getX(), e.getY())) {
                    onSendButtonClicked();
                }
            }
        });
    }
    
    /**
     * Called when send button is clicked.
     * First click shows player response, second dismisses phone.
     */
    private void onSendButtonClicked() {
        if (animatingOut) return;
        
        if (!showPlayerResponse && playerResponse != null) {
            // First click shows the reply
            showPlayerResponse = true;
            repaint();
        } else if (showPlayerResponse) {
            // Second click dismisses
            screenDimmed = true;
            repaint();
            Timer outTimer = new Timer(300, ev -> animateOut());
            outTimer.setRepeats(false);
            outTimer.start();
        } else {
            // No response needed, just dismiss
            animateOut();
        }
    }
    
    /**
     * Sets multiple messages to display from Mom.
     *
     * @param msgs list of message strings
     */
    public void setMessages(List<String> msgs) {
        this.messages = new ArrayList<>(msgs);
        this.visibleMessageCount = msgs.size();
        this.showPlayerResponse = false;
        this.screenDimmed = false;
    }
    
    /**
     * Sets a single message to display.
     *
     * @param sender who its from
     * @param message the message text
     */
    public void setMessage(String sender, String message) {
        this.senderName = sender;
        this.messages = new ArrayList<>();
        this.messages.add(message);
        this.visibleMessageCount = 1;
        this.showPlayerResponse = false;
        this.screenDimmed = false;
    }
    
    /**
     * Adds another message to the conversation.
     *
     * @param message the new message
     */
    public void addMessage(String message) {
        this.messages.add(message);
        this.visibleMessageCount = messages.size();
    }
    
    /**
     * Sets the player response shown after clicking send.
     *
     * @param response what the player says
     */
    public void setPlayerResponse(String response) {
        this.playerResponse = response;
    }
    
    /**
     * Placeholder for legacy API compatibility.
     *
     * @param show ignored
     */
    public void setShowResponseOnSend(boolean show) {
        // Response shows automatically when send clicked
    }
    
    /**
     * Starts the phone sliding up from bottom of screen.
     */
    public void animateIn() {
        phoneY = 1.0f;
        animatingIn = true;
        animatingOut = false;
        showPlayerResponse = false;
        screenDimmed = false;
        animationTimer.start();
    }
    
    /**
     * Starts the phone sliding back down off screen.
     */
    public void animateOut() {
        animatingIn = false;
        animatingOut = true;
        if (!animationTimer.isRunning()) {
            animationTimer.start();
        }
    }
    
    /**
     * Sets the callback fired when phone finishes dismissing.
     *
     * @param listener action to run on completion
     */
    public void setCompletionListener(ActionListener listener) {
        this.completionListener = listener;
    }
    
    /**
     * Sets the background image shown behind the phone.
     *
     * @param bg background image
     */
    public void setBackgroundImage(Image bg) {
        this.backgroundImage = bg;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw background
        if (backgroundImage != null) {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                                 RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(backgroundImage, 0, 0, width, height, null);
        }
        
        // Dim overlay
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillRect(0, 0, width, height);
        
        // Calculate phone position based on animation
        int phoneX = (int)(width * 0.08);
        int margin = 40;
        int phoneBaseY = height - PHONE_HEIGHT - margin;
        int phoneCurrentY = phoneBaseY + (int)(phoneY * (height + PHONE_HEIGHT));
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        drawPhone(g2d, phoneX, phoneCurrentY);
        
        g2d.dispose();
    }
    
    /**
     * Draws the phone with iMessage style interface.
     *
     * @param g2d graphics context
     * @param x phone x position
     * @param y phone y position
     */
    private void drawPhone(Graphics2D g2d, int x, int y) {
        // Phone bezel
        g2d.setColor(PHONE_BEZEL);
        g2d.fill(new RoundRectangle2D.Float(x, y, PHONE_WIDTH, PHONE_HEIGHT, 
                                            PHONE_CORNER_RADIUS, PHONE_CORNER_RADIUS));
        
        // Screen area
        int screenMargin = 8;
        int screenX = x + screenMargin;
        int screenY = y + screenMargin + 20;
        int screenWidth = PHONE_WIDTH - (screenMargin * 2);
        int screenHeight = PHONE_HEIGHT - (screenMargin * 2) - 28;
        
        g2d.setColor(screenDimmed ? PHONE_SCREEN_DIM : PHONE_SCREEN);
        g2d.fill(new RoundRectangle2D.Float(screenX, screenY, screenWidth, screenHeight, 12, 12));
        
        // Header bar
        int headerHeight = 50;
        g2d.setColor(HEADER_BG);
        g2d.fillRect(screenX, screenY, screenWidth, headerHeight);
        
        // Header divider
        g2d.setColor(new Color(200, 200, 200));
        g2d.fillRect(screenX, screenY + headerHeight - 1, screenWidth, 1);
        
        // Contact name centered in header
        g2d.setColor(TEXT_COLOR);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 17));
        FontMetrics fm = g2d.getFontMetrics();
        int nameWidth = fm.stringWidth(senderName);
        g2d.drawString(senderName, screenX + (screenWidth - nameWidth) / 2, 
                       screenY + headerHeight / 2 + fm.getAscent() / 2 - 3);
        
        // Message bubbles
        int bubbleMargin = 15;
        int currentY = screenY + headerHeight + 20;
        int bubbleMaxWidth = screenWidth - (bubbleMargin * 2) - 30;
        
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 14));
        fm = g2d.getFontMetrics();
        
        // Draw incoming messages from Mom
        for (int i = 0; i < Math.min(visibleMessageCount, messages.size()); i++) {
            String msg = messages.get(i);
            currentY = drawMessageBubble(g2d, msg, screenX + bubbleMargin, currentY, 
                                         bubbleMaxWidth, fm, false);
            currentY += 12;
        }
        
        // Draw player response if showing
        if (showPlayerResponse && playerResponse != null) {
            int bubbleWidth = getMessageBubbleWidth(playerResponse, fm, bubbleMaxWidth);
            int responseX = screenX + screenWidth - bubbleMargin - bubbleWidth;
            drawMessageBubble(g2d, playerResponse, responseX, currentY, bubbleMaxWidth, fm, true);
        }
        
        // Input field and send button at bottom
        int inputHeight = 38;
        int inputMargin = 10;
        int sendBtnSize = 30;
        int inputY = screenY + screenHeight - inputHeight - 12;
        int inputFieldWidth = screenWidth - inputMargin * 2 - sendBtnSize - 10;
        
        // Input field background
        g2d.setColor(new Color(240, 240, 240));
        g2d.fill(new RoundRectangle2D.Float(screenX + inputMargin, inputY, 
                                            inputFieldWidth, inputHeight, 20, 20));
        
        // Input field border
        g2d.setColor(new Color(200, 200, 200));
        g2d.setStroke(new BasicStroke(1));
        g2d.draw(new RoundRectangle2D.Float(screenX + inputMargin, inputY, 
                                            inputFieldWidth, inputHeight, 20, 20));
        
        // Placeholder text
        g2d.setColor(new Color(140, 140, 140));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2d.drawString("Type your message here", screenX + inputMargin + 14, inputY + 26);
        
        // Send button
        int sendBtnX = screenX + screenWidth - inputMargin - sendBtnSize;
        int sendBtnY = inputY + (inputHeight - sendBtnSize) / 2;
        
        sendButtonBounds = new Rectangle(sendBtnX, sendBtnY, sendBtnSize, sendBtnSize);
        
        g2d.setColor(sendButtonHovered ? SEND_BUTTON_HOVER : SEND_BUTTON_NORMAL);
        g2d.fillOval(sendBtnX, sendBtnY, sendBtnSize, sendBtnSize);
        
        // Arrow icon on send button
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = sendBtnX + sendBtnSize / 2;
        int cy = sendBtnY + sendBtnSize / 2;
        g2d.drawLine(cx, cy + 5, cx, cy - 7);
        g2d.drawLine(cx - 5, cy - 2, cx, cy - 7);
        g2d.drawLine(cx + 5, cy - 2, cx, cy - 7);
    }
    
    /**
     * Draws a message bubble and returns the y position after it.
     *
     * @param g2d graphics context
     * @param text message text
     * @param x bubble x position
     * @param y bubble y position
     * @param maxWidth max bubble width
     * @param fm font metrics
     * @param isPlayerMessage true for blue bubble, false for gray
     * @return y position below the bubble
     */
    private int drawMessageBubble(Graphics2D g2d, String text, int x, int y, 
                                  int maxWidth, FontMetrics fm, boolean isPlayerMessage) {
        List<String> lines = wrapText(text, fm, maxWidth - 20);
        int lineHeight = fm.getHeight();
        int bubbleHeight = (lines.size() * lineHeight) + 16;
        int bubbleWidth = Math.min(maxWidth, getMaxLineWidth(lines, fm) + 24);
        
        g2d.setColor(isPlayerMessage ? RESPONSE_BG : MESSAGE_BG);
        g2d.fill(new RoundRectangle2D.Float(x, y, bubbleWidth, bubbleHeight, 16, 16));
        
        g2d.setColor(isPlayerMessage ? Color.WHITE : TEXT_COLOR);
        int textY = y + 12 + fm.getAscent();
        for (String line : lines) {
            g2d.drawString(line, x + 12, textY);
            textY += lineHeight;
        }
        
        return y + bubbleHeight;
    }
    
    /**
     * Calculates how wide a message bubble would be.
     *
     * @param text message text
     * @param fm font metrics
     * @param maxWidth max allowed width
     * @return actual bubble width
     */
    private int getMessageBubbleWidth(String text, FontMetrics fm, int maxWidth) {
        List<String> lines = wrapText(text, fm, maxWidth - 20);
        return Math.min(maxWidth, getMaxLineWidth(lines, fm) + 24);
    }
    
    /**
     * Wraps text to fit within max width.
     *
     * @param text the text to wrap
     * @param fm font metrics
     * @param maxWidth max line width
     * @return list of wrapped lines
     */
    private List<String> wrapText(String text, FontMetrics fm, int maxWidth) {
        List<String> lines = new ArrayList<>();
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
     * Finds the widest line for bubble sizing.
     *
     * @param lines list of text lines
     * @param fm font metrics
     * @return max width in pixels
     */
    private int getMaxLineWidth(List<String> lines, FontMetrics fm) {
        int maxWidth = 0;
        for (String line : lines) {
            maxWidth = Math.max(maxWidth, fm.stringWidth(line));
        }
        return maxWidth;
    }
    
    /**
     * Handles clicks on the send button.
     *
     * @param clickX click x position
     * @param clickY click y position
     */
    public void handleClick(int clickX, int clickY) {
        if (sendButtonBounds != null && sendButtonBounds.contains(clickX, clickY)) {
            onSendButtonClicked();
        }
    }
    
    /**
     * Returns true when phone has finished sliding off screen.
     *
     * @return true if animation done
     */
    public boolean isAnimationComplete() {
        return phoneY >= 1.0f && !animatingIn && !animatingOut;
    }
    
    /**
     * Stops all animation timers.
     */
    public void cleanup() {
        if (animationTimer != null) animationTimer.stop();
    }
}
