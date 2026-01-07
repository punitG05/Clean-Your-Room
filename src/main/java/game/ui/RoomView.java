package game.ui;

import game.model.GameObject;
import game.model.Location;
import game.model.LocationConnection;
import game.system.GameState;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.BasicStroke;
import java.io.FileReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * RoomView displays a Pokemon-style top-down view of the current room.
 * 
 * Features:
 *   - Player character that moves with arrow keys or WASD
 *   - Objects scattered around the room as interactive sprites
 *   - NPCs/Characters visible in the room
 *   - Doors/exits at the edges of the room
 *   - Walk up to something and press SPACE to interact
 */
public class RoomView extends JPanel implements KeyListener {

    /** Reference to the game state */
    private GameState state;

    /** Callback for interactions */
    private InteractionListener listener;

    /** Player position (managed by PlayerController) */
    // Note: Player position is now managed by PlayerController
    // Keeping these for backward compatibility during migration
    private int playerX = 200;
    private int playerY = 200;
    private int playerSpeed = 8;

    /** Player facing direction (0=down, 1=left, 2=right, 3=up) - managed by PlayerController */
    private int playerDirection = 0;

    /** Animation frame */
    private int animFrame = 0;

    /** Object positions in the current room */
    private Map<String, Point> objectPositions = new HashMap<>();
    
    /** Object z-coordinates for rendering order (higher z = drawn on top) */
    private Map<String, Integer> objectZCoordinates = new HashMap<>();

    /** Character positions in the current room */
    private Map<String, Point> characterPositions = new HashMap<>();

    /** Storage container positions (toy bin, laundry basket, etc.) */
    private Map<String, Point> containerPositions = new HashMap<>();

    /** Exit/door positions */
    private Map<String, Rectangle> exitZones = new HashMap<>();

    /** Positions of items dropped on the floor by player */
    private Map<String, Point> droppedItemPositions = new HashMap<>();

    /** Currently highlighted interactable */
    private String nearbyInteractable = null;
    private boolean isNearbyObject = false; // true=object, false=character

    /** Container player is currently near */
    private String nearbyContainer = null;
    
    /** Whether drop mode is currently active (disables movement) */
    private boolean dropModeActive = false;
    
    /** Whether the game is currently paused */
    private boolean gamePaused = false;

    /** Movement keys held (managed by PlayerController) */
    // Note: Movement keys are now managed by PlayerController
    private boolean upHeld, downHeld, leftHeld, rightHeld;

    /** Dialogue text to display on top of the game view */
    private String dialogueText = "";

    /** Timer for animation */
    private Timer animTimer;

    /** Renderer for drawing the room */
    private RoomRenderer renderer;
    
    /** Bottom banner for interaction prompts */
    private BottomBannerPanel bottomBanner;
    
    /** Controller for player movement and input */
    private PlayerController playerController;
    
    /** Detector for collision detection */
    private CollisionDetector collisionDetector;
    
    /** Detector for interaction detection */
    private InteractionDetector interactionDetector;
    
    /** Manager for cutscenes and animations */
    private CutsceneManager cutsceneManager;

    /** Colors */
    private static final Color FLOOR_COLOR = new Color(139, 119, 101);
    private static final Color WALL_COLOR = new Color(80, 60, 50);
    private static final Color PLAYER_COLOR = new Color(65, 105, 225);
    private static final Color PLAYER_SKIN = new Color(255, 220, 185);
    private static final Color OBJECT_COLOR = new Color(180, 140, 100);
    private static final Color NPC_COLOR = new Color(220, 100, 100);
    private static final Color EXIT_COLOR = new Color(100, 150, 100);
    private static final Color HIGHLIGHT_COLOR = new Color(255, 255, 100, 150);
    private static final Color TEXT_COLOR = Color.WHITE;

    /** Sprite sizes */
    private static final int PLAYER_SIZE = 32;
    private static final int OBJECT_SIZE = 28;
    private static final int NPC_SIZE = 32;


    /** Background image for the current room */
    private Image roomBackgroundImage = null;
    
    /** Background scale factors (for scaling object coordinates) */
    private double bgScaleX = 1.0;
    private double bgScaleY = 1.0;
    private int bgOriginalWidth = 550; // Default from roomDimensions
    private int bgOriginalHeight = 420;
    
    /** Current drawn background dimensions (for scaling calculations) */
    private int currentBgW = 550;
    private int currentBgH = -1; // Use -1 as sentinel to detect if initialized
    
    /** Previous background dimensions (for scaling player position on resize) */
    private int previousBgW = 550;
    private int previousBgH = 420;
    
    /** Walkable area boundaries for bedroom (scaled) */
    private int walkableMinX = 25;
    private int walkableMaxX = 500;
    private int walkableMinY = 25;
    private int walkableMaxY = 400;

    // ========== CUTSCENE SYSTEM ==========
    // Cutscene state is now managed by CutsceneManager
    // Keeping dogInRoom, dogX, dogY here as they're used by RoomRenderer
    
    /** Whether dog is currently present (for drawing) */
    private boolean dogInRoom = false;
    
    /** Dog's position when present */
    private int dogX = 0;
    private int dogY = 0;

    /**
     * Interface for interaction callbacks.
     */
    public interface InteractionListener {
        void onExamine(String name);
        void onPickUp(String name);
        void onTalk(String name);
        void onExit(String exitLabel);
        /**
         * Called when player presses H to drop an item.
         * @param nearbyContainer name of storage container player is near, or null if not near any
         * @param playerX player's X position for dropping at current location
         * @param playerY player's Y position for dropping at current location
         */
        void onDrop(String nearbyContainer, int playerX, int playerY);
        /**
         * Called when player presses U to use a tool or interact with an object.
         * @param objectName the object to use/interact with
         */
        void onUse(String objectName);
        /**
         * Called when player wants to give an item to a character (like bone to dog).
         * @param characterName the character to give to
         */
        void onGiveItem(String characterName);
        void onSlide(String objectName);
    }

    /**
     * Creates a new RoomView.
     */
    public RoomView(GameState state) {
        this.state = state;

        setBackground(Color.BLACK); // Black background for areas without room image
        setPreferredSize(new Dimension(550, 420));
        setMinimumSize(new Dimension(400, 300));
        // Allow scaling while maintaining aspect ratio
        setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        setFocusable(true);

        addKeyListener(this);

        // Load images (only once - static cache)
        RoomImageManager.loadImages();

        // Load room background
        roomBackgroundImage = RoomImageManager.loadRoomBackground(state);
        if (roomBackgroundImage != null) {
            updatePreferredSizeFromBackground();
        }
        
        // Initialize renderer
        renderer = new RoomRenderer(this);
        
        // Initialize player controller
        playerController = new PlayerController(this);
        
        // Initialize collision detector
        collisionDetector = new CollisionDetector(this);
        
        // Initialize interaction detector
        interactionDetector = new InteractionDetector(this, collisionDetector);
        
        // Initialize cutscene manager
        cutsceneManager = new CutsceneManager(this);

        // Animation timer
        animTimer = new Timer(50, e -> {
            if (cutsceneManager != null && cutsceneManager.isCutsceneActive()) {
                cutsceneManager.updateCutscene();
            } else if (cutsceneManager != null && cutsceneManager.isSlideAnimActive()) {
                cutsceneManager.updateSlideAnimation();
            } else {
                playerController.updatePlayer();
            }
            animFrame++;
            repaint();
        });
        animTimer.start();

        // Re-setup room when component is resized (fixes initial positioning)
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                // Calculate new background dimensions
                int w = getWidth();
                int h = getHeight();
                int dialogueHeight = dialogueText != null && !dialogueText.isEmpty() ? 80 : 0;
                int newBgW = w;
                int newBgH = h - dialogueHeight;
                
                if (roomBackgroundImage != null && state != null && state.getCurrentLocation() != null) {
                    String locationName = state.getCurrentLocation();
                    if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    int imgW = roomBackgroundImage.getWidth(null);
                    int imgH = roomBackgroundImage.getHeight(null);
                    if (imgW > 0 && imgH > 0) {
                        double aspectRatio = (double) imgH / imgW;
                        newBgW = w;
                        newBgH = (int)(w * aspectRatio);
                        if (newBgH > h - dialogueHeight) {
                            newBgH = h - dialogueHeight;
                            newBgW = (int)(newBgH / aspectRatio);
                            }
                        }
                    }
                }
                
                // Scale player position proportionally if background size changed
                // Check if previous dimensions were initialized (not at default values)
                boolean wasInitialized = (previousBgW != 550 || previousBgH != 420);
                
                if (wasInitialized && previousBgW > 0 && previousBgH > 0 && 
                    (newBgW != previousBgW || newBgH != previousBgH)) {
                    // Calculate scale factors
                    double scaleX = (double) newBgW / previousBgW;
                    double scaleY = (double) newBgH / previousBgH;
                    
                    // Get dialogue height for Y offset
                    int oldDialogueHeight = dialogueText != null && !dialogueText.isEmpty() ? 80 : 0;
                    
                    // Scale player position relative to background
                    // Player position is relative to the background, not the component
                    int currentPlayerX = playerController != null ? playerController.getPlayerX() : playerX;
                    int currentPlayerY = playerController != null ? playerController.getPlayerY() : playerY;
                    int relativeX = currentPlayerX; // X is already relative to background (starts at 0)
                    int relativeY = currentPlayerY - oldDialogueHeight; // Y needs to account for dialogue offset
                    
                    int newPlayerX = (int)(relativeX * scaleX);
                    int newPlayerY = dialogueHeight + (int)(relativeY * scaleY);
                    if (playerController != null) {
                        playerController.setPlayerX(newPlayerX);
                        playerController.setPlayerY(newPlayerY);
                    } else {
                        playerX = newPlayerX;
                        playerY = newPlayerY;
                    }
                } else {
                    // Check if player is at default position (first resize)
                    int currentPlayerX = playerController != null ? playerController.getPlayerX() : playerX;
                    int currentPlayerY = playerController != null ? playerController.getPlayerY() : playerY;
                    if (currentPlayerX == 200 && currentPlayerY == 200) {
                // Center player in room on first resize
                    int scaledPlayerSize = PLAYER_SIZE;
                        if (state != null && state.getCurrentLocation() != null && bgScaleX > 0) {
                            String locationName = state.getCurrentLocation();
                            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                        scaledPlayerSize = (int)(PLAYER_SIZE * bgScaleX);
                    }
                        }
                        int newPlayerX = newBgW / 2 - scaledPlayerSize / 2;
                        int newPlayerY = dialogueHeight + newBgH / 2;
                        if (playerController != null) {
                            playerController.setPlayerX(newPlayerX);
                            playerController.setPlayerY(newPlayerY);
                        } else {
                            playerX = newPlayerX;
                            playerY = newPlayerY;
                        }
                    }
                }
                
                // Update previous dimensions for next resize (initialize if first time)
                previousBgW = newBgW;
                previousBgH = newBgH;
                
                // Update scale factors immediately so they're available for drawing
                // This prevents lag between position update and visual update
                if (state != null && state.getCurrentLocation() != null) {
                    String locationName = state.getCurrentLocation();
                    if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    if (bgOriginalWidth > 0 && bgOriginalHeight > 0) {
                        bgScaleX = (double) newBgW / bgOriginalWidth;
                        bgScaleY = (double) newBgH / bgOriginalHeight;
                    } else {
                        bgScaleX = (double) newBgW / 550.0; // Default original width
                        bgScaleY = (double) newBgH / 420.0; // Default original height
                    }
                    if (bgScaleX <= 0) bgScaleX = 1.0;
                    if (bgScaleY <= 0) bgScaleY = 1.0;
                    }
                }
                
                // Also update currentBgW and currentBgH immediately
                currentBgW = newBgW;
                currentBgH = newBgH;
                
                setupRoom();
                repaint(); // Force immediate repaint to show updated position
            }
        });

    }


    /**
     * Gets loaded image for an object, or null if not found.
     * Delegates to RoomImageManager.
     */
    Image getObjectImage(GameObject obj) {
        return RoomImageManager.getObjectImage(obj, state);
    }
    

    /**
     * Sets the interaction listener.
     */
    public void setInteractionListener(InteractionListener listener) {
        this.listener = listener;
    }
    
    /**
     * Sets the bottom banner panel for displaying interaction prompts.
     */
    public void setBottomBanner(BottomBannerPanel bottomBanner) {
        this.bottomBanner = bottomBanner;
        if (renderer != null) {
            renderer.setBottomBanner(bottomBanner);
        }
    }

    /**
     * Updates with new game state.
     */
    public void updateState(GameState newState) {
        this.state = newState;
        loadRoomBackground();
        setupRoom();
        repaint();
    }

    /**
     * Called when location changes - resets positions.
     */
    public void onLocationChanged() {
        // Calculate scaled player size for initial positioning
        int scaledPlayerSize = PLAYER_SIZE;
        if (state != null && state.getCurrentLocation() != null && bgScaleX > 0) {
            String locationName = state.getCurrentLocation();
                        if (RoomCoordinateManager.hasCoordinates(locationName)) {
            scaledPlayerSize = (int)(PLAYER_SIZE * bgScaleX);
            }
        }
        
        int newPlayerX = getWidth() / 2 - scaledPlayerSize / 2;
        int newPlayerY = getHeight() / 2;
        if (playerController != null) {
            playerController.setPlayerX(newPlayerX);
            playerController.setPlayerY(newPlayerY);
        } else {
            playerX = newPlayerX;
            playerY = newPlayerY;
        }
        
        // Check if initial position collides with furniture and find a safe position if needed
        int currentPlayerX = playerController != null ? playerController.getPlayerX() : playerX;
        int currentPlayerY = playerController != null ? playerController.getPlayerY() : playerY;
        Rectangle initialRect = new Rectangle(currentPlayerX, currentPlayerY, scaledPlayerSize, scaledPlayerSize);
        if (collisionDetector != null && collisionDetector.wouldCollideWithFurniture(initialRect)) {
            // PlayerController will handle finding safe position in updatePlayer()
        }
        
        // Dog only visible if in the same location as the player
        // (dogInRoom state is controlled by GameState)
        
        loadRoomBackground();
        setupRoom();
        repaint();
    }

    /**
     * Loads the background image for the current room.
     */
    private void loadRoomBackground() {
        roomBackgroundImage = null;
        
        if (state == null) return;
        
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return;
        
        String locationName = loc.getName();
        
        // For rooms with coordinates, check coordinates file first for background imagePath
        if (RoomCoordinateManager.hasCoordinates(locationName)) {
            // Try loading from coordinates (now supports both locations.json and separate files)
            RoomCoordinateManager.loadCoordinates(locationName);
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                // Get background imagePath from roomDimensions via RoomCoordinateManager
                String imagePath = RoomCoordinateManager.getBackgroundImagePath(locationName);
                if (imagePath != null && !imagePath.isEmpty()) {
                    // Remove leading slash if present
                    String path = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
                    URL url = getClass().getResource("/" + path);
                    if (url != null) {
                        roomBackgroundImage = new ImageIcon(url).getImage();
                        // Set preferred size to match background image dimensions
                        updatePreferredSizeFromBackground();
                        return;
                    }
                }
            }
            // Fallback to default bedroom_background.png
            URL url = getClass().getResource("/images/bedroom/bedroom_background.png");
            if (url != null) {
                roomBackgroundImage = new ImageIcon(url).getImage();
                // Set preferred size to match background image dimensions
                updatePreferredSizeFromBackground();
            }
        } else {
            // For other locations, try to use the location's imagePath if specified
            String imagePath = loc.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                // Remove leading slash if present, ensure it starts with "images/"
                if (imagePath.startsWith("/")) {
                    imagePath = imagePath.substring(1);
                }
                if (!imagePath.startsWith("images/")) {
                    imagePath = "images/" + imagePath;
                }
                URL url = getClass().getResource("/" + imagePath);
                if (url != null) {
                    roomBackgroundImage = new ImageIcon(url).getImage();
                }
            }
        }
    }

    /**
     * Updates the preferred size to match the background image dimensions.
     */
    private void updatePreferredSizeFromBackground() {
        if (roomBackgroundImage == null) return;
        
        Location loc = state != null ? state.getCurrentLocationObject() : null;
        if (loc == null) return;
        
        String locationName = loc.getName();
        boolean hasCoordinates = RoomCoordinateManager.hasCoordinates(locationName);
        
        if (hasCoordinates) {
            // Load coordinates to get reference width (auto-detects room name)
            int originalWidth = RoomCoordinateManager.loadCoordinates(locationName);
            if (originalWidth > 0) {
                bgOriginalWidth = originalWidth;
            }
            
            int imgW = roomBackgroundImage.getWidth(null);
            int imgH = roomBackgroundImage.getHeight(null);
            if (imgW > 0 && imgH > 0) {
                // Use reference width from JSON and calculate height from image aspect ratio
                bgOriginalHeight = (int)((double)bgOriginalWidth * imgH / imgW);
                setPreferredSize(new Dimension(bgOriginalWidth, bgOriginalHeight));
                // Allow scaling while maintaining aspect ratio - don't lock maximum size
                setMinimumSize(new Dimension(bgOriginalWidth, bgOriginalHeight));
                // Maximum size allows scaling up
                setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
                // Trigger parent to revalidate if needed
                if (getParent() != null) {
                    SwingUtilities.invokeLater(() -> {
                        getParent().revalidate();
                    });
                }
            }
        }
    }

    /**
     * Sets up object/character/exit positions for the current room.
     */
    private void setupRoom() {
        objectPositions.clear();
        objectZCoordinates.clear();
        characterPositions.clear();
        containerPositions.clear();
        exitZones.clear();
        droppedItemPositions.clear();

        if (state == null) return;

        Location loc = state.getCurrentLocationObject();
        if (loc == null) return;
        
        // Load background if not already loaded
        if (roomBackgroundImage == null) {
            loadRoomBackground();
        }

        int w = getWidth() > 0 ? getWidth() : 500;
        int h = getHeight() > 0 ? getHeight() : 400;

        String locationName = loc.getName();
        boolean hasCoordinates = RoomCoordinateManager.hasCoordinates(locationName);
        
        // For rooms with coordinates, load them first (needed for scale calculation)
        if (hasCoordinates) {
            RoomCoordinateManager.loadCoordinates(locationName);
            int originalWidth = RoomCoordinateManager.getOriginalWidth(locationName);
            if (originalWidth > 0) {
                bgOriginalWidth = originalWidth;
            }
        }
        
        // For rooms with coordinates, calculate background scale factors
        if (hasCoordinates && roomBackgroundImage != null) {
            // Calculate height from image aspect ratio based on reference width
            int imgW = roomBackgroundImage.getWidth(null);
            int imgH = roomBackgroundImage.getHeight(null);
            if (imgW > 0 && imgH > 0) {
                bgOriginalHeight = (int)((double)bgOriginalWidth * imgH / imgW);
                } else {
                    // Image not loaded yet, use fallback height based on aspect ratio
                    // Default aspect ratio for bedroom is approximately 0.76 (420/550)
                    if (bgOriginalHeight <= 0 && bgOriginalWidth > 0) {
                        bgOriginalHeight = (int)(bgOriginalWidth * 0.76); // Fallback aspect ratio
                    }
                }
            
            // Calculate dialogue height for proper scaling
            int dialogueHeight = 0;
            if (dialogueText != null && !dialogueText.isEmpty()) {
                Font dialogueFont = new Font("Monospaced", Font.BOLD, 16);
                FontMetrics dialogueHeightFm = getFontMetrics(dialogueFont);
                String[] lines = dialogueText.split("\n");
                int textHeight = dialogueHeightFm.getHeight() * lines.length;
                int padding = 15;
                dialogueHeight = textHeight + padding * 2 + 20;
            }
            
            // Calculate scale factors for walkable area (based on actual background size, not full component height)
            // Background is drawn with height (h - dialogueHeight), so scale should be based on that
            int bgHeight = h - dialogueHeight;
            double tempScaleX = bgOriginalWidth > 0 ? (double)w / bgOriginalWidth : 1.0;
            double tempScaleY = bgOriginalHeight > 0 ? (double)bgHeight / bgOriginalHeight : 1.0;
            if (tempScaleX <= 0) tempScaleX = 1.0;
            if (tempScaleY <= 0) tempScaleY = 1.0;
            
            // Load and scale walkable area boundaries from location file
            try {
                // Try loading from location file (modular format)
                JsonObject json = null;
                String normalizedName = locationName.toLowerCase().replace(" ", "_");
                try {
                    // Try individual location file first
                    String locationFilePath = "data/locations/" + normalizedName + ".json";
                    FileReader reader = new FileReader(locationFilePath);
                    Gson gson = new Gson();
                    JsonObject location = gson.fromJson(reader, JsonObject.class);
                    reader.close();
                    
                    // Extract coordinates from location
                    if (location.has("coordinates")) {
                        json = location.getAsJsonObject("coordinates");
                    }
                } catch (Exception e) {
                    // Fallback: try old separate coordinate file (backward compatibility)
                    String filePath = "data/" + normalizedName + "_coordinates.json";
                    FileReader reader = new FileReader(filePath);
                    Gson gson = new Gson();
                    json = gson.fromJson(reader, JsonObject.class);
                    reader.close();
                }
                
                if (json != null && json.has("walkableArea")) {
                    JsonObject walkable = json.getAsJsonObject("walkableArea");
                    int origMinX = walkable.has("minX") ? walkable.get("minX").getAsInt() : 0;
                    // maxX can be a number, "width" to reference room width, or "width-N" to subtract N from width
                    int origMaxX = bgOriginalWidth;
                    if (walkable.has("maxX")) {
                        JsonElement maxXElement = walkable.get("maxX");
                        if (maxXElement.isJsonPrimitive() && maxXElement.getAsJsonPrimitive().isString()) {
                            String maxXStr = maxXElement.getAsString();
                            if (maxXStr.equals("width")) {
                                origMaxX = bgOriginalWidth;
                            } else if (maxXStr.startsWith("width-")) {
                                // Support expressions like "width-50" to subtract from width
                                try {
                                    int offset = Integer.parseInt(maxXStr.substring(6));
                                    origMaxX = bgOriginalWidth - offset;
                                } catch (NumberFormatException e) {
                                    origMaxX = bgOriginalWidth;
                                }
                            } else {
                                origMaxX = Integer.parseInt(maxXStr);
                            }
                        } else {
                            origMaxX = maxXElement.getAsInt();
                        }
                    }
                    // Validate that bgOriginalWidth is set - if it was 0, we need to recalculate origMaxX
                    if (bgOriginalWidth <= 0) {
                        bgOriginalWidth = 550; // Fallback default
                        // Always recalculate origMaxX if it was calculated from a "width-" expression
                        if (walkable.has("maxX") && walkable.get("maxX").isJsonPrimitive() && walkable.get("maxX").getAsJsonPrimitive().isString()) {
                            String maxXStr = walkable.get("maxX").getAsString();
                            if (maxXStr.startsWith("width-")) {
                                try {
                                    int offset = Integer.parseInt(maxXStr.substring(6));
                                    origMaxX = bgOriginalWidth - offset;
                                } catch (NumberFormatException e) {
                                    origMaxX = bgOriginalWidth;
                                }
                            } else if (maxXStr.equals("width")) {
                                origMaxX = bgOriginalWidth;
                            }
                        } else if (origMaxX <= 0) {
                            // If origMaxX is invalid, use fallback
                            origMaxX = bgOriginalWidth - 50; // Default offset
                        }
                    }
                    int origMinY = walkable.has("minY") ? walkable.get("minY").getAsInt() : 50;
                    // maxY can be a number, "height" to reference room height, or "height-N" to subtract N from height
                    int origMaxY = bgOriginalHeight;
                    if (walkable.has("maxY")) {
                        JsonElement maxYElement = walkable.get("maxY");
                        if (maxYElement.isJsonPrimitive() && maxYElement.getAsJsonPrimitive().isString()) {
                            String maxYStr = maxYElement.getAsString();
                            if (maxYStr.equals("height")) {
                                origMaxY = bgOriginalHeight;
                            } else if (maxYStr.startsWith("height-")) {
                                // Support expressions like "height-15" to subtract from height
                                try {
                                    int offset = Integer.parseInt(maxYStr.substring(7));
                                    origMaxY = bgOriginalHeight - offset;
                                } catch (NumberFormatException e) {
                                    origMaxY = bgOriginalHeight;
                                }
                            } else {
                                origMaxY = Integer.parseInt(maxYStr);
                            }
                        } else {
                            origMaxY = maxYElement.getAsInt();
                        }
                    }
                    // Validate that bgOriginalHeight is set - if it was 0, we need to recalculate origMaxY
                    if (bgOriginalHeight <= 0) {
                        bgOriginalHeight = 420; // Fallback default
                        // Always recalculate origMaxY if it was calculated from a "height-" expression
                        if (walkable.has("maxY") && walkable.get("maxY").isJsonPrimitive() && walkable.get("maxY").getAsJsonPrimitive().isString()) {
                            String maxYStr = walkable.get("maxY").getAsString();
                            if (maxYStr.startsWith("height-")) {
                                try {
                                    int offset = Integer.parseInt(maxYStr.substring(7));
                                    origMaxY = bgOriginalHeight - offset;
                                } catch (NumberFormatException e) {
                                    origMaxY = bgOriginalHeight;
                                }
                            } else if (maxYStr.equals("height")) {
                                origMaxY = bgOriginalHeight;
                            }
                        } else if (origMaxY <= 0) {
                            // If origMaxY is invalid, use fallback
                            origMaxY = bgOriginalHeight - 15; // Default offset
                        }
                    }
                    
                    // Scale walkable area boundaries using temporary scale factors
                    // Boundaries are relative to the background (which starts at dialogueHeight)
                    walkableMinX = (int)(origMinX * tempScaleX);
                    walkableMaxX = (int)(origMaxX * tempScaleX);
                    walkableMinY = (int)(origMinY * tempScaleY);
                    walkableMaxY = (int)(origMaxY * tempScaleY);
                } else {
                    // JSON loaded but no walkableArea section - use defaults
                    walkableMinX = 25;
                    walkableMaxX = w - PLAYER_SIZE - 25;
                    walkableMinY = 25;
                    walkableMaxY = bgHeight - PLAYER_SIZE - 65;
                }
            } catch (Exception e) {
                // Use defaults if loading fails
                // Recalculate dialogue height for fallback
                int fallbackDialogueHeight = 0;
                if (dialogueText != null && !dialogueText.isEmpty()) {
                    Font dialogueFont = new Font("Monospaced", Font.BOLD, 16);
                    FontMetrics dialogueHeightFm = getFontMetrics(dialogueFont);
                    String[] lines = dialogueText.split("\n");
                    int textHeight = dialogueHeightFm.getHeight() * lines.length;
                    int padding = 15;
                    fallbackDialogueHeight = textHeight + padding * 2 + 20;
                }
                int defaultBgHeight = h - fallbackDialogueHeight;
                walkableMinX = 25;
                walkableMaxX = w - PLAYER_SIZE - 25;
                walkableMinY = 25;
                walkableMaxY = defaultBgHeight - PLAYER_SIZE - 65;
            }
        }
        
        // For rooms with coordinates, use coordinates from JSON file (furniture/scatteredItems)
        if (hasCoordinates) {
            
        // DEBUG: Print objects being processed
        System.out.println("=== DEBUG: RoomView.setupRoom() - Processing " + loc.getObjects().size() + " objects ===");
        
        for (GameObject obj : loc.getObjects()) {
                String name = obj.getName();
                
                // Skip hidden containers - they shouldn't be displayed
                if (obj.getAttributes() != null && obj.getAttributes().contains("hidden")) {
                    System.out.println("  DEBUG: Skipping hidden container: " + name);
                    continue;
                }
                
                // Dog mess objects are now handled the same way as normal hidden objects:
                // - They stay in the container even after being revealed
                // - If they're in the location's objects list (which we're iterating over), they've been revealed
                // - So we display them like any other object - no special skip logic needed
                
                // Store UNSCALED coordinates - they will be scaled in paintComponent() based on current window size
                Point coords = RoomCoordinateManager.getCoordinatesUnscaled(locationName, name);
                
                // Debug bedroom_phone specifically
                if (name.equalsIgnoreCase("bedroom_phone")) {
                    System.out.println("  DEBUG: bedroom_phone found in objects, coords: " + coords + ", locationName: " + locationName);
                }
                
                if (coords != null) {
                    // Load z-coordinate if available
                    Integer z = RoomCoordinateManager.getObjectZ(locationName, name);
                    if (z != null) {
                        objectZCoordinates.put(name, z);
                    }
                    
                    if (isStorageContainer(obj)) {
                        containerPositions.put(name, coords);
                        if (name.equalsIgnoreCase("bedroom_phone")) {
                            System.out.println("  DEBUG: bedroom_phone added to containerPositions");
                        }
                    } else {
                        objectPositions.put(name, coords);
                        if (name.equalsIgnoreCase("bedroom_phone")) {
                            System.out.println("  DEBUG: bedroom_phone added to objectPositions at " + coords);
                        }
                    }
                } else if (name.equalsIgnoreCase("bedroom_phone")) {
                    System.out.println("  DEBUG: bedroom_phone coordinates NOT found!");
                }
                // If coordinates not found, object won't be positioned/displayed
                // This is expected for objects without coordinates defined
            }
        } else {
            // For other rooms, use original positioning logic
            Point tablePos = new Point(w / 2 + 30, h / 2 - 20);
            int tableSize = OBJECT_SIZE * 2;
            
        for (GameObject obj : loc.getObjects()) {
            String name = obj.getName().toLowerCase();
            boolean slidIn = obj.getAttributes().contains("slid-in");
            int x, y;
                
            if (name.equals("chair left")) {
                x = slidIn ? tablePos.x - 5 : tablePos.x - 25;
                y = tablePos.y + tableSize/2 - 10;
            } else if (name.equals("chair right")) {
                x = slidIn ? tablePos.x + tableSize - 15 : tablePos.x + tableSize + 5;
                y = tablePos.y + tableSize/2 - 10;
            } else if (name.equals("chair top")) {
                x = tablePos.x + tableSize/2 - 10;
                y = slidIn ? tablePos.y - 5 : tablePos.y - 25;
            } else if (name.equals("chair bottom")) {
                x = tablePos.x + tableSize/2 - 10;
                y = slidIn ? tablePos.y + tableSize - 15 : tablePos.y + tableSize + 5;
            } else if (name.contains("desk") && !name.contains("chair")) {
                x = w - 100; y = 60;
            } else if (name.contains("drawer")) {
                    x = 40 + OBJECT_SIZE * 3 + 10; y = 35;
            } else if (name.contains("wardrobe")) {
                    x = w - 110; y = h / 2 - 30;
            } else if (name.contains("nightstand")) {
                    x = 40 + OBJECT_SIZE * 3 + 80; y = 50;
            } else if (name.contains("lamp")) {
                    x = 40 + OBJECT_SIZE * 3 + 85; y = 35;
            } else if (name.contains("window")) {
                    x = w / 2 - 20; y = 25;
            } else if (name.contains("mat")) {
                    x = w / 2 - 15; y = h - 100;
            } else if (name.contains("trash")) {
                    x = 40; y = h - 100;
            } else if (name.contains("coffee table")) {
                    x = w / 2; y = h / 2;
            } else {
                Random r = new Random((loc.getName() + obj.getName()).hashCode());
                    x = 60 + r.nextInt(w - 140);
                    y = 80 + r.nextInt(h - 180);
                }
                
                if (isStorageContainer(obj)) {
                    containerPositions.put(obj.getName(), new Point(x, y));
                } else {
                    objectPositions.put(obj.getName(), new Point(x, y));
                }
            }
        }

        // Place characters - each based on own name hash
        // Skip Mom if she's not actually present (she appears via cutscene)
        int i = 0;
        for (String charName : loc.getCharacters()) {
            // Don't add Mom to character positions if she's not actually present
            // Mom appears via cutscene, not as a regular character
            if (charName.equalsIgnoreCase("Mom") && (state == null || !state.isMomPresent())) {
                continue;
            }
            Random charRand = new Random((loc.getName() + charName).hashCode());
            int x = 80 + (i * 100) % (w - 160);
            int y = 60 + charRand.nextInt(100);
            characterPositions.put(charName, new Point(x, y));
            i++;
        }

        // Place exits - use coordinate-defined zones if available, otherwise use default positions
        List<LocationConnection> connections = loc.getConnections();
        
        // Check if room has coordinate-defined exit zones
        if (hasCoordinates) {
            // Calculate scale factors if not already set (needed for exit zone scaling)
            double scaleX = bgScaleX > 0 ? bgScaleX : 1.0;
            double scaleY = bgScaleY > 0 ? bgScaleY : 1.0;
            
            // If scale factors aren't set yet, calculate them from background image
            if (scaleX <= 0 || scaleY <= 0 || scaleX == 1.0 || scaleY == 1.0) {
                if (roomBackgroundImage != null && bgOriginalWidth > 0) {
                    int imgW = roomBackgroundImage.getWidth(null);
                    int imgH = roomBackgroundImage.getHeight(null);
                    if (imgW > 0 && imgH > 0) {
                        int bgOriginalHeight = (int)((double)bgOriginalWidth * imgH / imgW);
                        if (bgOriginalHeight > 0) {
                            // Estimate background size (will be refined in paintComponent)
                            int estimatedBgW = w;
                            int estimatedBgH = h;
                            double aspectRatio = (double) imgH / imgW;
                            estimatedBgH = (int)(w * aspectRatio);
                            if (estimatedBgH > h) {
                                estimatedBgH = h;
                                estimatedBgW = (int)(estimatedBgH / aspectRatio);
                            }
                            double newScaleX = (double) estimatedBgW / bgOriginalWidth;
                            double newScaleY = (double) estimatedBgH / bgOriginalHeight;
                            if (newScaleX > 0 && newScaleY > 0) {
                                scaleX = newScaleX;
                                scaleY = newScaleY;
                            }
                        }
                    }
                }
            }
            
            // Only use coordinate-defined exit zones if scale factors are valid
            if (scaleX > 0 && scaleY > 0) {
                Map<String, Rectangle> coordExitZones = RoomCoordinateManager.getExitZones(locationName, scaleX, scaleY);
                if (!coordExitZones.isEmpty()) {
                    // Use coordinate-defined exit zones, matching by connection label
                    boolean foundAny = false;
                    for (LocationConnection conn : connections) {
                        Rectangle zone = coordExitZones.get(conn.getLabel());
                        if (zone != null && zone.width > 0 && zone.height > 0) {
                            exitZones.put(conn.getLabel(), zone);
                            foundAny = true;
                        }
                    }
                    // If we found at least one valid coordinate-defined exit, use them (and skip default placement)
                    if (foundAny) {
                        return; // Exit early, using coordinate-defined zones
                    }
                    // If coordinate-defined zones exist but none matched, fall through to default placement
                }
            }
        }
        
        // Default exit placement at edges - aligned with walls
        int wallThickness = 20;
        int bottomWall = 50;
        int exitIndex = 0;
        for (LocationConnection conn : connections) {
            Rectangle zone;
            switch (exitIndex % 4) {
                case 0: // Top - in the top wall
                    zone = new Rectangle(w / 2 - 40, 0, 80, wallThickness);
                    break;
                case 1: // Right - in the right wall
                    zone = new Rectangle(w - wallThickness, h / 2 - 60, wallThickness, 80);
                    break;
                case 2: // Bottom - in the bottom wall (thicker wall)
                    zone = new Rectangle(w / 2 - 40, h - bottomWall, 80, bottomWall);
                    break;
                default: // Left - in the left wall
                    zone = new Rectangle(0, h / 2 - 60, wallThickness, 80);
                    break;
            }
            exitZones.put(conn.getLabel(), zone);
            exitIndex++;
        }
    }

    /**
     * Updates player position based on held keys.
     */
    // Player control methods moved to PlayerController

    /**
     * Checks if a rectangle would collide with any furniture in the room.
     * Delegates to CollisionDetector.
     */
    boolean wouldCollideWithFurniture(Rectangle rect) {
        return collisionDetector != null && collisionDetector.wouldCollideWithFurniture(rect);
    }

    /**
     * Checks if an object is pickable by looking it up in the current location.
     */
    boolean isObjectPickable(String objectName) {
        if (state == null || state.getCurrentLocationObject() == null) {
            return false;
        }
        GameObject obj = state.getCurrentLocationObject().getObject(objectName);
        return obj != null && obj.isPickable();
    }

    /**
     * Gets the bounding rectangle for an object at a given position.
     * Delegates to CollisionDetector.
     */
    Rectangle getObjectBounds(String objectName, Point position) {
        return collisionDetector != null ? collisionDetector.getObjectBounds(objectName, position) : new Rectangle(position.x, position.y, OBJECT_SIZE, OBJECT_SIZE);
    }

    // ========== CUTSCENE METHODS ==========
    // Delegated to CutsceneManager
    
    /**
     * Starts Mom's inspection cutscene.
     * @param dialogue The dialogue Mom will say
     * @param onDialogueShow Callback to show dialogue popup
     */
    public void startMomCutscene(String dialogue, Runnable onDialogueShow) {
        if (cutsceneManager != null) {
            cutsceneManager.startMomCutscene(dialogue, onDialogueShow);
        }
    }
    
    /**
     * Starts Dog entering cutscene.
     * @param onComplete Callback when dog is in position
     */
    public void startDogEnterCutscene(Runnable onComplete) {
        if (cutsceneManager != null) {
            cutsceneManager.startDogEnterCutscene(onComplete);
        }
    }
    
    /**
     * Starts Dog leaving cutscene.
     * @param onComplete Callback when dog has left
     */
    public void startDogLeaveCutscene(Runnable onComplete) {
        if (cutsceneManager != null) {
            cutsceneManager.startDogLeaveCutscene(onComplete);
        }
    }
    
    /**
     * Called when dialogue popup is dismissed.
     */
    public void dismissDialogue() {
        if (cutsceneManager != null) {
            cutsceneManager.dismissDialogue();
        }
    }
    
    /**
     * Returns whether a cutscene is active.
     */
    public boolean isCutsceneActive() {
        return cutsceneManager != null && cutsceneManager.isCutsceneActive();
    }

    // ========== SLIDE ANIMATION ==========
    
    public void startSlideAnimation(String objectName, Runnable onComplete) {
        if (cutsceneManager != null) {
            cutsceneManager.startSlideAnimation(objectName, onComplete);
        }
    }
    
    /**
     * Returns whether dog is currently in the room.
     */
    public boolean isDogInRoom() {
        return dogInRoom;
    }
    
    /**
     * Checks if player is near the dog (for giving items).
     */
    public boolean isNearDog() {
        return interactionDetector != null ? interactionDetector.isNearDog() : false;
    }
    
    /**
     * Sets dog in room status (for when dog leaves via game logic).
     */
    public void setDogInRoom(boolean inRoom) {
        this.dogInRoom = inRoom;
    }
    
    /**
     * Sets dog X position.
     */
    public void setDogX(int x) {
        this.dogX = x;
    }
    
    /**
     * Sets dog Y position.
     */
    public void setDogY(int y) {
        this.dogY = y;
    }
    
    /**
     * Gets the cutscene dialogue.
     */
    public String getCutsceneDialogue() {
        return cutsceneManager != null ? cutsceneManager.getCutsceneDialogue() : "";
    }

    /**
     * Checks if an object is a storage container.
     */
    private boolean isStorageContainer(GameObject obj) {
        if (obj.getAttributes() == null) return false;
        return obj.getAttributes().contains("storage") || obj.getAttributes().contains("container");
    }

    /**
     * Checks if an object is slidable furniture.
     */
    boolean isSlidableFurniture(String objectName) {
        if (state == null) return false;
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return false;
        GameObject obj = loc.getObject(objectName);
        if (obj == null) return false;
        return obj.getAttributes().contains("slidable") && !obj.getAttributes().contains("slid-in");
    }

    /**
     * Checks if an object needs a cleaning tool (non-pickable with mess/dirt/stain attributes).
     */
    boolean needsCleaningTool(String objectName) {
        if (state == null) return false;
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return false;
        
        GameObject obj = loc.getObject(objectName);
        if (obj == null) return false;
        
        // Must be non-pickable and have mess, dirt, or stain attributes
        if (obj.isPickable()) return false;
        if (obj.getAttributes() == null) return false;
        
        return obj.getAttributes().contains("mess") || 
               obj.getAttributes().contains("dirt") || 
               obj.getAttributes().contains("stain");
    }
    
    /**
     * Checks if the player has a broom in inventory.
     */
    boolean hasBroom() {
        if (state == null || state.getInventory() == null) return false;
        for (String item : state.getInventory().getItems()) {
            if (item != null && item.toLowerCase().contains("broom")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if an object can be used directly (like phone).
     */
    private boolean canBeUsed(String objectName) {
        if (state == null) return false;
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return false;
        
        GameObject obj = loc.getObject(objectName);
        if (obj == null) return false;
        
        // Phone can be used (can be named "phone" or "bedroom_phone" or any location_phone)
        String nameLower = objectName.toLowerCase();
        if (nameLower.equals("phone") || nameLower.endsWith("_phone")) return true;
        
        // Check if object has "electronic" or "hint" attributes (things that can be used)
        if (obj.getAttributes() != null) {
            return obj.getAttributes().contains("electronic") || obj.getAttributes().contains("hint");
        }
        
        return false;
    }

    boolean isFurniture(String objectName) {
        if (state == null) return false;
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return false;
        GameObject obj = loc.getObject(objectName);
        return obj != null && obj.getAttributes() != null && obj.getAttributes().contains("furniture");
    }

    /**
     * Checks if an object is a lock.
     */
    boolean isLock(String objectName) {
        if (state == null) return false;
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return false;
        GameObject obj = loc.getObject(objectName);
        if (obj == null) return false;
        if (obj.getAttributes() == null) return false;
        return obj.getAttributes().contains("lock");
    }

    /**
     * Checks if the player has a key in inventory.
     */
    boolean hasKey() {
        if (state == null || state.getInventory() == null) return false;
        for (String itemName : state.getInventory().getItems()) {
            if (itemName.toLowerCase().contains("key")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if player is near any interactable.
     * Prioritizes objects in the direction the player is facing.
     * Uses extended range when a key is held in the direction of the object.
     */
    void checkNearbyInteractables() {
        if (interactionDetector != null) {
            interactionDetector.checkNearbyInteractables();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Delegate rendering to RoomRenderer
        if (renderer != null) {
            renderer.render(g, getWidth(), getHeight());
        }
    }

    /**
     * Gets the exit the player is near, if any.
     */
    String getNearbyExit() {
        return interactionDetector != null ? interactionDetector.getNearbyExit() : null;
    }

    /**
     * Checks if player is near an exit and triggers it.
     */
    void checkExitInteraction() {
        if (interactionDetector != null) {
            interactionDetector.checkExitInteraction();
        }
    }

    /**
     * Draws an object sprite based on its GameObject properties.
     *
     * @param graphics the graphics context to draw on
     * @param x the x position
     * @param y the y position
     * @param obj the GameObject to draw
     */
    private void drawObject(Graphics2D graphics, int x, int y, GameObject obj) {
        String objectName = obj != null ? obj.getName() : "";
        // Try custom image first (checks imagePath from object)
        Image img = getObjectImage(obj);
        if (img != null) {
            int width, height;
            // Check if we're in bedroom/kitchen and have width info from coordinates
            int displayWidth = -1;
            if (state != null && state.getCurrentLocation() != null) {
                String locationName = state.getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    displayWidth = RoomCoordinateManager.getObjectWidth(locationName, objectName, bgScaleX);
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
            graphics.drawImage(img, x, y, width, height, null);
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
     *
     * @param graphics the graphics context to draw on
     * @param x the x position
     * @param y the y position
     * @param containerObj the GameObject container to draw
     */
    private void drawContainer(Graphics2D graphics, int x, int y, GameObject containerObj) {
        String containerName = containerObj != null ? containerObj.getName() : "";
        // Try custom image first (checks imagePath from object)
        Image img = getObjectImage(containerObj);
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
     *
     * @param graphics the graphics context to draw on
     * @param x the x position
     * @param y the y position
     * @param characterName the name of the character (used to determine color/style)
     */
    private void drawNPC(Graphics2D graphics, int x, int y, String characterName) {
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
            img = getObjectImage(charObj);
        } else {
            // Fallback: create temp object for image lookup
            GameObject tempObj = new GameObject(characterName, "", false);
            img = getObjectImage(tempObj);
        }
        
        if (img != null) {
            graphics.drawImage(img, x, y, NPC_SIZE, NPC_SIZE, null);
            graphics.setColor(TEXT_COLOR);
            graphics.setFont(new Font("Monospaced", Font.BOLD, 10));
            graphics.drawString(characterName, x, y + NPC_SIZE + 12);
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
            headColor = new Color(139, 90, 43);
        }
        graphics.setColor(headColor);
        graphics.fillOval(x + 6, y + 2, NPC_SIZE - 12, NPC_SIZE - 16);

        // Eyes
        graphics.setColor(Color.BLACK);
        graphics.fillOval(x + 10, y + 10, 4, 4);
        graphics.fillOval(x + 18, y + 10, 4, 4);

        // Label below NPC
        graphics.setColor(TEXT_COLOR);
        graphics.setFont(new Font("Arial", Font.BOLD, 10));
        graphics.drawString(characterName, x, y + NPC_SIZE + 12);
    }

    // KeyListener implementation
    @Override
    public void keyPressed(KeyEvent e) {
        // Block input during cutscenes
        if (cutsceneManager != null && cutsceneManager.isCutsceneActive()) return;
        
        // Delegate to player controller
        if (playerController != null) {
            playerController.keyPressed(e);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // Delegate to player controller
        if (playerController != null) {
            playerController.keyReleased(e);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    /**
     * Refreshes the room after state changes.
     */
    public void refresh() {
        setupRoom();
        repaint();
    }

    /**
     * Adds a dropped item at the specified position.
     * @param itemName the name of the item
     * @param x the x position
     * @param y the y position
     */
    public void addDroppedItem(String itemName, int x, int y) {
        droppedItemPositions.put(itemName, new Point(x, y));
        repaint();
    }

    /**
     * Removes a dropped item (when picked up).
     * @param itemName the name of the item
     */
    public void removeDroppedItem(String itemName) {
        droppedItemPositions.remove(itemName);
        repaint();
    }

    /**
     * Gets the current player X position.
     */
    public int getPlayerX() {
        return playerController != null ? playerController.getPlayerX() : playerX;
    }

    /**
     * Gets the current player Y position.
     */
    public int getPlayerY() {
        return playerController != null ? playerController.getPlayerY() : playerY;
    }

    @Override
    public Dimension getPreferredSize() {
        // Check if we have a parent container to scale based on available space
        Container parent = getParent();
        if (parent != null) {
            // Try to scale based on available space in parent
            int availableWidth = parent.getWidth();
            if (availableWidth > 0) {
                // Calculate height from width using aspect ratio
                if (roomBackgroundImage != null && bgOriginalWidth > 0 && bgOriginalHeight > 0) {
                    double aspectRatio = (double) bgOriginalHeight / bgOriginalWidth;
                    int scaledWidth = availableWidth;
                    int scaledHeight = (int) (scaledWidth * aspectRatio);
                    return new Dimension(scaledWidth, scaledHeight);
                }
            }
        }
        
        // Fallback: use original dimensions
        if (roomBackgroundImage != null && bgOriginalWidth > 0 && bgOriginalHeight > 0) {
            return new Dimension(bgOriginalWidth, bgOriginalHeight);
        }
        // Fallback if background not loaded yet
        return new Dimension(550, 420);
    }

    /**
     * Sets the dialogue text to display on top of the game view.
     */
    public void setDialogue(String text) {
        this.dialogueText = text != null ? text : "";
        repaint();
    }
    
    // ========== GETTER METHODS FOR ROOMRENDERER ==========
    
    public GameState getState() {
        return state;
    }
    
    public String getDialogueText() {
        return dialogueText;
    }
    
    public Image getRoomBackgroundImage() {
        return roomBackgroundImage;
    }
    
    public int getBgOriginalWidth() {
        return bgOriginalWidth;
    }
    
    public int getBgOriginalHeight() {
        return bgOriginalHeight;
    }
    
    public double getBgScaleX() {
        return bgScaleX;
    }
    
    public double getBgScaleY() {
        return bgScaleY;
    }
    
    public void setBgScaleX(double scaleX) {
        this.bgScaleX = scaleX;
    }
    
    public void setBgScaleY(double scaleY) {
        this.bgScaleY = scaleY;
    }
    
    public int getCurrentBgW() {
        return currentBgW;
    }
    
    public int getCurrentBgH() {
        return currentBgH;
    }
    
    public int getWalkableMinX() {
        return walkableMinX;
    }
    
    public int getWalkableMaxX() {
        return walkableMaxX;
    }
    
    public int getWalkableMinY() {
        return walkableMinY;
    }
    
    public int getWalkableMaxY() {
        return walkableMaxY;
    }
    
    public void setCurrentBgW(int w) {
        this.currentBgW = w;
    }
    
    public void setCurrentBgH(int h) {
        this.currentBgH = h;
    }
    
    public Map<String, Point> getObjectPositions() {
        return objectPositions;
    }
    
    public Map<String, Integer> getObjectZCoordinates() {
        return objectZCoordinates;
    }
    
    public Map<String, Point> getCharacterPositions() {
        return characterPositions;
    }
    
    public Map<String, Point> getContainerPositions() {
        return containerPositions;
    }
    
    public Map<String, Rectangle> getExitZones() {
        return exitZones;
    }
    
    public Map<String, Point> getDroppedItemPositions() {
        return droppedItemPositions;
    }
    
    public String getNearbyInteractable() {
        return nearbyInteractable;
    }
    
    public String getNearbyContainer() {
        return nearbyContainer;
    }
    
    public boolean isNearbyObject() {
        return isNearbyObject;
    }
    
    public String getCutsceneType() {
        return cutsceneManager != null ? cutsceneManager.getCutsceneType() : "";
    }
    
    public int getCutsceneCharX() {
        return cutsceneManager != null ? cutsceneManager.getCutsceneCharX() : 0;
    }
    
    public int getCutsceneCharY() {
        return cutsceneManager != null ? cutsceneManager.getCutsceneCharY() : 0;
    }
    
    /**
     * Gets mom's direction during cutscene (for rendering).
     */
    public int getMomDirection() {
        return cutsceneManager != null ? cutsceneManager.getMomDirection() : 0;
    }
    
    /**
     * Returns whether mom is currently walking during cutscene.
     */
    public boolean isMomWalking() {
        return cutsceneManager != null ? cutsceneManager.isMomWalking() : false;
    }
    
    /**
     * Gets the cutscene phase (0=walking in, 1=waiting, 2=walking out).
     */
    public int getCutscenePhase() {
        return cutsceneManager != null ? cutsceneManager.getCutscenePhase() : 0;
    }
    
    /**
     * Gets dog's direction during cutscene (for rendering).
     */
    public int getDogDirection() {
        return cutsceneManager != null ? cutsceneManager.getDogDirection() : 1;
    }
    
    /**
     * Returns whether dog is currently walking during cutscene.
     */
    public boolean isDogWalking() {
        return cutsceneManager != null ? cutsceneManager.isDogWalking() : false;
    }
    
    public int getDogX() {
        return dogX;
    }
    
    public int getDogY() {
        return dogY;
    }
    
    public boolean isPlayerWalking() {
        return playerController != null ? 
            (playerController.isUpHeld() || playerController.isDownHeld() || 
             playerController.isLeftHeld() || playerController.isRightHeld()) :
            (upHeld || downHeld || leftHeld || rightHeld);
    }
    
    public int getPlayerDirection() {
        return playerController != null ? playerController.getPlayerDirection() : playerDirection;
    }
    
    public int getAnimFrame() {
        return animFrame;
    }
    
    public Map<String, Image> getObjectImages() {
        return RoomImageManager.getImageCache();
    }
    
    // Additional getters for PlayerController
    
    public InteractionListener getInteractionListener() {
        return listener;
    }
    
    public void removeObjectPosition(String objectName) {
        objectPositions.remove(objectName);
    }
    
    public void clearNearbyInteractable() {
        nearbyInteractable = null;
        nearbyContainer = null;
        isNearbyObject = false;
    }
    
    public void setNearbyInteractable(String name, boolean isObject, boolean isContainer) {
        nearbyInteractable = name;
        isNearbyObject = isObject;
        nearbyContainer = isContainer ? name : null;
    }
    
    public boolean isDownHeld() {
        return playerController != null ? playerController.isDownHeld() : downHeld;
    }
    
    public boolean isLeftHeld() {
        return playerController != null ? playerController.isLeftHeld() : leftHeld;
    }
    
    public boolean isRightHeld() {
        return playerController != null ? playerController.isRightHeld() : rightHeld;
    }
    
    public boolean isUpHeld() {
        return playerController != null ? playerController.isUpHeld() : upHeld;
    }
    
    public PlayerController getPlayerController() {
        return playerController;
    }
    
    public boolean hasFurnitureAttribute(String objectName) {
        if (state == null || state.getCurrentLocationObject() == null) {
            return false;
        }
        GameObject obj = state.getCurrentLocationObject().getObject(objectName);
        if (obj == null) {
            return false;
        }
        return obj.getAttributes() != null && obj.getAttributes().contains("furniture");
    }
    
    public CollisionDetector getCollisionDetector() {
        return collisionDetector;
    }
    
    public InteractionDetector getInteractionDetector() {
        return interactionDetector;
    }
    
    /**
     * Sets whether drop mode is active (disables movement when true).
     */
    public void setDropModeActive(boolean active) {
        this.dropModeActive = active;
    }
    
    /**
     * Checks if drop mode is currently active.
     */
    public boolean isDropModeActive() {
        return dropModeActive;
    }
    
    /**
     * Sets whether the game is paused (disables all input and movement).
     */
    public void setGamePaused(boolean paused) {
        this.gamePaused = paused;
    }
    
    /**
     * Checks if the game is currently paused.
     */
    public boolean isGamePaused() {
        return gamePaused;
    }
    
}

