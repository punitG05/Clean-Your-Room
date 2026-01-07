package game.ui;

import javax.swing.ImageIcon;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles loading and caching images throughout the game.
 * 
 * This utility class exists to prevent repeated file reads for the same
 * images. Since our game uses lots of pixel art assets, we want to load
 * each one just once and reuse it. The cache makes things snappy.
 * 
 * When scaling images, we use nearest neighbor interpolation to keep
 * that crisp pixel art look instead of blurry anti aliased edges.
 * 
 * @author ethan
 */
public class ImageManager {

    /** Stores loaded images so we don't hit the disk repeatedly */
    private static final Map<String, ImageIcon> imageCache = new HashMap<>();
    
    /**
     * Loads an image from the resources folder.
     * 
     * If we've already loaded this image before, we just return the
     * cached version instead of reading the file again.
     * 
     * @param path where to find the image relative to resources
     * @return the loaded image, or null if something went wrong
     */
    public static ImageIcon getImage(String path) {
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }
        
        try {
            java.net.URL imageURL = ImageManager.class.getClassLoader().getResource(path);
            if (imageURL == null) {
                return null;
            }
            
            ImageIcon icon = new ImageIcon(imageURL);
            imageCache.put(path, icon);
            return icon;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Loads an image and scales it to the requested size.
     * 
     * We use fast scaling which behaves like nearest neighbor, keeping
     * those pixel art edges nice and sharp. Scaled versions get cached
     * too since the same image might need multiple sizes.
     * 
     * @param path where to find the original image
     * @param width how wide you want it
     * @param height how tall you want it
     * @return the scaled image, or null if loading failed
     */
    public static ImageIcon getScaledImage(String path, int width, int height) {
        String cacheKey = path + "_" + width + "x" + height;
        if (imageCache.containsKey(cacheKey)) {
            return imageCache.get(cacheKey);
        }
        
        ImageIcon original = getImage(path);
        if (original == null) {
            return null;
        }
        
        // Use SCALE_FAST (0) which is closest to nearest-neighbor for pixel-art
        // Alternatively, we could use a custom scaling method with Graphics2D
        Image scaled = original.getImage().getScaledInstance(
            width, height, Image.SCALE_FAST
        );
        ImageIcon scaledIcon = new ImageIcon(scaled);
        imageCache.put(cacheKey, scaledIcon);
        return scaledIcon;
    }
    
    /**
     * Wipes out all cached images.
     * 
     * You'd call this if memory is getting tight or when switching
     * between very different screens that don't share assets.
     */
    public static void clearCache() {
        imageCache.clear();
    }
}

