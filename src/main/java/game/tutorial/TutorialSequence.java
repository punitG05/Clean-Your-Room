package game.tutorial;

import game.ui.ImageManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

/**
 * Orchestrates the complete tutorial experience.
 * 
 * This walks new players through everything they need to know
 * before diving into the game. It alternates between phone
 * messages from Mom and tutorial screens that highlight
 * specific UI elements.
 * 
 * The flow goes: phone message, explain dialogue box, phone,
 * explain info, phone with reply, then hearts, tools, inventory,
 * controls, navigation, item placement, and finally a warning.
 * Clicking the final button launches the actual game.
 * 
 * @author ethan
 * @author isabel
 */
public class TutorialSequence extends JPanel {
    
    /**
     * All the stages the tutorial goes through.
     */
    public enum Stage {
        PHONE_1,            // First Mom message
        TUTORIAL_DIALOGUE,  // Explains dialogue box
        PHONE_2,            // Second Mom message
        TUTORIAL_INFO,      // More on info display
        PHONE_3,            // Final Mom message with reply
        TUTORIAL_HEARTS,    // Lives explanation
        TUTORIAL_BONE,      // Bone tool
        TUTORIAL_KEY,       // Key tool
        TUTORIAL_BROOM,     // Broom tool
        TUTORIAL_INVENTORY, // Inventory explanation
        TUTORIAL_CONTROLS,  // WASD controls
        TUTORIAL_NAVIGATION,// Room navigation
        TUTORIAL_ITEMS,     // Where items go
        TUTORIAL_FINAL,     // Final warning
        COMPLETE            // Done
    }
    
    private Stage currentStage = Stage.PHONE_1;
    
    // The two overlay types we flip between
    private PhoneOverlay phoneOverlay;
    private TutorialOverlay tutorialOverlay;
    
    // Background image
    private Image backgroundImage;
    
    // Callbacks
    private ActionListener completionListener;
    private ActionListener startGameListener;
    
    // Parent frame reference
    private JFrame parentFrame;
    
    /**
     * Creates the tutorial sequence panel.
     *
     * @param parent the parent frame
     */
    public TutorialSequence(JFrame parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(Color.BLACK);
        
        createBackgroundImage();
        initializeOverlays();
        
        // Kick off the tutorial
        showPhone1();
        
        // Forward clicks to active overlay
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }
    
    /**
     * Loads the bedroom background image.
     */
    private void createBackgroundImage() {
        ImageIcon bedroomBg = ImageManager.getImage("images/bedroom/bedroom_clean.png");
        if (bedroomBg != null) {
            backgroundImage = bedroomBg.getImage();
        }
    }
    
    /**
     * Sets up the phone and tutorial overlay panels.
     */
    private void initializeOverlays() {
        phoneOverlay = new PhoneOverlay();
        phoneOverlay.setBackgroundImage(backgroundImage);
        phoneOverlay.setCompletionListener(e -> advanceToNextStage());
        
        tutorialOverlay = new TutorialOverlay();
        tutorialOverlay.setBackgroundImage(backgroundImage);
        tutorialOverlay.setNextListener(e -> advanceToNextStage());
    }
    
    /**
     * Shows the first phone message from Mom.
     */
    private void showPhone1() {
        currentStage = Stage.PHONE_1;
        removeAll();
        
        phoneOverlay.setMessage("Mom", "Guests are coming in an hour.");
        phoneOverlay.setPlayerResponse(null);
        
        add(phoneOverlay, BorderLayout.CENTER);
        phoneOverlay.animateIn();
        revalidate();
        repaint();
    }
    
    /**
     * Shows the second phone message.
     */
    private void showPhone2() {
        currentStage = Stage.PHONE_2;
        removeAll();
        
        phoneOverlay.setMessages(Arrays.asList(
            "Guests are coming in an hour.",
            "The house better be clean by then!"
        ));
        phoneOverlay.setPlayerResponse(null);
        
        add(phoneOverlay, BorderLayout.CENTER);
        phoneOverlay.animateIn();
        revalidate();
        repaint();
    }
    
    /**
     * Shows the third phone message with player reply option.
     */
    private void showPhone3() {
        currentStage = Stage.PHONE_3;
        removeAll();
        
        phoneOverlay.setMessages(Arrays.asList(
            "Guests are coming in an hour.",
            "The house better be clean by then!",
            "And that means your bedroom as well as the kitchen, living room and bathroom!"
        ));
        phoneOverlay.setPlayerResponse("On it...");
        
        add(phoneOverlay, BorderLayout.CENTER);
        phoneOverlay.animateIn();
        revalidate();
        repaint();
    }
    
    /**
     * Shows the dialogue box explanation screen.
     */
    private void showTutorialDialogue() {
        currentStage = Stage.TUTORIAL_DIALOGUE;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "GAMEPLAY INFORMATION IS DISPLAYED IN THIS BOX HERE.",
            TutorialOverlay.HighlightType.DIALOGUE_BOX
        );
        repaint();
    }
    
    /**
     * Shows more info about the dialogue display.
     */
    private void showTutorialInfo() {
        currentStage = Stage.TUTORIAL_INFO;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "FOR EXAMPLE, YOU'LL FIND INFORMATION ABOUT OBJECTS, HINTS, AND INTERACTIONS DISPLAYED HERE.",
            TutorialOverlay.HighlightType.DIALOGUE_BOX
        );
        repaint();
    }
    
    /**
     * Shows the hearts and lives explanation.
     */
    private void showTutorialHearts() {
        currentStage = Stage.TUTORIAL_HEARTS;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "THESE HEARTS SHOW YOUR LIVES. MOM CHECKS IN PERIODICALLY - IF THE ROOM ISN'T CLEAN ENOUGH, YOU LOSE A HEART!",
            TutorialOverlay.HighlightType.HEARTS
        );
        repaint();
    }
    
    /**
     * Shows the broom tool explanation.
     */
    private void showTutorialBroom() {
        currentStage = Stage.TUTORIAL_BROOM;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "THE BROOM IS YOUR MAIN CLEANING TOOL. USE IT TO SWEEP UP MESSES AND STAINS ON THE FLOOR!",
            TutorialOverlay.HighlightType.BROOM
        );
        repaint();
    }
    
    /**
     * Shows the bone tool explanation.
     */
    private void showTutorialBone() {
        currentStage = Stage.TUTORIAL_BONE;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "THE BONE CAN BE USED TO DISTRACT THE DOG WHEN IT APPEARS. GIVE IT TO THE DOG TO MAKE IT LEAVE!",
            TutorialOverlay.HighlightType.BONE
        );
        repaint();
    }
    
    /**
     * Shows the key tool explanation.
     */
    private void showTutorialKey() {
        currentStage = Stage.TUTORIAL_KEY;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "THE KEY UNLOCKS THE NIGHTSTAND DRAWER. YOU'LL FIND USEFUL ITEMS INSIDE!",
            TutorialOverlay.HighlightType.KEY
        );
        repaint();
    }
    
    /**
     * Shows the inventory explanation.
     */
    private void showTutorialInventory() {
        currentStage = Stage.TUTORIAL_INVENTORY;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "YOUR INVENTORY HAS LIMITED SPACE. PICK UP ITEMS WITH 'P' AND DROP THEM WITH 'H'. PUT ITEMS IN THE RIGHT CONTAINERS!",
            TutorialOverlay.HighlightType.INVENTORY_HIGHLIGHTED
        );
        repaint();
    }
    
    /**
     * Shows the movement controls explanation.
     */
    private void showTutorialControls() {
        currentStage = Stage.TUTORIAL_CONTROLS;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "USE THE WASD KEYS TO MOVE AROUND. WALK UP TO OBJECTS AND PRESS 'E' TO EXAMINE OR INTERACT WITH THEM.",
            TutorialOverlay.HighlightType.NONE
        );
        repaint();
    }
    
    /**
     * Shows the room navigation explanation.
     */
    private void showTutorialNavigation() {
        currentStage = Stage.TUTORIAL_NAVIGATION;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "USE THE STAIRS AND DOORS TO NAVIGATE BETWEEN THE 4 ROOMS. EXPLORE AND DISCOVER WHAT EACH ROOM HOLDS!",
            TutorialOverlay.HighlightType.STAIRS_AND_DOOR
        );
        repaint();
    }
    
    /**
     * Shows hints about where items should go.
     */
    private void showTutorialItems() {
        currentStage = Stage.TUTORIAL_ITEMS;
        switchToTutorialOverlay();
        
        tutorialOverlay.setStep(
            "TOYS GO IN THE TOY BOX. DIRTY CLOTHES GO IN THE LAUNDRY BIN. CLEAN CLOTHES GO IN THE WARDROBE. TRASH GOES IN THE BIN!",
            TutorialOverlay.HighlightType.NONE
        );
        repaint();
    }
    
    /**
     * Shows the final warning before starting the game.
     */
    private void showTutorialFinal() {
        currentStage = Stage.TUTORIAL_FINAL;
        switchToTutorialOverlay();
        
        tutorialOverlay.setFinalStep(
            "...JUST REMEMBER, YOU'RE NOT GETTING GROUNDED FOR NOT CLEANING PROPERLY... YOU'LL GET KILLED BY MOM.",
            "GOT IT, LET'S START!"
        );
        repaint();
    }
    
    /**
     * Swaps in the tutorial overlay panel.
     */
    private void switchToTutorialOverlay() {
        removeAll();
        add(tutorialOverlay, BorderLayout.CENTER);
        revalidate();
    }
    
    /**
     * Moves to the next tutorial stage.
     */
    private void advanceToNextStage() {
        switch (currentStage) {
            case PHONE_1:
                showTutorialDialogue();
                break;
            case TUTORIAL_DIALOGUE:
                showPhone2();
                break;
            case PHONE_2:
                showTutorialInfo();
                break;
            case TUTORIAL_INFO:
                showPhone3();
                break;
            case PHONE_3:
                showTutorialHearts();
                break;
            case TUTORIAL_HEARTS:
                showTutorialBroom();
                break;
            case TUTORIAL_BROOM:
                showTutorialBone();
                break;
            case TUTORIAL_BONE:
                showTutorialKey();
                break;
            case TUTORIAL_KEY:
                showTutorialInventory();
                break;
            case TUTORIAL_INVENTORY:
                showTutorialControls();
                break;
            case TUTORIAL_CONTROLS:
                showTutorialNavigation();
                break;
            case TUTORIAL_NAVIGATION:
                showTutorialItems();
                break;
            case TUTORIAL_ITEMS:
                showTutorialFinal();
                break;
            case TUTORIAL_FINAL:
                startGame();
                break;
            default:
                completeTutorial();
                break;
        }
    }
    
    /**
     * Starts the game after tutorial is done.
     */
    private void startGame() {
        currentStage = Stage.COMPLETE;
        phoneOverlay.cleanup();
        tutorialOverlay.cleanup();
        
        if (startGameListener != null) {
            startGameListener.actionPerformed(null);
        } else if (completionListener != null) {
            completionListener.actionPerformed(null);
        }
    }
    
    /**
     * Finishes the tutorial without starting the game.
     */
    private void completeTutorial() {
        currentStage = Stage.COMPLETE;
        phoneOverlay.cleanup();
        tutorialOverlay.cleanup();
        
        if (completionListener != null) {
            completionListener.actionPerformed(null);
        }
    }
    
    /**
     * Forwards clicks to whichever overlay is active.
     *
     * @param x click x position
     * @param y click y position
     */
    private void handleClick(int x, int y) {
        switch (currentStage) {
            case PHONE_1:
            case PHONE_2:
            case PHONE_3:
                phoneOverlay.handleClick(x, y);
                break;
            default:
                tutorialOverlay.handleClick(x, y);
                break;
        }
    }
    
    /**
     * Sets callback for when tutorial completes and returns to title.
     *
     * @param listener action to run
     */
    public void setCompletionListener(ActionListener listener) {
        this.completionListener = listener;
    }
    
    /**
     * Sets callback for when player clicks start button to launch game.
     *
     * @param listener action to run
     */
    public void setStartGameListener(ActionListener listener) {
        this.startGameListener = listener;
    }
    
    /**
     * Returns the current tutorial stage.
     *
     * @return current stage enum value
     */
    public Stage getCurrentStage() {
        return currentStage;
    }
    
    /**
     * Restarts the tutorial from the beginning.
     */
    public void restart() {
        showPhone1();
    }
    
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1200, 800);
    }
}
