package game.commands;

import game.system.GameState;

/**
 * Central dispatcher that routes player commands to the right handler.
 * Each command type like go, pick up, drop has its own class.
 * Keeps everything modular and easy to extend.
 *
 * @author ethan
 */
public class CommandHandler {

    // All the individual command handlers
    private final GoCommand goCommand;
    private final PickUpCommand pickUpCommand;
    private final DropCommand dropCommand;
    private final ExamineCommand examineCommand;
    private final UseCommand useCommand;
    private final GiveCommand giveCommand;
    private final TalkCommand talkCommand;
    private final SlideCommand slideCommand;
    private final UnlockCommand unlockCommand;

    /**
     * Creates all command handlers with shared game state.
     *
     * @param state the game state everyone shares
     */
    public CommandHandler(GameState state) {
        this.goCommand = new GoCommand(state);
        this.pickUpCommand = new PickUpCommand(state);
        this.dropCommand = new DropCommand(state);
        this.examineCommand = new ExamineCommand(state);
        this.useCommand = new UseCommand(state);
        this.giveCommand = new GiveCommand(state);
        this.talkCommand = new TalkCommand(state);
        this.slideCommand = new SlideCommand(state);
        this.unlockCommand = new UnlockCommand(state);
    }

    /**
     * Executes a command by name with given arguments.
     *
     * @param commandName the command type like go, pick up, use
     * @param arg1 main argument like object name
     * @param arg2 secondary argument, can be null
     * @return result message for player feedback
     */
    public String execute(String commandName, String arg1, String arg2) {

        switch (commandName.toLowerCase()) {

            case "go":
                return goCommand.execute(arg1);

            case "pick up":
                return pickUpCommand.execute(arg1);

            case "drop":
                return dropCommand.execute(arg1);

            case "examine":
                return examineCommand.execute(arg1);

            case "use":
                return useCommand.execute(arg1, arg2);

            case "give":
                return giveCommand.execute(arg1, arg2);

            case "talk":
                return talkCommand.execute(arg1);

            case "slide":
                return slideCommand.execute(arg1);

            case "unlock":
            case "u":
                return unlockCommand.execute(arg1);

            default:
                return "Unknown command: " + commandName;
        }
    }
}
