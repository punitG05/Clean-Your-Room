package game.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Player inventory for storing picked up items.
 * Regular items max out at 9, but tools like the key, bone, and broom
 * have their own slots and dont count toward the limit.
 *
 * @author ethan
 */
public class Inventory {

    /** Max regular items the player can hold */
    public static final int MAX_CAPACITY = 9;

    /** Item names currently in inventory */
    private List<String> items;

    /** Quick lookup from name to actual GameObject */
    private Map<String, GameObject> itemObjects;

    /**
     * Creates an empty inventory ready to fill.
     */
    public Inventory() {
        this.items = new ArrayList<>();
        this.itemObjects = new HashMap<>();
    }

    /**
     * Checks if the item is a tool that gets its own dedicated slot.
     *
     * @param itemName name to check
     * @return true if its a key, bone, or broom
     */
    private boolean isTool(String itemName) {
        if (itemName == null) return false;
        String lowerName = itemName.toLowerCase();
        return lowerName.contains("key") || lowerName.contains("bone") || lowerName.contains("broom");
    }

    /**
     * Counts how many regular non-tool items are in inventory.
     *
     * @return count of regular items
     */
    public int getRegularItemCount() {
        int count = 0;
        for (String item : items) {
            if (!isTool(item)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Checks if inventory is full for regular items.
     * Tools can always be added.
     *
     * @return true if at capacity
     */
    public boolean isFull() {
        return getRegularItemCount() >= MAX_CAPACITY;
    }

    /**
     * Returns how much space is left for regular items.
     *
     * @return remaining slots
     */
    public int getRemainingSpace() {
        return MAX_CAPACITY - getRegularItemCount();
    }

    /**
     * Gets the list of all item names in inventory.
     *
     * @return item names
     */
    public List<String> getItems() {
        return items;
    }

    /**
     * Adds an item by name to inventory.
     * Tools always fit, regular items need available space.
     *
     * @param itemName name to add
     * @return true if added, false if full
     */
    public boolean addItem(String itemName) {
        if (items.contains(itemName)) {
            return true;
        }
        
        if (isTool(itemName)) {
            items.add(itemName);
            return true;
        }
        
        int currentRegularCount = getRegularItemCount();
        if (currentRegularCount >= MAX_CAPACITY) {
            return false;
        }
        
        items.add(itemName);
        return true;
    }

    /**
     * Removes an item by name from inventory.
     *
     * @param itemName name to remove
     * @return true if removed, false if not found
     */
    public boolean removeItem(String itemName) {
        boolean removed = items.remove(itemName);
        if (removed) {
            itemObjects.remove(itemName);
        }
        return removed;
    }

    /**
     * Checks if inventory contains an item by name.
     *
     * @param itemName name to look for
     * @return true if present
     */
    public boolean contains(String itemName) {
        return items.contains(itemName);
    }

    /**
     * Checks if inventory contains a specific GameObject.
     *
     * @param obj object to find
     * @return true if present
     */
    public boolean contains(GameObject obj) {
        return obj != null && items.contains(obj.getName());
    }

    /**
     * Gets a GameObject from inventory by name.
     * Tries exact match first, then case insensitive.
     *
     * @param itemName name to find
     * @return the object or null if not found
     */
    public GameObject getItem(String itemName) {
        GameObject item = itemObjects.get(itemName);
        if (item != null) {
            return item;
        }
        for (Map.Entry<String, GameObject> entry : itemObjects.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(itemName)) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * Adds a GameObject to inventory.
     * Tools always fit, regular items need available space.
     *
     * @param obj object to add
     * @return true if added, false if full
     */
    public boolean addItem(GameObject obj) {
        if (obj == null) {
            return false;
        }
        
        String itemName = obj.getName();
        if (items.contains(itemName)) {
            itemObjects.put(itemName, obj);
            return true;
        }
        
        if (isTool(itemName)) {
            items.add(itemName);
            itemObjects.put(itemName, obj);
            return true;
        }
        
        int currentRegularCount = getRegularItemCount();
        if (currentRegularCount >= MAX_CAPACITY) {
            return false;
        }
        
        items.add(itemName);
        itemObjects.put(itemName, obj);
        return true;
    }

    /**
     * Clears all items from inventory. Used on game restart.
     */
    public void clear() {
        items.clear();
        itemObjects.clear();
    }

    @Override
    public String toString() {
        return "Inventory{" +
                "items=" + items +
                '}';
    }
}
