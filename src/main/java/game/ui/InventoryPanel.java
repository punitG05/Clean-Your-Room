package game.ui;

import game.model.GameObject;
import game.system.GameState;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Inventory panel with 3x3 grid layout (9 slots total).
 * Displays player inventory items in a pixel-art style grid.
 */
public class InventoryPanel extends JPanel {
    private static final Color BG_DARK = new Color(92, 64, 51); // Dark brown
    private static final int SLOTS_PER_ROW = 3;
    private static final int TOTAL_SLOTS = 9;
    private static final int TOOL_SLOTS = 3; // Key, bone, broom
    
    private List<InventorySlot> slots;
    private List<InventorySlot> toolSlots; // Tool slots (key, bone, broom)
    private GameState gameState;
    private InventoryInteractionListener listener;
    
    // Drop mode state
    private boolean dropMode = false;
    private Set<String> selectedItems = new HashSet<>();
    private JButton dropButton;
    private JButton cancelButton;
    private DropActionListener dropActionListener;
    
    // Tool item names
    private static final String[] TOOL_NAMES = {"key", "bone", "broom"};
    
    public interface InventoryInteractionListener {
        void onItemClick(GameObject item);
        void onItemDoubleClick(GameObject item);
    }
    
    public interface DropActionListener {
        void onDropSelected(java.util.List<String> selectedItems);
        void onDropCancel();
    }
    
    public InventoryPanel(GameState gameState) {
        this.gameState = gameState;
        setLayout(null); // Use null layout to manually position slots
        setOpaque(false);
        // No border - parent container handles padding
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        
        // Create tool slots (transparent, for key, bone, broom)
        toolSlots = new ArrayList<>();
        for (int i = 0; i < TOOL_SLOTS; i++) {
            InventorySlot toolSlot = new InventorySlot(this, -1 - i); // Negative index for tool slots
            toolSlot.setToolSlot(true); // Mark as tool slot (transparent)
            toolSlots.add(toolSlot);
            add(toolSlot);
        }
        
        // Create regular inventory slots
        slots = new ArrayList<>();
        for (int i = 0; i < TOTAL_SLOTS; i++) {
            InventorySlot slot = new InventorySlot(this, i);
            slots.add(slot);
            add(slot);
        }
        
        // Create drop button (initially hidden)
        dropButton = new JButton("Drop");
        dropButton.setVisible(false);
        dropButton.setOpaque(true);
        dropButton.setBackground(new Color(100, 180, 255));
        dropButton.setForeground(Color.WHITE);
        dropButton.setFont(new Font("Arial", Font.BOLD, 12));
        dropButton.setBorder(BorderFactory.createRaisedBevelBorder());
        dropButton.addActionListener(e -> {
            if (dropActionListener != null && !selectedItems.isEmpty()) {
                java.util.List<String> itemsToDrop = new ArrayList<>(selectedItems);
                dropActionListener.onDropSelected(itemsToDrop);
            }
        });
        add(dropButton);
        
        // Create cancel button (initially hidden)
        cancelButton = new JButton("Cancel");
        cancelButton.setVisible(false);
        cancelButton.setOpaque(true);
        cancelButton.setBackground(new Color(150, 150, 150));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 12));
        cancelButton.setBorder(BorderFactory.createRaisedBevelBorder());
        cancelButton.addActionListener(e -> {
            if (dropActionListener != null) {
                dropActionListener.onDropCancel();
            }
        });
        add(cancelButton);
        
        // Add component listener to revalidate slots when panel resizes
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                doLayout();
            }
        });
        
        updateInventory();
    }
    
    @Override
    public void doLayout() {
        super.doLayout();
        
        if (slots == null || slots.isEmpty()) return;
        
        int panelWidth = getWidth();
        int panelHeight = getHeight();
        
        if (panelWidth <= 0 || panelHeight <= 0) return;
        
        // Get border insets
        Insets borderInsets = getBorder() != null ? 
            getBorder().getBorderInsets(this) : new Insets(0, 0, 0, 0);
        
        // Calculate available space
        int horizontalPadding = borderInsets.left + borderInsets.right;
        int verticalPadding = borderInsets.top + borderInsets.bottom;
        int availableWidth = panelWidth - horizontalPadding;
        int availableHeight = panelHeight - verticalPadding;
        
        // Calculate slot size - use width to determine size, maintain square
        int horizontalGap = 5;
        int gapsTotal = horizontalGap * 2; // 2 gaps between 3 columns
        int slotSize = Math.max(30, (availableWidth - gapsTotal) / 3);
        
        // Calculate total height needed: tool slots (1 row) + regular inventory (3 rows)
        int toolSlotsHeight = slotSize;
        int regularSlotsHeight = slotSize * 3;
        int totalHeight = toolSlotsHeight + regularSlotsHeight;
        int verticalGap = 5; // Gap between tool slots and regular inventory
        
        // Center vertically if there's extra space
        int startY = borderInsets.top;
        if (availableHeight > totalHeight + verticalGap) {
            startY += (availableHeight - totalHeight - verticalGap) / 2;
        }
        
        // Position tool slots (top row)
        if (toolSlots != null && !toolSlots.isEmpty()) {
            for (int i = 0; i < toolSlots.size(); i++) {
                InventorySlot toolSlot = toolSlots.get(i);
                int col = i % 3;
                int x = borderInsets.left + col * (slotSize + horizontalGap);
                int y = startY;
                toolSlot.setBounds(x, y, slotSize, slotSize);
            }
        }
        
        // Position regular inventory slots (below tool slots)
        int regularStartY = startY + toolSlotsHeight + verticalGap;
        for (int i = 0; i < slots.size(); i++) {
            InventorySlot slot = slots.get(i);
            int row = i / 3;
            int col = i % 3;
            
            int x = borderInsets.left + col * (slotSize + horizontalGap);
            int y = regularStartY + row * slotSize; // No vertical gap between rows
            
            slot.setBounds(x, y, slotSize, slotSize);
        }
        
        // Position cancel and drop buttons at bottom right (cancel on left, drop on right)
        if (dropButton != null && cancelButton != null) {
            int buttonWidth = 60;
            int buttonHeight = 30;
            int buttonGap = 5;
            int dropX = panelWidth - borderInsets.right - buttonWidth;
            int cancelX = dropX - buttonWidth - buttonGap;
            int buttonY = panelHeight - borderInsets.bottom - buttonHeight;
            cancelButton.setBounds(cancelX, buttonY, buttonWidth, buttonHeight);
            dropButton.setBounds(dropX, buttonY, buttonWidth, buttonHeight);
        }
    }
    
    public void setInteractionListener(InventoryInteractionListener listener) {
        this.listener = listener;
    }
    
    public void onItemClick(GameObject item) {
        if (listener != null) {
            listener.onItemClick(item);
        }
    }
    
    public void onItemDoubleClick(GameObject item) {
        if (listener != null) {
            listener.onItemDoubleClick(item);
        }
    }
    
    /**
     * Updates the game state reference (useful if game state changes).
     */
    public void updateGameState(GameState newGameState) {
        this.gameState = newGameState;
        updateInventory();
    }
    
    /**
     * Checks if an item is a tool (key, bone, broom).
     */
    private boolean isTool(String itemName) {
        if (itemName == null) return false;
        String lowerName = itemName.toLowerCase();
        // Check if it's a tool (key, bone, broom) - handle variations like "living_room_key", "bathroom_broom", "living_room_bone"
        return lowerName.contains("key") || lowerName.contains("bone") || lowerName.contains("broom");
    }
    
    /**
     * Gets the tool index for a tool item (0=key, 1=bone, 2=broom).
     */
    private int getToolIndex(String itemName) {
        if (itemName == null) return -1;
        String lowerName = itemName.toLowerCase();
        if (lowerName.contains("key")) return 0;
        if (lowerName.contains("bone")) return 1;
        if (lowerName.contains("broom")) return 2;
        return -1;
    }
    
    /**
     * Updates the inventory display based on current game state.
     * This method reads items from the inventory and displays them in the slots.
     * Tools (key, bone, broom) go in tool slots, other items go in regular slots.
     */
    public void updateInventory() {
        // Ensure we're on the EDT for UI updates
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> updateInventory());
            return;
        }
        
        // Clear all slots first
        if (toolSlots != null) {
            for (InventorySlot slot : toolSlots) {
                slot.setItem(null);
            }
        }
        for (InventorySlot slot : slots) {
            slot.setItem(null);
        }
        
        if (gameState == null || gameState.getInventory() == null) {
            repaint();
            return;
        }
        
        // Separate tools from regular items
        List<String> items = gameState.getInventory().getItems();
        List<String> regularItems = new ArrayList<>();
        
        // First, place tools in tool slots
        for (String itemName : items) {
            if (isTool(itemName)) {
                int toolIndex = getToolIndex(itemName);
                if (toolIndex >= 0 && toolIndex < toolSlots.size()) {
                    GameObject item = gameState.getInventory().getItem(itemName);
                    if (item != null && item.getName().equalsIgnoreCase(itemName)) {
                        toolSlots.get(toolIndex).setItem(item);
                    }
                }
            } else {
                // Not a tool, add to regular items list
                regularItems.add(itemName);
            }
        }
        
        // Fill regular slots with non-tool items
        for (int i = 0; i < regularItems.size() && i < TOTAL_SLOTS; i++) {
            String itemName = regularItems.get(i);
            GameObject item = gameState.getInventory().getItem(itemName);
            if (item != null) {
                // Verify the item name matches to prevent wrong items from appearing
                if (item.getName().equalsIgnoreCase(itemName)) {
                    slots.get(i).setItem(item);
                } else {
                    // Item name mismatch - log and skip to prevent wrong item display
                    System.err.println("Warning: Inventory item name mismatch. Expected: " + itemName + ", Got: " + item.getName());
                    slots.get(i).setItem(null);
                }
            } else {
                // Item not found in map - slot stays empty
                slots.get(i).setItem(null);
            }
        }
        
        revalidate();
        repaint();
    }
    
    /**
     * Gets the index of a slot in the regular slots list.
     */
    public int getSlotIndex(InventorySlot slot) {
        return slots.indexOf(slot);
    }
    
    /**
     * Enables or disables drop selection mode.
     */
    public void setDropMode(boolean enabled) {
        this.dropMode = enabled;
        if (!enabled) {
            // Clear selections when exiting drop mode
            selectedItems.clear();
            updateSelectionVisuals();
        }
        if (dropButton != null) {
            dropButton.setVisible(enabled);
        }
        if (cancelButton != null) {
            cancelButton.setVisible(enabled);
        }
        repaint();
    }
    
    /**
     * Checks if drop mode is active.
     */
    public boolean isDropMode() {
        return dropMode;
    }
    
    /**
     * Toggles selection of an item.
     * Tools cannot be selected for dropping.
     */
    public void toggleItemSelection(GameObject item) {
        if (item == null) return;
        String itemName = item.getName();
        
        // Tools cannot be dropped, so don't allow them to be selected in drop mode
        if (dropMode && isTool(itemName)) {
            return; // Silently ignore tool selection attempts
        }
        
        if (selectedItems.contains(itemName)) {
            selectedItems.remove(itemName);
        } else {
            selectedItems.add(itemName);
        }
        updateSelectionVisuals();
    }
    
    /**
     * Updates visual selection state of all slots.
     */
    private void updateSelectionVisuals() {
        // Clear all selections first
        for (InventorySlot slot : slots) {
            slot.setSelected(false);
        }
        for (InventorySlot slot : toolSlots) {
            slot.setSelected(false);
        }
        
        // Set selections based on selectedItems set
        for (InventorySlot slot : slots) {
            GameObject item = slot.getItem();
            if (item != null && selectedItems.contains(item.getName())) {
                slot.setSelected(true);
            }
        }
        for (InventorySlot slot : toolSlots) {
            GameObject item = slot.getItem();
            if (item != null && selectedItems.contains(item.getName())) {
                slot.setSelected(true);
            }
        }
        
        repaint();
    }
    
    /**
     * Sets the drop action listener.
     */
    public void setDropActionListener(DropActionListener listener) {
        this.dropActionListener = listener;
    }
    
    /**
     * Gets the currently selected items.
     */
    public java.util.List<String> getSelectedItems() {
        return new ArrayList<>(selectedItems);
    }
}

