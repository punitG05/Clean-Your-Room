package game.model;

/**
 * Heavy furniture that cant be picked up but might be slideable.
 * Some furniture like chairs can be pushed into place as part of cleaning.
 *
 * @author ethan
 * @author punit
 */
public class Furniture extends GameObject {

    /** Whether this furniture can be slid or pushed */
    private boolean canSlide;
    
    /** Whether its already been slid into correct position */
    private boolean slidIn;

    /**
     * Default constructor for JSON loading.
     */
    public Furniture() {
        super();
        setCanPickup(false);
        this.canSlide = false;
        this.slidIn = false;
    }

    /**
     * Creates furniture with specified properties.
     *
     * @param name furniture name
     * @param description what you see when examining
     * @param canSlide whether it can be pushed
     */
    public Furniture(String name, String description, boolean canSlide) {
        super(name, description, false);
        this.canSlide = canSlide;
        this.slidIn = false;
        addAttribute("furniture");
        if (canSlide) addAttribute("slidable");
    }

    /**
     * Checks if this furniture can be slid.
     *
     * @return true if slideable
     */
    public boolean canSlide() { return canSlide; }
    
    /**
     * Sets whether this furniture can be slid.
     *
     * @param canSlide new value
     */
    public void setCanSlide(boolean canSlide) { this.canSlide = canSlide; }
    
    /**
     * Checks if furniture has been slid into place.
     *
     * @return true if already positioned
     */
    public boolean isSlidIn() { return slidIn; }
    
    /**
     * Sets the slid-in state.
     *
     * @param slidIn new value
     */
    public void setSlidIn(boolean slidIn) { this.slidIn = slidIn; }

    /**
     * Attempts to slide the furniture into place.
     *
     * @return result message for player
     */
    public String slideIn() {
        if (!canSlide) return "This furniture cannot be moved.";
        if (slidIn) return "The " + getName() + " is already in place.";
        slidIn = true;
        return "You slide the " + getName() + " into place.";
    }

    @Override
    public boolean isPickable() { return false; }
    
    @Override
    public String toString() {
        return "Furniture{name='" + getName() + "', canSlide=" + canSlide + ", slidIn=" + slidIn + "}";
    }
}
