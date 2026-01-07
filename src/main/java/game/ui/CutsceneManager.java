package game.ui;

import java.awt.Point;
import java.util.Map;
import javax.swing.SwingUtilities;

/**
 * Manages all cutscene animations and special character sequences.
 * 
 * This was extracted from RoomView to keep things organized and make
 * the code easier to maintain. Cutscenes add polish to the game by
 * showing Mom walking in for inspections and the dog running around.
 * 
 * The manager handles three main types of animations:
 * Mom's inspection visits where she walks in, delivers dialogue, then leaves.
 * Dog entering the bedroom to cause mischief.
 * Dog leaving after being given a bone.
 * 
 * It also handles furniture slide animations for tidying up chairs.
 * 
 * @author ethan
 */
public class CutsceneManager {
    
    private static final int NPC_SIZE = 32;
    private static final int OBJECT_SIZE = 28;
    
    /** We need RoomView access to update character positions and check dimensions */
    private RoomView roomView;
    

    /** Cutscene State Fields */
    
    private boolean cutsceneActive = false;
    private String cutsceneType = "";
    private int cutscenePhase = 0;
    private int cutsceneCharX = 0;
    private int cutsceneCharY = 0;
    private int cutsceneTargetX = 0;
    private String cutsceneDialogue = "";
    private Runnable onShowDialogue = null;
    

    /** Slide Animation State Fields */
    
    private boolean slideAnimActive = false;
    private String slideObjectName = null;
    private int slideCurrentX, slideCurrentY;
    private int slideTargetX, slideTargetY;
    private Runnable onSlideComplete = null;
    
    /**
     * Creates a new cutscene manager tied to the given room view.
     * 
     * @param roomView the parent view this manager controls animations for
     */
    public CutsceneManager(RoomView roomView) {
        this.roomView = roomView;
    }
    
    
    /**
     * Kicks off Mom's inspection sequence.
     * 
     * She'll walk in from the right side of the screen, stop in the
     * center to deliver her dialogue, then walk back out. This gives
     * the inspection a cinematic feel rather than just popping up text.
     * 
     * @param dialogue what Mom's going to say during the inspection
     * @param onDialogueShow callback that triggers when she reaches center
     */
    public void startMomCutscene(String dialogue, Runnable onDialogueShow) {
        this.cutsceneActive = true;
        this.cutsceneType = "mom";
        this.cutscenePhase = 0;
        this.cutsceneDialogue = dialogue;
        this.onShowDialogue = onDialogueShow;
        
        // Mom enters from the right side
        int w = roomView.getWidth() > 0 ? roomView.getWidth() : 550; // Default width if not initialized
        int h = roomView.getHeight() > 0 ? roomView.getHeight() : 420; // Default height if not initialized
        
        // Calculate dialogue height to account for dialogue box at top
        int dialogueHeight = calculateDialogueHeight(roomView.getDialogueText());
        
        // Calculate drawable area height (below dialogue box)
        int drawableHeight = Math.max(h - dialogueHeight, h / 2); // Ensure minimum drawable height
        
        // Position mom in the middle of the drawable area (in room coordinates, relative to dialogueHeight)
        // When rendering, dialogueHeight will be added to convert to screen coordinates
        cutsceneCharX = w + 50; // Start off-screen right
        cutsceneCharY = Math.max(0, (drawableHeight / 2) - NPC_SIZE - 50); // Ensure Y is never negative
        cutsceneTargetX = w / 2; // Walk to center
    }
    
    /**
     * Figures out how tall the dialogue box will be.
     * 
     * We need this to position characters correctly below the dialogue area.
     * Since the Graphics context might not exist when a cutscene starts,
     * we estimate based on typical font metrics. Monospaced BOLD 16 usually
     * gives about 19 pixels per line, which matches what RoomRenderer uses.
     */
    private int calculateDialogueHeight(String dialogueText) {
        if (dialogueText == null || dialogueText.isEmpty()) {
            return 0;
        }
        // Estimate dialogue height to match RoomRenderer.calculateDialogueHeight()
        // Font: Monospaced BOLD 16, FontMetrics.getHeight() typically returns ~19 pixels
        String[] lines = dialogueText.split("\n");
        int estimatedLineHeight = 19; // Matches typical FontMetrics.getHeight() for Monospaced BOLD 16
        int padding = 15;
        int textHeight = estimatedLineHeight * lines.length;
        return textHeight + padding * 2 + 20; // Add extra space below (matches RoomRenderer exactly)
    }
    
    /**
     * Starts the dog's entrance animation.
     * 
     * The pup runs in from the left side and stops at a spot
     * where it'll cause trouble. Players need to give it a bone
     * to make it leave peacefully.
     * 
     * @param onComplete runs once the dog reaches its destination
     */
    public void startDogEnterCutscene(Runnable onComplete) {
        this.cutsceneActive = true;
        this.cutsceneType = "dog_enter";
        this.cutscenePhase = 0;
        this.onShowDialogue = onComplete;
        
        // Dog enters from the left side
        int w = roomView.getWidth();
        int h = roomView.getHeight();
        
        // Calculate dialogue height to account for dialogue box at top
        int dialogueHeight = calculateDialogueHeight(roomView.getDialogueText());
        
        // Calculate drawable area height (below dialogue box)
        int drawableHeight = h - dialogueHeight;
        
        // Position dog in the middle of the drawable area (in room coordinates)
        cutsceneCharX = -50; // Start off-screen left
        cutsceneCharY = (drawableHeight / 2) - NPC_SIZE;
        cutsceneTargetX = w / 3; // Walk to left-center area
        roomView.setDogX(cutsceneTargetX);
        roomView.setDogY(cutsceneCharY);
    }
    
    /**
     * Starts the dog's exit animation.
     * 
     * After getting a bone, the happy pup trots off screen to the left.
     * This clears the dog from the room so the player can continue cleaning.
     * 
     * @param onComplete runs once the dog disappears off screen
     */
    public void startDogLeaveCutscene(Runnable onComplete) {
        this.cutsceneActive = true;
        this.cutsceneType = "dog_leave";
        this.cutscenePhase = 0;
        this.onShowDialogue = onComplete;
        
        // Dog leaves to the left
        cutsceneCharX = roomView.getDogX();
        cutsceneCharY = roomView.getDogY();
        cutsceneTargetX = -50; // Walk off-screen left
    }
    
    /**
     * Advances the cutscene by one frame.
     * 
     * Called by the animation timer every tick. Handles movement
     * for whichever character is currently in a cutscene and
     * triggers phase transitions when they reach their targets.
     */
    public void updateCutscene() {
        int speed = 5;
        
        if (cutsceneType.equals("mom")) {
            // Recalculate Y position based on current window size to handle fullscreen/resize
            int h = roomView.getHeight() > 0 ? roomView.getHeight() : 420;
            int dialogueHeight = calculateDialogueHeight(roomView.getDialogueText());
            int drawableHeight = Math.max(h - dialogueHeight, h / 2);
            cutsceneCharY = Math.max(0, (drawableHeight / 2) - NPC_SIZE - 50);
            
            // Update target X position based on current width
            int w = roomView.getWidth() > 0 ? roomView.getWidth() : 550;
            cutsceneTargetX = w / 2;
            
            switch (cutscenePhase) {
                case 0: // Mom walking in
                    if (cutsceneCharX > cutsceneTargetX) {
                        cutsceneCharX -= speed;
                    } else {
                        // Reached center, show dialogue
                        cutscenePhase = 1;
                        if (onShowDialogue != null) {
                            SwingUtilities.invokeLater(onShowDialogue);
                        }
                    }
                    break;
                case 1: // Waiting for dialogue
                    break;
                case 2: // Mom walking out
                    if (cutsceneCharX < roomView.getWidth() + 50) {
                        cutsceneCharX += speed;
                    } else {
                        cutsceneActive = false;
                    }
                    break;
            }
        } else if (cutsceneType.equals("dog_enter")) {
            if (cutsceneCharX < cutsceneTargetX) {
                cutsceneCharX += speed;
            } else {
                // Dog arrived, stays in room
                roomView.setDogInRoom(true);
                roomView.setDogX(cutsceneCharX);
                roomView.setDogY(cutsceneCharY);
                cutsceneActive = false;
                if (onShowDialogue != null) {
                    SwingUtilities.invokeLater(onShowDialogue);
                }
            }
        } else if (cutsceneType.equals("dog_leave")) {
            if (cutsceneCharX > cutsceneTargetX) {
                cutsceneCharX -= speed;
            } else {
                // Dog left
                roomView.setDogInRoom(false);
                cutsceneActive = false;
                if (onShowDialogue != null) {
                    SwingUtilities.invokeLater(onShowDialogue);
                }
            }
        }
    }
    
    /**
     * Handles when the player dismisses the dialogue popup.
     * 
     * If Mom was waiting to deliver her message, this moves her
     * to the exit phase so she walks back out of the room.
     */
    public void dismissDialogue() {
        if (cutscenePhase == 1) {
            cutscenePhase = 2;
        }
    }
    
    /**
     * Checks if any cutscene is currently playing.
     * 
     * @return true if a cutscene is in progress
     */
    public boolean isCutsceneActive() {
        return cutsceneActive;
    }
    

    /** Slide Animation Methods */
    
    /**
     * Kicks off a furniture sliding animation.
     * 
     * Used when the player tidies up by sliding chairs back to the table.
     * The furniture smoothly moves to its proper position over several frames.
     * 
     * @param objectName which piece of furniture to slide
     * @param onComplete runs when the furniture reaches its destination
     */
    public void startSlideAnimation(String objectName, Runnable onComplete) {
        Map<String, Point> objectPositions = roomView.getObjectPositions();
        Point currentPos = objectPositions.get(objectName);
        if (currentPos == null) return;
        
        slideAnimActive = true;
        slideObjectName = objectName;
        slideCurrentX = currentPos.x;
        slideCurrentY = currentPos.y;
        onSlideComplete = onComplete;
        
        int w = roomView.getWidth() > 0 ? roomView.getWidth() : 500;
        int h = roomView.getHeight() > 0 ? roomView.getHeight() : 400;
        int tableSize = OBJECT_SIZE * 2;
        Point tablePos = new Point(w / 2 + 30, h / 2 - 20);
        
        String lower = objectName.toLowerCase();
        if (lower.equals("chair left")) {
            slideTargetX = tablePos.x - 5;
            slideTargetY = currentPos.y;
        } else if (lower.equals("chair right")) {
            slideTargetX = tablePos.x + tableSize - 15;
            slideTargetY = currentPos.y;
        } else if (lower.equals("chair top")) {
            slideTargetX = currentPos.x;
            slideTargetY = tablePos.y - 5;
        } else if (lower.equals("chair bottom")) {
            slideTargetX = currentPos.x;
            slideTargetY = tablePos.y + tableSize - 15;
        } else {
            slideTargetX = currentPos.x;
            slideTargetY = currentPos.y;
        }
    }
    
    /**
     * Advances the slide animation by one frame.
     * 
     * Moves the furniture closer to its target each tick until
     * it arrives, then triggers the completion callback.
     */
    public void updateSlideAnimation() {
        int speed = 4;
        boolean reachedX = Math.abs(slideCurrentX - slideTargetX) <= speed;
        boolean reachedY = Math.abs(slideCurrentY - slideTargetY) <= speed;
        
        if (!reachedX) slideCurrentX += (slideTargetX > slideCurrentX) ? speed : -speed;
        else slideCurrentX = slideTargetX;
        
        if (!reachedY) slideCurrentY += (slideTargetY > slideCurrentY) ? speed : -speed;
        else slideCurrentY = slideTargetY;
        
        roomView.getObjectPositions().put(slideObjectName, new Point(slideCurrentX, slideCurrentY));
        
        if (reachedX && reachedY) {
            slideAnimActive = false;
            if (onSlideComplete != null) {
                onSlideComplete.run();
                onSlideComplete = null;
            }
        }
    }
    
    /**
     * Checks if furniture is currently sliding.
     * 
     * @return true if a slide animation is in progress
     */
    public boolean isSlideAnimActive() {
        return slideAnimActive;
    }
    

    /** Getter Methods */
    
    /** Returns what type of cutscene is playing (mom, dog_enter, dog_leave) */
    public String getCutsceneType() {
        return cutsceneType;
    }
    
    /** Returns the cutscene character's current X position */
    public int getCutsceneCharX() {
        return cutsceneCharX;
    }
    
    /** Returns the cutscene character's current Y position */
    public int getCutsceneCharY() {
        return cutsceneCharY;
    }
    
    /** Returns the dialogue text for the current cutscene */
    public String getCutsceneDialogue() {
        return cutsceneDialogue;
    }
    
    /**
     * Returns which phase the cutscene is in.
     * 
     * Phase 0 means walking in, phase 1 is waiting for dialogue,
     * and phase 2 means walking back out.
     */
    public int getCutscenePhase() {
        return cutscenePhase;
    }
    
    /**
     * Figures out which way Mom should face during her cutscene.
     * 
     * She faces left when walking in from the right, down when
     * standing still, and right when walking back out.
     * 
     * @return direction code (0 down, 1 left, 2 right)
     */
    public int getMomDirection() {
        if (!cutsceneType.equals("mom")) return 0;
        if (cutscenePhase == 0) return 1; // Walking in from right (facing left)
        if (cutscenePhase == 2) return 2; // Walking out to right (facing right)
        return 0; // Idle (facing down)
    }
    
    /**
     * Checks if Mom is actively walking during her cutscene.
     * 
     * She walks during phases 0 and 2 but stands still in phase 1
     * while the dialogue plays.
     * 
     * @return true if Mom is currently moving
     */
    public boolean isMomWalking() {
        if (!cutsceneType.equals("mom")) return false;
        return cutscenePhase == 0 || cutscenePhase == 2;
    }
    
    /**
     * Figures out which way the dog should face during its cutscene.
     * 
     * The dog faces right when running into the room and left when
     * trotting back out after getting a bone.
     * 
     * @return direction code (1 left, 2 right)
     */
    public int getDogDirection() {
        if (!cutsceneType.startsWith("dog")) return 1;
        if (cutsceneType.equals("dog_enter")) {
            return 2;
        } else if (cutsceneType.equals("dog_leave")) {
            return 1;
        }
        return 1;
    }
    
    /**
     * Checks if the dog is actively walking during its cutscene.
     * 
     * Unlike Mom who pauses for dialogue, the dog is always
     * moving throughout its enter and leave sequences.
     * 
     * @return true if the dog is currently moving
     */
    public boolean isDogWalking() {
        if (!cutsceneType.startsWith("dog")) return false;
        return true;
    }
}

