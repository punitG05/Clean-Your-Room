package game.ui;

import game.commands.CommandHandler;
import game.ending.EndingScreen;
import game.model.GameObject;
import game.model.Location;
import game.model.LocationConnection;
import game.system.Game;
import game.system.GameLauncher;
import game.system.GameState;
import game.tutorial.PhoneOverlay;

import javax.swing.*;
import java.util.List;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * GameUI provides a graphical user interface for the adventure game.
 * 
 * This Swing-based UI displays:
 *   - Current location name and description
 *   - Location image
 *   - Objects in the current location
 *   - Available connections/exits
 *   - Player inventory
 *   - Command buttons and output
 *   - Turn counter
 */
public class GameUI extends JFrame {

    /** Reference to the game state */
    private GameState state;

    /** Command handler for executing player actions */
    private CommandHandler commandHandler;

    /** Reference to the main game for restart functionality */
    private Game game;

    /** Whether the game is currently paused */
    private boolean gamePaused = false;

    // UI Components
    private JLabel locationNameLabel;
    private JTextArea locationDescArea;
    private JLabel locationImageLabel;
    private JList<String> objectsList;
    private DefaultListModel<String> objectsListModel;
    private JList<String> connectionsList;
    private DefaultListModel<String> connectionsListModel;
    private JList<String> inventoryList;
    private DefaultListModel<String> inventoryListModel;
    private JList<String> charactersList;
    private DefaultListModel<String> charactersListModel;
    private JTextArea outputArea;
    private JLabel turnLabel;
    private RoomView roomView;
    private JTextArea dialogueArea;  // Prominent dialogue display at top

    // New pixel-art UI components
    private TopBannerPanel topBanner;
    private JPanel topBannerContainer; // Store reference for doLayout access
    private BottomBannerPanel bottomBanner;
    private JPanel bottomBannerContainer; // Store reference for doLayout access
    private CharacterStatusPanel characterStatusPanel;
    private InventoryPanel inventoryPanel;
    private ControlButtonsPanel controlButtonsPanel;
    private JPanel darkOverlay; // Dark overlay for drop mode
    private String dropModeContainer; // Container to drop into (if any)
    private int dropModePlayerX, dropModePlayerY; // Player position for dropping
    private PhoneOverlay phoneOverlay; // Phone overlay for talking to phone
    private JLayeredPane layeredPane; // Layered pane for overlays
    private EndingScreen endingScreen; // Ending screen overlay for win/lose

    /** Colors for the UI theme */
    private static final Color BG_DARK = Color.BLACK; // Pure black for sides
    private static final Color BG_PANEL = new Color(45, 45, 50);
    private static final Color BG_LIST = new Color(55, 55, 60);
    private static final Color TEXT_PRIMARY = new Color(230, 230, 230);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    private static final Color ACCENT = new Color(100, 180, 255);
    private static final Color ACCENT_DARK = new Color(70, 130, 200);

    /**
     * Creates the game UI.
     *
     * @param state the game state
     * @param game the main game instance
     */
    public GameUI(GameState state, Game game) {
        this.state = state;
        this.game = game;
        this.commandHandler = new CommandHandler(state);

        initializeUI();
        refreshDisplay();
    }

    /**
     * Initializes all UI components.
     */
    private void initializeUI() {
        setTitle("Clean Your Room - Adventure Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Frame size will be determined by RoomView preferred size + spacers
        setMinimumSize(new Dimension(1000, 700));

        // Set dark theme
        getContentPane().setBackground(BG_DARK);

        // Main layout - padding and spacing flex based on window size
        // Padding: 5% of window dimensions, min 30px, max 100px
        // Spacing: 0.5% of window dimensions, min 5px, max 15px
        int defaultPadding = 50;
        int defaultSpacing = 10;
        
        JPanel mainPanel = new JPanel(new BorderLayout(defaultSpacing, defaultSpacing));
        mainPanel.setBackground(BG_DARK);
        
        // Calculate flexed padding based on window size
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int windowWidth = getWidth();
                int windowHeight = getHeight();
                
                // Padding: 5% of window dimensions, min 30px, max 100px
                int flexPadding = Math.max(30, Math.min(100, Math.min(windowWidth, windowHeight) / 20));
                
                // Spacing: 0.5% of window dimensions, min 5px, max 15px
                int flexSpacing = Math.max(5, Math.min(15, Math.min(windowWidth, windowHeight) / 200));
                
                // Update padding border
                mainPanel.setBorder(new EmptyBorder(flexPadding, flexPadding, flexPadding, flexPadding));
                
                // Note: BorderLayout spacing can't be updated dynamically, but padding can
                mainPanel.revalidate();
            }
        });
        
        // Set initial padding
        mainPanel.setBorder(new EmptyBorder(defaultPadding, defaultPadding, defaultPadding, defaultPadding));

        // Create roomView first so we can reference it for top banner width
        roomView = new RoomView(state);
        setupRoomViewInteractions();
        
        // Initialize phone overlay (will be added to layeredPane when needed)
        phoneOverlay = new PhoneOverlay();
        phoneOverlay.setCompletionListener(e -> {
            // When phone dismisses, remove overlay and refresh
            if (layeredPane != null) {
                layeredPane.remove(phoneOverlay);
            }
            revalidate();
            repaint();
            roomView.requestFocusInWindow();
        });
        
        // Left side container: Top banner + Game frame + Bottom banner
        // This container will scale all three components together based on available space
        JPanel leftContainer = new JPanel(new BorderLayout(0, defaultSpacing)) {
            @Override
            public Dimension getPreferredSize() {
                // Calculate total height: banner + spacing + game frame
                int availableWidth = getWidth();
                if (availableWidth <= 0) {
                    // Use parent width or default
                    Container parent = getParent();
                    if (parent != null && parent.getWidth() > 0) {
                        availableWidth = parent.getWidth();
                    } else {
                        availableWidth = UIAspectRatios.getReferenceGameFrameWidth();
                    }
                }
                
                // Calculate banner heights
                int topBannerHeight = UIAspectRatios.calculateTopBannerHeight(availableWidth);
                // Bottom banner container - calculate based on prompt size (60% width) plus padding
                // Container width is 95% of available width (slightly narrower)
                int containerWidth = (int)(availableWidth * 0.95);
                int promptWidth = (int)(containerWidth * 0.6);
                int promptHeight = UIAspectRatios.calculateTopBannerHeight(promptWidth);
                // Add padding to prevent cutoff (50px total: 20px top + 30px bottom)
                int bottomBannerHeight = promptHeight + 50;
                
                // Calculate game frame height
                int gameFrameHeight = 0;
                if (roomView != null && roomView.getBgOriginalWidth() > 0 && roomView.getBgOriginalHeight() > 0) {
                    double gameFrameAspectRatio = (double) roomView.getBgOriginalHeight() / roomView.getBgOriginalWidth();
                    gameFrameHeight = (int) (availableWidth * gameFrameAspectRatio);
                } else {
                    gameFrameHeight = UIAspectRatios.calculateGameFrameHeight(availableWidth);
                }
                
                // Total height = top banner + spacing + game frame + reduced spacing + bottom banner
                int bottomBannerSpacing = 5; // Reduced spacing above bottom banner
                int totalHeight = topBannerHeight + defaultSpacing + gameFrameHeight + bottomBannerSpacing + bottomBannerHeight;
                Dimension preferred = new Dimension(availableWidth, totalHeight);
                return preferred;
            }
            
            @Override
            public void doLayout() {
                super.doLayout();
                
                // Calculate available width for scaling - all components use the same width
                int availableWidth = getWidth();
                if (availableWidth > 0 && roomView != null) {
                    // All components scale to the same width
                    int componentWidth = availableWidth;
                    
                    // Calculate game frame dimensions based on available width
                    int gameFrameHeight = 0;
                    if (roomView.getBgOriginalWidth() > 0 && roomView.getBgOriginalHeight() > 0) {
                        double gameFrameAspectRatio = (double) roomView.getBgOriginalHeight() / roomView.getBgOriginalWidth();
                        gameFrameHeight = (int) (componentWidth * gameFrameAspectRatio);
                    } else {
                        // Fallback to centralized ratio
                        gameFrameHeight = UIAspectRatios.calculateGameFrameHeight(componentWidth);
                    }
                    
                    // Update top banner container size - scales with component width
                    if (topBannerContainer != null) {
                        int bannerHeight = UIAspectRatios.calculateTopBannerHeight(componentWidth);
                        topBannerContainer.setSize(componentWidth, bannerHeight);
                        topBannerContainer.setLocation(0, 0);
                    }
                    
                    // Set game frame size - scales with component width
                    int topBannerH = topBannerContainer != null ? topBannerContainer.getHeight() : 0;
                    roomView.setSize(componentWidth, gameFrameHeight);
                    roomView.setLocation(0, topBannerH + defaultSpacing);
                    
                    // Update bottom banner container size - scales with component width
                    if (bottomBannerContainer != null) {
                        // Container width is 95% of component width (slightly narrower)
                        int containerWidth = (int)(componentWidth * 0.95);
                        
                        // Always recalculate height based on current width to ensure vertical scaling
                        int promptWidth = (int)(containerWidth * 0.6);
                        int promptHeight = UIAspectRatios.calculateTopBannerHeight(promptWidth);
                        int bottomBannerHeight = promptHeight + 50;
                        
                        bottomBannerContainer.setSize(containerWidth, bottomBannerHeight);
                        // Center horizontally
                        int containerX = (componentWidth - containerWidth) / 2;
                        // Reduced spacing above bottom banner (5px instead of defaultSpacing)
                        int bottomBannerSpacing = 5;
                        bottomBannerContainer.setLocation(containerX, topBannerH + defaultSpacing + gameFrameHeight + bottomBannerSpacing);
                    }
                    
                    // Ensure this container's size matches its preferred size to prevent clipping
                    // Calculate required height including all components
                    int bottomBannerSpacing = 5; // Reduced spacing above bottom banner
                    int requiredHeight = topBannerH + defaultSpacing + gameFrameHeight + bottomBannerSpacing;
                    if (bottomBannerContainer != null) {
                        requiredHeight += bottomBannerContainer.getHeight();
                    }
                    
                    // Get the actual allocated height from parent
                    int allocatedHeight = getHeight();
                    
                    // If parent allocated less than we need, scale all components proportionally
                    if (allocatedHeight < requiredHeight && allocatedHeight > 0) {
                        // Calculate scale factor to fit all components
                        double scaleFactor = (double) allocatedHeight / requiredHeight;
                        
                        // Scale down all components proportionally
                        if (topBannerContainer != null) {
                            int scaledBannerHeight = (int)(topBannerH * scaleFactor);
                            topBannerContainer.setSize(componentWidth, scaledBannerHeight);
                            topBannerContainer.setLocation(0, 0);
                        }
                        
                        int scaledTopBannerH = topBannerContainer != null ? topBannerContainer.getHeight() : 0;
                        int scaledGameFrameHeight = (int)(gameFrameHeight * scaleFactor);
                        roomView.setSize(componentWidth, scaledGameFrameHeight);
                        roomView.setLocation(0, scaledTopBannerH + defaultSpacing);
                        
                        // Scale bottom banner proportionally
                        if (bottomBannerContainer != null) {
                            int availableForBanner = allocatedHeight - (scaledTopBannerH + defaultSpacing + scaledGameFrameHeight + bottomBannerSpacing);
                            if (availableForBanner > 0) {
                                // Maintain aspect ratio - recalculate based on scaled width
                                int containerWidth = (int)(componentWidth * 0.95);
                                int promptWidth = (int)(containerWidth * 0.6);
                                int promptHeight = UIAspectRatios.calculateTopBannerHeight(promptWidth);
                                int preferredBannerHeight = promptHeight + 50;
                                
                                // Use the smaller of: preferred height or available space
                                int bannerHeight = Math.min(preferredBannerHeight, availableForBanner);
                                bottomBannerContainer.setSize(containerWidth, bannerHeight);
                                int containerX = (componentWidth - containerWidth) / 2;
                                bottomBannerContainer.setLocation(containerX, scaledTopBannerH + defaultSpacing + scaledGameFrameHeight + bottomBannerSpacing);
                            }
                        }
                    } else if (allocatedHeight >= requiredHeight) {
                        // We have enough space - use preferred size
                        Dimension preferred = getPreferredSize();
                        if (preferred != null && preferred.height > 0 && allocatedHeight != preferred.height) {
                            // Request preferred size if we have room
                            setSize(getWidth(), Math.min(requiredHeight, allocatedHeight));
                        }
                    }
                    
                    // Force repaint to ensure all components update
                    if (topBannerContainer != null) topBannerContainer.repaint();
                    if (bottomBannerContainer != null) bottomBannerContainer.repaint();
                    roomView.repaint();
                } else {
                    super.doLayout();
                }
            }
        };
        leftContainer.setBackground(BG_DARK);
        leftContainer.setOpaque(false);
        // Ensure leftContainer respects its preferred size and doesn't get clipped
        leftContainer.setMinimumSize(new Dimension(100, 100));
        
        // Top banner container - pixel-art style (same width as game frame)
        topBanner = new TopBannerPanel();
        topBannerContainer = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                // Calculate based on available space in parent, or use default
                Container parent = getParent();
                if (parent != null && parent.getWidth() > 0) {
                    int availableWidth = parent.getWidth();
                    int bannerHeight = UIAspectRatios.calculateTopBannerHeight(availableWidth);
                    return new Dimension(availableWidth, bannerHeight);
                }
                // Fallback to default width
                int defaultWidth = UIAspectRatios.getReferenceGameFrameWidth();
                int bannerHeight = UIAspectRatios.calculateTopBannerHeight(defaultWidth);
                return new Dimension(defaultWidth, bannerHeight);
            }
        };
        topBannerContainer.setBackground(BG_DARK);
        topBannerContainer.setOpaque(true);
        topBannerContainer.add(topBanner, BorderLayout.CENTER);
        leftContainer.add(topBannerContainer, BorderLayout.NORTH);
        
        // Bottom banner container - pixel-art style (same width as game frame)
        bottomBanner = new BottomBannerPanel();
        bottomBannerContainer = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                // Calculate based on available space in parent, or use default
                Container parent = getParent();
                int availableWidth = UIAspectRatios.getReferenceGameFrameWidth();
                
                if (parent != null && parent.getWidth() > 0) {
                    availableWidth = parent.getWidth();
                }
                
                // Container width is 95% of available width (slightly narrower)
                int containerWidth = (int)(availableWidth * 0.95);
                // Calculate based on prompt size (60% of container width) plus padding
                int promptWidth = (int)(containerWidth * 0.6);
                int promptHeight = UIAspectRatios.calculateTopBannerHeight(promptWidth);
                // Add padding to prevent cutoff (50px total: 20px top + 30px bottom)
                int bannerHeight = promptHeight + 50;
                return new Dimension(containerWidth, bannerHeight);
            }
            
            @Override
            public Dimension getMinimumSize() {
                // Minimum size should scale with width to maintain aspect ratio
                return getPreferredSize();
            }
            
            @Override
            public Dimension getMaximumSize() {
                // Maximum size should scale with width to maintain aspect ratio
                return getPreferredSize();
            }
        };
        bottomBannerContainer.setBackground(BG_DARK);
        bottomBannerContainer.setOpaque(true);
        bottomBannerContainer.add(bottomBanner, BorderLayout.CENTER);
        
        // Add component listener to ensure vertical scaling when parent resizes
        bottomBannerContainer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                // Force recalculation of preferred size when container is resized
                bottomBannerContainer.revalidate();
                if (bottomBanner != null) {
                    bottomBanner.revalidate();
                }
            }
        });
        
        leftContainer.add(bottomBannerContainer, BorderLayout.SOUTH);
        
        // Game frame - will be sized by leftContainer's doLayout
        leftContainer.add(roomView, BorderLayout.CENTER);
        
        // Add left container to main panel
        mainPanel.add(leftContainer, BorderLayout.CENTER);
        
        // Set bottom banner reference in roomView so it can update prompts
        if (roomView != null) {
            roomView.setBottomBanner(bottomBanner);
        }
        
        // Sidebar container - character status, inventory, and controls (extends full height)
        JPanel rightPanel = createRightPanel();
        mainPanel.add(rightPanel, BorderLayout.EAST);

        // Bottom panel removed - game log UI no longer displayed

        // Create dark overlay for drop mode (initially hidden)
        // Overlay only covers the left container (room view), not the inventory panel
        darkOverlay = new JPanel() {
            @Override
            public boolean contains(int x, int y) {
                // Only intercept mouse events in the left container area (room view)
                // Allow events to pass through to inventory panel
                Container parent = getParent();
                if (parent != null && mainPanel != null) {
                    BorderLayout layout = (BorderLayout) mainPanel.getLayout();
                    Component leftContainer = layout.getLayoutComponent(BorderLayout.CENTER);
                    
                    if (leftContainer != null) {
                        Point leftPos = SwingUtilities.convertPoint(mainPanel, leftContainer.getLocation(), this);
                        int leftX = leftPos.x;
                        int leftY = leftPos.y;
                        int leftWidth = leftContainer.getWidth();
                        int leftHeight = leftContainer.getHeight();
                        
                        // Only intercept if click is in the left container area
                        if (x >= leftX && x < leftX + leftWidth &&
                            y >= leftY && y < leftY + leftHeight) {
                            return super.contains(x, y);
                        }
                    }
                }
                // Allow clicks to pass through to inventory
                return false;
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                // Find the left container bounds by looking at mainPanel's layout
                Container parent = getParent();
                if (parent != null && mainPanel != null) {
                    // Get the left container from mainPanel
                    Component leftContainer = null;
                    BorderLayout layout = (BorderLayout) mainPanel.getLayout();
                    leftContainer = layout.getLayoutComponent(BorderLayout.CENTER);
                    
                    if (leftContainer != null) {
                        // Get the left container's position relative to the frame
                        Point leftPos = SwingUtilities.convertPoint(mainPanel, leftContainer.getLocation(), this);
                        int leftX = leftPos.x;
                        int leftY = leftPos.y;
                        int leftWidth = leftContainer.getWidth();
                        int leftHeight = leftContainer.getHeight();
                        
                        // Only darken the left container area
                        g2d.setColor(new Color(0, 0, 0, 180)); // Semi-transparent black
                        g2d.fillRect(leftX, leftY, leftWidth, leftHeight);
                    } else {
                        // Fallback: darken everything if we can't find left container
                        g2d.setColor(new Color(0, 0, 0, 180));
                        g2d.fillRect(0, 0, getWidth(), getHeight());
                    }
                } else {
                    // Fallback: darken everything
                    g2d.setColor(new Color(0, 0, 0, 180));
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
                
                g2d.dispose();
            }
        };
        darkOverlay.setOpaque(false);
        darkOverlay.setVisible(false);
        darkOverlay.setLayout(null);
        // Add mouse listener to cancel drop mode when clicking on darkened area
        darkOverlay.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                // Only cancel if click is actually on the overlay (left container area)
                if (darkOverlay.contains(e.getX(), e.getY())) {
                    cancelDropMode();
                }
            }
        });
        
        // Use a layered pane to allow overlay on top
        layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);
        layeredPane.add(mainPanel, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(darkOverlay, JLayeredPane.PALETTE_LAYER);
        
        // Create ending screen (initially hidden, will be added when game ends)
        endingScreen = new EndingScreen(false);
        endingScreen.setVisible(false);
        endingScreen.setStartOverListener(e -> {
            hideEndingScreen();
            restartGame();
        });
        endingScreen.setReturnToMenuListener(e -> {
            hideEndingScreen();
            returnToMainMenu();
        });
        layeredPane.add(endingScreen, JLayeredPane.MODAL_LAYER);
        
        // Set up layout manager for layered pane
        setLayout(new BorderLayout());
        
        // Add component listener to resize overlay and layered pane when frame resizes
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int width = getWidth();
                int height = getHeight();
                if (layeredPane != null) {
                    layeredPane.setBounds(0, 0, width, height);
                    mainPanel.setBounds(0, 0, width, height);
                }
                // Overlay should only cover the left container (room view), not the inventory
                // We'll update this in the overlay's paintComponent to only darken the left area
                if (darkOverlay != null) {
                    darkOverlay.setBounds(0, 0, width, height);
                }
                // Ending screen covers entire frame
                if (endingScreen != null) {
                    endingScreen.setBounds(0, 0, width, height);
                }
            }
        });
        
        // Initially size the layered pane
        layeredPane.setPreferredSize(new Dimension(getWidth(), getHeight()));
        add(layeredPane, BorderLayout.CENTER);

        // Menu bar
        setJMenuBar(createMenuBar());
    }
    

    /**
     * Creates the top panel with location name, turn counter, and dialogue box.
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(BG_DARK);

        // Top row: Location name and turn counter
        JPanel headerRow = new JPanel(new BorderLayout(10, 5));
        headerRow.setBackground(BG_DARK);

        // Location name
        locationNameLabel = new JLabel("Location");
        locationNameLabel.setFont(new Font("Monospaced", Font.BOLD, 28));
        locationNameLabel.setForeground(ACCENT);
        headerRow.add(locationNameLabel, BorderLayout.WEST);

        // Turn counter
        turnLabel = new JLabel("Turn: 0");
        turnLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        turnLabel.setForeground(TEXT_SECONDARY);
        turnLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        headerRow.add(turnLabel, BorderLayout.EAST);

        panel.add(headerRow, BorderLayout.NORTH);

        // Dialogue box - prominent message display
        dialogueArea = new JTextArea(3, 50);
        dialogueArea.setFont(new Font("Monospaced", Font.BOLD, 16));
        dialogueArea.setLineWrap(true);
        dialogueArea.setWrapStyleWord(true);
        dialogueArea.setEditable(false);
        dialogueArea.setFocusable(false);  // Don't steal focus from RoomView
        dialogueArea.setBackground(new Color(60, 60, 80));
        dialogueArea.setForeground(new Color(255, 255, 200));
        dialogueArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 150), 2),
            new EmptyBorder(10, 15, 10, 15)
        ));
        dialogueArea.setText("Welcome! Clean your room before Mom gets upset!");
        
        JPanel dialoguePanel = new JPanel(new BorderLayout());
        dialoguePanel.setBackground(BG_DARK);
        dialoguePanel.setBorder(new EmptyBorder(8, 0, 5, 0));
        dialoguePanel.add(dialogueArea, BorderLayout.CENTER);
        
        panel.add(dialoguePanel, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Sets up the room view interaction listeners.
     */
    private void setupRoomViewInteractions() {
        // Let RoomView determine its own preferred size (based on background image)
        // Preferred size is set by RoomView based on background image dimensions
        roomView.setInteractionListener(new RoomView.InteractionListener() {
            @Override
            public void onExamine(String name) {
                executeCommand("examine", name, null);
                roomView.requestFocusInWindow();
            }

            @Override
            public void onPickUp(String name) {
                executeCommand("pick up", name, null);
                roomView.refresh();
                // Explicitly update inventory panel to ensure items appear in slots
                if (inventoryPanel != null) {
                    inventoryPanel.updateInventory();
                }
                roomView.requestFocusInWindow();
            }

            @Override
            public void onTalk(String name) {
                executeCommand("talk", name, null);
                roomView.requestFocusInWindow();
            }

            @Override
            public void onExit(String exitLabel) {
                executeCommand("go", exitLabel, null);
                roomView.onLocationChanged();
                roomView.requestFocusInWindow();
            }


            @Override
            public void onGiveItem(String characterName) {
                if (characterName.equals("Dog")) {
                    // Find a bone in inventory
                    String bone = findBoneInInventory();
                    if (bone != null) {
                        String result = commandHandler.execute("give", bone, "Dog");
                        appendOutput("> give " + bone + " to Dog");
                        appendOutput(result);
                        showDialogue(result);
                        
                        // Process character events to trigger dog leaving logic
                        state.processCharacterEvents();
                        
                        // Dog leaving cutscene will be handled by displayTurnMessages() 
                        // when it processes the DOG_LEAVES message
                        displayTurnMessages(result);
                        refreshDisplay();
                    } else {
                        showDialogue("You don't have a bone to give the dog!");
                    }
                }
                roomView.requestFocusInWindow();
            }

            @Override
            public void onSlide(String objectName) {
                roomView.startSlideAnimation(objectName, () -> {
                    String result = commandHandler.execute("slide", objectName, null);
                    appendOutput("> slide " + objectName);
                    appendOutput(result);
                    showDialogue(result);
                    refreshDisplay();
                });
                roomView.requestFocusInWindow();
            }

            @Override
            public void onUse(String objectName) {
                Location loc = state.getCurrentLocationObject();
                if (loc == null) {
                    showDialogue("Error: No location found.");
                    roomView.requestFocusInWindow();
                    return;
                }
                
                GameObject obj = loc.getObject(objectName);
                if (obj == null) {
                    showDialogue("You can't find \"" + objectName + "\" here.");
                    roomView.requestFocusInWindow();
                    return;
                }
                
                // Phone uses Talk command (handled separately with T key)
                // Phone can be named "phone" or "bedroom_phone" or any location_phone
                String nameLower = objectName.toLowerCase();
                if (nameLower.equals("phone") || nameLower.endsWith("_phone")) {
                    showDialogue("Press T to talk to the phone!");
                    roomView.requestFocusInWindow();
                    return;
                }
                
                // Check if object is a lock - use unlock command
                if (obj.getAttributes() != null && obj.getAttributes().contains("lock")) {
                    String result = commandHandler.execute("unlock", objectName, null);
                    appendOutput("> unlock " + objectName);
                    appendOutput(result);
                    showDialogue(result);
                    state.processCharacterEvents();
                    displayTurnMessages(result);
                    refreshDisplay();
                    roomView.refresh();
                    roomView.requestFocusInWindow();
                    return;
                }
                
                // Check if object needs a tool (has mess, dirt, or stain attribute)
                if (obj.getAttributes() != null && 
                    (obj.getAttributes().contains("mess") || obj.getAttributes().contains("dirt") || obj.getAttributes().contains("stain"))) {
                    // Find a cleaning tool in inventory (broom, or anything with "cleaning" attribute)
                    String toolName = findToolInInventory();
                    if (toolName == null) {
                        showDialogue("You need a cleaning tool (like a broom) to clean " + objectName + "!");
                        roomView.requestFocusInWindow();
                        return;
                    }
                    
                    // Use the tool on the object
                    String result = commandHandler.execute("use", toolName, objectName);
                    appendOutput("> use " + toolName + " on " + objectName);
                    appendOutput(result);
                    showDialogue(result);
                    state.processCharacterEvents();
                    displayTurnMessages(result);
                    refreshDisplay();
                    roomView.refresh();
                } else {
                    // Object doesn't need a tool, try using it directly
                    String result = commandHandler.execute("use", objectName, null);
                    appendOutput("> use " + objectName);
                    appendOutput(result);
                    showDialogue(result);
                    state.processCharacterEvents();
                    displayTurnMessages(result);
                    refreshDisplay();
                }
                roomView.requestFocusInWindow();
            }

            @Override
            public void onDrop(String nearbyContainer, int playerX, int playerY) {
                java.util.List<String> inventoryItems = state.getInventory().getItems();
                if (inventoryItems.isEmpty()) {
                    showDialogue("Your inventory is empty!");
                    roomView.requestFocusInWindow();
                    return;
                }
                
                // Enable drop mode with dark overlay
                enableDropMode(nearbyContainer, playerX, playerY);
            }
        });
    }

    /**
     * Creates the bottom panel with command controls and output.
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(BG_DARK);

        // Output area - compact game log
        outputArea = new JTextArea(4, 50);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setEditable(false);
        outputArea.setBackground(BG_LIST);
        outputArea.setForeground(TEXT_PRIMARY);
        outputArea.setBorder(new EmptyBorder(5, 8, 5, 8));
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(createTitledBorder("Game Log"));
        outputScroll.setPreferredSize(new Dimension(0, 100));
        panel.add(outputScroll, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates the right panel with character status, inventory, and controls.
     */
    private JPanel createRightPanel() {
        // Create a panel that matches the frame_right.png image dimensions
        JPanel panel = new JPanel(new BorderLayout(5, 5)) {
            private static final String FRAME_RIGHT_PATH = "images/game_frame_and_inventory/frame_right.png";
            private Double frameAspectRatio = null;
            
            private double getFrameAspectRatio() {
                if (frameAspectRatio == null) {
                    ImageIcon frameIcon = ImageManager.getImage(FRAME_RIGHT_PATH);
                    if (frameIcon != null && frameIcon.getIconWidth() > 0 && frameIcon.getIconHeight() > 0) {
                        frameAspectRatio = (double) frameIcon.getIconHeight() / frameIcon.getIconWidth();
                    } else {
                        // Fallback aspect ratio if image can't be loaded
                        frameAspectRatio = 1.5; // Default aspect ratio
                    }
                }
                return frameAspectRatio;
            }
            
            @Override
            public Dimension getPreferredSize() {
                // Match the height of the left container (top banner + game frame + spacing)
                Container parent = getParent();
                if (parent != null) {
                    // Find the main panel and then the left container
                    Container mainPanel = parent.getParent();
                    if (mainPanel instanceof JPanel) {
                        Component[] components = ((JPanel) mainPanel).getComponents();
                        for (Component comp : components) {
                            // Find the left container (it's not the right panel and not the bottom panel)
                            if (comp != parent && comp instanceof JPanel) {
                                JPanel leftContainer = (JPanel) comp;
                                // Check if this is the left container by checking if it has roomView
                                if (leftContainer.getComponentCount() > 0) {
                                    // Try to get preferred size first (more reliable during layout)
                                    Dimension leftPreferred = leftContainer.getPreferredSize();
                                    int leftHeight = leftPreferred.height;
                                    
                                    // If preferred size height is 0, try actual height
                                    if (leftHeight <= 0) {
                                        leftHeight = leftContainer.getHeight();
                                    }
                                    
                                    // If we have a valid height, use it
                                    if (leftHeight > 0) {
                                        // Calculate width based on aspect ratio, but also consider window width
                                        // to prevent the right panel from becoming too wide
                                        Window window = SwingUtilities.getWindowAncestor(this);
                                        int maxWidth = 600; // Maximum width
                                        
                                        if (window != null && window.getWidth() > 0) {
                                            // Limit right panel to 25-30% of window width to keep it reasonable
                                            int windowBasedMax = (int) (window.getWidth() * 0.30);
                                            maxWidth = Math.min(maxWidth, windowBasedMax);
                                        }
                                        
                                        double aspectRatio = getFrameAspectRatio();
                                        int calculatedWidth = (int) (leftHeight / aspectRatio);
                                        
                                        // Ensure reasonable bounds - use the more restrictive limit
                                        int width = Math.max(200, Math.min(maxWidth, calculatedWidth));
                                        return new Dimension(width, leftHeight);
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Fallback: calculate based on window if left container not found yet
                Window window = SwingUtilities.getWindowAncestor(this);
                if (window != null) {
                    int windowWidth = window.getWidth();
                    int windowHeight = window.getHeight();
                    
                    // Calculate the same way as left container
                    // Get available width (accounting for padding and right panel space)
                    int padding = Math.max(30, Math.min(100, Math.min(windowWidth, windowHeight) / 20));
                    int estimatedRightPanelWidth = 350; // Estimate
                    int availableWidth = windowWidth - (padding * 2) - estimatedRightPanelWidth;
                    
                    if (availableWidth > 0) {
                        // Calculate left container height = top banner + spacing + game frame + spacing + bottom banner
                        // Use the same defaultSpacing value as leftContainer (10)
                        int topBannerHeight = UIAspectRatios.calculateTopBannerHeight(availableWidth);
                        int gameFrameHeight = 0;
                        if (roomView != null && roomView.getBgOriginalWidth() > 0 && roomView.getBgOriginalHeight() > 0) {
                            double gameFrameAspectRatio = (double) roomView.getBgOriginalHeight() / roomView.getBgOriginalWidth();
                            gameFrameHeight = (int) (availableWidth * gameFrameAspectRatio);
                        } else {
                            gameFrameHeight = UIAspectRatios.calculateGameFrameHeight(availableWidth);
                        }
                        // Calculate bottom banner height
                        int containerWidth = (int)(availableWidth * 0.95);
                        int promptWidth = (int)(containerWidth * 0.6);
                        int promptHeight = UIAspectRatios.calculateTopBannerHeight(promptWidth);
                        int bottomBannerHeight = promptHeight + 50;
                        int spacing = 10; // Use the same spacing as leftContainer (defaultSpacing)
                        int leftContainerHeight = topBannerHeight + spacing + gameFrameHeight + spacing + bottomBannerHeight;
                        
                        // Use this height for right panel
                        double aspectRatio = getFrameAspectRatio();
                        int calculatedWidth = (int) (leftContainerHeight / aspectRatio);
                        
                        // Limit right panel to 25-30% of window width to keep it reasonable
                        int windowBasedMax = (int) (windowWidth * 0.30);
                        int maxWidth = Math.min(600, windowBasedMax);
                        
                        // Ensure reasonable bounds - use the more restrictive limit
                        int width = Math.max(200, Math.min(maxWidth, calculatedWidth));
                        return new Dimension(width, leftContainerHeight);
                    }
                }
                
                // Default size based on frame_right.png aspect ratio
                // Calculate default left container height for consistency
                int defaultWidth = UIAspectRatios.getReferenceGameFrameWidth();
                int defaultBannerHeight = UIAspectRatios.calculateTopBannerHeight(defaultWidth);
                int defaultGameFrameHeight = UIAspectRatios.calculateGameFrameHeight(defaultWidth);
                int defaultLeftHeight = defaultBannerHeight + 10 + defaultGameFrameHeight; // 10 = defaultSpacing
                
                double aspectRatio = getFrameAspectRatio();
                int calculatedWidth = (int) (defaultLeftHeight / aspectRatio);
                int width = Math.max(200, Math.min(600, calculatedWidth));
                return new Dimension(width, defaultLeftHeight);
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                
                int width = getWidth();
                int height = getHeight();
                
                // Draw frame_right.png background
                ImageIcon frameIcon = ImageManager.getImage(FRAME_RIGHT_PATH);
                if (frameIcon != null) {
                    // Scale the frame to fit the panel
                    ImageIcon scaledFrame = ImageManager.getScaledImage(FRAME_RIGHT_PATH, width, height);
                    if (scaledFrame != null) {
                        scaledFrame.paintIcon(this, g2d, 0, 0);
                    }
                } else {
                    // Fallback: draw solid color if image not found
                    g2d.setColor(new Color(92, 64, 51));
                    g2d.fillRect(0, 0, width, height);
                }
                
                g2d.dispose();
            }
        };
        panel.setOpaque(true);
        panel.setMinimumSize(new Dimension(200, 300)); // Min width and height
        panel.setMaximumSize(new Dimension(600, 1200)); // Max width and height
        
        // Add significant border to panel to create inset so child components don't cover frame border
        // This ensures the frame_right.png border is visible (frame borders are typically 30-40px)
        panel.setBorder(BorderFactory.createEmptyBorder(35, 35, 35, 35));
        
        // Add component listener to revalidate when window resizes
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                panel.revalidate();
            }
        });

        // Character status panel (top)
        characterStatusPanel = new CharacterStatusPanel();
        panel.add(characterStatusPanel, BorderLayout.NORTH);

        // Inventory container - wraps inventory panel with its own padding
        JPanel inventoryContainer = new JPanel(new BorderLayout());
        inventoryContainer.setOpaque(false);
        inventoryContainer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                // Calculate padding based on container size to maintain proportional padding
                // No top padding to remove margin between character and tool slots
                int containerWidth = inventoryContainer.getWidth();
                if (containerWidth > 0) {
                    // Use 2-3% of width for padding, minimum 5px, maximum 15px
                    int padding = Math.max(5, Math.min(15, containerWidth / 30));
                    inventoryContainer.setBorder(BorderFactory.createEmptyBorder(0, padding, padding, padding));
                }
            }
        });
        // Initial border with padding - no top padding to remove margin
        inventoryContainer.setBorder(BorderFactory.createEmptyBorder(0, 5, 5, 5));
        
        inventoryPanel = new InventoryPanel(state);
        inventoryPanel.setInteractionListener(new InventoryPanel.InventoryInteractionListener() {
            @Override
            public void onItemClick(GameObject item) {
                // In drop mode, clicking toggles selection instead of examining
                if (!inventoryPanel.isDropMode()) {
                    executeCommand("examine", item.getName(), null);
                    roomView.requestFocusInWindow();
                }
            }

            @Override
            public void onItemDoubleClick(GameObject item) {
                // In drop mode, don't auto-drop on double click
                if (!inventoryPanel.isDropMode()) {
                    // Try to drop item
                    executeCommand("drop", item.getName(), null);
                    roomView.requestFocusInWindow();
                }
            }
        });
        
        // Set up drop action listener
        inventoryPanel.setDropActionListener(new InventoryPanel.DropActionListener() {
            @Override
            public void onDropSelected(java.util.List<String> selectedItems) {
                if (selectedItems.isEmpty()) {
                    cancelDropMode();
                    return;
                }
                
                int correctDrops = 0;
                int misplacements = 0;
                
                for (String itemName : selectedItems) {
                    DropResult result;
                    if (dropModeContainer != null) {
                        result = handleSmartDrop(itemName, dropModeContainer, 0, 0);
                    } else {
                        result = handleSmartDrop(itemName, null, dropModePlayerX, dropModePlayerY);
                    }
                    
                    if (result == DropResult.CORRECT) {
                        correctDrops++;
                    } else if (result == DropResult.MISPLACED) {
                        misplacements++;
                    }
                    // FLOOR and ERROR results are ignored in the summary
                }
                
                // Build summary message for top banner
                StringBuilder summary = new StringBuilder();
                if (correctDrops > 0) {
                    summary.append("Successfully dropped ").append(correctDrops).append(" object").append(correctDrops > 1 ? "s" : "").append(" in container");
                }
                if (misplacements > 0) {
                    if (summary.length() > 0) summary.append(", ");
                    summary.append("misplaced ").append(misplacements).append(" object").append(misplacements > 1 ? "s" : "");
                }
                
                if (summary.length() > 0) {
                    showDialogue(summary.toString());
                }
                
                cancelDropMode();
                refreshDisplay();
                roomView.requestFocusInWindow();
            }
            
            @Override
            public void onDropCancel() {
                cancelDropMode();
            }
        });
        
        inventoryContainer.add(inventoryPanel, BorderLayout.CENTER);
        panel.add(inventoryContainer, BorderLayout.CENTER);

        // Control buttons container - wraps buttons panel with its own padding
        JPanel buttonsContainer = new JPanel(new BorderLayout());
        buttonsContainer.setOpaque(false);
        buttonsContainer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                // Calculate padding based on container size to maintain proportional padding
                int containerWidth = buttonsContainer.getWidth();
                if (containerWidth > 0) {
                    // Use 2-3% of width for padding, minimum 5px, maximum 15px
                    int padding = Math.max(5, Math.min(15, containerWidth / 30));
                    buttonsContainer.setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
                }
            }
        });
        // Initial border with padding
        buttonsContainer.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        controlButtonsPanel = new ControlButtonsPanel();
        controlButtonsPanel.setListener(new ControlButtonsPanel.ControlButtonListener() {
            @Override
            public void onPlay() {
                if (gamePaused) {
                    gamePaused = false;
                    // Update RoomView paused state
                    if (roomView != null) {
                        roomView.setGamePaused(false);
                        roomView.requestFocusInWindow();
                    }
                    showDialogue("Game resumed! Continue cleaning your room.");
                    appendOutput("Game resumed.");
                }
            }

            @Override
            public void onPause() {
                if (!gamePaused) {
                    gamePaused = true;
                    // Update RoomView paused state
                    if (roomView != null) {
                        roomView.setGamePaused(true);
                    }
                    showDialogue("Game paused. Press Play to continue.");
                    appendOutput("Game paused.");
                }
            }

            @Override
            public void onSettings() {
                // Show commands help dialog
                showCommandsHelp();
            }

            @Override
            public void onExit() {
                int result = JOptionPane.showConfirmDialog(
                    GameUI.this,
                    "Are you sure you want to exit?",
                    "Exit Game",
                    JOptionPane.YES_NO_OPTION
                );
                if (result == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        buttonsContainer.add(controlButtonsPanel, BorderLayout.CENTER);
        panel.add(buttonsContainer, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates a styled JList with dark theme.
     */
    private JList<String> createStyledList(DefaultListModel<String> model) {
        JList<String> list = new JList<>(model);
        list.setFont(new Font("Monospaced", Font.PLAIN, 13));
        list.setBackground(BG_LIST);
        list.setForeground(TEXT_PRIMARY);
        list.setSelectionBackground(ACCENT_DARK);
        list.setSelectionForeground(Color.WHITE);
        list.setBorder(new EmptyBorder(5, 5, 5, 5));
        return list;
    }

    /**
     * Creates a titled border with dark theme styling.
     */
    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(ACCENT_DARK, 1),
            title
        );
        border.setTitleColor(ACCENT);
        border.setTitleFont(new Font("Monospaced", Font.BOLD, 12));
        return border;
    }

    /**
     * Creates the menu bar.
     */
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(BG_PANEL);
        menuBar.setBorderPainted(false);

        // Game menu
        JMenu gameMenu = new JMenu("Game");
        gameMenu.setForeground(TEXT_PRIMARY);

        JMenuItem restartItem = new JMenuItem("Restart");
        restartItem.addActionListener(e -> restartGame());
        gameMenu.add(restartItem);

        gameMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setForeground(TEXT_PRIMARY);

        JMenuItem commandsItem = new JMenuItem("Commands");
        commandsItem.addActionListener(e -> showCommandsHelp());
        helpMenu.add(commandsItem);

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);

        menuBar.add(helpMenu);

        return menuBar;
    }

    /**
     * Executes a command and updates the display.
     */
    private void executeCommand(String command, String arg1, String arg2) {
        String result = commandHandler.execute(command, arg1, arg2);
        appendOutput("> " + formatCommand(command, arg1, arg2));
        appendOutput(result);
        appendOutput("");
        
        // Special handling for phone talk command - show overlay instead of normal dialogue
        // Phone can be named "phone" or "bedroom_phone" or any location_phone
        if (command.equals("talk") && arg1 != null) {
            String arg1Lower = arg1.toLowerCase();
            if (arg1Lower.equals("phone") || arg1Lower.equals("bedroom_phone") || arg1Lower.endsWith("_phone")) {
                Location currentLoc = state.getCurrentLocationObject();
                if (currentLoc != null) {
                    // Search for phone object - try exact match first (especially "bedroom_phone")
                    GameObject phoneObj = currentLoc.getObject(arg1);
                    if (phoneObj == null) {
                        // Try exact match for "bedroom_phone" specifically
                        phoneObj = currentLoc.getObject("bedroom_phone");
                    }
                    if (phoneObj == null) {
                        // Search for any object with "phone" in the name
                        for (GameObject obj : currentLoc.getObjects()) {
                            String objName = obj.getName().toLowerCase();
                            if (objName.equals("phone") || objName.equals("bedroom_phone") || 
                                objName.endsWith("_phone") || objName.contains("phone")) {
                                phoneObj = obj;
                                break;
                            }
                        }
                    }
                    if (phoneObj != null) {
                        // Phone exists - show overlay (hint already retrieved in TalkCommand)
                        showPhoneOverlay(result);
                        return; // Don't show normal dialogue
                    }
                }
                // Phone doesn't exist - show error message normally
            }
        }
        
        // Show result in the prominent dialogue box
        showDialogue(result);
        
        // Process character events AFTER the turn completes (characters appear after turn)
        state.processCharacterEvents();
        
        // Display character event messages (Mom inspection, Dog messing up, etc.)
        // Only overwrite dialogue if there are important events
        displayTurnMessages(result);
        
        // Check for victory condition
        if (state.checkVictoryCondition()) {
            refreshDisplay();
            showDialogue(state.getGameOverMessage());
            // Show win ending screen
            showEndingScreen(true, "Congratulations! The house is fully clean and\nyou've managed to avoid death for another day.");
            return;
        }
        
        // Check for game over (lives)
        if (state.getLives() <= 0) {
            // Game over message is already set in getMomEvaluation()
            if (!state.isGameOver()) {
                state.setGameOver(true, "GAME OVER - No lives left!");
            }
        }

        refreshDisplay();

        // Check for game over
        if (state.isGameOver()) {
            String message = state.getGameOverMessage();
            if (message == null) {
                message = "Game Over!";
            }
            // Show lose ending screen
            showEndingScreen(false, "Mom has had enough! You've lost all your lives.\nBetter luck next time!");
        }
    }

    /**
     * Result of a drop operation.
     */
    private enum DropResult {
        CORRECT,    // Item placed in correct container
        MISPLACED,  // Item placed in wrong container
        FLOOR,      // Item dropped on floor
        ERROR       // Error occurred (item not in inventory, etc.)
    }
    
    /**
     * Handles smart drop logic:
     * - Near correct container: item placed correctly, success message
     * - Near wrong container: "object misplaced", item returns to inventory
     * - Not near container: item dropped at player's position on floor
     * 
     * @return DropResult indicating the outcome of the drop
     */
    private DropResult handleSmartDrop(String itemName, String nearbyContainer, int playerX, int playerY) {
        // Check if item is a tool (key, bone, broom) - tools cannot be dropped
        if (isTool(itemName)) {
            String msg = "You cannot drop the " + itemName + ". Tools cannot be dropped once picked up.";
            appendOutput(msg);
            showDialogue(msg);
            return DropResult.ERROR;
        }
        
        // Get the item from inventory
        GameObject item = state.getInventory().getItem(itemName);
        if (item == null) {
            String msg = "You don't have a \"" + itemName + "\" to drop.";
            appendOutput(msg);
            // Don't show dialogue here - will be shown in summary
            return DropResult.ERROR;
        }
        
        if (nearbyContainer != null) {
            // Player is near a storage container - check if item matches
            boolean correctPlacement = isCorrectPlacement(item, nearbyContainer);
            
            if (correctPlacement) {
                // Correct placement - remove from inventory, show success
                state.getInventory().removeItem(itemName);
                state.incrementCleanedItems(); // Track cleaning progress
                state.nextTurn();
                state.processCharacterEvents(); // Process character events after turn
                String successMsg = "You put the " + itemName + " in the " + nearbyContainer + ". That's the right place!\nCleaning progress: " + state.getItemsCleanedCorrectly() + "/" + state.getTotalItemsToClean() + " items!";
                appendOutput("> drop " + itemName + " in " + nearbyContainer);
                appendOutput("You put the " + itemName + " in the " + nearbyContainer + ". That's the right place!");
                appendOutput("Cleaning progress: " + state.getItemsCleanedCorrectly() + "/" + state.getTotalItemsToClean() + " items!");
                appendOutput("");
                // Don't show dialogue here - will be shown in summary
                displayTurnMessages(successMsg);
                
                // Check for victory
                if (state.checkVictoryCondition()) {
                    refreshDisplay();
                    showDialogue(state.getGameOverMessage());
                    // Show win ending screen
                    showEndingScreen(true, "Congratulations! The house is fully clean and\nyou've managed to avoid death for another day.");
                    return DropResult.CORRECT;
                }
                
                refreshDisplay();
                roomView.refresh();
                return DropResult.CORRECT;
            } else {
                // Wrong container - item stays in inventory
                String failMsg = "Object misplaced! The " + itemName + " doesn't belong in the " + nearbyContainer + ".\nIt goes back into your inventory.";
                appendOutput("> drop " + itemName + " in " + nearbyContainer);
                appendOutput("Object misplaced! The " + itemName + " doesn't belong in the " + nearbyContainer + ".");
                appendOutput("The " + itemName + " goes back into your inventory.");
                appendOutput("");
                // Don't show dialogue here - will be shown in summary
                // Item stays in inventory - no state change needed
                return DropResult.MISPLACED;
            }
        } else {
            // Not near a container - drop at current position
            state.getInventory().removeItem(itemName);
            
            // Add to current location
            Location current = state.getCurrentLocationObject();
            if (current != null) {
                current.addObject(item);
            }
            
            state.nextTurn();
            state.processCharacterEvents(); // Process character events after turn
            appendOutput("> drop " + itemName);
            String dropMsg = "You drop the " + itemName + " on the floor.";
            // Don't show dialogue here - will be shown in summary
            appendOutput(dropMsg);
            appendOutput("");
            displayTurnMessages(dropMsg);
            
            // Add visual representation at player position
            roomView.addDroppedItem(itemName, playerX, playerY);
            refreshDisplay();
            return DropResult.FLOOR;
        }
    }
    
    /**
     * Enables drop mode: darkens the screen and allows selecting items from inventory.
     */
    private void enableDropMode(String nearbyContainer, int playerX, int playerY) {
        dropModeContainer = nearbyContainer;
        dropModePlayerX = playerX;
        dropModePlayerY = playerY;
        
        // Show dark overlay
        if (darkOverlay != null) {
            darkOverlay.setVisible(true);
            darkOverlay.repaint();
        }
        
        // Enable drop mode in inventory panel
        if (inventoryPanel != null) {
            inventoryPanel.setDropMode(true);
        }
        
        // Disable movement in room view
        if (roomView != null) {
            roomView.setDropModeActive(true);
        }
    }
    
    /**
     * Cancels drop mode and hides the overlay.
     */
    private void cancelDropMode() {
        // Hide dark overlay
        if (darkOverlay != null) {
            darkOverlay.setVisible(false);
        }
        
        // Disable drop mode in inventory panel
        if (inventoryPanel != null) {
            inventoryPanel.setDropMode(false);
        }
        
        // Re-enable movement in room view
        if (roomView != null) {
            roomView.setDropModeActive(false);
        }
        
        dropModeContainer = null;
    }
    
    /**
     * Checks if an item belongs in a specific container.
     * First checks dropTargets from objects.json (data-driven).
     * Falls back to attribute-based logic for backward compatibility.
     */
    private boolean isCorrectPlacement(GameObject item, String containerName) {
        // First priority: use dropTargets from objects.json if available
        List<String> dropTargets = item.getDropTargets();
        if (dropTargets != null && !dropTargets.isEmpty()) {
            String containerLower = containerName.toLowerCase();
            // Normalize container name: remove location prefix and normalize separators
            String containerNormalized = containerLower.replace("bedroom_", "").replace("_", " ");
            String containerNoPrefix = containerLower.replace("bedroom_", "");
            
            // Debug for laundry items
            if (item.getAttributes() != null && item.getAttributes().contains("dirty")) {
                System.out.println("DEBUG: Checking dirty item: " + item.getName() + " with container: " + containerName);
                System.out.println("DEBUG: dropTargets: " + dropTargets);
                System.out.println("DEBUG: containerLower: " + containerLower + ", containerNormalized: " + containerNormalized);
            }
            
            for (String target : dropTargets) {
                String targetLower = target.toLowerCase();
                String targetNormalized = targetLower.replace("_", " ");
                String targetWithUnderscore = targetLower.replace(" ", "_");
                
                // Check multiple variations: 
                // 1. Direct contains (e.g., "bedroom_laundry_bin" contains "laundry_bin")
                // 2. Normalized contains (e.g., "bedroom laundry bin" contains "laundry bin")
                // 3. Without location prefix (e.g., "laundry_bin" matches "laundry_bin")
                // 4. With space/underscore variations
                if (containerLower.contains(targetLower) || 
                    containerNormalized.contains(targetNormalized) ||
                    containerLower.contains(targetNormalized) ||
                    containerNormalized.contains(targetLower) ||
                    containerNoPrefix.contains(targetLower) ||
                    containerNoPrefix.contains(targetWithUnderscore) ||
                    containerLower.contains(targetWithUnderscore)) {
                    if (item.getAttributes() != null && item.getAttributes().contains("dirty")) {
                        System.out.println("DEBUG: MATCHED! target: " + target);
                    }
                    return true;
                }
            }
            if (item.getAttributes() != null && item.getAttributes().contains("dirty")) {
                System.out.println("DEBUG: NO MATCH in dropTargets, falling back to attributes");
            }
            return false; // If dropTargets specified but no match, return false
        }
        
        // Fallback: attribute-based logic (backward compatibility)
        if (item.getAttributes() == null) return false;
        
        String containerLower = containerName.toLowerCase();
        List<String> attrs = item.getAttributes();
        
        // Debug for dirty items without dropTargets
        if (attrs.contains("dirty")) {
            System.out.println("DEBUG: Attribute-based check for dirty item: " + item.getName() + " with container: " + containerName);
            System.out.println("DEBUG: Attributes: " + attrs);
            System.out.println("DEBUG: containerLower: " + containerLower);
        }
        
        // Laundry bin/basket accepts dirty clothing items (check FIRST before generic "bin" check)
        if (containerLower.contains("laundry") || containerLower.contains("basket")) {
            boolean hasClothing = attrs.contains("clothing");
            boolean hasDirty = attrs.contains("dirty");
            if (attrs.contains("dirty")) {
                System.out.println("DEBUG: Checking laundry/basket - hasClothing: " + hasClothing + ", hasDirty: " + hasDirty);
            }
            if (hasClothing && hasDirty) {
                if (attrs.contains("dirty")) {
                    System.out.println("DEBUG: MATCHED via attributes! Laundry basket accepts dirty clothing");
                }
                return true;
            }
        }
        
        // Wardrobe accepts clean clothing items
        if (containerLower.contains("wardrobe") || containerLower.contains("dresser")) {
            if (attrs.contains("clothing") && attrs.contains("clean")) {
                return true;
            }
        }
        
        // Toy bin accepts toys (check for "toy" specifically, or generic "bin" that's not laundry)
        if (containerLower.contains("toy") || (containerLower.contains("bin") && !containerLower.contains("laundry"))) {
            if (attrs.contains("toy")) {
                return true;
            }
        }
        
        // Trash can accepts mess items (including dog mess), trash items, and dishes
        if (containerLower.contains("trash") || containerLower.contains("can")) {
            return attrs.contains("mess") || attrs.contains("dog-mess") || attrs.contains("dish") || attrs.contains("trash");
        }
        
        // Bookshelf accepts books (check for "bookshelf", "book shelf", or just "shelf")
        if (containerLower.contains("bookshelf") || 
            containerLower.contains("book shelf") || 
            containerLower.contains("shelf")) {
            return attrs.contains("book") || attrs.contains("reading");
        }
        
        // Final fallback: check useRules
        Location currentLoc = state.getCurrentLocationObject();
        if (currentLoc != null) {
            GameObject containerObj = currentLoc.getObject(containerName);
            if (containerObj != null) {
                // Check if there's a useRule that matches item and container
                for (game.model.UseRule rule : state.getUseRules()) {
                    if (rule.getSecondary() != null && !rule.getSecondary().isEmpty()) {
                        // Check if rule matches: primary matches item, secondary matches container
                        boolean primaryMatches = matchesRuleKey(rule.getPrimary(), item);
                        boolean secondaryMatches = matchesRuleKey(rule.getSecondary(), containerObj);
                        if (primaryMatches && secondaryMatches) {
                            return true;
                        }
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Helper method to check if a rule key matches an object (by name or attribute).
     */
    private boolean matchesRuleKey(String ruleKey, GameObject obj) {
        if (obj == null || ruleKey == null) return false;
        if (obj.getName().equalsIgnoreCase(ruleKey)) return true;
        if (obj.getAttributes() == null) return false;
        return obj.getAttributes().contains(ruleKey.toLowerCase());
    }

    /**
     * Displays character event messages from the current turn.
     * Mom's inspection and Dog events trigger cutscenes.
     * @param originalResult the command result to preserve if no major events
     */
    private void displayTurnMessages(String originalResult) {
        java.util.List<String> messages = state.getTurnMessages();
        if (messages.isEmpty()) {
            // No events - keep the original command result showing
            return;
        }
        if (!messages.isEmpty()) {
            appendOutput("--- Events ---");
            StringBuilder dialogueText = new StringBuilder();
            StringBuilder momDialogue = new StringBuilder();
            boolean momInspection = false;
            boolean dogEnters = false;
            boolean dogLeaves = false;
            
            for (String msg : messages) {
                // Check for special cutscene markers
                if (msg.contains("DOG_ENTERS")) {
                    dogEnters = true;
                    continue; // Don't display marker
                }
                if (msg.contains("DOG_LEAVES")) {
                    dogLeaves = true;
                    continue; // Don't display marker
                }
                
                appendOutput(msg);
                
                // Check if this is Mom's inspection (detected by "Mom says:" dialogue)
                if (msg.contains("Mom says:")) {
                    momInspection = true;
                }
                
                // Collect Mom's dialogue for popup
                if (msg.contains("Mom says:") || msg.contains("Mom")) {
                    if (momDialogue.length() > 0) momDialogue.append("\n\n");
                    momDialogue.append(msg);
                }
                
                if (dialogueText.length() > 0) dialogueText.append("\n");
                dialogueText.append(msg);
            }
            appendOutput("");
            
            // Handle Dog entering cutscene (only in Bedroom)
            String currentLocation = state.getCurrentLocation();
            boolean inBedroom = currentLocation != null && currentLocation.equalsIgnoreCase("bedroom");
            boolean majorEvent = false;
            
            if (dogEnters && roomView != null && inBedroom) {
                majorEvent = true;
                roomView.startDogEnterCutscene(() -> {
                    showDialogue("The dog is here and causing trouble! Give it a bone!");
                    roomView.requestFocusInWindow();
                });
                showDialogue("The dog runs in...");
            } else if (dogEnters) {
                majorEvent = true;
                showDialogue("You hear the dog causing trouble in the Bedroom!");
            }
            // Handle Dog leaving cutscene (only in Bedroom)
            else if (dogLeaves && roomView != null && inBedroom) {
                majorEvent = true;
                roomView.startDogLeaveCutscene(() -> {
                    showDialogue("The dog has left. Peace at last!");
                    roomView.requestFocusInWindow();
                });
                showDialogue("The dog is leaving...");
            } else if (dogLeaves) {
                majorEvent = true;
                roomView.setDogInRoom(false);
                showDialogue("The dog has wandered off from the Bedroom.");
            }
            // Handle Mom inspection cutscene
            else if (momInspection && roomView != null && momDialogue.length() > 0) {
                majorEvent = true;
                final String momText = momDialogue.toString();
                roomView.startMomCutscene(momText, () -> {
                    MomPopupDialog.showDialog(GameUI.this, momText);
                    roomView.dismissDialogue();
                    roomView.requestFocusInWindow();
                });
                showDialogue("Mom is inspecting the room...");
            }
            
            // Only overwrite dialogue for major events, otherwise keep original result
            if (!majorEvent && originalResult != null) {
                showDialogue(originalResult);
            }
            
            state.clearTurnMessages();
        }
    }

    /**
     * Checks if an item is a tool (key, bone, broom).
     * Tools cannot be dropped once picked up.
     */
    private boolean isTool(String itemName) {
        if (itemName == null) return false;
        String lowerName = itemName.toLowerCase();
        return lowerName.contains("key") || lowerName.contains("bone") || lowerName.contains("broom");
    }
    
    /**
     * Finds a cleaning tool in the player's inventory (broom or anything with "cleaning" attribute).
     */
    private String findToolInInventory() {
        for (String itemName : state.getInventory().getItems()) {
            GameObject item = state.getInventory().getItem(itemName);
            if (item != null) {
                // Check if it's a broom by name (handles "broom", "bathroom_broom", etc.)
                if (itemName != null && itemName.toLowerCase().contains("broom")) {
                    return itemName;
                }
                // Check attributes
                if (item.getAttributes() != null) {
                    if (item.getAttributes().contains("cleaning") || 
                        item.getAttributes().contains("tool") ||
                        item.getAttributes().contains("broom")) {
                        return itemName;
                    }
                }
            }
        }
        return null;
    }

    private String findBoneInInventory() {
        for (String item : state.getInventory().getItems()) {
            if (item.toLowerCase().contains("bone") || item.toLowerCase().contains("treat")) {
                return item;
            }
        }
        return null;
    }

    /**
     * Formats a command for display.
     */
    private String formatCommand(String command, String arg1, String arg2) {
        StringBuilder sb = new StringBuilder(command);
        if (arg1 != null) {
            sb.append(" ").append(arg1);
        }
        if (arg2 != null) {
            if (command.equals("give")) {
                sb.append(" to ").append(arg2);
            } else if (command.equals("use")) {
                sb.append(" on ").append(arg2);
            } else {
                sb.append(" ").append(arg2);
            }
        }
        return sb.toString();
    }

    /**
     * Refreshes all display elements.
     */
    public void refreshDisplay() {
        Location loc = state.getCurrentLocationObject();
        if (loc == null) return;

        // Update location name (if panel is visible)
        if (locationNameLabel != null) {
            locationNameLabel.setText(loc.getName());
        }

        // Update description (if panel is visible)
        if (locationDescArea != null) {
            locationDescArea.setText(loc.getDescription());
        }

        // Update turn counter with lives (if panel is visible)
        if (turnLabel != null) {
            StringBuilder turnText = new StringBuilder();
            turnText.append("Turn: ").append(state.getTurnCount());
            turnText.append(" | Lives: ").append(state.getLives()).append("/").append(state.getMaxLives());
            turnText.append(" | Progress: ").append(state.getItemsCleanedCorrectly()).append("/").append(state.getTotalItemsToClean());
            turnLabel.setText(turnText.toString());
        }
        
        // Update character status panel with current lives
        if (characterStatusPanel != null) {
            characterStatusPanel.setLives(state.getLives());
        }

        // Update inventory panel (if panel is visible)
        if (inventoryPanel != null) {
            inventoryPanel.updateInventory();
        }
        
        // Also update old inventory list for backward compatibility (if still used)
        if (inventoryListModel != null) {
            inventoryListModel.clear();
            for (String item : state.getInventory().getItems()) {
                inventoryListModel.addElement(item);
            }
        }

        // Update room view
        if (roomView != null) {
            roomView.refresh();
        }
        
        // Update bottom banner counter
        if (bottomBanner != null) {
            int remaining = state.getItemsRemaining();
            bottomBanner.setRemainingCount(remaining);
        }
    }


    /**
     * Appends text to the output area (no-op since game log UI removed).
     */
    public void appendOutput(String text) {
        // Game log UI removed - method kept for compatibility
        if (outputArea != null) {
            outputArea.append(text + "\n");
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        }
    }

    /**
     * Shows a message in the prominent dialogue box at the top.
     */
    public void showDialogue(String text) {
        // Update top banner only
        if (topBanner != null) {
            topBanner.setText(text);
        }
    }

    /**
     * Shows the phone overlay with Mom's hint messages.
     * This is called when the player talks to the phone.
     * 
     * @param hintText The hint text returned from TalkCommand (already formatted)
     */
    private void showPhoneOverlay(String hintText) {
        // Extract just the hint message (remove formatting)
        String hintMessage = extractHintFromText(hintText);
        
        // Get background image from room view
        Image backgroundImage = null;
        if (roomView != null) {
            backgroundImage = roomView.getRoomBackgroundImage();
        }
        
        // Set up phone overlay
        phoneOverlay.setMessage("Mom", hintMessage);
        phoneOverlay.setPlayerResponse(null); // No player response needed for hints
        phoneOverlay.setBackgroundImage(backgroundImage);
        
        // Add overlay to layered pane on top layer (covers everything)
        if (layeredPane != null) {
            layeredPane.add(phoneOverlay, JLayeredPane.MODAL_LAYER);
            int width = getWidth();
            int height = getHeight();
            phoneOverlay.setBounds(0, 0, width, height);
        }
        
        // Start animation
        phoneOverlay.animateIn();
        
        // Update display
        revalidate();
        repaint();
        
        // Note: Turn is already advanced in TalkCommand.execute()
    }
    
    /**
     * Extracts the hint message from the formatted text returned by GameState.getPhoneHint().
     * Format: "📱 Mom texts: 'HINT_TEXT'\n(Hints remaining: X)"
     */
    private String extractHintFromText(String hintText) {
        // Remove emoji prefix
        String cleaned = hintText.replace("📱 ", "");
        
        // Extract message between quotes
        if (cleaned.contains("Mom texts: '")) {
            int start = cleaned.indexOf("Mom texts: '") + 12;
            int end = cleaned.indexOf("'", start);
            if (end > start) {
                return cleaned.substring(start, end);
            }
        }
        
        // Fallback: return first line (before newline)
        int newlineIndex = cleaned.indexOf("\n");
        if (newlineIndex > 0) {
            return cleaned.substring(0, newlineIndex);
        }
        
        return cleaned;
    }

    /**
     * Shows a message in the output area.
     */
    public void showMessage(String message) {
        appendOutput(message);
        appendOutput("");
    }

    /**
     * Resets the UI with a new game state.
     */
    public void reset(GameState newState) {
        this.state = newState;
        this.commandHandler = new CommandHandler(newState);
        this.gamePaused = false; // Ensure game is not paused on reset
        
        // Clear output area
        if (outputArea != null) {
            outputArea.setText("");
        }

        // Update room view with new state
        if (roomView != null) {
            roomView.setGamePaused(false); // Reset pause state
            roomView.updateState(newState);
        }
        
        // Update inventory panel with new state
        if (inventoryPanel != null) {
            inventoryPanel.updateGameState(newState);
        }
        
        // Update character status panel
        if (characterStatusPanel != null) {
            characterStatusPanel.setLives(newState.getLives());
        }

        refreshDisplay();
        showMessage(newState.getStartingMessage());
        showDialogue("Welcome! Clean your room before Mom gets upset!\nWASD: move | E: examine/talk | T: talk to phone/characters | P: pick up | H: drop | U: use");
    }

    /**
     * Restarts the game.
     */
    private void restartGame() {
        game.restart();
        reset(game.getState());
    }
    
    /**
     * Shows the ending screen with the specified win/lose state.
     * 
     * @param isWin true for win screen, false for lose screen
     * @param subtitle optional custom subtitle text (null for default)
     */
    private void showEndingScreen(boolean isWin, String subtitle) {
        if (endingScreen == null) return;
        
        // Capture current game state as background
        Image gameBackground = captureGameBackground();
        endingScreen.setBackgroundImage(gameBackground);
        
        // Set win/lose state
        endingScreen.setIsWin(isWin);
        
        // Set custom subtitle if provided
        if (subtitle != null && !subtitle.isEmpty()) {
            endingScreen.setSubtitleText(subtitle);
        }
        
        // Show the ending screen
        endingScreen.setBounds(0, 0, getWidth(), getHeight());
        endingScreen.setVisible(true);
        endingScreen.repaint();
    }
    
    /**
     * Hides the ending screen.
     */
    private void hideEndingScreen() {
        if (endingScreen != null) {
            endingScreen.setVisible(false);
        }
    }
    
    /**
     * Captures the current game view as a background image.
     * 
     * @return the captured image
     */
    private Image captureGameBackground() {
        // Try to get the room background from RoomView
        if (roomView != null) {
            return roomView.getRoomBackgroundImage();
        }
        return null;
    }
    
    /**
     * Returns to the main menu (title screen).
     */
    private void returnToMainMenu() {
        GameLauncher launcher = GameLauncher.getInstance();
        if (launcher != null) {
            launcher.returnToMainMenu();
        } else {
            // Fallback: just exit if no launcher available
            int result = JOptionPane.showConfirmDialog(
                this,
                "Return to main menu is not available.\nWould you like to restart the game instead?",
                "Return to Menu",
                JOptionPane.YES_NO_OPTION
            );
            if (result == JOptionPane.YES_OPTION) {
                restartGame();
            }
        }
    }

    /**
     * Shows the commands help dialog.
     */
    private void showCommandsHelp() {
        String help = "Available Commands:\n\n" +
            "GO <location>     - Move to a connected location\n" +
            "PICK UP <object>  - Pick up an object\n" +
            "DROP <object>     - Drop an object from inventory\n" +
            "EXAMINE <target>  - Examine an object or character\n" +
            "USE <object>      - Use an object (alone or with another)\n" +
            "GIVE <object> TO <character> - Give an item to a character\n" +
            "TALK TO <character> - Talk to a character\n" +
            "TALK TO phone     - Talk to phone for hints from Mom\n\n" +
            "Keyboard Shortcuts:\n" +
            "WASD/Arrow Keys - Move\n" +
            "E - Examine object or talk to character\n" +
            "T - Talk to phone (when nearby) or talk to character\n" +
            "P - Pick up object\n" +
            "H - Drop item\n" +
            "U - Use object\n" +
            "SPACE - Enter/exit rooms\n\n" +
            "Tips:\n" +
            "- Click on the command buttons for quick actions\n" +
            "- Select from the lists to interact with items\n" +
            "- Check your inventory on the right side\n" +
            "- Press T near the phone to get hints from Mom!";
        JOptionPane.showMessageDialog(this, help, "Commands Help", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Returns whether the game is currently paused.
     */
    public boolean isGamePaused() {
        return gamePaused;
    }

    /**
     * Shows the about dialog.
     */
    private void showAbout() {
        String about = "Clean Your Room\n" +
            "A Text Adventure Game\n\n" +
            "Clean your messy room before time runs out!\n" +
            "Pick up toys, organize clothes, and keep\n" +
            "your pet from making more messes.\n\n" +
            "Group 17";
        JOptionPane.showMessageDialog(this, about, "About", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Launches the UI.
     */
    public void launch() {
        SwingUtilities.invokeLater(() -> {
            // Pack frame to size based on preferred sizes
            pack();
            setVisible(true);
            // Center frame on screen - must be called after setVisible
            SwingUtilities.invokeLater(() -> {
                setLocationRelativeTo(null);
                // Request focus for RoomView so it can receive key events
                if (roomView != null) {
                    roomView.requestFocusInWindow();
                }
            });
            showMessage(state.getStartingMessage());
            showDialogue("Welcome! Clean your room before Mom gets upset!\nWASD: move | E: examine/talk | T: talk to phone/characters | P: pick up | H: drop | U: use");
        });
    }
}

