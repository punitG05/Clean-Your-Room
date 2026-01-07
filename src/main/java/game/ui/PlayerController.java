package game.ui;

import game.system.GameState;
import game.ui.RoomCoordinateManager;
import game.ui.RoomView.InteractionListener;

import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Handles all player movement and input control logic.
 * Extracted from RoomView to improve maintainability and separate concerns.
 */
public class PlayerController {
    
    private static final int PLAYER_SIZE = 32;
    
    /** Reference to RoomView for accessing state and helper methods */
    private RoomView roomView;
    
    /** Player position */
    private int playerX = 200;
    private int playerY = 200;
    private int playerSpeed = 8;
    
    /** Player facing direction (0=down, 1=left, 2=right, 3=up) */
    private int playerDirection = 0;
    
    /** Movement keys held */
    private boolean upHeld, downHeld, leftHeld, rightHeld;
    
    public PlayerController(RoomView roomView) {
        this.roomView = roomView;
    }
    
    /**
     * Updates player position based on movement keys and handles collision detection.
     */
    public void updatePlayer() {
        // Disable movement if game is paused
        if (roomView != null && roomView.isGamePaused()) {
            return;
        }
        
        // Disable movement if drop mode is active
        if (roomView != null && roomView.isDropModeActive()) {
            return;
        }
        
        int dx = 0, dy = 0;

        if (upHeld) { dy -= playerSpeed; playerDirection = 3; }
        if (downHeld) { dy += playerSpeed; playerDirection = 0; }
        if (leftHeld) { dx -= playerSpeed; playerDirection = 1; }
        if (rightHeld) { dx += playerSpeed; playerDirection = 2; }

        // Get component dimensions and calculate background dimensions (same logic as paintComponent)
        int w = roomView.getWidth();
        int h = roomView.getHeight();
        
        // Skip movement if component hasn't been sized yet
        if (w <= 0 || h <= 0) {
            return;
        }

        // Calculate scaled player size for collision detection (same as drawing)
        int scaledPlayerSize = PLAYER_SIZE;
        String locationName = null;
        GameState state = roomView.getState();
        if (state != null && state.getCurrentLocation() != null && roomView.getBgScaleX() > 0) {
            locationName = state.getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                scaledPlayerSize = (int)(PLAYER_SIZE * roomView.getBgScaleX());
            }
        }
        
        // Calculate dialogue height (same as paintComponent)
        int dialogueHeight = 0;
        String dialogueText = roomView.getDialogueText();
        if (dialogueText != null && !dialogueText.isEmpty()) {
            // Estimate dialogue height (same calculation as paintComponent)
            Font dialogueFont = new Font("Monospaced", Font.BOLD, 16);
            FontMetrics dialogueHeightFm = roomView.getFontMetrics(dialogueFont);
            String[] lines = dialogueText.split("\n");
            int textHeight = dialogueHeightFm.getHeight() * lines.length;
            int padding = 15;
            dialogueHeight = textHeight + padding * 2 + 20; // Add extra space below
        }
        
        // Calculate actual background dimensions (same logic as paintComponent)
        int bgW = w;
        int bgH = h - dialogueHeight;
        Image roomBackgroundImage = roomView.getRoomBackgroundImage();
        if (roomBackgroundImage != null && state != null && locationName != null) {
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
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
                }
            }
        }
        
        // Try to move in X and Y separately to allow sliding along furniture
        if (dx != 0) {
            int newX = playerX + dx;
            // Use walkable area boundaries from RoomView (already scaled and relative to dialogueHeight)
            int minX = roomView.getWalkableMinX();
            int maxX = roomView.getWalkableMaxX() - scaledPlayerSize; // Adjust for player size
            // Fallback to background bounds if walkable boundaries aren't set
            if (maxX <= minX) {
                int margin = (int)(25 * (roomView.getBgScaleX() > 0 && state != null && state.getCurrentLocation() != null && 
                    (RoomCoordinateManager.hasCoordinates(state.getCurrentLocation())) ? roomView.getBgScaleX() : 1.0));
                minX = margin;
                maxX = bgW - scaledPlayerSize - margin;
            }
            // Only clamp if bounds are valid
            if (maxX > minX) {
                newX = Math.max(minX, Math.min(maxX, newX));
            }
            // Only update position if it actually changed
            if (newX != playerX) {
                Rectangle testRect = new Rectangle(newX, playerY, scaledPlayerSize, scaledPlayerSize);
                // Only block if colliding with furniture - no fixed walkable boundaries
                if (roomView.getCollisionDetector() != null && !roomView.getCollisionDetector().wouldCollideWithFurniture(testRect)) {
                    playerX = newX;
                }
            }
        }

        if (dy != 0) {
            int newY = playerY + dy;
            // Use walkable area boundaries from RoomView (already scaled and relative to dialogueHeight)
            // walkableMinY and walkableMaxY are already scaled and account for the room's walkable area
            int minY = roomView.getWalkableMinY();
            int maxY = roomView.getWalkableMaxY() - scaledPlayerSize; // Adjust for player size
            // Only clamp if bounds are valid
            if (maxY > minY) {
                int clampedY = Math.max(minY, Math.min(maxY, newY));
                newY = clampedY;
            }
            // Only update position if it actually changed
            if (newY != playerY) {
                Rectangle testRect = new Rectangle(playerX, newY, scaledPlayerSize, scaledPlayerSize);
                // Only allow movement if no furniture collision
                if (roomView.getCollisionDetector() != null && !roomView.getCollisionDetector().wouldCollideWithFurniture(testRect)) {
                    playerY = newY;
                }
            }
            // CRITICAL: Always enforce boundary after any movement attempt (only if bounds are valid)
            if (maxY > minY && playerY > maxY) {
                playerY = maxY;
            }
        }

        // Final safety check: ensure player is always within walkable area bounds
        // Use walkable area boundaries from RoomView
        int checkMinY = roomView.getWalkableMinY();
        int checkMaxY = roomView.getWalkableMaxY() - scaledPlayerSize; // Adjust for player size
        if (checkMaxY > checkMinY) {
            // Only clamp if player is actually out of bounds
            if (playerY < checkMinY) {
                playerY = checkMinY;
            } else if (playerY > checkMaxY) {
                playerY = checkMaxY;
            }
        }

        // Check if player is currently stuck (colliding with furniture) and try to free them
        Rectangle currentRect = new Rectangle(playerX, playerY, scaledPlayerSize, scaledPlayerSize);
        if (roomView.getCollisionDetector() != null && roomView.getCollisionDetector().wouldCollideWithFurniture(currentRect)) {
            // Try to find a nearby safe position
            findSafePosition();
        }

        // Don't auto-exit when walking into zones - require SPACE key
        if (roomView.getInteractionDetector() != null) {
            roomView.getInteractionDetector().checkNearbyInteractables();
        }
    }
    
    /**
     * Tries to find a safe position near the current position if player is stuck.
     */
    private void findSafePosition() {
        // Calculate scaled player size for collision detection
        int scaledPlayerSize = PLAYER_SIZE;
        GameState state = roomView.getState();
        if (state != null && state.getCurrentLocation() != null && roomView.getBgScaleX() > 0) {
            String locationName = state.getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                scaledPlayerSize = (int)(PLAYER_SIZE * roomView.getBgScaleX());
            }
        }
        
        int w = roomView.getWidth();
        int h = roomView.getHeight();
        
        // Calculate dialogue height (same as paintComponent)
        int dialogueHeight = 0;
        String dialogueText = roomView.getDialogueText();
        if (dialogueText != null && !dialogueText.isEmpty()) {
            // Estimate dialogue height (same calculation as paintComponent)
            Font dialogueFont = new Font("Monospaced", Font.BOLD, 16);
            FontMetrics dialogueHeightFm = roomView.getFontMetrics(dialogueFont);
            String[] lines = dialogueText.split("\n");
            int textHeight = dialogueHeightFm.getHeight() * lines.length;
            int padding = 15;
            dialogueHeight = textHeight + padding * 2 + 20; // Add extra space below
        }
        
        int margin = (int)(25 * (roomView.getBgScaleX() > 0 && state != null && state.getCurrentLocation() != null && 
                    (state.getCurrentLocation() != null && RoomCoordinateManager.hasCoordinates(state.getCurrentLocation())) ? roomView.getBgScaleX() : 1.0));
        
        // Calculate actual background dimensions (same logic as paintComponent)
        int bgW = w;
        int bgH = h - dialogueHeight;
        Image roomBackgroundImage = roomView.getRoomBackgroundImage();
        if (roomBackgroundImage != null && state != null && state.getCurrentLocation() != null) {
            String locationName = state.getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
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
                }
            }
        }
        
        int maxAttempts = 20;
        int radius = 10;
        
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            for (int angle = 0; angle < 360; angle += 45) {
                double rad = Math.toRadians(angle);
                int testX = playerX + (int)(Math.cos(rad) * radius * attempt);
                int testY = playerY + (int)(Math.sin(rad) * radius * attempt);
                
                // Clamp to background bounds (with margin on top/sides, but no margin at bottom - constrain to bottom of bg)
                // Use currentBgH (updated in paintComponent) which is the actual drawn background height
                // If currentBgH hasn't been updated yet, use calculated bgH as fallback
                // Use actual background dimensions - background is drawn at dialogueHeight with height bgH
                // Player is drawn at playerY + dialogueHeight, so playerY is relative to dialogueHeight
                // Background bottom is at dialogueHeight + bgH, player bottom is at (playerY + dialogueHeight) + scaledPlayerSize
                // So we need: playerY <= bgH - scaledPlayerSize
                int effectiveBgH = (roomView.getCurrentBgH() > 0) ? roomView.getCurrentBgH() : bgH;
                // Add a small margin (a couple of frames) so player stops before the border
                // Scale bottomMargin the same way as margin
                int bottomMargin = (int)(30 * (roomView.getBgScaleX() > 0 && state != null && state.getCurrentLocation() != null && 
                    (RoomCoordinateManager.hasCoordinates(state.getCurrentLocation())) ? roomView.getBgScaleX() : 1.0));
                int maxY = effectiveBgH - scaledPlayerSize - bottomMargin;
                testX = Math.max(margin, Math.min(bgW - scaledPlayerSize - margin, testX));
                testY = Math.max(margin, Math.min(maxY, testY));
                
                Rectangle testRect = new Rectangle(testX, testY, scaledPlayerSize, scaledPlayerSize);
                // Only check furniture collision, no fixed boundaries
                if (roomView.getCollisionDetector() != null && !roomView.getCollisionDetector().wouldCollideWithFurniture(testRect)) {
                    playerX = testX;
                    playerY = testY;
                    return;
                }
            }
        }
    }
    
    /**
     * Handles keyboard input for player movement and interactions.
     */
    public void keyPressed(KeyEvent e) {
        // Block input during cutscenes
        if (roomView.isCutsceneActive()) return;
        
        // Block input when game is paused
        if (roomView != null && roomView.isGamePaused()) return;
        
        // Block movement keys during drop mode
        boolean isDropMode = roomView != null && roomView.isDropModeActive();
        
        InteractionListener listener = roomView.getInteractionListener();
        
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                if (!isDropMode) {
                    upHeld = true;
                }
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                if (!isDropMode) {
                    downHeld = true;
                }
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                if (!isDropMode) {
                    leftHeld = true;
                }
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                if (!isDropMode) {
                    rightHeld = true;
                }
                break;
            case KeyEvent.VK_SPACE:
                // Enter/leave rooms - check if near an exit
                if (roomView.getInteractionDetector() != null) {
                    roomView.getInteractionDetector().checkExitInteraction();
                }
                break;
            case KeyEvent.VK_E:
                // Check if near dog first - E gives item to dog
                if (roomView.getInteractionDetector() != null && roomView.getInteractionDetector().isNearDog() && listener != null) {
                    listener.onGiveItem("Dog");
                }
                // Otherwise examine object or talk to character
                else if (roomView.getNearbyInteractable() != null && listener != null) {
                    if (roomView.isNearbyObject()) {
                        listener.onExamine(roomView.getNearbyInteractable());
                    } else {
                        listener.onTalk(roomView.getNearbyInteractable());
                    }
                }
                break;
            case KeyEvent.VK_T:
                // Talk to phone (special case - phone is an object but uses Talk command)
                // Phone can be named "phone" or "bedroom_phone" or any location_phone
                String nearby = roomView.getNearbyInteractable();
                if (nearby != null && listener != null) {
                    String nearbyLower = nearby.toLowerCase();
                    if (nearbyLower.equals("phone") || nearbyLower.endsWith("_phone")) {
                        listener.onTalk(nearby); // Use the actual object name
                    }
                }
                // Otherwise talk to character
                else if (roomView.getNearbyInteractable() != null && !roomView.isNearbyObject() && listener != null) {
                    listener.onTalk(roomView.getNearbyInteractable());
                }
                break;
            case KeyEvent.VK_P:
                // Pick up - only remove from display if object is actually pickable
                String nearbyInteractable = roomView.getNearbyInteractable();
                if (nearbyInteractable != null && roomView.isNearbyObject() && listener != null) {
                    // Check if object can be picked up before removing from display
                    if (roomView.isObjectPickable(nearbyInteractable)) {
                        listener.onPickUp(nearbyInteractable);
                        roomView.removeObjectPosition(nearbyInteractable);
                        roomView.removeDroppedItem(nearbyInteractable);
                        roomView.clearNearbyInteractable();
                    } else {
                        listener.onPickUp(nearbyInteractable); // Will show error message
                    }
                }
                break;
            case KeyEvent.VK_H:
                // Drop item(s) from inventory (supports single and multiple items)
                if (listener != null) {
                    listener.onDrop(roomView.getNearbyContainer(), playerX, playerY);
                }
                break;
            case KeyEvent.VK_F:
                // Slide furniture
                String nearbyInteractableF = roomView.getNearbyInteractable();
                if (nearbyInteractableF != null && roomView.isNearbyObject() && roomView.isSlidableFurniture(nearbyInteractableF) && listener != null) {
                    listener.onSlide(nearbyInteractableF);
                }
                break;
            case KeyEvent.VK_U:
                // Use tool or interact with object (phone, broom on mess, etc.)
                String nearbyInteractableU = roomView.getNearbyInteractable();
                if (nearbyInteractableU != null && roomView.isNearbyObject() && listener != null) {
                    listener.onUse(nearbyInteractableU);
                }
                break;
        }
    }
    
    /**
     * Handles key release events for movement keys.
     */
    public void keyReleased(KeyEvent e) {
        // Always allow key releases even when paused (to prevent stuck keys)
        // Block movement keys during drop mode
        boolean isDropMode = roomView != null && roomView.isDropModeActive();
        boolean isPaused = roomView != null && roomView.isGamePaused();
        
        // If paused, still process key releases to prevent stuck keys
        if (isPaused) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP: case KeyEvent.VK_W: upHeld = false; break;
                case KeyEvent.VK_DOWN: case KeyEvent.VK_S: downHeld = false; break;
                case KeyEvent.VK_LEFT: case KeyEvent.VK_A: leftHeld = false; break;
                case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: rightHeld = false; break;
            }
            return;
        }
        
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                if (!isDropMode) {
                    upHeld = false;
                }
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                if (!isDropMode) {
                    downHeld = false;
                }
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                if (!isDropMode) {
                    leftHeld = false;
                }
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                if (!isDropMode) {
                    rightHeld = false;
                }
                break;
        }
    }
    
    // Getters and setters for player state
    
    public int getPlayerX() {
        return playerX;
    }
    
    public int getPlayerY() {
        return playerY;
    }
    
    public void setPlayerX(int x) {
        this.playerX = x;
    }
    
    public void setPlayerY(int y) {
        this.playerY = y;
    }
    
    public int getPlayerDirection() {
        return playerDirection;
    }
    
    public void setPlayerDirection(int direction) {
        this.playerDirection = direction;
    }
    
    public int getPlayerSpeed() {
        return playerSpeed;
    }
    
    public void setPlayerSpeed(int speed) {
        this.playerSpeed = speed;
    }
    
    public boolean isUpHeld() {
        return upHeld;
    }
    
    public boolean isDownHeld() {
        return downHeld;
    }
    
    public boolean isLeftHeld() {
        return leftHeld;
    }
    
    public boolean isRightHeld() {
        return rightHeld;
    }
}

