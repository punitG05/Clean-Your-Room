package game.ui;

import game.model.GameObject;
import game.model.Location;
import game.system.GameState;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Handles all rendering logic for RoomView.
 * Extracted from RoomView to improve maintainability and separate concerns.
 */
public class RoomRenderer {
    
    // Constants (shared with RoomView)
    private static final Color FLOOR_COLOR = new Color(139, 119, 101);
    private static final Color WALL_COLOR = new Color(80, 60, 50);
    private static final Color PLAYER_COLOR = new Color(65, 105, 225);
    private static final Color PLAYER_SKIN = new Color(255, 220, 185);
    private static final Color OBJECT_COLOR = new Color(180, 140, 100);
    private static final Color NPC_COLOR = new Color(220, 100, 100);
    private static final Color EXIT_COLOR = new Color(100, 150, 100);
    private static final Color HIGHLIGHT_COLOR = new Color(255, 255, 100, 150);
    private static final Color TEXT_COLOR = Color.WHITE;
    
    private static final int PLAYER_SIZE = 32;
    private static final int OBJECT_SIZE = 28;
    private static final int NPC_SIZE = 32;
    
    /** Reference to RoomView for accessing state and helper methods */
    private RoomView roomView;
    
    /** Bottom banner for interaction prompts */
    private BottomBannerPanel bottomBanner;
    
    public RoomRenderer(RoomView roomView) {
        this.roomView = roomView;
    }
    
    /**
     * Sets the bottom banner panel for displaying interaction prompts.
     */
    public void setBottomBanner(BottomBannerPanel bottomBanner) {
        this.bottomBanner = bottomBanner;
    }
    
    /**
     * Renders the entire room view.
     * This is the main entry point called from RoomView.paintComponent().
     */
    public void render(Graphics g, int width, int height) {
        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Calculate dialogue box height first (if there's dialogue)
        int dialogueHeight = calculateDialogueHeight(graphics, roomView.getDialogueText());
        
        // Draw background and calculate scale factors
        drawBackground(graphics, width, height, dialogueHeight);
        
        // Draw dialogue box at top if there's dialogue text
        if (roomView.getDialogueText() != null && !roomView.getDialogueText().isEmpty()) {
            drawDialogueBox(graphics, width, roomView.getDialogueText());
        }
        
        // Draw exits
        drawExits(graphics, width, height, dialogueHeight);
        
        // Draw storage containers
        drawContainers(graphics, dialogueHeight);
        
        // Draw objects (sorted by z-coordinate)
        drawObjects(graphics, dialogueHeight);
        
        // Draw dropped items
        drawDroppedItems(graphics, dialogueHeight);
        
        // Draw characters/NPCs
        drawCharacters(graphics, dialogueHeight);
        
        // Draw dog if present
        drawDog(graphics, dialogueHeight);
        
        // Draw cutscene characters
        drawCutsceneCharacters(graphics, dialogueHeight);
        
        // Draw player
        drawPlayer(graphics, dialogueHeight);
        
        // Update interaction prompts in bottom banner (no longer drawn here)
        updateInteractionPrompts();
        
        // Draw exit prompt at top (still drawn on room view)
        drawExitPrompt(graphics, width);
    }
    
    /**
     * Calculates the height needed for the dialogue box.
     */
    private int calculateDialogueHeight(Graphics2D graphics, String dialogueText) {
        if (dialogueText == null || dialogueText.isEmpty()) {
            return 0;
        }
        Font dialogueFont = new Font("Monospaced", Font.BOLD, 16);
        graphics.setFont(dialogueFont);
        FontMetrics fm = graphics.getFontMetrics();
        String[] lines = dialogueText.split("\n");
        int textHeight = fm.getHeight() * lines.length;
        int padding = 15;
        return textHeight + padding * 2 + 20; // Add extra space below
    }
    
    /**
     * Draws the room background and calculates scale factors.
     */
    private void drawBackground(Graphics2D graphics, int w, int h, int dialogueHeight) {
        int bgW = w;
        int bgH = h - dialogueHeight;
        
        Image roomBackgroundImage = roomView.getRoomBackgroundImage();
        GameState state = roomView.getState();
        
        if (roomBackgroundImage != null) {
            // For rooms with coordinates, scale background to fill component while maintaining aspect ratio
            if (state != null && state.getCurrentLocation() != null) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    // Scale background to fill component, maintaining aspect ratio
                    int imgW = roomBackgroundImage.getWidth(null);
                    int imgH = roomBackgroundImage.getHeight(null);
                    if (imgW > 0 && imgH > 0) {
                        double aspectRatio = (double) imgH / imgW;
                        bgW = w;
                        bgH = (int)(w * aspectRatio);
                        if (bgH > h - dialogueHeight) {
                            bgH = h - dialogueHeight;
                            bgW = (int)(bgH / aspectRatio);
                        }
                        // Calculate current scale factors based on actual drawn background size
                        // Update class variables so they can be used in interaction detection
                        roomView.setCurrentBgW(bgW);
                        roomView.setCurrentBgH(bgH);
                        int bgOriginalWidth = roomView.getBgOriginalWidth();
                        int bgOriginalHeight = roomView.getBgOriginalHeight();
                        if (bgOriginalWidth > 0 && bgOriginalHeight > 0) {
                            double bgScaleX = (double) bgW / bgOriginalWidth;
                            double bgScaleY = (double) bgH / bgOriginalHeight;
                            roomView.setBgScaleX(bgScaleX);
                            roomView.setBgScaleY(bgScaleY);
                        } else {
                            // Fallback: calculate from component size if original dimensions not set
                            roomView.setBgScaleX((double) bgW / 550.0); // Default original width
                            roomView.setBgScaleY((double) bgH / 420.0); // Default original height
                        }
                        // Ensure bgScaleX is always set (shouldn't be 0)
                        if (roomView.getBgScaleX() <= 0) roomView.setBgScaleX(1.0);
                        if (roomView.getBgScaleY() <= 0) roomView.setBgScaleY(1.0);
                    } else {
                        bgW = w;
                        bgH = h - dialogueHeight;
                        roomView.setCurrentBgW(bgW);
                        roomView.setCurrentBgH(bgH);
                        // Still calculate scale factors even if image dimensions unavailable
                        int bgOriginalWidth = roomView.getBgOriginalWidth();
                        int bgOriginalHeight = roomView.getBgOriginalHeight();
                        if (bgOriginalWidth > 0 && bgOriginalHeight > 0) {
                            double bgScaleX = (double) bgW / bgOriginalWidth;
                            double bgScaleY = (double) bgH / bgOriginalHeight;
                            roomView.setBgScaleX(bgScaleX);
                            roomView.setBgScaleY(bgScaleY);
                        } else {
                            // Fallback: calculate from component size if original dimensions not set
                            roomView.setBgScaleX((double) bgW / 550.0); // Default original width
                            roomView.setBgScaleY((double) bgH / 420.0); // Default original height
                        }
                        // Ensure bgScaleX is always set (shouldn't be 0)
                        if (roomView.getBgScaleX() <= 0) roomView.setBgScaleX(1.0);
                        if (roomView.getBgScaleY() <= 0) roomView.setBgScaleY(1.0);
                    }
                } else {
                    // Fallback: calculate for other rooms
                    int imgW = roomBackgroundImage.getWidth(null);
                    int imgH = roomBackgroundImage.getHeight(null);
                    bgW = w;
                    bgH = h - dialogueHeight;
                    if (imgW > 0 && imgH > 0) {
                        bgH = (int)((double)bgW * imgH / imgW);
                        if (bgH > h - dialogueHeight) {
                            bgH = h - dialogueHeight;
                            bgW = (int)((double)bgH * imgW / imgH);
                        }
                    }
                }
            }
            graphics.drawImage(roomBackgroundImage, 0, dialogueHeight, bgW, bgH, null);
        } else {
            // Fallback: Draw floor pattern (offset by dialogue height)
            graphics.setColor(FLOOR_COLOR);
            graphics.fillRect(0, dialogueHeight, w, h - dialogueHeight);
            
            // Draw floor tiles
            graphics.setColor(new Color(120, 100, 85));
            for (int x = 0; x < w; x += 40) {
                for (int y = dialogueHeight; y < h; y += 40) {
                    graphics.drawRect(x, y, 40, 40);
                }
            }
            
            // Draw walls
            int wallThickness = 20;
            graphics.setColor(WALL_COLOR);
            graphics.fillRect(0, dialogueHeight, w, wallThickness); // Top wall (below dialogue)
            graphics.fillRect(0, dialogueHeight, wallThickness, h - dialogueHeight); // Left wall
            graphics.fillRect(w - wallThickness, dialogueHeight, wallThickness, h - dialogueHeight); // Right wall
        }
    }
    
    /**
     * Draws the dialogue box at the top of the screen.
     */
    private void drawDialogueBox(Graphics2D graphics, int w, String dialogueText) {
        Font dialogueFont = new Font("Monospaced", Font.BOLD, 16);
        graphics.setFont(dialogueFont);
        FontMetrics dialogueFm = graphics.getFontMetrics();
        
        // Calculate text dimensions
        String[] lines = dialogueText.split("\n");
        int padding = 15;
        int boxX = 20; // Left-aligned with padding
        int boxY = 10;
        
        // Draw text (left-aligned) - no background, no border, white text
        graphics.setColor(Color.WHITE);
        int y = boxY + padding + dialogueFm.getAscent();
        for (String line : lines) {
            int x = boxX + padding;
            graphics.drawString(line, x, y);
            y += dialogueFm.getHeight();
        }
    }
    
    /**
     * Draws exit zones and labels.
     */
    private void drawExits(Graphics2D graphics, int w, int h, int dialogueHeight) {
        Map<String, Rectangle> exitZones = roomView.getExitZones();
        for (Map.Entry<String, Rectangle> entry : exitZones.entrySet()) {
            Rectangle zone = entry.getValue();
            // Exit zones are now transparent (no fill)
            // Optional: Draw a subtle border for visibility (commented out for full transparency)
            // graphics.setColor(new Color(60, 100, 60, 100)); // Semi-transparent border
            // graphics.drawRect(zone.x, zone.y + dialogueHeight, zone.width - 1, zone.height - 1);
            
            // Exit labels removed for cleaner UI
        }
    }
    
    /**
     * Draws storage containers.
     */
    private void drawContainers(Graphics2D graphics, int dialogueHeight) {
        Map<String, Point> containerPositions = roomView.getContainerPositions();
        GameState state = roomView.getState();
        Location currentLoc = state != null ? state.getCurrentLocationObject() : null;
        String nearbyContainer = roomView.getNearbyContainer();
        
        for (Map.Entry<String, Point> entry : containerPositions.entrySet()) {
            Point pos = entry.getValue();
            String name = entry.getKey();
            
            // Get the actual GameObject from location
            GameObject containerObj = currentLoc != null ? currentLoc.getObject(name) : null;
            
            // For rooms with coordinates, recalculate position based on current background scale
            int drawX = pos.x;
            int drawY = pos.y;
            if (state != null && state.getCurrentLocation() != null && roomView.getBgOriginalWidth() > 0) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    // Get original unscaled coordinates from JSON
                    Point originalPos = RoomCoordinateManager.getCoordinatesUnscaled(locationName, name);
                    if (originalPos != null) {
                        drawX = (int)(originalPos.x * roomView.getBgScaleX());
                        drawY = (int)(originalPos.y * roomView.getBgScaleY());
                    }
                }
            }
            
            // Highlight if nearby
            if (name.equals(nearbyContainer)) {
                graphics.setColor(new Color(100, 255, 100, 150)); // Green highlight for containers
                graphics.fillOval(drawX - 8, drawY - 8 + dialogueHeight, OBJECT_SIZE + 16, OBJECT_SIZE + 16);
            }
            
            // Draw container (offset by dialogue height)
            drawContainer(graphics, drawX, drawY + dialogueHeight, containerObj != null ? containerObj : new GameObject(name, "", false));
        }
    }
    
    /**
     * Draws objects sorted by z-coordinate.
     */
    private void drawObjects(Graphics2D graphics, int dialogueHeight) {
        Map<String, Point> objectPositions = roomView.getObjectPositions();
        Map<String, Integer> objectZCoordinates = roomView.getObjectZCoordinates();
        GameState state = roomView.getState();
        Location currentLoc = state != null ? state.getCurrentLocationObject() : null;
        String nearbyInteractable = roomView.getNearbyInteractable();
        String nearbyContainer = roomView.getNearbyContainer();
        
        // Sort objects by z-coordinate (higher z = drawn on top)
        List<Map.Entry<String, Point>> sortedObjects = new ArrayList<>(objectPositions.entrySet());
        Collections.sort(sortedObjects, new Comparator<Map.Entry<String, Point>>() {
            @Override
            public int compare(Map.Entry<String, Point> e1, Map.Entry<String, Point> e2) {
                String name1 = e1.getKey();
                String name2 = e2.getKey();
                Integer z1 = objectZCoordinates.get(name1);
                Integer z2 = objectZCoordinates.get(name2);
                
                // Sort by z-coordinate (both default to 0 if not specified)
                int z1Value = z1 != null ? z1 : 0;
                int z2Value = z2 != null ? z2 : 0;
                if (z1Value != z2Value) {
                    return Integer.compare(z1Value, z2Value);
                }
                // If z-coordinates are equal, fall back to y-coordinate
                return Integer.compare(e1.getValue().y, e2.getValue().y);
            }
        });
        
        for (Map.Entry<String, Point> entry : sortedObjects) {
            Point pos = entry.getValue();
            String name = entry.getKey();
            
            // Get the actual GameObject from location
            GameObject obj = currentLoc != null ? currentLoc.getObject(name) : null;
            
            // For rooms with coordinates, recalculate position based on current background scale
            int drawX = pos.x;
            int drawY = pos.y;
            if (state != null && state.getCurrentLocation() != null && roomView.getBgOriginalWidth() > 0) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    // Get original unscaled coordinates from JSON
                    Point originalPos = RoomCoordinateManager.getCoordinatesUnscaled(locationName, name);
                    if (originalPos != null) {
                        drawX = (int)(originalPos.x * roomView.getBgScaleX());
                        drawY = (int)(originalPos.y * roomView.getBgScaleY());
                    }
                }
            }
            
            // Highlight if nearby (offset by dialogue height)
            if (name.equals(nearbyInteractable) && !name.equals(nearbyContainer)) {
                graphics.setColor(HIGHLIGHT_COLOR);
                graphics.fillOval(drawX - 5, drawY - 5 + dialogueHeight, OBJECT_SIZE + 10, OBJECT_SIZE + 10);
            }
            
            // Draw object as a box/chest shape (offset by dialogue height)
            drawObject(graphics, drawX, drawY + dialogueHeight, obj != null ? obj : new GameObject(name, "", false));
        }
    }
    
    /**
     * Draws dropped items.
     */
    private void drawDroppedItems(Graphics2D graphics, int dialogueHeight) {
        Map<String, Point> droppedItemPositions = roomView.getDroppedItemPositions();
        GameState state = roomView.getState();
        Location currentLoc = state != null ? state.getCurrentLocationObject() : null;
        String nearbyInteractable = roomView.getNearbyInteractable();
        
        for (Map.Entry<String, Point> entry : droppedItemPositions.entrySet()) {
            Point pos = entry.getValue();
            String name = entry.getKey();
            
            // Get the actual GameObject from location or master objects map
            GameObject obj = currentLoc != null ? currentLoc.getObject(name) : null;
            if (obj == null && state != null) {
                // Search all locations for the object
                for (Location loc : state.getLocations().values()) {
                    if (loc != null) {
                        obj = loc.getObject(name);
                        if (obj != null) break;
                    }
                }
            }
            
            // For rooms with coordinates, recalculate position based on current background scale
            int drawX = pos.x;
            int drawY = pos.y;
            if (state != null && state.getCurrentLocation() != null && roomView.getBgOriginalWidth() > 0) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    // Get original unscaled coordinates from JSON
                    Point originalPos = RoomCoordinateManager.getCoordinatesUnscaled(locationName, name);
                    if (originalPos != null) {
                        // Use unscaled coordinates and scale them with current scale factor
                        drawX = (int)(originalPos.x * roomView.getBgScaleX());
                        drawY = (int)(originalPos.y * roomView.getBgScaleY());
                    }
                }
            }
            
            // Highlight if nearby (offset by dialogue height)
            if (name.equals(nearbyInteractable)) {
                graphics.setColor(HIGHLIGHT_COLOR);
                graphics.fillOval(drawX - 5, drawY - 5 + dialogueHeight, OBJECT_SIZE + 10, OBJECT_SIZE + 10);
            }
            
            // Draw dropped item (offset by dialogue height)
            drawObject(graphics, drawX, drawY + dialogueHeight, obj != null ? obj : new GameObject(name, "", false));
        }
    }
    
    /**
     * Draws characters/NPCs.
     */
    private void drawCharacters(Graphics2D graphics, int dialogueHeight) {
        Map<String, Point> characterPositions = roomView.getCharacterPositions();
        String nearbyInteractable = roomView.getNearbyInteractable();
        boolean cutsceneActive = roomView.isCutsceneActive();
        String cutsceneType = roomView.getCutsceneType();
        
        for (Map.Entry<String, Point> entry : characterPositions.entrySet()) {
            Point pos = entry.getValue();
            String name = entry.getKey();
            
            // Skip characters that are handled by cutscene or special logic
            if (cutsceneActive && cutsceneType.equals("mom") && name.equalsIgnoreCase("Mom")) continue;
            if (name.equalsIgnoreCase("Dog")) continue; // Dog drawn separately
            
            // Highlight if nearby (offset by dialogue height)
            if (name.equals(nearbyInteractable)) {
                graphics.setColor(HIGHLIGHT_COLOR);
                graphics.fillOval(pos.x - 5, pos.y - 5 + dialogueHeight, NPC_SIZE + 10, NPC_SIZE + 10);
            }
            
            // Draw NPC (offset by dialogue height)
            drawNPC(graphics, pos.x, pos.y + dialogueHeight, name);
        }
    }
    
    /**
     * Draws the dog if present.
     */
    private void drawDog(Graphics2D graphics, int dialogueHeight) {
        GameState state = roomView.getState();
        boolean dogInRoom = roomView.isDogInRoom();
        boolean cutsceneActive = roomView.isCutsceneActive();
        int dogX = roomView.getDogX();
        int dogY = roomView.getDogY();
        int playerX = roomView.getPlayerX();
        int playerY = roomView.getPlayerY();
        
        // Draw dog if in the same room as player
        boolean dogInCurrentRoom = state != null && state.isDogPresent() && 
            state.getCurrentLocation() != null && 
            state.getCurrentLocation().equals(state.getDogCurrentLocation());
        if (dogInRoom && !cutsceneActive && dogInCurrentRoom) {
            // Check if dog is nearby for highlight (offset by dialogue height)
            Point playerCenter = new Point(playerX + PLAYER_SIZE / 2, playerY + PLAYER_SIZE / 2);
            double dist = playerCenter.distance(dogX + NPC_SIZE / 2, dogY + NPC_SIZE / 2);
            if (dist < 50) {
                graphics.setColor(HIGHLIGHT_COLOR);
                graphics.fillOval(dogX - 5, dogY - 5 + dialogueHeight, NPC_SIZE + 10, NPC_SIZE + 10);
            }
            // Draw dog using special dog character drawing method (handles walking animations)
            drawNPC(graphics, dogX, dogY + dialogueHeight, "Dog");
        }
    }
    
    /**
     * Draws cutscene characters.
     */
    private void drawCutsceneCharacters(Graphics2D graphics, int dialogueHeight) {
        boolean cutsceneActive = roomView.isCutsceneActive();
        String cutsceneType = roomView.getCutsceneType();
        int cutsceneCharX = roomView.getCutsceneCharX();
        int cutsceneCharY = roomView.getCutsceneCharY();
        
        if (cutsceneActive && cutsceneType != null && cutsceneType.equals("mom")) {
            // Always draw mom if cutscene is active, even if position is off-screen initially
            // The position will be updated by updateCutscene() each frame
            drawNPC(graphics, cutsceneCharX, cutsceneCharY + dialogueHeight, "Mom");
        } else if (cutsceneActive && cutsceneType != null && cutsceneType.startsWith("dog")) {
            // Draw dog using special dog character drawing method
            drawNPC(graphics, cutsceneCharX, cutsceneCharY + dialogueHeight, "Dog");
            graphics.setColor(new Color(255, 180, 50));
            graphics.setFont(new Font("Monospaced", Font.BOLD, 12));
            String label = cutsceneType.equals("dog_enter") ? "*runs in*" : "*leaves*";
            graphics.drawString(label, cutsceneCharX, cutsceneCharY - 5 + dialogueHeight);
        }
    }
    
    /**
     * Draws the player character.
     */
    private void drawPlayer(Graphics2D graphics, int dialogueHeight) {
        int playerX = roomView.getPlayerX();
        int playerY = roomView.getPlayerY();
        GameState state = roomView.getState();
        
        // Scale player size exactly like objects do - use bgScaleX that was calculated earlier
        int scaledPlayerSize = PLAYER_SIZE;
        if (state != null && state.getCurrentLocation() != null) {
            String locationName = state.getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                // Use the same bgScaleX that objects use
                scaledPlayerSize = (int)(PLAYER_SIZE * roomView.getBgScaleX());
            }
        }
        
        drawPlayer(graphics, playerX, playerY + dialogueHeight, scaledPlayerSize);
    }
    
    /**
     * Updates interaction prompts in the bottom banner.
     */
    private void updateInteractionPrompts() {
        if (bottomBanner == null) return;
        
        String nearbyInteractable = roomView.getNearbyInteractable();
        String nearbyContainer = roomView.getNearbyContainer();
        boolean isNearbyObject = roomView.isNearbyObject();
        
        // Set interaction prompt when near something
        if (nearbyInteractable != null) {
            String prompt = buildInteractionPrompt(nearbyInteractable, nearbyContainer, isNearbyObject);
            bottomBanner.setText(prompt);
        } else {
            bottomBanner.setText("");
        }
    }
    
    /**
     * Draws exit prompt at the top of the room view.
     */
    private void drawExitPrompt(Graphics2D graphics, int w) {
        // Check if near an exit and show prompt
        String nearbyExit = roomView.getInteractionDetector() != null ? roomView.getInteractionDetector().getNearbyExit() : null;
        if (nearbyExit != null) {
            graphics.setColor(new Color(0, 80, 0, 220));
            graphics.fillRoundRect(w / 2 - 100, 25, 200, 28, 8, 8);
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font("Arial", Font.BOLD, 12));
            // Format exit name as location name (not object name - don't remove location prefix)
            String exitName = formatLocationName(nearbyExit);
            String exitPrompt = "[SPACE] Go to " + exitName;
            FontMetrics exitPromptFm = graphics.getFontMetrics();
            graphics.drawString(exitPrompt, w / 2 - exitPromptFm.stringWidth(exitPrompt) / 2, 44);
        }
    }
    
    /**
     * Formats a location name to be human-readable.
     * Example: "bedroom" -> "Bedroom", "living_room" -> "Living Room"
     */
    private String formatLocationName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        
        // Split by underscores and capitalize each word
        String[] parts = name.split("_");
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                result.append(" ");
            }
            String part = parts[i];
            if (part.length() > 0) {
                result.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    result.append(part.substring(1).toLowerCase());
                }
            }
        }
        
        return result.toString();
    }
    
    /**
     * Formats an object name to be human-readable.
     * Removes location prefixes and trailing numbers.
     * Example: "bedroom_shorts_clean" -> "Shorts (clean)"
     * Example: "bathroom_green_stain_1" -> "Green stain"
     */
    private String formatObjectName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        
        // Common location prefixes to remove
        String[] locationPrefixes = {"bedroom", "bathroom", "kitchen", "living_room", "livingroom"};
        
        // Common descriptors that should go in parentheses
        String[] descriptors = {"clean", "dirty", "made", "unmade", "open", "closed", "locked", "unlocked"};
        
        // Split by underscores
        String[] parts = name.split("_");
        
        if (parts.length == 0) {
            return name;
        }
        
        // Remove location prefix if present (first part)
        int startIndex = 0;
        if (parts.length > 0) {
            String firstPart = parts[0].toLowerCase();
            for (String prefix : locationPrefixes) {
                if (firstPart.equals(prefix)) {
                    startIndex = 1;
                    break;
                }
            }
        }
        
        // Check if last part is a number (remove it) or a descriptor
        int endIndex = parts.length;
        String lastPart = parts[parts.length - 1].toLowerCase();
        boolean lastIsDescriptor = false;
        boolean lastIsNumber = false;
        
        // Check if last part is a number
        try {
            Integer.parseInt(lastPart);
            lastIsNumber = true;
            endIndex = parts.length - 1;
        } catch (NumberFormatException e) {
            // Not a number, check if it's a descriptor
            for (String desc : descriptors) {
                if (lastPart.equals(desc)) {
                    lastIsDescriptor = true;
                    endIndex = parts.length - 1;
                    break;
                }
            }
        }
        
        // Build the main name (skip location prefix, skip trailing number/descriptor)
        StringBuilder result = new StringBuilder();
        boolean firstWord = true;
        for (int i = startIndex; i < endIndex; i++) {
            if (!firstWord) {
                result.append(" ");
            }
            // Capitalize first letter of each word
            String part = parts[i];
            if (part.length() > 0) {
                result.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    result.append(part.substring(1).toLowerCase());
                }
            }
            firstWord = false;
        }
        
        // Add descriptor in parentheses if present (and it wasn't a number)
        if (lastIsDescriptor && !lastIsNumber) {
            result.append(" (").append(lastPart).append(")");
        }
        
        return result.toString();
    }
    
    /**
     * Builds the interaction prompt string based on the nearby object.
     * First line: object name, Second line: commands (bolded)
     */
    private String buildInteractionPrompt(String nearbyInteractable, String nearbyContainer, boolean isNearbyObject) {
        String displayName = formatObjectName(nearbyInteractable);
        String commands = "";
        
        if (nearbyContainer != null) {
            commands = "[H] Drop";
        } else if (isNearbyObject) {
            // Check if it's a lock and player has a key
            if (roomView.isLock(nearbyInteractable) && roomView.hasKey()) {
                commands = "[E] Examine  [U] Unlock";
            } else if (nearbyInteractable.equalsIgnoreCase("phone") || 
                       nearbyInteractable.equalsIgnoreCase("bedroom_phone") ||
                       nearbyInteractable.toLowerCase().endsWith("_phone")) {
                // Check if it's the phone (special case - uses Talk)
                // Phone can be named "phone" or "bedroom_phone" or any location_phone
                commands = "[E] Examine  [T] Talk";
            } else if (roomView.isSlidableFurniture(nearbyInteractable)) {
                // Check if it's slidable furniture
                commands = "[E] Examine  [F] Slide in";
            } else if (roomView.needsCleaningTool(nearbyInteractable)) {
                // Non-pickable objects that need cleaning (dust pile, stains, etc.)
                // Show "Use Broom" if player has broom, otherwise "Use tool"
                if (roomView.hasBroom()) {
                    commands = "[E] Examine  [U] Use Broom";
                } else {
                    commands = "[E] Examine  [U] Use tool";
                }
            } else if (roomView.isFurniture(nearbyInteractable)) {
                commands = "[E] Examine";
            } else if (roomView.isObjectPickable(nearbyInteractable)) {
                commands = "[E] Examine  [P] Pick Up";
            } else {
                commands = "[E] Examine";
            }
        } else {
            // Character interaction - check if it's the dog and player has a bone
            if (nearbyInteractable != null && nearbyInteractable.equalsIgnoreCase("Dog")) {
                // Check if player has a bone
                GameState state = roomView.getState();
                boolean hasBone = false;
                if (state != null && state.getInventory() != null) {
                    for (String itemName : state.getInventory().getItems()) {
                        if (itemName.toLowerCase().contains("bone") || itemName.toLowerCase().contains("treat")) {
                            hasBone = true;
                            break;
                        }
                    }
                }
                if (hasBone) {
                    commands = "[E] Give bone";
                } else {
                    commands = "[E] Talk";
                }
            } else {
                commands = "[E] Talk";
            }
        }
        
        // Return with object name on first line, colon and bolded commands on second line
        return displayName + "<br>: <b>" + commands + "</b>";
    }
    
    /**
     * Draws the mom character sprite at the given position.
     * Uses standardized image naming from mom_character/ folder:
     * - down.png, up.png, left.png, right.png (idle)
     * - left_walk1.png, left_walk2.png (walking left - used when entering from right)
     * - right_walk1.png, right_walk2.png (walking right - used when exiting to right)
     * - down_walk1.png, down_walk2.png, etc. (walking in other directions)
     * 
     * During cutscenes, Mom uses left_walk and right_walk animations:
     * - Phase 0 (walking in): direction = left (1), uses left_walk1/walk2 frames
     * - Phase 2 (walking out): direction = right (2), uses right_walk1/walk2 frames
     * - Phase 1 (idle): direction = down (0), uses down.png idle frame
     * 
     * @param graphics the graphics context to draw on
     * @param x the x position
     * @param y the y position
     * @param size the size to draw mom (scaled)
     */
    private void drawMomCharacter(Graphics2D graphics, int x, int y, int size) {
        // EXACTLY replicate main character walking logic
        // Get mom's walking state and direction from cutscene
        boolean isWalking = false;
        int momDirection = 0; // Default to down
        int animFrame = roomView.getAnimFrame();
        
        // Only get walking state and direction if mom is in a cutscene
        if (roomView.isCutsceneActive() && roomView.getCutsceneType().equals("mom")) {
            momDirection = roomView.getMomDirection();
            
            // CRITICAL FIX: Determine walking state directly from cutscene phase
            // Phase 0 = walking in from right (facing left), uses left_walk1/walk2 images
            // Phase 2 = walking out to right (facing right), uses right_walk1/walk2 images
            // Phase 1 = idle (facing down), uses down.png idle image
            int cutscenePhase = roomView.getCutscenePhase();
            isWalking = (cutscenePhase == 0 || cutscenePhase == 2);
            
            // Additional safeguard: force walking when facing left or right
            // This ensures left_walk and right_walk animations are always used during movement
            if (momDirection == 1 || momDirection == 2) {
                isWalking = true; // ALWAYS walking when facing left or right (movement phases)
            }
        }
        
        String[] dirNames = {"down", "left", "right", "up"};
        String dirName = dirNames[momDirection];
        
        Image momImg = null;
        
        // Try walking animation frames if walking
        // Alternate between idle (left.png/right.png) and walk1 (left_walk1.png/right_walk1.png) for animation
        if (isWalking) {
            // Fast animation: switch every 2 frames (100ms at 50ms per frame) for clearly visible walking
            int walkFrame = (animFrame / 2) % 2; // Alternate between idle (0) and walk1 (1) every 2 frames
            
            Map<String, Image> objectImages = RoomImageManager.getImageCache();
            String walkKey = "mom_character_" + dirName + "_walk1";
            String idleKey = "mom_character_" + dirName;
            
            // Preload both frames to ensure they're available
            if (!objectImages.containsKey(walkKey)) {
                String walkPath = "images/mom_character/" + dirName + "_walk1.png";
                URL walkUrl = RoomImageManager.class.getResource("/" + walkPath);
                if (walkUrl != null) {
                    objectImages.put(walkKey, new ImageIcon(walkUrl).getImage());
                }
            }
            if (!objectImages.containsKey(idleKey)) {
                String idlePath = "images/mom_character/" + dirName + ".png";
                URL idleUrl = RoomImageManager.class.getResource("/" + idlePath);
                if (idleUrl != null) {
                    objectImages.put(idleKey, new ImageIcon(idleUrl).getImage());
                }
            }
            
            // Alternate between idle and walk1 based on walkFrame
            if (walkFrame == 1) {
                // Use walk1 frame when walkFrame == 1
                if (objectImages.containsKey(walkKey)) {
                    momImg = objectImages.get(walkKey);
                }
            } else {
                // Use idle frame when walkFrame == 0
                if (objectImages.containsKey(idleKey)) {
                    momImg = objectImages.get(idleKey);
                }
            }
        }
        
        // If no image found and NOT walking, try idle image as fallback
        // When walking, we should have already set momImg above, so this only applies when not walking
        if (momImg == null && !isWalking) {
            String idleKey = "mom_character_" + dirName;
            Map<String, Image> objectImages = RoomImageManager.getImageCache();
            if (objectImages.containsKey(idleKey)) {
                momImg = objectImages.get(idleKey);
            } else {
                // Try loading from mom_character folder
                String idlePath = "images/mom_character/" + dirName + ".png";
                URL idleUrl = RoomImageManager.class.getResource("/" + idlePath);
                if (idleUrl != null) {
                    momImg = new ImageIcon(idleUrl).getImage();
                    objectImages.put(idleKey, momImg); // Cache it
                }
            }
        }
        
        // If image found, draw it (use scaled size) and return - don't draw shape fallback
        if (momImg != null) {
            graphics.drawImage(momImg, x, y, size, size, null);
            // Name label removed for cleaner UI
            return; // Exit early - don't draw shape fallback
        }
        
        // Fallback to shape drawing ONLY if no images found (use scaled size)
        // Body
        Color bodyColor = new Color(255, 182, 193); // Pink
        graphics.setColor(bodyColor);
        int bodyX = x + (int)(4 * size / NPC_SIZE);
        int bodyY = y + (int)(12 * size / NPC_SIZE);
        int bodyW = size - (int)(8 * size / NPC_SIZE);
        int bodyH = size - (int)(12 * size / NPC_SIZE);
        int cornerRadius = (int)(8 * size / NPC_SIZE);
        graphics.fillRoundRect(bodyX, bodyY, bodyW, bodyH, cornerRadius, cornerRadius);
        
        // Head
        graphics.setColor(PLAYER_SKIN);
        int headX = x + (int)(6 * size / NPC_SIZE);
        int headY = y;
        int headW = size - (int)(12 * size / NPC_SIZE);
        int headH = size - (int)(14 * size / NPC_SIZE);
        graphics.fillOval(headX, headY, headW, headH);
        
        // Eyes based on direction (scaled)
        graphics.setColor(Color.BLACK);
        int eyeSize = Math.max(2, (int)(4 * size / NPC_SIZE));
        int eyeY = y + (int)(8 * size / NPC_SIZE);
        switch (momDirection) {
            case 0: // Down
                graphics.fillOval(x + (int)(10 * size / NPC_SIZE), eyeY, eyeSize, eyeSize);
                graphics.fillOval(x + (int)(18 * size / NPC_SIZE), eyeY, eyeSize, eyeSize);
                break;
            case 1: // Left
                graphics.fillOval(x + (int)(8 * size / NPC_SIZE), eyeY, eyeSize, eyeSize);
                graphics.fillOval(x + (int)(14 * size / NPC_SIZE), eyeY, eyeSize, eyeSize);
                break;
            case 2: // Right
                graphics.fillOval(x + (int)(14 * size / NPC_SIZE), eyeY, eyeSize, eyeSize);
                graphics.fillOval(x + (int)(20 * size / NPC_SIZE), eyeY, eyeSize, eyeSize);
                break;
            case 3: // Up - no eyes visible
                break;
        }
        
        // Walking animation - feet (scaled) - EXACTLY like main character
        if (isWalking) {
            int footOffset = (animFrame / 2) % 2 == 0 ? (int)(2 * size / NPC_SIZE) : -(int)(2 * size / NPC_SIZE);
            graphics.setColor(new Color(50, 50, 50));
            int footX1 = x + (int)(6 * size / NPC_SIZE);
            int footX2 = x + (int)(18 * size / NPC_SIZE);
            int footY = y + size - (int)(8 * size / NPC_SIZE);
            int footWidth = (int)(8 * size / NPC_SIZE);
            int footHeight = (int)(6 * size / NPC_SIZE);
            graphics.fillOval(footX1, footY + footOffset, footWidth, footHeight);
            graphics.fillOval(footX2, footY - footOffset, footWidth, footHeight);
        }
        
        // Name label removed for cleaner UI
    }
    
    /**
     * Draws the dog character sprite at the given position.
     * Uses images from dog/ folder:
     * - dog_walk_left_1.png, dog_walk_left_2.png, dog_walk_left_3.png (walking left)
     * - dog_walk_right_1.png, dog_walk_right_2.png, dog_walk_right_3.png (walking right)
     * 
     * During cutscenes, Dog uses left_walk animations:
     * - dog_enter: direction = left (1), uses dog_walk_left_1/2/3 frames
     * - dog_leave: direction = left (1), uses dog_walk_left_1/2/3 frames
     * 
     * @param graphics the graphics context to draw on
     * @param x the x position
     * @param y the y position
     * @param size the size to draw dog (scaled)
     */
    private void drawDogCharacter(Graphics2D graphics, int x, int y, int size) {
        // Get dog's walking state and direction from cutscene
        boolean isWalking = false;
        int dogDirection = 1; // Default to left
        int animFrame = roomView.getAnimFrame();
        
        // Get walking state and direction if dog is in a cutscene
        if (roomView.isCutsceneActive() && roomView.getCutsceneType().startsWith("dog")) {
            dogDirection = roomView.getDogDirection();
            isWalking = roomView.isDogWalking();
        } else {
            // When dog is in room (not in cutscene), check if it should be walking
            // For now, dog is always walking when present (it's a playful dog!)
            isWalking = true;
            dogDirection = 1; // Default to facing left
        }
        
        String[] dirNames = {"down", "left", "right", "up"};
        String dirName = dirNames[dogDirection];
        
        Image dogImg = null;
        
        // Try walking animation frames if walking
        // Cycle through frames 1, 2, 3 for animation
        if (isWalking) {
            // Cycle through 3 frames: switch every 2 frames for faster, more visible animation
            int walkFrame = (animFrame / 2) % 3; // Cycles 0, 1, 2
            int frameNumber = walkFrame + 1; // Convert to 1, 2, 3
            
            Map<String, Image> objectImages = RoomImageManager.getImageCache();
            String walkKey = "dog_walk_" + dirName + "_" + frameNumber;
            
            // Try to get from cache first
            if (objectImages.containsKey(walkKey)) {
                dogImg = objectImages.get(walkKey);
            } else {
                // Try loading from resources
                String walkPath = "images/dog/dog_walk_" + dirName + "_" + frameNumber + ".png";
                URL walkUrl = RoomImageManager.class.getResource("/" + walkPath);
                if (walkUrl != null) {
                    dogImg = new ImageIcon(walkUrl).getImage();
                    objectImages.put(walkKey, dogImg); // Cache it
                }
            }
        }
        
        // If no walking image found, try first frame as fallback
        if (dogImg == null) {
            Map<String, Image> objectImages = RoomImageManager.getImageCache();
            String fallbackKey = "dog_walk_" + dirName + "_1";
            if (objectImages.containsKey(fallbackKey)) {
                dogImg = objectImages.get(fallbackKey);
            } else {
                // Try loading first frame
                String fallbackPath = "images/dog/dog_walk_" + dirName + "_1.png";
                URL fallbackUrl = RoomImageManager.class.getResource("/" + fallbackPath);
                if (fallbackUrl != null) {
                    dogImg = new ImageIcon(fallbackUrl).getImage();
                    objectImages.put(fallbackKey, dogImg); // Cache it
                }
            }
        }
        
        // If image found, draw it (use scaled size) and return - don't draw shape fallback
        if (dogImg != null) {
            graphics.drawImage(dogImg, x, y, size, size, null);
            // Name label removed for cleaner UI
            return; // Exit early - don't draw shape fallback
        }
        
        // Fallback to shape drawing ONLY if no images found (use scaled size)
        // Body
        Color bodyColor = new Color(139, 90, 43); // Brown
        graphics.setColor(bodyColor);
        int bodyX = x + (int)(4 * size / NPC_SIZE);
        int bodyY = y + (int)(12 * size / NPC_SIZE);
        int bodyW = size - (int)(8 * size / NPC_SIZE);
        int bodyH = size - (int)(12 * size / NPC_SIZE);
        int cornerRadius = (int)(8 * size / NPC_SIZE);
        graphics.fillRoundRect(bodyX, bodyY, bodyW, bodyH, cornerRadius, cornerRadius);
        
        // Head
        graphics.setColor(new Color(139, 90, 43)); // Brown
        int headX = x + (int)(6 * size / NPC_SIZE);
        int headY = y;
        int headW = size - (int)(12 * size / NPC_SIZE);
        int headH = size - (int)(14 * size / NPC_SIZE);
        graphics.fillOval(headX, headY, headW, headH);
        
        // Eyes
        graphics.setColor(Color.BLACK);
        int eyeSize = Math.max(2, (int)(4 * size / NPC_SIZE));
        int eyeY = y + (int)(8 * size / NPC_SIZE);
        graphics.fillOval(x + (int)(10 * size / NPC_SIZE), eyeY, eyeSize, eyeSize);
        graphics.fillOval(x + (int)(18 * size / NPC_SIZE), eyeY, eyeSize, eyeSize);
        
        // Name label removed for cleaner UI
    }
    
    /**
     * Draws the player character sprite at the given position.
     */
    private void drawPlayer(Graphics2D graphics, int x, int y, int size) {
        // Try to load player sprite image first
        boolean isWalking = roomView.isPlayerWalking();
        int playerDirection = roomView.getPlayerDirection();
        int animFrame = roomView.getAnimFrame();
        
        String[] dirNames = {"down", "left", "right", "up"};
        String dirName = dirNames[playerDirection];
        
        Image playerImg = null;
        
        // Try walking animation frames if walking
        if (isWalking) {
            int walkFrame = (animFrame / 5) % 2; // Alternate between walk1 and walk2
            String walkFrameName = walkFrame == 0 ? "walk1" : "walk2";
            String walkKey = "main_character_" + dirName + "_" + walkFrameName;
            
            // Check cache first
            // Use RoomImageManager for image retrieval
            Map<String, Image> objectImages = RoomImageManager.getImageCache();
            if (objectImages.containsKey(walkKey)) {
                playerImg = objectImages.get(walkKey);
            } else {
                // Try loading from main_character folder
                String walkPath = "images/main_character/" + dirName + "_" + walkFrameName + ".png";
                URL walkUrl = RoomImageManager.class.getResource("/" + walkPath);
                if (walkUrl != null) {
                    playerImg = new ImageIcon(walkUrl).getImage();
                    objectImages.put(walkKey, playerImg); // Cache it
                }
            }
        }
        
        // If no walking image found, try idle image
        if (playerImg == null) {
            String idleKey = "main_character_" + dirName;
            // Use RoomImageManager for image retrieval
            Map<String, Image> objectImages = RoomImageManager.getImageCache();
            if (objectImages.containsKey(idleKey)) {
                playerImg = objectImages.get(idleKey);
            } else {
                // Try loading from main_character folder
                String idlePath = "images/main_character/" + dirName + ".png";
                URL idleUrl = RoomImageManager.class.getResource("/" + idlePath);
                if (idleUrl != null) {
                    playerImg = new ImageIcon(idleUrl).getImage();
                    objectImages.put(idleKey, playerImg); // Cache it
                }
            }
        }
        
        // If image found, draw it (use scaled size)
        if (playerImg != null) {
            graphics.drawImage(playerImg, x, y, size, size, null);
            return;
        }
        
        // Fallback to shape drawing if no images found (use scaled size)
        // Body
        graphics.setColor(PLAYER_COLOR);
        int bodyX = x + (int)(4 * size / PLAYER_SIZE);
        int bodyY = y + (int)(12 * size / PLAYER_SIZE);
        int bodyW = size - (int)(8 * size / PLAYER_SIZE);
        int bodyH = size - (int)(12 * size / PLAYER_SIZE);
        int cornerRadius = (int)(8 * size / PLAYER_SIZE);
        graphics.fillRoundRect(bodyX, bodyY, bodyW, bodyH, cornerRadius, cornerRadius);
        
        // Head
        graphics.setColor(PLAYER_SKIN);
        int headX = x + (int)(6 * size / PLAYER_SIZE);
        int headY = y;
        int headW = size - (int)(12 * size / PLAYER_SIZE);
        int headH = size - (int)(14 * size / PLAYER_SIZE);
        graphics.fillOval(headX, headY, headW, headH);
        
        // Eyes based on direction (scaled)
        graphics.setColor(Color.BLACK);
        int eyeSize = Math.max(2, (int)(4 * size / PLAYER_SIZE));
        int eyeY = y + (int)(8 * size / PLAYER_SIZE);
        switch (playerDirection) {
            case 0: // Down
                graphics.fillOval(x + (int)(10 * size / PLAYER_SIZE), eyeY, eyeSize, eyeSize);
                graphics.fillOval(x + (int)(18 * size / PLAYER_SIZE), eyeY, eyeSize, eyeSize);
                break;
            case 1: // Left
                graphics.fillOval(x + (int)(8 * size / PLAYER_SIZE), eyeY, eyeSize, eyeSize);
                graphics.fillOval(x + (int)(14 * size / PLAYER_SIZE), eyeY, eyeSize, eyeSize);
                break;
            case 2: // Right
                graphics.fillOval(x + (int)(14 * size / PLAYER_SIZE), eyeY, eyeSize, eyeSize);
                graphics.fillOval(x + (int)(20 * size / PLAYER_SIZE), eyeY, eyeSize, eyeSize);
                break;
            case 3: // Up - no eyes visible
                break;
        }
        
        // Walking animation - feet (scaled)
        if (isWalking) {
            int footOffset = (animFrame / 3) % 2 == 0 ? (int)(2 * size / PLAYER_SIZE) : -(int)(2 * size / PLAYER_SIZE);
            graphics.setColor(new Color(50, 50, 50));
            int footX1 = x + (int)(6 * size / PLAYER_SIZE);
            int footX2 = x + (int)(18 * size / PLAYER_SIZE);
            int footY = y + size - (int)(8 * size / PLAYER_SIZE);
            int footWidth = (int)(8 * size / PLAYER_SIZE);
            int footHeight = (int)(6 * size / PLAYER_SIZE);
            graphics.fillOval(footX1, footY + footOffset, footWidth, footHeight);
            graphics.fillOval(footX2, footY - footOffset, footWidth, footHeight);
        }
    }
    
    /**
     * Draws an object sprite based on its GameObject properties.
     */
    private void drawObject(Graphics2D graphics, int x, int y, GameObject obj) {
        String objectName = obj != null ? obj.getName() : "";
        GameState state = roomView.getState();
        double bgScaleX = roomView.getBgScaleX();
        Map<String, Image> objectImages = RoomImageManager.getImageCache();
        
        // Try custom image first (checks imagePath from object)
        Image img = RoomImageManager.getObjectImage(obj, roomView.getState());
        if (img != null) {
            int width, height;
            // Check if we're in bedroom/kitchen and have width info from coordinates
            int displayWidth = -1;
            Integer rotation = 0;
            if (state != null && state.getCurrentLocation() != null) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    displayWidth = RoomCoordinateManager.getObjectWidth(locationName, objectName, bgScaleX);
                    rotation = RoomCoordinateManager.getObjectRotation(locationName, objectName);
                }
            }
            
            if (displayWidth > 0) {
                // Use width from coordinates file, calculate height from image aspect ratio
                width = displayWidth;
                int imgWidth = img.getWidth(null);
                int imgHeight = img.getHeight(null);
                if (imgWidth > 0 && imgHeight > 0) {
                    height = (int) ((double) width * imgHeight / imgWidth);
                } else {
                    height = width; // Fallback if image dimensions unavailable
                }
            } else {
                // Fallback to default sizing logic - scale with bgScaleX for bedroom
                String lower = objectName.toLowerCase();
                int baseSize = OBJECT_SIZE;
                if (lower.contains("bed")) baseSize = OBJECT_SIZE * 3;
                else if (lower.contains("wardrobe")) baseSize = OBJECT_SIZE * 3; // Wardrobe is big
                else if (lower.contains("drawer")) baseSize = OBJECT_SIZE * 2;
                else if (lower.contains("chair")) baseSize = 20; // Chairs are smaller
                else if (lower.contains("table") || lower.contains("desk")) baseSize = OBJECT_SIZE * 2;
                
                // Scale with bgScaleX for bedroom/kitchen
                if (state != null && state.getCurrentLocation() != null && bgScaleX > 0) {
                    String locationName = state.getCurrentLocation();
                    if (RoomCoordinateManager.hasCoordinates(locationName)) {
                        width = (int)(baseSize * bgScaleX);
                        height = (int)(baseSize * bgScaleX);
                    } else {
                        width = baseSize;
                        height = baseSize;
                    }
                } else {
                    width = baseSize;
                    height = baseSize;
                }
            }
            
            // Apply rotation if specified
            if (rotation != null && rotation != 0) {
                java.awt.geom.AffineTransform oldTransform = graphics.getTransform();
                // Rotate around the center of the image
                graphics.rotate(Math.toRadians(rotation), x + width / 2.0, y + height / 2.0);
                graphics.drawImage(img, x, y, width, height, null);
                graphics.setTransform(oldTransform);
            } else {
                graphics.drawImage(img, x, y, width, height, null);
            }
            return;
        }
        
        // Fallback to shape drawing
        String nameLower = objectName.toLowerCase();
        // Calculate scale factor for bedroom/kitchen
        double scale = 1.0;
        if (state != null && state.getCurrentLocation() != null && bgScaleX > 0) {
            String locationName = state.getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                scale = bgScaleX;
            }
        }
        
        if (nameLower.contains("key")) {
            // Key shape
            graphics.setColor(new Color(218, 165, 32));
            graphics.fillOval(x, y, (int)(12 * scale), (int)(12 * scale));
            graphics.fillRect(x + (int)(10 * scale), y + (int)(4 * scale), (int)(18 * scale), (int)(4 * scale));
            graphics.fillRect(x + (int)(22 * scale), y + (int)(4 * scale), (int)(3 * scale), (int)(8 * scale));
            graphics.fillRect(x + (int)(26 * scale), y + (int)(4 * scale), (int)(3 * scale), (int)(6 * scale));
        } else if (nameLower.contains("bone")) {
            // Bone shape
            graphics.setColor(Color.WHITE);
            graphics.fillOval(x, y + (int)(8 * scale), (int)(10 * scale), (int)(10 * scale));
            graphics.fillOval(x + (int)(18 * scale), y + (int)(8 * scale), (int)(10 * scale), (int)(10 * scale));
            graphics.fillRect(x + (int)(5 * scale), y + (int)(10 * scale), (int)(18 * scale), (int)(6 * scale));
        } else if (nameLower.contains("toy") || nameLower.contains("bear")) {
            // Toy/stuffed animal - scale with bgScaleX for bedroom
            int size = (int)(OBJECT_SIZE * scale);
            graphics.setColor(new Color(139, 90, 43));
            graphics.fillOval(x, y, size, size);
            graphics.setColor(Color.BLACK);
            int eyeSize = (int)(4 * scale);
            int eyeOffset1 = (int)(8 * scale);
            int eyeOffset2 = (int)(16 * scale);
            int eyeY = (int)(10 * scale);
            graphics.fillOval(x + eyeOffset1, y + eyeY, eyeSize, eyeSize);
            graphics.fillOval(x + eyeOffset2, y + eyeY, eyeSize, eyeSize);
        } else if (nameLower.contains("shirt") || nameLower.contains("cloth")) {
            // Clothing - scale with bgScaleX for bedroom
            int w = (int)(20 * scale);
            int h = (int)(24 * scale);
            graphics.setColor(new Color(100, 149, 237));
            graphics.fillRect(x + (int)(4 * scale), y, w, h);
            int sleeveW = (int)(8 * scale);
            int sleeveH = (int)(12 * scale);
            graphics.fillRect(x, y, sleeveW, sleeveH);
            graphics.fillRect(x + w, y, sleeveW, sleeveH);
        } else {
            // Generic box/item - scale with bgScaleX for bedroom
            int size = (int)(OBJECT_SIZE * scale);
            graphics.setColor(OBJECT_COLOR);
            graphics.fill3DRect(x, y, size, size - (int)(6 * scale), true);
            graphics.setColor(new Color(160, 120, 80));
            int offset = (int)(2 * scale);
            int border = (int)(4 * scale);
            graphics.fillRect(x + offset, y + offset, size - border, border);
        }
    }
    
    /**
     * Draws a storage container sprite (toy bin, laundry basket, etc.).
     */
    private void drawContainer(Graphics2D graphics, int x, int y, GameObject containerObj) {
        String containerName = containerObj != null ? containerObj.getName() : "";
        GameState state = roomView.getState();
        double bgScaleX = roomView.getBgScaleX();
        
        // Try custom image first (checks imagePath from object)
        Image img = roomView.getObjectImage(containerObj);
        if (img != null) {
            int width, height;
            // Check if we're in bedroom/kitchen and have width info from coordinates
            int displayWidth = -1;
            if (state != null && state.getCurrentLocation() != null) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    displayWidth = RoomCoordinateManager.getObjectWidth(locationName, containerName, bgScaleX);
                }
            }
            
            if (displayWidth > 0) {
                // Use width from coordinates file, calculate height from image aspect ratio
                width = displayWidth;
                int imgWidth = img.getWidth(null);
                int imgHeight = img.getHeight(null);
                if (imgWidth > 0 && imgHeight > 0) {
                    height = (int) ((double) width * imgHeight / imgWidth);
                } else {
                    height = width; // Fallback if image dimensions unavailable
                }
            } else {
                // Fallback to default size
                width = OBJECT_SIZE + 8;
                height = width;
            }
            graphics.drawImage(img, x - 4, y, width, height, null);
            return;
        }
        
        // Fallback to shape drawing
        String nameLower = containerName.toLowerCase();
        if (nameLower.contains("toy") || nameLower.contains("bin")) {
            // Toy bin - large colorful box
            graphics.setColor(new Color(255, 100, 100)); // Red
            graphics.fill3DRect(x - 4, y, OBJECT_SIZE + 8, OBJECT_SIZE + 4, true);
            graphics.setColor(new Color(200, 80, 80));
            graphics.drawRect(x - 4, y, OBJECT_SIZE + 8, OBJECT_SIZE + 4);
            // Toys peeking out
            graphics.setColor(new Color(255, 200, 0));
            graphics.fillOval(x + 2, y - 4, 10, 10);
            graphics.setColor(new Color(100, 200, 255));
            graphics.fillRect(x + 16, y - 2, 8, 6);
        } else if (nameLower.contains("laundry") || nameLower.contains("basket")) {
            // Laundry basket - woven basket shape
            graphics.setColor(new Color(180, 140, 100)); // Brown wicker
            graphics.fill3DRect(x - 4, y, OBJECT_SIZE + 8, OBJECT_SIZE + 6, true);
            // Wicker pattern
            graphics.setColor(new Color(150, 110, 70));
            for (int i = 0; i < 4; i++) {
                graphics.drawLine(x - 2, y + i * 8, x + OBJECT_SIZE + 4, y + i * 8);
            }
        } else {
            // Generic container
            graphics.setColor(new Color(100, 150, 100));
            graphics.fill3DRect(x - 2, y, OBJECT_SIZE + 4, OBJECT_SIZE + 2, true);
        }
    }
    
    /**
     * Draws an NPC (non-player character) sprite.
     */
    private void drawNPC(Graphics2D graphics, int x, int y, String characterName) {
        GameState state = roomView.getState();
        
        // Special handling for Mom character - use mom_character folder like main_character
        if (characterName.equalsIgnoreCase("Mom")) {
            // Calculate scaled size like player does
            int scaledSize = NPC_SIZE;
            if (state != null && state.getCurrentLocation() != null) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    // Use the same bgScaleX that objects use
                    scaledSize = (int)(NPC_SIZE * roomView.getBgScaleX());
                }
            }
            // Position is already correct (cutscene positions are in screen coordinates)
            // No adjustment needed - just draw at the given position
            drawMomCharacter(graphics, x, y, scaledSize);
            return;
        }
        
        // Special handling for Dog character - use dog folder with walking animations
        if (characterName.equalsIgnoreCase("Dog")) {
            // Calculate scaled size like player does
            int scaledSize = NPC_SIZE;
            if (state != null && state.getCurrentLocation() != null) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    // Use the same bgScaleX that objects use
                    scaledSize = (int)(NPC_SIZE * roomView.getBgScaleX());
                }
            }
            // Position is already correct (cutscene positions are in screen coordinates)
            // No adjustment needed - just draw at the given position
            drawDogCharacter(graphics, x, y, scaledSize);
            return;
        }
        
        // Get the Character object if available to check for directional images
        GameObject charObj = null;
        if (state != null) {
            Location loc = state.getCurrentLocationObject();
            if (loc != null) {
                // Characters are stored by name in location, get from characters map
                if (state.getCharacters() != null) {
                    charObj = state.getCharacters().get(characterName);
                }
            }
        }
        
        // Try custom image first (with direction support if character has it)
        Image img = null;
        if (charObj != null) {
            img = roomView.getObjectImage(charObj);
        } else {
            // Fallback: create temp object for image lookup
            GameObject tempObj = new GameObject(characterName, "", false);
            img = roomView.getObjectImage(tempObj);
        }
        
        if (img != null) {
            graphics.drawImage(img, x, y, NPC_SIZE, NPC_SIZE, null);
            // Name label removed for cleaner UI
            return;
        }
        
        // Fallback to shape drawing
        String nameLower = characterName.toLowerCase();
        Color bodyColor = NPC_COLOR;
        if (nameLower.contains("mom")) {
            bodyColor = new Color(255, 182, 193); // Pink
        } else if (nameLower.contains("dog")) {
            bodyColor = new Color(139, 90, 43); // Brown
        }
        
        // Body
        graphics.setColor(bodyColor);
        graphics.fillRoundRect(x + 4, y + 14, NPC_SIZE - 8, NPC_SIZE - 14, 8, 8);
        
        // Head
        Color headColor = PLAYER_SKIN;
        if (nameLower.contains("dog")) {
            headColor = new Color(139, 90, 43); // Brown
        }
        graphics.setColor(headColor);
        graphics.fillOval(x + 6, y, NPC_SIZE - 12, NPC_SIZE - 14);
        
        // Eyes
        graphics.setColor(Color.BLACK);
        graphics.fillOval(x + 10, y + 8, 4, 4);
        graphics.fillOval(x + 18, y + 8, 4, 4);
        
        // Name label removed for cleaner UI
    }
}

