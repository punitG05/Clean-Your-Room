package game.ui;

/**
 * Central hub for all UI sizing calculations.
 * 
 * @author ethan
 */
public class UIAspectRatios {
    
    // Reference dimensions (from bedroom.json and images)
    private static final int REFERENCE_GAME_FRAME_WIDTH = 650;
    private static final int REFERENCE_GAME_FRAME_HEIGHT = 494; // Calculated from bedroom_background.png aspect ratio
    
    // Game frame aspect ratio (calculated from reference dimensions)
    private static final double GAME_FRAME_ASPECT_RATIO = (double) REFERENCE_GAME_FRAME_HEIGHT / REFERENCE_GAME_FRAME_WIDTH;
    
    // Top banner configuration
    private static final double TOP_BANNER_HEIGHT_MULTIPLIER = 1.2;
    // text_area_cropped.png dimensions: 1225x164
    private static final double TOP_BANNER_IMAGE_ASPECT_RATIO = 164.0 / 1225.0;
    
    // Calculated ratios
    private static final double TOP_BANNER_TO_FRAME_RATIO;
    
    static {
        // Calculate top banner height relative to game frame width
        int referenceBannerHeight = (int) (REFERENCE_GAME_FRAME_WIDTH * TOP_BANNER_IMAGE_ASPECT_RATIO * TOP_BANNER_HEIGHT_MULTIPLIER);
        TOP_BANNER_TO_FRAME_RATIO = (double) referenceBannerHeight / REFERENCE_GAME_FRAME_WIDTH;
    }
    
    /**
     * Gets the reference game frame width.
     */
    public static int getReferenceGameFrameWidth() {
        return REFERENCE_GAME_FRAME_WIDTH;
    }
    
    /**
     * Gets the reference game frame height.
     */
    public static int getReferenceGameFrameHeight() {
        return REFERENCE_GAME_FRAME_HEIGHT;
    }
    
    /**
     * Gets the ratio of top banner height to game frame width.
     * This ensures the top banner scales proportionally with the game frame.
     * 
     * @return The ratio (banner height / game frame width)
     */
    public static double getTopBannerToFrameRatio() {
        return TOP_BANNER_TO_FRAME_RATIO;
    }
    
    /**
     * Calculates the top banner height for a given game frame width.
     * 
     * @param gameFrameWidth The width of the game frame
     * @return The calculated top banner height
     */
    public static int calculateTopBannerHeight(int gameFrameWidth) {
        return (int) (gameFrameWidth * TOP_BANNER_TO_FRAME_RATIO);
    }
    
    /**
     * Gets the game frame aspect ratio (height / width).
     * 
     * @return The aspect ratio
     */
    public static double getGameFrameAspectRatio() {
        return GAME_FRAME_ASPECT_RATIO;
    }
    
    /**
     * Calculates the game frame height for a given width using the centralized aspect ratio.
     * 
     * @param gameFrameWidth The width of the game frame
     * @return The calculated game frame height
     */
    public static int calculateGameFrameHeight(int gameFrameWidth) {
        return (int) (gameFrameWidth * GAME_FRAME_ASPECT_RATIO);
    }
}

