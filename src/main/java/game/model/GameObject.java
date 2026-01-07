package game.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for all objects in the game world.
 * Can be pickable items, fixed furniture, or containers holding hidden stuff.
 * Each object has a name, description, attributes for rule matching,
 * and an optional image path for display.
 *
 * @author ethan
 * @author punit
 */
public class GameObject {

    /** Unique object name used for identification */
    private String name;

    /** Description shown when examining */
    private String description;

    /** Attributes used for rule matching like sharp, heavy, toy */
    private List<String> attributes;

    /** Hidden objects revealed when examining */
    private List<GameObject> containedObjects;

    /** Whether player can pick this up */
    private boolean canPickup;

    /** Path to sprite image, can also be JSON for directional sprites */
    private String imagePath;
    
    /** Facing direction for directional sprites */
    private int direction = 0;
    
    /** Whether currently in walking animation */
    private boolean isWalking = false;
    
    /** Whether this object has directional images */
    private boolean hasDirectionalImages = false;
    
    /** Valid containers this item can be dropped into */
    private List<String> dropTargets;
    
    /** Coordinate fields for room positioning */
    private Integer x;
    private Integer y;
    private Integer displayWidth;
    private Integer z;
    private Integer rotation;

    /**
     * Default constructor for JSON loading.
     */
    public GameObject() {
        this.attributes = new ArrayList<>();
        this.containedObjects = new ArrayList<>();
        this.dropTargets = new ArrayList<>();
    }

    /**
     * Creates an object with name, description, and pickable state.
     *
     * @param name object name
     * @param description examine text
     * @param canPickup whether it can be picked up
     */
    public GameObject(String name, String description, boolean canPickup) {
        this.name = name;
        this.description = description;
        this.canPickup = canPickup;
        this.attributes = new ArrayList<>();
        this.containedObjects = new ArrayList<>();
    }

    /**
     * Gets the object name.
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the object name.
     *
     * @param name new name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the description shown when examining.
     *
     * @return description text
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description.
     *
     * @param description new text
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the list of attributes for rule matching.
     *
     * @return attribute list
     */
    public List<String> getAttributes() {
        return attributes;
    }

    /**
     * Sets the attribute list.
     *
     * @param attributes new list
     */
    public void setAttributes(List<String> attributes) {
        this.attributes = attributes;
    }

    /**
     * Gets objects hidden inside this one.
     *
     * @return contained objects
     */
    public List<GameObject> getContainedObjects() {
        return containedObjects;
    }

    /**
     * Sets the contained objects.
     *
     * @param containedObjects new list
     */
    public void setContainedObjects(List<GameObject> containedObjects) {
        this.containedObjects = containedObjects;
    }

    /**
     * Returns true if player can pick this up.
     *
     * @return pickable state
     */
    public boolean canPickup() {
        return canPickup;
    }

    /**
     * Sets whether player can pick this up.
     *
     * @param canPickup new state
     */
    public void setCanPickup(boolean canPickup) {
        this.canPickup = canPickup;
    }

    /**
     * Gets the sprite image path.
     *
     * @return image path
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Sets the sprite image path.
     *
     * @param imagePath new path
     */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Gets the facing direction for directional sprites.
     *
     * @return direction value
     */
    public int getDirection() {
        return direction;
    }

    /**
     * Sets the facing direction by number.
     *
     * @param direction 0=down, 1=left, 2=right, 3=up
     */
    public void setDirection(int direction) {
        this.direction = direction;
    }
    
    /**
     * Sets the facing direction by name.
     *
     * @param directionName up, down, left, or right
     */
    public void setDirection(String directionName) {
        switch (directionName.toLowerCase()) {
            case "up": this.direction = 3; break;
            case "down": this.direction = 0; break;
            case "left": this.direction = 1; break;
            case "right": this.direction = 2; break;
            default: this.direction = 0; break;
        }
    }

    /**
     * Returns true if in walking animation state.
     *
     * @return walking state
     */
    public boolean isWalking() {
        return isWalking;
    }

    /**
     * Sets the walking animation state.
     *
     * @param walking new state
     */
    public void setWalking(boolean walking) {
        isWalking = walking;
    }

    /**
     * Returns true if object has directional sprites.
     *
     * @return has directional images
     */
    public boolean hasDirectionalImages() {
        return hasDirectionalImages;
    }

    /**
     * Sets whether object has directional sprites.
     *
     * @param hasDirectionalImages new state
     */
    public void setHasDirectionalImages(boolean hasDirectionalImages) {
        this.hasDirectionalImages = hasDirectionalImages;
    }

    /**
     * Gets valid container names for dropping this item.
     *
     * @return drop target list
     */
    public List<String> getDropTargets() {
        return dropTargets != null ? dropTargets : new ArrayList<>();
    }

    /**
     * Sets valid drop targets.
     *
     * @param dropTargets new list
     */
    public void setDropTargets(List<String> dropTargets) {
        this.dropTargets = dropTargets != null ? dropTargets : new ArrayList<>();
    }

    /**
     * Gets x coordinate for room positioning.
     *
     * @return x value
     */
    public Integer getX() {
        return x;
    }

    /**
     * Sets x coordinate.
     *
     * @param x new value
     */
    public void setX(Integer x) {
        this.x = x;
    }

    /**
     * Gets y coordinate for room positioning.
     *
     * @return y value
     */
    public Integer getY() {
        return y;
    }

    /**
     * Sets y coordinate.
     *
     * @param y new value
     */
    public void setY(Integer y) {
        this.y = y;
    }

    /**
     * Gets the display width for rendering.
     *
     * @return display width
     */
    public Integer getDisplayWidth() {
        return displayWidth;
    }

    /**
     * Sets display width.
     *
     * @param displayWidth new value
     */
    public void setDisplayWidth(Integer displayWidth) {
        this.displayWidth = displayWidth;
    }

    /**
     * Gets z layer for rendering order.
     *
     * @return z value
     */
    public Integer getZ() {
        return z;
    }

    /**
     * Sets z layer.
     *
     * @param z new value
     */
    public void setZ(Integer z) {
        this.z = z;
    }

    /**
     * Gets rotation angle.
     *
     * @return rotation value
     */
    public Integer getRotation() {
        return rotation;
    }

    /**
     * Sets rotation.
     *
     * @param rotation new value
     */
    public void setRotation(Integer rotation) {
        this.rotation = rotation;
    }

    /**
     * Adds an attribute to this object.
     *
     * @param attribute attribute to add
     */
    public void addAttribute(String attribute) {
        attributes.add(attribute);
    }

    /**
     * Adds a hidden object inside this one.
     *
     * @param obj object to hide
     */
    public void addContainedObject(GameObject obj) {
        containedObjects.add(obj);
    }

    /**
     * Returns true if this object has hidden items inside.
     *
     * @return has hidden objects
     */
    public boolean hasHiddenObjects() {
        return !containedObjects.isEmpty();
    }

    /**
     * Alias for canPickup for consistent API.
     *
     * @return pickable state
     */
    public boolean isPickable() {
        return canPickup;
    }

    /**
     * Returns true if this object cant be dropped.
     * Override in subclasses for special items.
     *
     * @return non-droppable state
     */
    public boolean isNonDroppable() {
        return false;
    }

    /**
     * Creates a copy of this object with same properties.
     *
     * @return cloned object
     */
    public GameObject cloneObject() {
        GameObject copy = new GameObject(this.name, this.description, this.canPickup);
        copy.setAttributes(new ArrayList<>(this.attributes));
        copy.setContainedObjects(new ArrayList<>(this.containedObjects));
        copy.setImagePath(this.imagePath);
        copy.setDirection(this.direction);
        copy.setWalking(this.isWalking);
        copy.setHasDirectionalImages(this.hasDirectionalImages);
        copy.setDropTargets(this.dropTargets != null ? new ArrayList<>(this.dropTargets) : new ArrayList<>());
        return copy;
    }

    @Override
    public String toString() {
        return "GameObject{name='" + name + "', canPickup=" + canPickup + "}";
    }
}
