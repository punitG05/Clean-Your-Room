package game.ui;

import game.model.GameObject;
import game.system.GameState;
import game.model.Location;

import javax.swing.ImageIcon;
import java.awt.*;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages loading and caching of game images.
 *
 * Handles sprites, backgrounds, and character images.
 * Images are cached to avoid repeated disk access.
 *
 * @author ethan
 * @author isabel
 */
public class RoomImageManager {
    
    /** Static cache of loaded images */
    private static Map<String, Image> objectImages = new HashMap<>();
    private static boolean imagesLoaded = false;
    
    /**
     * Loads common images from resources folder.
     * File naming uses lowercase with underscores.
     */
    public static void loadImages() {
        if (imagesLoaded) return;
        
        String[] names = {
            // Objects from game
            "toy car", "teddy bear", "sock", "dirty sock", "shirt", "bone",
            "key", "broom", "phone", "toy bin", "laundry basket", "desk",
            "bed", "dust pile", "ball", "drawer", "backpack",
            // Furniture images
            "coffee table", "lamp", "mat", "nightstand", "table", 
            "trash can", "wardrobe", "window",
            // Chair orientations
            "chair_back", "chair_left", "chair_right", "desk_chair",
            // Characters
            "mom", "dog"
        };
        for (String name : names) {
            String filename = name.replace(" ", "_").toLowerCase() + ".png";
            URL url = RoomImageManager.class.getResource("/images/" + filename);
            if (url != null) {
                String key = name.replace(" ", "_").toLowerCase();
                objectImages.put(key, new ImageIcon(url).getImage());
            }
        }
        
        // Mom walking sprites for cutscenes
        String[] momDirections = {"left", "right"};
        String[] walkFrames = {"walk1", "walk2"};
        for (String dir : momDirections) {
            for (String frame : walkFrames) {
                String walkKey = "mom_character_" + dir + "_" + frame;
                String walkPath = "images/mom_character/" + dir + "_" + frame + ".png";
                URL walkUrl = RoomImageManager.class.getResource("/" + walkPath);
                if (walkUrl != null) {
                    objectImages.put(walkKey, new ImageIcon(walkUrl).getImage());
                }
            }
        }
        
        // Dog walking animation frames
        String[] dogDirections = {"left", "right"};
        String[] dogWalkFrames = {"1", "2", "3"};
        for (String dir : dogDirections) {
            for (String frame : dogWalkFrames) {
                String walkKey = "dog_walk_" + dir + "_" + frame;
                String walkPath = "images/dog/dog_walk_" + dir + "_" + frame + ".png";
                URL walkUrl = RoomImageManager.class.getResource("/" + walkPath);
                if (walkUrl != null) {
                    objectImages.put(walkKey, new ImageIcon(walkUrl).getImage());
                }
            }
        }
        
        imagesLoaded = true;
    }
    
    /**
     * Gets sprite for an object. Checks imagePath first, then naming convention.
     */
    public static Image getObjectImage(GameObject obj, GameState state) {
        return getObjectImage(obj, obj != null ? obj.getDirection() : 0, obj != null && obj.isWalking(), state);
    }
    
    /**
     * Gets sprite with specified direction and walking state.
     */
    public static Image getObjectImage(GameObject obj, int direction, boolean isWalking, GameState state) {
        if (obj == null) return null;
        
        // Check for directional images
        if (obj.hasDirectionalImages() && obj.getImagePath() != null) {
            Image dirImg = getDirectionalImage(obj, direction, isWalking);
            if (dirImg != null) return dirImg;
        }
        
        // Check explicit imagePath
        if (obj.getImagePath() != null && !obj.getImagePath().isEmpty()) {
            String imagePath = obj.getImagePath();
            
            // Handle JSON image map format
            if (imagePath.trim().startsWith("{")) {
                Image mapImg = parseImageMap(obj, direction, isWalking);
                if (mapImg != null) return mapImg;
            }
            
            // Normalize path
            if (imagePath.startsWith("/")) {
                imagePath = imagePath.substring(1);
            }
            if (!imagePath.startsWith("images/")) {
                imagePath = "images/" + imagePath;
            }
            
            URL url = RoomImageManager.class.getResource("/" + imagePath);
            if (url != null) {
                return new ImageIcon(url).getImage();
            }
        }
        
        // Fall back to naming convention
        String name = obj.getName();
        String lower = name.toLowerCase();
        String key = lower.replace(" ", "_");
        
        // Try directional filenames
        if (obj.hasDirectionalImages()) {
            String[] dirNames = {"down", "left", "right", "up"};
            String dirName = dirNames[direction];
            String dirKey = key + "_" + dirName;
            if (isWalking) {
                dirKey = key + "_walk_" + dirName;
            }
            if (objectImages.containsKey(dirKey)) {
                return objectImages.get(dirKey);
            }
            // Try loading from resources
            String dirPath = "images/" + dirKey + ".png";
            URL dirUrl = RoomImageManager.class.getResource("/" + dirPath);
            if (dirUrl != null) {
                Image img = new ImageIcon(dirUrl).getImage();
                objectImages.put(dirKey, img);
                return img;
            }
        }
        
        // Chair orientations
        if (lower.equals("chair left")) return objectImages.get("chair_left");
        if (lower.equals("chair right")) return objectImages.get("chair_right");
        if (lower.equals("chair top")) return objectImages.get("chair_back");
        if (lower.equals("chair bottom")) return objectImages.get("desk_chair");
        
        // Check coordinate files for image paths
        if (state != null && state.getCurrentLocation() != null) {
            String locationName = state.getCurrentLocation();
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                String imagePath = RoomCoordinateManager.getObjectImagePath(locationName, name);
                if (imagePath != null && !imagePath.isEmpty()) {
                    String path = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
                    URL url = RoomImageManager.class.getResource("/" + path);
                    if (url != null) {
                        Image img = new ImageIcon(url).getImage();
                        objectImages.put(key, img);
                        return img;
                    }
                }
            }
        }
        
        // Check cache
        if (objectImages.containsKey(key)) return objectImages.get(key);
        
        // Bedroom furniture special cases
        String bedroomImageName = null;
        if (key.equals("sofa")) {
            bedroomImageName = "sofa";
        } else if (key.equals("bookshelf")) {
            URL bookshelfUrl = RoomImageManager.class.getResource("/images/bedroom/bookshelf_1.png");
            if (bookshelfUrl != null) {
                Image img = new ImageIcon(bookshelfUrl).getImage();
                objectImages.put(key, img);
                return img;
            }
            bedroomImageName = "bookshelf";
        } else if (key.equals("dresser") || key.equals("tall_dresser")) {
            bedroomImageName = "dresser";
        } else if (key.equals("desk") || key.contains("desk")) {
            if (key.equals("desk_chair")) {
                bedroomImageName = "desk_chair_1";
            } else if (key.equals("desk_plant")) {
                bedroomImageName = "plant";
            } else {
                bedroomImageName = "desk_1";
            }
        } else if (key.equals("coffee_table")) {
            bedroomImageName = "coffee_table";
        } else if (key.equals("trash_can") || key.contains("trash")) {
            bedroomImageName = "trash_can";
        } else if (key.equals("wardrobe")) {
            bedroomImageName = "wardrobe";
        } else if (key.equals("nightstand")) {
            bedroomImageName = "nightstand";
        } else if (key.equals("lamp")) {
            bedroomImageName = "lamp";
        } else if (key.equals("lamp2")) {
            bedroomImageName = "lamp2";
        } else if (key.equals("plant") || key.equals("potted_plant")) {
            bedroomImageName = "plant";
        }
        
        if (bedroomImageName != null) {
            String bedroomPath = "images/bedroom/" + bedroomImageName + ".png";
            URL bedroomUrl = RoomImageManager.class.getResource("/" + bedroomPath);
            if (bedroomUrl != null) {
                Image img = new ImageIcon(bedroomUrl).getImage();
                objectImages.put(key, img);
                return img;
            }
        }
        
        // Handle name mismatches
        if (key.contains("drawer")) {
            URL drawerUrl = RoomImageManager.class.getResource("/images/bedroom/drawer.png");
            if (drawerUrl == null) {
                drawerUrl = RoomImageManager.class.getResource("/images/drawer.png");
            }
            if (drawerUrl != null) {
                Image img = new ImageIcon(drawerUrl).getImage();
                objectImages.put("drawer", img);
                return img;
            }
            return objectImages.get("drawer");
        }
        if (key.contains("basket")) return objectImages.get("laundry_basket");
        
        return null;
    }
    
    /**
     * Parses JSON image map for directional sprites.
     */
    private static Image parseImageMap(GameObject obj, int direction, boolean isWalking) {
        try {
            String imagePathJson = obj.getImagePath();
            String[] dirNames = {"down", "left", "right", "up"};
            String dirName = dirNames[direction];
            
            // Extract path for current direction
            String searchPattern = "\"" + dirName + "\"\\s*:\\s*\"([^\"]+)\"";
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(searchPattern);
            java.util.regex.Matcher matcher = pattern.matcher(imagePathJson);
            
            if (matcher.find()) {
                String path = matcher.group(1);
                // Check for walking sprite
                if (isWalking && imagePathJson.contains("\"walking\"")) {
                    String walkPattern = "\"walking\"\\s*:\\s*\\[\\s*\"([^\"]+)\"";
                    java.util.regex.Pattern walkP = java.util.regex.Pattern.compile(walkPattern);
                    java.util.regex.Matcher walkM = walkP.matcher(imagePathJson);
                    if (walkM.find()) {
                        path = walkM.group(1);
                    }
                }
                
                // Load image
                if (path.startsWith("/")) path = path.substring(1);
                if (!path.startsWith("images/")) path = "images/" + path;
                URL url = RoomImageManager.class.getResource("/" + path);
                if (url != null) {
                    return new ImageIcon(url).getImage();
                }
            }
            
            // Try default fallback
            if (imagePathJson.contains("\"default\"")) {
                java.util.regex.Pattern defPattern = java.util.regex.Pattern.compile("\"default\"\\s*:\\s*\"([^\"]+)\"");
                java.util.regex.Matcher defMatcher = defPattern.matcher(imagePathJson);
                if (defMatcher.find()) {
                    String path = defMatcher.group(1);
                    if (path.startsWith("/")) path = path.substring(1);
                    if (!path.startsWith("images/")) path = "images/" + path;
                    URL url = RoomImageManager.class.getResource("/" + path);
                    if (url != null) {
                        return new ImageIcon(url).getImage();
                    }
                }
            }
        } catch (Exception e) {
            // Fall through to other methods
        }
        return null;
    }
    
    /**
     * Gets directional sprite using naming convention.
     */
    private static Image getDirectionalImage(GameObject obj, int direction, boolean isWalking) {
        String name = obj.getName();
        String baseName = name.toLowerCase().replace(" ", "_");
        String[] dirNames = {"down", "left", "right", "up"};
        String dirName = dirNames[direction];
        
        // Try walking sprite first
        if (isWalking) {
            String walkKey = baseName + "_walk_" + dirName;
            if (objectImages.containsKey(walkKey)) {
                return objectImages.get(walkKey);
            }
            String walkPath = "images/" + walkKey + ".png";
            URL walkUrl = RoomImageManager.class.getResource("/" + walkPath);
            if (walkUrl != null) {
                Image img = new ImageIcon(walkUrl).getImage();
                objectImages.put(walkKey, img);
                return img;
            }
        }
        
        // Try directional sprite
        String dirKey = baseName + "_" + dirName;
        if (objectImages.containsKey(dirKey)) {
            return objectImages.get(dirKey);
        }
        String dirPath = "images/" + dirKey + ".png";
        URL dirUrl = RoomImageManager.class.getResource("/" + dirPath);
        if (dirUrl != null) {
            Image img = new ImageIcon(dirUrl).getImage();
            objectImages.put(dirKey, img);
            return img;
        }
        
        // Fallback to base name
        if (objectImages.containsKey(baseName)) {
            return objectImages.get(baseName);
        }
        
        return null;
    }
    
    /**
     * Loads background image for current room.
     */
    public static Image loadRoomBackground(GameState state) {
        if (state == null) return null;
        
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return null;
        
        String locationName = loc.getName();
        
        // Check coordinate files for background path
        if (RoomCoordinateManager.hasCoordinates(locationName)) {
            RoomCoordinateManager.loadCoordinates(locationName);
            if (RoomCoordinateManager.hasCoordinates(locationName)) {
                String imagePath = RoomCoordinateManager.getBackgroundImagePath(locationName);
                if (imagePath != null && !imagePath.isEmpty()) {
                    String path = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
                    URL url = RoomImageManager.class.getResource("/" + path);
                    if (url != null) {
                        return new ImageIcon(url).getImage();
                    }
                }
            }
            // Try default bedroom background
            URL url = RoomImageManager.class.getResource("/images/bedroom/bedroom_background.png");
            if (url != null) {
                return new ImageIcon(url).getImage();
            }
        } else {
            // Check location imagePath
            String imagePath = loc.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                if (imagePath.startsWith("/")) {
                    imagePath = imagePath.substring(1);
                }
                if (!imagePath.startsWith("images/")) {
                    imagePath = "images/" + imagePath;
                }
                URL url = RoomImageManager.class.getResource("/" + imagePath);
                if (url != null) {
                    return new ImageIcon(url).getImage();
                }
            }
        }
        return null;
    }
    
    /**
     * Returns the image cache for direct access.
     */
    public static Map<String, Image> getImageCache() {
        return objectImages;
    }
    
    /**
     * Calculates preferred size based on background image dimensions.
     */
    public static Dimension getPreferredSizeFromBackground(Image roomBackgroundImage, GameState state) {
        if (roomBackgroundImage == null) return null;
        
        Location loc = state != null ? state.getCurrentLocationObject() : null;
        if (loc == null) return null;
        
        String locationName = loc.getName();
        boolean hasCoordinates = RoomCoordinateManager.hasCoordinates(locationName);
        
        if (hasCoordinates) {
            int originalWidth = RoomCoordinateManager.loadCoordinates(locationName);
            if (originalWidth > 0) {
                int imgWidth = roomBackgroundImage.getWidth(null);
                int imgHeight = roomBackgroundImage.getHeight(null);
                if (imgWidth > 0 && imgHeight > 0) {
                    double aspectRatio = (double) imgHeight / imgWidth;
                    int preferredWidth = originalWidth;
                    int preferredHeight = (int)(originalWidth * aspectRatio);
                    return new Dimension(preferredWidth, preferredHeight);
                }
            }
        }
        
        // Use image dimensions directly
        int imgWidth = roomBackgroundImage.getWidth(null);
        int imgHeight = roomBackgroundImage.getHeight(null);
        if (imgWidth > 0 && imgHeight > 0) {
            return new Dimension(imgWidth, imgHeight);
        }
        
        return null;
    }
}
