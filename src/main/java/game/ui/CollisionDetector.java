package game.ui;

import game.model.GameObject;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.swing.ImageIcon;

/**
 * Figures out when the player bumps into furniture.
 * 
 * This was pulled out of RoomView to keep things tidy. Collision detection
 * can get pretty complex, especially when you want players to squeeze
 * between furniture pieces. We use reduced collision boxes (70% of visual
 * size) so movement feels natural rather than frustratingly blocked.
 * 
 * For special objects like the kitchen island and sink, we do pixel perfect
 * collision checking so players can walk around their irregular shapes.
 * 
 * @author ethan
 */
public class CollisionDetector {
    
    private static final int OBJECT_SIZE = 28;
    
    /** We need RoomView to check object attributes and positions */
    private RoomView roomView;
    
    /**
     * Creates a collision detector for the given room view.
     * 
     * @param roomView the view we're detecting collisions in
     */
    public CollisionDetector(RoomView roomView) {
        this.roomView = roomView;
    }
    
    /**
     * Checks if the player would hit furniture at the given position.
     * 
     * Only furniture blocks movement. Pickable items and things like dust
     * piles don't stop the player. We use smaller collision boxes than
     * the visual size to let players navigate tight spaces.
     * 
     * @param rect the area to check for collisions
     * @return true if something solid is in the way
     */
    public boolean wouldCollideWithFurniture(Rectangle rect) {
        // Check collisions with regular objects (only if they have "furniture" attribute)
        for (var entry : roomView.getObjectPositions().entrySet()) {
            String objectName = entry.getKey();
            // Skip pickable items - player can walk through them
            if (roomView.isObjectPickable(objectName)) {
                continue;
            }
            // Only block objects with "furniture" attribute (skip dust pile, etc.)
            if (!roomView.hasFurnitureAttribute(objectName)) {
                continue;
            }
            Point objPos = entry.getValue();
            
            // Special case: island and sink use pixel-perfect collision (only solid pixels block)
            if (objectName.equalsIgnoreCase("island") || objectName.equalsIgnoreCase("sink")) {
                if (intersectsObjectPixels(rect, objPos, objectName)) {
                    return true;
                }
            } else {
                Rectangle objRect = getCollisionBounds(objectName, objPos);
                if (rect.intersects(objRect)) {
                    return true;
                }
            }
        }

        // Check collisions with containers (only if they have "furniture" attribute)
        for (var entry : roomView.getContainerPositions().entrySet()) {
            String containerName = entry.getKey();
            // Skip pickable containers (shouldn't happen, but be safe)
            if (roomView.isObjectPickable(containerName)) {
                continue;
            }
            // Only block containers with "furniture" attribute
            if (!roomView.hasFurnitureAttribute(containerName)) {
                continue;
            }
            Point containerPos = entry.getValue();
            
            // Special case: island and sink use pixel-perfect collision (only solid pixels block)
            if (containerName.equalsIgnoreCase("island") || containerName.equalsIgnoreCase("sink")) {
                if (intersectsObjectPixels(rect, containerPos, containerName)) {
                    return true;
                }
            } else {
                Rectangle containerRect = getCollisionBounds(containerName, containerPos);
                if (rect.intersects(containerRect)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Gets a smaller collision box for more forgiving movement.
     * 
     * Using the full visual size would make navigation frustrating.
     * By shrinking to 70% and centering it, players can slip through
     * gaps that look walkable.
     * 
     * @param objectName which object we're getting bounds for
     * @param position where the object sits
     * @return the collision rectangle
     */
    public Rectangle getCollisionBounds(String objectName, Point position) {
        Rectangle visualBounds = getObjectBounds(objectName, position);
        // Reduce collision box to 70% of visual size, centered
        int reducedWidth = (int)(visualBounds.width * 0.7);
        int reducedHeight = (int)(visualBounds.height * 0.7);
        int offsetX = (visualBounds.width - reducedWidth) / 2;
        int offsetY = (visualBounds.height - reducedHeight) / 2;
        
        return new Rectangle(
            visualBounds.x + offsetX,
            visualBounds.y + offsetY,
            reducedWidth,
            reducedHeight
        );
    }
    
    /**
     * Calculates where an object actually appears on screen.
     * 
     * Objects store their positions in unscaled coordinates from the JSON.
     * This method applies the current scale factors so we know exactly
     * where the object sits in the window, accounting for different
     * display sizes and image dimensions.
     * 
     * @param objectName which object we're measuring
     * @param position the unscaled position from the data
     * @return a rectangle covering the object's screen area
     */
    public Rectangle getObjectBounds(String objectName, Point position) {
        // Scale position for rooms with coordinates (position is unscaled from objectPositions)
        int scaledX = position.x;
        int scaledY = position.y;
        if (roomView.getState() != null && roomView.getState().getCurrentLocation() != null && roomView.getBgScaleX() > 0) {
            String locationName = roomView.getState().getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                scaledX = (int)(position.x * roomView.getBgScaleX());
                scaledY = (int)(position.y * roomView.getBgScaleY());
            }
        }
        
        int width, height;
        
        // Check if we're in a room with coordinates and have width info from coordinates
        int displayWidth = -1;
        if (roomView.getState() != null && roomView.getState().getCurrentLocation() != null) {
            String locationName = roomView.getState().getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                displayWidth = RoomCoordinateManager.getObjectWidth(locationName, objectName, roomView.getBgScaleX());
            }
        }
        
        if (displayWidth > 0) {
            // Use width from coordinates file, calculate height from image aspect ratio
            width = displayWidth;
            // Get the image to calculate aspect ratio - try to find GameObject by name
            GameObject obj = null;
            if (roomView.getState() != null && roomView.getState().getCurrentLocationObject() != null) {
                String objNameLower = objectName.toLowerCase();
                for (GameObject gameObj : roomView.getState().getCurrentLocationObject().getObjects()) {
                    String gameObjNameLower = gameObj.getName().toLowerCase();
                    // Try exact match or key match (objectName might be a key like "desk_chair")
                    if (gameObjNameLower.equals(objNameLower) || 
                        gameObjNameLower.replace(" ", "_").equals(objNameLower) ||
                        objNameLower.replace("_", " ").equals(gameObjNameLower)) {
                        obj = gameObj;
                        break;
                    }
                }
            }
            Image img = obj != null ? RoomImageManager.getObjectImage(obj, roomView.getState()) : null;
            if (img != null) {
                int imgWidth = img.getWidth(null);
                int imgHeight = img.getHeight(null);
                if (imgWidth > 0 && imgHeight > 0) {
                    height = (int) ((double) width * imgHeight / imgWidth);
                } else {
                    height = width; // Fallback
                }
            } else {
                // If we can't get the image, try loading it directly using the imagePath from coordinates
                String locationName = roomView.getState() != null && roomView.getState().getCurrentLocation() != null ? roomView.getState().getCurrentLocation() : "";
                String imagePath = RoomCoordinateManager.hasCoordinates(locationName) ? 
                                  RoomCoordinateManager.getObjectImagePath(locationName, objectName) : null;
                if (imagePath != null && !imagePath.isEmpty()) {
                    String path = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
                    URL url = CollisionDetector.class.getResource("/" + path);
                    if (url != null) {
                        Image img2 = new ImageIcon(url).getImage();
                        int imgWidth = img2.getWidth(null);
                        int imgHeight = img2.getHeight(null);
                        if (imgWidth > 0 && imgHeight > 0) {
                            height = (int) ((double) width * imgHeight / imgWidth);
                        } else {
                            height = width; // Fallback
                        }
                    } else {
                        height = width; // Fallback
                    }
                } else {
                    height = width; // Fallback
                }
            }
        } else {
            // Fallback to default sizing logic
            String lower = objectName.toLowerCase();
            int size = OBJECT_SIZE;
            if (lower.contains("bed")) size = OBJECT_SIZE * 3;
            else if (lower.contains("wardrobe")) size = OBJECT_SIZE * 3;
            else if (lower.contains("drawer")) size = OBJECT_SIZE * 2;
            else if (lower.contains("chair")) size = 20;
            else if (lower.contains("table") || lower.contains("desk")) size = OBJECT_SIZE * 2;
            width = size;
            height = size;
        }
        
        return new Rectangle(scaledX, scaledY, width, height);
    }

    /**
     * Checks if a spot is blocked by furniture.
     * 
     * This is used when placing scattered items to make sure they
     * don't spawn inside tables or beds. Unlike collision detection
     * for movement, we use full visual bounds here.
     * 
     * @param rect the area to check
     * @return true if furniture occupies this space
     */
    public boolean wouldOverlapWithFurniture(Rectangle rect) {
        // Check collisions with regular objects (only if they have "furniture" attribute)
        for (var entry : roomView.getObjectPositions().entrySet()) {
            String objectName = entry.getKey();
            // Only check furniture objects
            if (!roomView.hasFurnitureAttribute(objectName)) {
                continue;
            }
            Point objPos = entry.getValue();
            Rectangle objRect = getObjectBounds(objectName, objPos);
            if (rect.intersects(objRect)) {
                return true;
            }
        }

        // Check collisions with containers (only if they have "furniture" attribute)
        for (var entry : roomView.getContainerPositions().entrySet()) {
            String containerName = entry.getKey();
            // Only check furniture containers
            if (!roomView.hasFurnitureAttribute(containerName)) {
                continue;
            }
            Point containerPos = entry.getValue();
            Rectangle containerRect = getObjectBounds(containerName, containerPos);
            if (rect.intersects(containerRect)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Hunts for a clear spot to place a scattered item.
     * 
     * Items shouldn't spawn inside furniture, so we try random positions
     * until we find one that's open. The randomness is seeded by the
     * item and location names so items land in consistent spots between
     * game sessions.
     * 
     * @param itemName affects the random seed for consistent placement
     * @param roomWidth how wide the room is
     * @param roomHeight how tall the room is
     * @param locationName which room we're placing in
     * @return a position that doesn't overlap with furniture
     */
    public Point findSafePositionForItem(String itemName, int roomWidth, int roomHeight, String locationName) {
        java.util.Random r = new java.util.Random((locationName + itemName).hashCode());
        int maxAttempts = 50;
        int itemSize = OBJECT_SIZE; // Default size for scattered items
        
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int x = 60 + r.nextInt(roomWidth - 140);
            int y = 80 + r.nextInt(roomHeight - 180);
            
            // Check if this position would overlap with furniture
            Rectangle itemRect = new Rectangle(x, y, itemSize, itemSize);
            if (!wouldOverlapWithFurniture(itemRect)) {
                return new Point(x, y);
            }
        }
        
        // If we couldn't find a safe position after many attempts, return a default position
        // This shouldn't happen in a normal room, but provides a fallback
        return new Point(roomWidth / 2, roomHeight / 2);
    }
    
    /**
     * Does pixel level collision checking for irregular shapes.
     * 
     * Some objects like the kitchen island have weird outlines that
     * don't match a simple rectangle. For these we actually check the
     * image pixels to see if the player is hitting something solid.
     * Transparent pixels don't count as collisions.
     * 
     * We sample a grid of points rather than every pixel because
     * checking everything would be too slow. A small buffer avoids
     * false positives at edges.
     * 
     * @param rect where the player is trying to go
     * @param objectPos where the object sits unscaled
     * @param objectName which object to check against
     * @return true if solid pixels are in the way
     */
    private boolean intersectsObjectPixels(Rectangle rect, Point objectPos, String objectName) {
        // Get the scaled object bounds
        Rectangle objectBounds = getObjectBounds(objectName, objectPos);
        
        // Check if rectangles overlap at all
        if (!rect.intersects(objectBounds)) {
            return false;
        }
        
        // Load the object image
        BufferedImage objectImage = getObjectImageForCollision(objectName);
        if (objectImage == null) {
            // Fallback to regular collision if image can't be loaded
            Rectangle objRect = getCollisionBounds(objectName, objectPos);
            return rect.intersects(objRect);
        }
        
        // Calculate the intersection area between player rect and object bounds
        Rectangle intersection = rect.intersection(objectBounds);
        if (intersection.isEmpty()) {
            return false;
        }
        
        // Scale factor: how much the image was scaled from original to display size
        double scaleX = (double) objectBounds.width / objectImage.getWidth();
        double scaleY = (double) objectBounds.height / objectImage.getHeight();
        
        // Add a small buffer to avoid edge cases (subtract a few pixels from the intersection)
        // This makes the collision detection more forgiving and avoids false positives at edges
        int buffer = 2; // pixels to subtract from each side
        Rectangle bufferedIntersection = new Rectangle(
            intersection.x + buffer,
            intersection.y + buffer,
            Math.max(0, intersection.width - buffer * 2),
            Math.max(0, intersection.height - buffer * 2)
        );
        
        if (bufferedIntersection.width <= 0 || bufferedIntersection.height <= 0) {
            return false; // Buffer removed entire intersection
        }
        
        // Use denser sampling for better accuracy
        // Sample every 2-3 pixels for small intersections, every 4-5 for larger ones
        int sampleStep = Math.max(2, Math.min(bufferedIntersection.width / 6, bufferedIntersection.height / 6));
        if (sampleStep < 2) sampleStep = 2; // Minimum step of 2 pixels
        
        // Count how many solid pixels we find
        int solidPixelCount = 0;
        int totalSamples = 0;
        
        // Sample points in a grid pattern across the buffered intersection
        for (int y = bufferedIntersection.y; y < bufferedIntersection.y + bufferedIntersection.height; y += sampleStep) {
            for (int x = bufferedIntersection.x; x < bufferedIntersection.x + bufferedIntersection.width; x += sampleStep) {
                totalSamples++;
                
                // Convert screen coordinates to image coordinates
                int imgX = (int)((x - objectBounds.x) / scaleX);
                int imgY = (int)((y - objectBounds.y) / scaleY);
                
                // Clamp to image bounds
                if (imgX >= 0 && imgX < objectImage.getWidth() && 
                    imgY >= 0 && imgY < objectImage.getHeight()) {
                    
                    // Check if pixel is not transparent (alpha channel)
                    int pixel = objectImage.getRGB(imgX, imgY);
                    int alpha = (pixel >> 24) & 0xFF;
                    
                    // Consider pixel solid if it's not transparent (alpha > 75% for stricter detection)
                    // Higher threshold (192 instead of 128) makes it more accurate
                    if (alpha > 192) {
                        solidPixelCount++;
                    }
                }
            }
        }
        
        // Require at least 30% of sampled points to be solid for a collision
        // This prevents false positives from single edge pixels
        if (totalSamples == 0) {
            return false;
        }
        
        double solidRatio = (double) solidPixelCount / totalSamples;
        return solidRatio >= 0.3; // At least 30% of samples must be solid
    }
    
    /**
     * Grabs the image for an object so we can check its pixels.
     * 
     * For pixel perfect collision we need the actual image data.
     * This loads it from the resources and converts to BufferedImage
     * so we can read individual pixel values.
     * 
     * @param objectName which object's image to load
     * @return the image ready for pixel access, or null if not found
     */
    private BufferedImage getObjectImageForCollision(String objectName) {
        // Try to get image from RoomImageManager or load directly
        if (roomView.getState() != null && roomView.getState().getCurrentLocation() != null) {
            String locationName = roomView.getState().getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                String imagePath = RoomCoordinateManager.getObjectImagePath(locationName, objectName);
                if (imagePath != null && !imagePath.isEmpty()) {
                    String path = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
                    URL url = CollisionDetector.class.getResource("/" + path);
                    if (url != null) {
                        Image img = new ImageIcon(url).getImage();
                        // Convert to BufferedImage for pixel access
                        if (img instanceof BufferedImage) {
                            return (BufferedImage) img;
                        } else {
                            // Convert Image to BufferedImage
                            BufferedImage buffered = new BufferedImage(
                                img.getWidth(null), 
                                img.getHeight(null), 
                                BufferedImage.TYPE_INT_ARGB
                            );
                            Graphics2D g = buffered.createGraphics();
                            g.drawImage(img, 0, 0, null);
                            g.dispose();
                            return buffered;
                        }
                    }
                }
            }
        }
        return null;
    }
}


