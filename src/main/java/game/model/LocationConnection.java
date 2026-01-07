package game.model;

/**
 * Simple labeled connection between two locations.
 * The label is what the player sees like closet or bathroom.
 * The target location is where it leads to.
 *
 * @author ethan
 */
public class LocationConnection {

    /** What player sees and clicks like closet or bathroom */
    private String label;

    /** Name of the destination location */
    private String targetLocation;

    /**
     * Default constructor for JSON loading.
     */
    public LocationConnection() {
    }

    /**
     * Creates a connection with label and destination.
     *
     * @param label clickable label
     * @param targetLocation where it goes
     */
    public LocationConnection(String label, String targetLocation) {
        this.label = label;
        this.targetLocation = targetLocation;
    }

    /**
     * Gets the label shown to player.
     *
     * @return label text
     */
    public String getLabel() {
        return label;
    }

    /**
     * Sets the label.
     *
     * @param label new label
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * Gets the destination location name.
     *
     * @return target location
     */
    public String getTargetLocation() {
        return targetLocation;
    }

    /**
     * Sets the destination.
     *
     * @param targetLocation new destination
     */
    public void setTargetLocation(String targetLocation) {
        this.targetLocation = targetLocation;
    }

    @Override
    public String toString() {
        return label + " -> " + targetLocation;
    }
}
