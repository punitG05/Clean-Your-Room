package game.ui;

import game.model.GameObject;
import javax.swing.*;
import java.awt.*;
import java.awt.BasicStroke;

/**
 * Individual inventory slot component.
 * Displays an item icon or empty slot background.
 */
public class InventorySlot extends JPanel {
    private static final String INVENTORY_SQUARE_PATH = "images/game_frame_and_inventory/inventory_square.png";
    
    private GameObject item;
    private boolean isEmpty = true;
    private boolean isHovered = false;
    private InventoryPanel parentPanel;
    private int slotIndex; // Store slot index for row calculation
    private boolean isToolSlot = false; // If true, slot is transparent (for tools)
    private boolean isSelected = false; // If true, slot is selected for dropping
    
    public InventorySlot(InventoryPanel parent, int index) {
        this.parentPanel = parent;
        this.slotIndex = index;
        // Remove fixed sizes - will be calculated dynamically based on parent width
        setOpaque(false);
        
        // Add mouse listeners
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                isHovered = true;
                repaint();
                if (item != null) {
                    setToolTipText(item.getName() + ": " + item.getDescription());
                }
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                isHovered = false;
                repaint();
            }
            
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (item != null) {
                    // Check if we're in drop selection mode
                    if (parentPanel.isDropMode()) {
                        // Toggle selection
                        parentPanel.toggleItemSelection(item);
                    } else {
                        if (e.getClickCount() == 2) {
                            // Double-click to drop/use
                            parentPanel.onItemDoubleClick(item);
                        } else {
                            // Single-click to examine
                            parentPanel.onItemClick(item);
                        }
                    }
                }
            }
        });
    }
    
    public void setItem(GameObject item) {
        this.item = item;
        this.isEmpty = (item == null);
        repaint();
    }
    
    public void setToolSlot(boolean isToolSlot) {
        this.isToolSlot = isToolSlot;
        repaint();
    }
    
    public GameObject getItem() {
        return item;
    }
    
    public boolean isEmpty() {
        return isEmpty;
    }
    
    public void setSelected(boolean selected) {
        this.isSelected = selected;
        repaint();
    }
    
    public boolean isSelected() {
        return isSelected;
    }
    
    @Override
    public Dimension getPreferredSize() {
        // Calculate size based on parent panel width to fill the sidebar
        if (parentPanel != null) {
            int parentWidth = parentPanel.getWidth();
            if (parentWidth > 0) {
                // Get actual border insets from the parent panel
                Insets borderInsets = parentPanel.getBorder() != null ? 
                    parentPanel.getBorder().getBorderInsets(parentPanel) : new Insets(0, 0, 0, 0);
                
                // Get gap from GridLayout (5px horizontal gap)
                int horizontalGap = 5;
                int gapsTotal = horizontalGap * 2; // 2 gaps between 3 columns
                
                // Calculate available width: parent width minus border padding and gaps
                int horizontalPadding = borderInsets.left + borderInsets.right;
                int availableWidth = parentWidth - horizontalPadding - gapsTotal;
                
                // With 3 columns, divide available width by 3
                // Subtract more to ensure padding is maintained even when GridLayout stretches
                // Use 4-5% of available width as safety margin
                int safetyMargin = Math.max(4, availableWidth / 25); // At least 4px, or 4% of width
                int slotSize = Math.max(30, (availableWidth / 3) - safetyMargin); // Minimum 30px
                return new Dimension(slotSize, slotSize);
            }
        }
        // Fallback size
        return new Dimension(40, 40);
    }
    
    @Override
    public Dimension getMinimumSize() {
        return new Dimension(30, 30);
    }
    
    @Override
    public Dimension getMaximumSize() {
        // Allow some scaling but ensure we don't exceed the calculated preferred size
        // This prevents slots from touching borders when panel scales up
        Dimension pref = getPreferredSize();
        // Allow up to preferred size, maintaining square aspect
        return new Dimension(pref.width, pref.height);
    }
    
    @Override
    public void setBounds(int x, int y, int width, int height) {
        // Enforce square aspect ratio - use the smaller dimension to maintain square shape
        // But prefer width if it's close to height to minimize gaps
        int size;
        if (Math.abs(width - height) <= 5) {
            // If dimensions are close, use width to maintain horizontal alignment
            size = width;
        } else {
            // Otherwise use the smaller dimension to prevent squishing
            size = Math.min(width, height);
        }
        // Center vertically if height is larger than size
        int yOffset = height > size ? (height - size) / 2 : 0;
        super.setBounds(x, y + yOffset, size, size);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw inventory square background image (skip for tool slots - they're transparent)
        if (!isToolSlot) {
            ImageIcon squareIcon = ImageManager.getImage(INVENTORY_SQUARE_PATH);
            if (squareIcon != null) {
                // Scale the inventory square to fit the slot
                ImageIcon scaledSquare = ImageManager.getScaledImage(INVENTORY_SQUARE_PATH, width, height);
                if (scaledSquare != null) {
                    scaledSquare.paintIcon(this, g2d, 0, 0);
                }
            } else {
                // Fallback: draw a simple background if image not found
                g2d.setColor(new Color(245, 230, 211));
                g2d.fillRect(0, 0, width, height);
            }
        }
        
        // Draw selection highlight if selected
        if (isSelected && item != null) {
            g2d.setColor(new Color(100, 180, 255, 150));
            g2d.fillRect(0, 0, width, height);
            // Draw border
            g2d.setColor(new Color(100, 180, 255));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(0, 0, width - 1, height - 1);
        }
        
        // Draw hover highlight if hovering over an item (only if not selected)
        if (isHovered && item != null && !isSelected) {
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.fillRect(0, 0, width, height);
        }
        
        // Draw item icon if present
        if (item != null) {
            String imagePath = item.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                ImageIcon icon = ImageManager.getImage(imagePath);
                if (icon != null) {
                    // Scale icon to fit slot (80% of slot size for padding)
                    int iconSize = Math.min(width, height) * 4 / 5;
                    ImageIcon scaledIcon = ImageManager.getScaledImage(imagePath, iconSize, iconSize);
                    if (scaledIcon != null) {
                        int iconX = (width - scaledIcon.getIconWidth()) / 2;
                        int iconY = (height - scaledIcon.getIconHeight()) / 2;
                        scaledIcon.paintIcon(this, g2d, iconX, iconY);
                    }
                }
            }
        }
        
        g2d.dispose();
    }
}

