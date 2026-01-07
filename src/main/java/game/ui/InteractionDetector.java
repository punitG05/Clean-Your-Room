package game.ui;

import game.model.GameObject;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Figures out what the player can interact with nearby.
 * 
 * When you walk around the room, this class tracks which objects,
 * containers, characters, and exits are within reach. It prioritizes
 * things in the direction you're facing or moving so interactions
 * feel natural and predictable.
 * 
 * The detection ranges scale with the room's display size so
 * interactions work consistently at any window resolution.
 * 
 * @author ethan
 */
public class InteractionDetector {
    
    private static final int PLAYER_SIZE = 28;
    private static final int OBJECT_SIZE = 28;
    private static final int NPC_SIZE = 28;
    
    /** Need RoomView to check positions and player state */
    private RoomView roomView;
    
    /** Use CollisionDetector to get accurate object bounds */
    private CollisionDetector collisionDetector;
    
    /**
     * Creates a detector for the given room view.
     * 
     * @param roomView where to detect interactions
     * @param collisionDetector helps with accurate positioning
     */
    public InteractionDetector(RoomView roomView, CollisionDetector collisionDetector) {
        this.roomView = roomView;
        this.collisionDetector = collisionDetector;
    }
    
    /**
     * Scans for anything the player can interact with right now.
     * 
     * Checks all objects, containers, dropped items, characters, and
     * the dog if it's around. When multiple things are nearby, we pick
     * the best one based on what direction the player is facing and
     * which way they're holding movement keys.
     */
    public void checkNearbyInteractables() {
        roomView.clearNearbyInteractable();
        
        // Calculate scaled player size for interaction detection
        int scaledPlayerSize = PLAYER_SIZE;
        if (roomView.getState() != null && roomView.getState().getCurrentLocation() != null && roomView.getBgScaleX() > 0) {
            String locationName = roomView.getState().getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                scaledPlayerSize = (int)(PLAYER_SIZE * roomView.getBgScaleX());
            }
        }
        
        // Scale interaction ranges with bgScaleX for rooms with coordinates
        int interactRange = 50;
        int extendedRange = 120;
        if (roomView.getState() != null && roomView.getState().getCurrentLocation() != null && roomView.getBgScaleX() > 0) {
            String locationName = roomView.getState().getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                interactRange = (int)(50 * roomView.getBgScaleX());
                extendedRange = (int)(120 * roomView.getBgScaleX());
            }
        }

        int px = roomView.getPlayerX();
        int py = roomView.getPlayerY();
        Point playerCenter = new Point(px + scaledPlayerSize / 2, py + scaledPlayerSize / 2);

        // Store candidates with their distances and directions
        List<InteractableCandidate> candidates = new ArrayList<>();

        // Check storage containers
        for (Map.Entry<String, Point> entry : roomView.getContainerPositions().entrySet()) {
            // Use unscaled position - getInteractionPoint will scale it via getObjectBounds
            Point containerPos = entry.getValue();
            Point interactionPoint = getInteractionPoint(entry.getKey(), containerPos);
            double dist = playerCenter.distance(interactionPoint.x, interactionPoint.y);
            int direction = getDirectionFromPlayer(playerCenter, interactionPoint);
            // Use extended range if key is held in that direction
            boolean keyHeldInDirection = (direction == 0 && roomView.isDownHeld()) || 
                                         (direction == 1 && roomView.isLeftHeld()) || 
                                         (direction == 2 && roomView.isRightHeld()) || 
                                         (direction == 3 && roomView.isUpHeld());
            int rangeToUse = keyHeldInDirection ? extendedRange : interactRange;
            if (dist < rangeToUse) {
                // Get z-coordinate (defaults to 0 if not specified)
                int z = roomView.getObjectZCoordinates().getOrDefault(entry.getKey(), 0);
                candidates.add(new InteractableCandidate(entry.getKey(), dist, direction, true, true, z));
            }
        }

        // Check objects
        for (Map.Entry<String, Point> entry : roomView.getObjectPositions().entrySet()) {
            String key = entry.getKey();
            // Use unscaled position - getInteractionPoint will scale it via getObjectBounds
            Point objPos = entry.getValue();
            Point interactionPoint = getInteractionPoint(key, objPos);
            double dist = playerCenter.distance(interactionPoint.x, interactionPoint.y);
            int direction = getDirectionFromPlayer(playerCenter, interactionPoint);
            // Use extended range if key is held in that direction
            boolean keyHeldInDirection = (direction == 0 && roomView.isDownHeld()) || 
                                         (direction == 1 && roomView.isLeftHeld()) || 
                                         (direction == 2 && roomView.isRightHeld()) || 
                                         (direction == 3 && roomView.isUpHeld());
            int rangeToUse = keyHeldInDirection ? extendedRange : interactRange;
            if (dist < rangeToUse) {
                // Get z-coordinate (defaults to 0 if not specified)
                int z = roomView.getObjectZCoordinates().getOrDefault(key, 0);
                candidates.add(new InteractableCandidate(key, dist, direction, true, false, z));
            }
        }

        // Check dropped items
        for (Map.Entry<String, Point> entry : roomView.getDroppedItemPositions().entrySet()) {
            Point itemPos = entry.getValue();
            // For rooms with coordinates, get unscaled position and scale it
            if (roomView.getState() != null && roomView.getState().getCurrentLocation() != null && roomView.getBgOriginalWidth() > 0) {
                String locationName = roomView.getState().getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    Point originalPos = RoomCoordinateManager.getCoordinatesUnscaled(locationName, entry.getKey());
                    if (originalPos != null) {
                        itemPos = new Point((int)(originalPos.x * roomView.getBgScaleX()), (int)(originalPos.y * roomView.getBgScaleY()));
                    }
                }
            }
            // Calculate scaled object size for interaction point
            int scaledObjectSize = OBJECT_SIZE;
            if (roomView.getState() != null && roomView.getState().getCurrentLocation() != null && roomView.getBgScaleX() > 0) {
                String locationName = roomView.getState().getCurrentLocation();
                if (RoomCoordinateManager.hasCoordinates(locationName)) {
                    scaledObjectSize = (int)(OBJECT_SIZE * roomView.getBgScaleX());
                }
            }
            Point interactionPoint = new Point(itemPos.x + scaledObjectSize / 2, itemPos.y + scaledObjectSize / 2);
            double dist = playerCenter.distance(interactionPoint.x, interactionPoint.y);
            int direction = getDirectionFromPlayer(playerCenter, interactionPoint);
            // Use extended range if key is held in that direction
            boolean keyHeldInDirection = (direction == 0 && roomView.isDownHeld()) || 
                                         (direction == 1 && roomView.isLeftHeld()) || 
                                         (direction == 2 && roomView.isRightHeld()) || 
                                         (direction == 3 && roomView.isUpHeld());
            int rangeToUse = keyHeldInDirection ? extendedRange : interactRange;
            if (dist < rangeToUse) {
                // Dropped items default to z=0
                candidates.add(new InteractableCandidate(entry.getKey(), dist, direction, true, false, 0));
            }
        }

        // Check characters
        for (Map.Entry<String, Point> entry : roomView.getCharacterPositions().entrySet()) {
            Point charPos = entry.getValue();
            Point interactionPoint = new Point(charPos.x + NPC_SIZE / 2, charPos.y + NPC_SIZE / 2);
            double dist = playerCenter.distance(interactionPoint.x, interactionPoint.y);
            int direction = getDirectionFromPlayer(playerCenter, interactionPoint);
            // Use extended range if key is held in that direction
            boolean keyHeldInDirection = (direction == 0 && roomView.isDownHeld()) || 
                                         (direction == 1 && roomView.isLeftHeld()) || 
                                         (direction == 2 && roomView.isRightHeld()) || 
                                         (direction == 3 && roomView.isUpHeld());
            int rangeToUse = keyHeldInDirection ? extendedRange : interactRange;
            if (dist < rangeToUse) {
                // Characters default to z=0
                candidates.add(new InteractableCandidate(entry.getKey(), dist, direction, false, false, 0));
            }
        }

        // Select the best candidate: prioritize objects in direction of held key, then facing direction, then closest
        if (!candidates.isEmpty()) {
            InteractableCandidate best = null;
            int playerDirection = roomView.getPlayerDirection();
            boolean downHeld = roomView.isDownHeld();
            boolean leftHeld = roomView.isLeftHeld();
            boolean rightHeld = roomView.isRightHeld();
            boolean upHeld = roomView.isUpHeld();
            
            for (InteractableCandidate candidate : candidates) {
                // Check if key is held in this candidate's direction
                boolean keyHeldInCandidateDirection = (candidate.direction == 0 && downHeld) || 
                                                      (candidate.direction == 1 && leftHeld) || 
                                                      (candidate.direction == 2 && rightHeld) || 
                                                      (candidate.direction == 3 && upHeld);
                // Check if object is in facing direction
                boolean inFacingDirection = candidate.direction == playerDirection;
                
                if (best == null) {
                    best = candidate;
                } else {
                    // Check if best candidate has key held in its direction
                    boolean keyHeldInBestDirection = (best.direction == 0 && downHeld) || 
                                                    (best.direction == 1 && leftHeld) || 
                                                    (best.direction == 2 && rightHeld) || 
                                                    (best.direction == 3 && upHeld);
                    boolean bestInFacingDirection = best.direction == playerDirection;
                    
                    // Priority 1: Objects with key held in their direction
                    if (keyHeldInCandidateDirection && !keyHeldInBestDirection) {
                        best = candidate; // This one has key held, best doesn't
                    } else if (keyHeldInCandidateDirection == keyHeldInBestDirection) {
                        // Both have same key-held status, check facing direction
                        if (inFacingDirection && !bestInFacingDirection) {
                            best = candidate; // This one is in facing direction, best isn't
                        } else if (inFacingDirection == bestInFacingDirection) {
                            // Both same priority, check z-coordinate (prefer objects on top)
                            if (candidate.z > best.z) {
                                best = candidate; // This one is on top (higher z)
                            } else if (candidate.z == best.z) {
                                // Same z-coordinate, pick closer one
                                if (candidate.distance < best.distance) {
                                    best = candidate;
                                }
                            }
                        }
                    }
                }
            }
            
            if (best != null) {
                roomView.setNearbyInteractable(best.name, best.isObject, best.isContainer);
            }
        }
        
        // Check dog separately (dog is not in character positions, it's tracked separately)
        if (isNearDog()) {
            // Dog takes priority if player is near it
            roomView.setNearbyInteractable("Dog", false, false);
        }
    }

    /**
     * Bundles info about something the player might interact with.
     * 
     * Keeps track of distance, direction, and other properties so
     * we can compare candidates and pick the best one.
     */
    private static class InteractableCandidate {
        String name;
        double distance;
        int direction; // Direction from player to object (0=down, 1=left, 2=right, 3=up)
        boolean isObject;
        boolean isContainer;
        int z; // Z-coordinate (higher z = on top, e.g., lamp on nightstand)
        
        InteractableCandidate(String name, double distance, int direction, boolean isObject, boolean isContainer, int z) {
            this.name = name;
            this.distance = distance;
            this.direction = direction;
            this.isObject = isObject;
            this.isContainer = isContainer;
            this.z = z;
        }
    }

    /**
     * Works out which way something is from the player.
     * 
     * We compare horizontal and vertical distances to decide
     * if it's more left/right or up/down from the player.
     * 
     * @param playerCenter where the player is standing
     * @param target what we're measuring to
     * @return direction (0 down, 1 left, 2 right, 3 up)
     */
    private int getDirectionFromPlayer(Point playerCenter, Point target) {
        int dx = target.x - playerCenter.x;
        int dy = target.y - playerCenter.y;
        
        // Determine primary direction based on which axis has larger difference
        if (Math.abs(dy) > Math.abs(dx)) {
            // Vertical direction dominates
            return dy > 0 ? 0 : 3; // 0=down, 3=up
        } else {
            // Horizontal direction dominates
            return dx > 0 ? 2 : 1; // 2=right, 1=left
        }
    }

    /**
     * Finds the best spot to measure interaction distance from.
     * 
     * For most objects we use the center, but furniture pushed against
     * walls needs special handling. You can't walk behind a dresser
     * against the wall, so we measure from the side you can actually
     * approach from. This makes interactions feel more natural.
     * 
     * @param objectName what we're finding the interaction point for
     * @param position where the object sits
     * @return the point to measure distance from
     */
    public Point getInteractionPoint(String objectName, Point position) {
        Rectangle bounds = collisionDetector.getObjectBounds(objectName, position);
        int w = roomView.getWidth() > 0 ? roomView.getWidth() : 500;
        int h = roomView.getHeight() > 0 ? roomView.getHeight() : 400;
        
        // Calculate dialogue height for wall detection (same as in paintComponent)
        int dialogueHeight = 0;
        String dialogueText = roomView.getDialogueText();
        if (dialogueText != null && !dialogueText.isEmpty()) {
            // Use a temporary graphics context to measure text
            Graphics2D tempGraphics = (Graphics2D) roomView.getGraphics();
            if (tempGraphics != null) {
                Font dialogueFont = new Font("Monospaced", Font.BOLD, 16);
                tempGraphics.setFont(dialogueFont);
                FontMetrics fm = tempGraphics.getFontMetrics();
                String[] lines = dialogueText.split("\n");
                int textHeight = fm.getHeight() * lines.length;
                int padding = 15;
                dialogueHeight = textHeight + padding * 2 + 20;
            } else {
                // Fallback: estimate dialogue height
                String[] lines = dialogueText.split("\n");
                Font dialogueFont = new Font("Monospaced", Font.BOLD, 16);
                FontRenderContext frc = new FontRenderContext(new AffineTransform(), true, true);
                int textHeight = (int) (dialogueFont.getLineMetrics("", frc).getHeight() * lines.length);
                dialogueHeight = textHeight + 15 * 2 + 20;
            }
        }
        
        // Check if furniture is against a wall (within 20 pixels of edge)
        // Account for dialogue offset - background starts at dialogueHeight
        boolean againstTopWall = position.y < dialogueHeight + 20;
        boolean againstBottomWall = position.y + bounds.height > h - 20;
        boolean againstLeftWall = position.x < 20;
        boolean againstRightWall = position.x + bounds.width > w - 20;
        
        // Only adjust for furniture objects
        if (!roomView.hasFurnitureAttribute(objectName)) {
            // For non-furniture, use center
            return new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height / 2);
        }
        
        // For furniture against walls, use interaction point at walkable side
        if (againstTopWall) {
            // Furniture against top wall - interaction at bottom center
            return new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height);
        } else if (againstBottomWall) {
            // Furniture against bottom wall - interaction at top center
            return new Point(bounds.x + bounds.width / 2, bounds.y);
        } else if (againstLeftWall) {
            // Furniture against left wall - interaction at right center
            return new Point(bounds.x + bounds.width, bounds.y + bounds.height / 2);
        } else if (againstRightWall) {
            // Furniture against right wall - interaction at left center
            return new Point(bounds.x, bounds.y + bounds.height / 2);
        } else {
            // Furniture not against wall - use center
            return new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height / 2);
        }
    }

    /**
     * Checks if the player is standing near a room exit.
     * 
     * Exit zones are expanded by 60 pixels on each side so they're
     * easy to hit. Returns the exit label if there's one nearby.
     * 
     * @return the exit name, or null if not near any exit
     */
    public String getNearbyExit() {
        // Calculate scaled player size for collision detection
        int scaledPlayerSize = PLAYER_SIZE;
        if (roomView.getState() != null && roomView.getState().getCurrentLocation() != null && roomView.getBgScaleX() > 0) {
            String locationName = roomView.getState().getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                scaledPlayerSize = (int)(PLAYER_SIZE * roomView.getBgScaleX());
            }
        }
        int px = roomView.getPlayerX();
        int py = roomView.getPlayerY();
        Rectangle playerRect = new Rectangle(px, py, scaledPlayerSize, scaledPlayerSize);
        for (Map.Entry<String, Rectangle> entry : roomView.getExitZones().entrySet()) {
            // Expand exit zone by 60 pixels on each side for easier detection
            Rectangle expanded = new Rectangle(
                entry.getValue().x - 60,
                entry.getValue().y - 60,
                entry.getValue().width + 120,
                entry.getValue().height + 120
            );
            if (expanded.intersects(playerRect)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Tries to use a nearby exit if there is one.
     * 
     * When the player presses space near an exit, this triggers the
     * room transition and centers the player in the new room.
     */
    public void checkExitInteraction() {
        String nearbyExit = getNearbyExit();
        if (nearbyExit != null && roomView.getInteractionListener() != null) {
            roomView.getInteractionListener().onExit(nearbyExit);
            int newX = roomView.getWidth() / 2 - PLAYER_SIZE / 2;
            int newY = roomView.getHeight() / 2;
            if (roomView.getPlayerController() != null) {
                roomView.getPlayerController().setPlayerX(newX);
                roomView.getPlayerController().setPlayerY(newY);
            }
        }
    }

    /**
     * Checks if the player is close enough to interact with the dog.
     * 
     * The dog is tracked separately from other characters since it
     * uses the cutscene system. We verify the dog is actually in
     * the current room before reporting it as nearby.
     * 
     * @return true if the dog is here and within reach
     */
    public boolean isNearDog() {
        if (!roomView.isDogInRoom()) return false;
        // Check if dog is in same room as player
        boolean dogInCurrentRoom = roomView.getState() != null && roomView.getState().isDogPresent() && 
            roomView.getState().getCurrentLocation() != null && 
            roomView.getState().getCurrentLocation().equals(roomView.getState().getDogCurrentLocation());
        if (!dogInCurrentRoom) return false;
        
        int px = roomView.getPlayerX();
        int py = roomView.getPlayerY();
        Point playerCenter = new Point(px + PLAYER_SIZE / 2, py + PLAYER_SIZE / 2);
        double dist = playerCenter.distance(roomView.getDogX() + NPC_SIZE / 2, roomView.getDogY() + NPC_SIZE / 2);
        return dist < 60;
    }
}

