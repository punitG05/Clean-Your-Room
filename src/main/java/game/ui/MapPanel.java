package game.ui;

import game.model.Location;
import game.system.GameState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.HashMap;
import java.util.Map;

/**
 * Shows a bird's eye view map of the game world.
 * 
 * The map draws each room as a colored node connected by lines.
 * Players can click on adjacent rooms to travel there directly.
 * A little stick figure shows which room you're currently in.
 * 
 * Colors indicate what's reachable: blue for current location,
 * green for places you can travel to, and gold for special endings.
 * 
 * @author ethan
 */
public class MapPanel extends JPanel {

    /** Reference to the game state */
    private GameState state;

    /** Callback for when a location is clicked */
    private LocationClickListener clickListener;

    /** Map of location names to their positions on the map */
    private Map<String, Point> locationPositions;

    /** Size of location nodes */
    private static final int NODE_SIZE = 60;

    /** Player icon size */
    private static final int PLAYER_SIZE = 30;

    /** Colors */
    private static final Color BG_COLOR = Color.BLACK; // Pure black background
    private static final Color NODE_COLOR = new Color(60, 60, 70);
    private static final Color NODE_CURRENT = new Color(100, 180, 255);
    private static final Color NODE_CONNECTED = new Color(80, 140, 80);
    private static final Color NODE_ENDING = new Color(255, 200, 80);
    private static final Color LINE_COLOR = new Color(80, 80, 90);
    private static final Color TEXT_COLOR = new Color(220, 220, 220);
    private static final Color PLAYER_COLOR = new Color(255, 100, 100);
    private static final Color PLAYER_OUTLINE = new Color(255, 255, 255);

    /**
     * Interface for location click callbacks.
     */
    public interface LocationClickListener {
        void onLocationClicked(String locationName);
    }

    /**
     * Creates a new MapPanel.
     *
     * @param state the game state
     */
    public MapPanel(GameState state) {
        this.state = state;
        this.locationPositions = new HashMap<>();

        setBackground(BG_COLOR);
        setPreferredSize(new Dimension(400, 300));

        // Calculate positions for all locations
        calculatePositions();

        // Add mouse listener for clicking locations
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getPoint());
            }
        });
    }

    /**
     * Sets the click listener.
     */
    public void setClickListener(LocationClickListener listener) {
        this.clickListener = listener;
    }

    /**
     * Updates the game state reference and recalculates positions.
     */
    public void updateState(GameState newState) {
        this.state = newState;
        calculatePositions();
        repaint();
    }

    /**
     * Calculates positions for all locations in a grid/circular layout.
     */
    private void calculatePositions() {
        locationPositions.clear();

        if (state == null || state.getLocations() == null) return;

        // Define positions for the "Clean Your Room" game layout
        // This creates a house-like layout
        Map<String, Point> predefinedPositions = new HashMap<>();
        predefinedPositions.put("Bedroom", new Point(200, 100));
        predefinedPositions.put("Closet", new Point(80, 100));
        predefinedPositions.put("Under the Bed", new Point(200, 30));
        predefinedPositions.put("Bathroom", new Point(380, 100));
        predefinedPositions.put("Kitchen", new Point(300, 230));
        predefinedPositions.put("Backyard", new Point(380, 280));
        predefinedPositions.put("Shed", new Point(450, 280));
        predefinedPositions.put("Attic", new Point(200, 200));
        predefinedPositions.put("Clean Bedroom", new Point(120, 180));

        // Use predefined positions or calculate dynamically
        int i = 0;
        for (String locName : state.getLocations().keySet()) {
            if (predefinedPositions.containsKey(locName)) {
                locationPositions.put(locName, predefinedPositions.get(locName));
            } else {
                // Fallback: arrange in a circle
                double angle = 2 * Math.PI * i / state.getLocations().size();
                int x = (int) (200 + 120 * Math.cos(angle));
                int y = (int) (150 + 100 * Math.sin(angle));
                locationPositions.put(locName, new Point(x, y));
                i++;
            }
        }
    }

    /**
     * Handles mouse clicks on the map.
     */
    private void handleClick(Point clickPoint) {
        if (state == null) return;

        Location currentLoc = state.getCurrentLocationObject();
        if (currentLoc == null) return;

        // Check if click is on a connected location
        for (var conn : currentLoc.getConnections()) {
            String targetName = conn.getTargetLocation();
            Point pos = locationPositions.get(targetName);
            if (pos != null) {
                // Check if click is within the node
                double dist = clickPoint.distance(pos);
                if (dist <= NODE_SIZE / 2 + 5) {
                    // Clicked on this location!
                    if (clickListener != null) {
                        clickListener.onLocationClicked(conn.getLabel());
                    }
                    return;
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (state == null || state.getLocations() == null) {
            graphics.setColor(TEXT_COLOR);
            graphics.drawString("No map data", 50, 50);
            return;
        }

        Location currentLocation = state.getCurrentLocationObject();
        String currentLocationName = state.getCurrentLocation();

        // Draw connections first (so they're behind nodes)
        graphics.setColor(LINE_COLOR);
        graphics.setStroke(new BasicStroke(2));

        for (Location location : state.getLocations().values()) {
            Point fromPosition = locationPositions.get(location.getName());
            if (fromPosition == null) continue;

            for (var connection : location.getConnections()) {
                Point toPosition = locationPositions.get(connection.getTargetLocation());
                if (toPosition != null) {
                    graphics.draw(new Line2D.Double(fromPosition.x, fromPosition.y, toPosition.x, toPosition.y));
                }
            }
        }

        // Draw location nodes
        for (Map.Entry<String, Location> entry : state.getLocations().entrySet()) {
            String locationName = entry.getKey();
            Location location = entry.getValue();
            Point position = locationPositions.get(locationName);
            if (position == null) continue;

            // Determine node color based on location type
            Color nodeColor = NODE_COLOR;
            if (locationName.equals(currentLocationName)) {
                nodeColor = NODE_CURRENT;
            } else if (location.isEndingLocation()) {
                nodeColor = NODE_ENDING;
            } else if (currentLocation != null) {
                // Check if this is a connected location
                for (var connection : currentLocation.getConnections()) {
                    if (connection.getTargetLocation().equals(locationName)) {
                        nodeColor = NODE_CONNECTED;
                        break;
                    }
                }
            }

            // Draw node circle
            int nodeX = position.x - NODE_SIZE / 2;
            int nodeY = position.y - NODE_SIZE / 2;

            graphics.setColor(nodeColor);
            graphics.fill(new Ellipse2D.Double(nodeX, nodeY, NODE_SIZE, NODE_SIZE));

            graphics.setColor(nodeColor.brighter());
            graphics.setStroke(new BasicStroke(2));
            graphics.draw(new Ellipse2D.Double(nodeX, nodeY, NODE_SIZE, NODE_SIZE));

            // Draw location name label
            graphics.setColor(TEXT_COLOR);
            graphics.setFont(new Font("Monospaced", Font.BOLD, 10));
            FontMetrics fontMetrics = graphics.getFontMetrics();

            // Shorten long names for display
            String displayName = locationName;
            if (displayName.length() > 10) {
                displayName = displayName.substring(0, 8) + "..";
            }

            int textWidth = fontMetrics.stringWidth(displayName);
            graphics.drawString(displayName, position.x - textWidth / 2, position.y + NODE_SIZE / 2 + 15);
        }

        // Draw player icon at current location
        if (currentLocationName != null) {
            Point playerPosition = locationPositions.get(currentLocationName);
            if (playerPosition != null) {
                drawPlayerIcon(graphics, playerPosition.x, playerPosition.y);
            }
        }

        // Draw legend
        drawLegend(graphics);
    }

    /**
     * Draws the player icon (a simple stick figure) at the given position.
     *
     * @param graphics the graphics context to draw with
     * @param centerX the center x position
     * @param centerY the center y position
     */
    private void drawPlayerIcon(Graphics2D graphics, int centerX, int centerY) {
        int size = PLAYER_SIZE;

        // Head
        graphics.setColor(PLAYER_COLOR);
        graphics.fill(new Ellipse2D.Double(centerX - size/4, centerY - size/2, size/2, size/2));

        // Body
        graphics.setStroke(new BasicStroke(3));
        graphics.drawLine(centerX, centerY, centerX, centerY + size/3);

        // Arms
        graphics.drawLine(centerX - size/3, centerY + size/6, centerX + size/3, centerY + size/6);

        // Legs
        graphics.drawLine(centerX, centerY + size/3, centerX - size/4, centerY + size/2 + 5);
        graphics.drawLine(centerX, centerY + size/3, centerX + size/4, centerY + size/2 + 5);

        // Outline for visibility
        graphics.setColor(PLAYER_OUTLINE);
        graphics.setStroke(new BasicStroke(1));
        graphics.draw(new Ellipse2D.Double(centerX - size/4 - 1, centerY - size/2 - 1, size/2 + 2, size/2 + 2));
    }

    /**
     * Draws a legend explaining the map colors.
     *
     * @param graphics the graphics context to draw with
     */
    private void drawLegend(Graphics2D graphics) {
        int legendX = 10;
        int legendY = getHeight() - 80;

        graphics.setFont(new Font("Monospaced", Font.PLAIN, 10));
        graphics.setColor(TEXT_COLOR);
        graphics.drawString("Legend:", legendX, legendY);

        legendY += 15;
        graphics.setColor(NODE_CURRENT);
        graphics.fillOval(legendX, legendY - 8, 10, 10);
        graphics.setColor(TEXT_COLOR);
        graphics.drawString("Current", legendX + 15, legendY);

        legendY += 15;
        graphics.setColor(NODE_CONNECTED);
        graphics.fillOval(legendX, legendY - 8, 10, 10);
        graphics.setColor(TEXT_COLOR);
        graphics.drawString("Can Go (Click!)", legendX + 15, legendY);

        legendY += 15;
        graphics.setColor(PLAYER_COLOR);
        graphics.fillOval(legendX, legendY - 8, 10, 10);
        graphics.setColor(TEXT_COLOR);
        graphics.drawString("You", legendX + 15, legendY);
    }
}

