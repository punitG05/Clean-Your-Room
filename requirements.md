Objectives

This project is designed to give you experience in:

applying the principles of software engineering towards a real-world problem
working with, interpreting, and following a detailed specification provided to you
creating models of requirements and design from such a specification
implementing your design in Java and having to deal with decisions made earlier in the design process
creating graphical, user-facing content and applications
writing robust and efficient code
write good, clean, well-documented Java code that adheres to best practices
reflecting on good/bad design decisions made over the course of the project 
The project is intended to give you some freedom in design and programming to explore the subject matter, while still providing solid direction towards reaching a specified goal.
 

3.  Requirements

Your project will need to adhere to a collection of functional and non-functional requirements.  In essence, the functional requirements outline what your application will need to do, while the non-functional requirements specify how you're supposed to go about doing things.

 

3.1  Functional Requirements

Functional requirements include required functionality, as discussed in the sections below.  While this functionality is required, you still have a fair number of design choices to make along the way, as well as opportunities to exercise creativity.

3.1.1  Required Functionality

You must implement all of the required functionality for your project to be considered complete.  How the below functionality is delivered is for the most part up to you.  While we will not be grading visual appeal or aesthetics directly, if things slide to the point where your application is unintuitive, difficult to use, or unreadable, then this could impact your overall grade.

General Workflow

The general workflow for using your application is as follows:  user launches your application, application loads game data, user is presented with a starting message establishing the premise of the game,  user is placed in a designated starting location, user selects commands to the play the game until they reach an end condition.  Once the game finishes, the user gets the opportunity to try again with the game resetting to its initial conditions.  This process repeats until the user opts to quit the game.

Locations

The game world is comprised of a number of locations that are connected with one another.  Depending on the setting of the game, locations can be rooms in a building, exterior locales that are outside, or some combination of the two.  Each location has the following data:

A name (which you can assume are unique)
A description
A list of objects that the location currently contains (and this list could be an empty list)
A list of named connections to specific other locations (and this list could also be an empty list, with a puzzle adding a connection to let the user out of the location)
A picture of the location
When the user enters a location, its name, description, contained objects, connections to other locations, and picture are displayed to the user.  

Traditionally, adventure games would use the cardinal directions (north, south, west, and east) as well as up and down.  You are certainly free to do so as well, but technically connections are just labels that the user selects from when they want to go to a different location, so you have the flexibility to be creative here.  (So a user can go to "a red door" or "an elevator shaft", and go to the corresponding location.). If you ensure that location names are unique, connections can be a simple tuple consisting of the label for the connection and the name of the location that the connection connects to.  (So your "red door" leads to "The Library" or your "elevator shaft" leads to "The Grungy Basement".)

The picture of the location can be in any image format that you prefer; my suggestion would be something that could be loaded within Java readily. You can source your pictures from wherever you like:  you can create them yourself, find them online, frame grab them from a game or movie, or use generative AI to create them from your location description text.  You must credit where they came from, but otherwise the source doesn't matter from a course perspective.  (You want a Star Wars, Lord of the Rings, or KPop Demon Hunters themed game, go for it.)

One location must be identified as the starting location, so that when the user starts the game, they are placed in this location by default.  At least one location must be identified to be an ending location; when the user reaches an ending location, the game ends after providing the user with the location's description.  (And so this description should include appropriate messaging that concludes the experience.)   You may have multiple such ending locations.  How locations are designated to be starting or ending locations is up to you.

Objects

Objects are entities that exist in your game that the user can pick up or otherwise interact with in some way.  There are two main types of objects:  objects that can be picked up, and objects that are fixed and cannot be picked up.  Objects that can be picked up will either reside in a location or in the user's inventory, while objects that cannot be picked up must reside in a location and won't ever find themselves in the user's inventory.  Each object has the following data associated with it:

A name (which you can assume are unique)
A description
A list of attributes (and this list could be empty)
A list of contained objects (and this could be, and typically is, empty)
When an object is first encountered in a location, it is only identified by its name.  If an object is examined more closely, that's when its full description is given to the user.  This is also when any contained objects are discovered.

Attributes can be viewed for the most part as text labels applied to an object -- things like long, sharp, heavy, wet.  These attributes can be used in puzzles to allow multiple alternatives to be used instead of a particular named object.  For instance, suppose a vine hung from a tree and the user needed to cut it down to obtain a rope.  Instead of requiring a particular object, like a machete, to be able to cut it down, you could instead specify that any object with a sharp attribute could be used.  This would allow a knife, scissors, or a piece of broken glass to do the job.  For simplicity, you can assume that there is no overlap between your list of object attributes and object names.  So, for example, you cannot have blunt as an attribute and a blunt as an object name in your game.

Certain objects may contain other objects.  Some of these might be an obvious container, like a box or a bowl, while some of these might be more subtle like a crack in the wall or a loose floorboard.  Objects contained within other objects are technically contained in a location but are not part of the location's list of objects at first.  Once the user examines an object more closely, any contained objects are discovered and added to the location's list of objects.  Consequently, the description of the container object should appropriately mention the hidden contained object.  For example, suppose our loose floorboard hides a notebook; the description for the loose floorboard could be "Upon examining the loose floorboard more closely and lifting it up, you find a notebook carefully hidden away underneath."  The notebook object is then added to the location so the user could pick it up and interact with it.

In a way, connections between locations can be viewed as a type of fixed object that cannot be picked up.  Representing them in that way has certain advantages; in particular, this will readily allow the user to create new connections to other locations as they play.  This will be discussed in further detail below.

Depending on your game, the user may start the game with specific objects already in their inventory, or they may start with nothing.  That is up to you and your game.  How you specify the user's starting inventory is up to you, but should be done somewhere in your game's data.

Characters

Characters are other entities that exist in the locations of the game world.  For what you have to do with them in your project, they are fairly simple and so it might be best to view them as another type of fixed object that cannot be picked up.  They are different from other objects in a few ways, however:

Characters should likely only ever have empty attribute lists, unlike objects
Characters can be talked to and can you can give things to them; in response they may give something back to you (and so, in a sense. can contain other objects as well)
To support these extended abilities, characters will also need this data:

A list of phrases that are said in response to being talked to by the user (and this list could be empty)
A list of wanted objects or object attributes representing things that can be given to the character (which may also be empty)
For simplicity, the list of phrases to say in return to the user will be said in sequence to the user -- one for each time the user attempts to talk.  (So the first phrase in the list is said on the user's first talk request, the second phrase in response to the second, and so on.)  When the character runs out of things to say, or if they had nothing to say in the first place, the game simply reports something to the effect that the character has nothing (more) to say if the user tries to talk to it.  

If the user attempts to give something to the character, and the object is on the character's list of wanted objects or has an attribute that it wants, then the character may give something back to the user, say something to the user, and/or potentially end the game.  (Please see how to handle giving things in the Commands section below.)  If the object is not on the character's wanted list or does not posses a listed attribute, the user is informed that the character has no need for the object.

Commands

To play the game, the user can select from a variety of commands.  Depending on the command, the user may then select location connections, objects (either in the location or in their own inventory), or characters in the location that the command is to work with.   (Entities that are in other locations or that are currently undiscovered in the user's current location should not be given as options to select.)  The commands available to the user include the following:

Go.  This command moves the user to another location by selecting a named connection in the current location.
Pick Up.  This command adds an object to the user's inventory from their current location.  The object in question must be an object that can be picked up.  (Objects that cannot be picked up are either not given as options to select from with this command, or give a response to the user that they cannot be picked up should the user attempt to do so.)
Drop.  This command adds an object to the current location from the user's inventory.  It is, of course, removed from the user's inventory when dropped.
Inventory.  This command lists the objects that are currently in the user's inventory.  (If the user's inventory is constantly on display on screen as part of your application's interface, this command does not need to be implemented.)
Examine.  Displays the description of the object selected by the user to go with this command.  If the object contains other objects, the description should provide mention of them, as a side effect of this command is that any such contained objects are added to the location to be interacted with the user in subsequent commands.  (The exception to this would be if the user was to examine a character.  The character's description may or may not provide any mention of objects in their possession, and those objects are not added to the location after examination.  They may only be given to the user in response to the user giving something to the character.)
Use.  This highly versatile command is what the user will use to solve puzzles in the game.  The user can use objects in their inventory or objects in their current location.  An object can also be used on its own or with another object from the user's inventory or location.  The results of the use command could be far-reaching and rather complex in some adventure games, but we will be simplifying things here.  In our case, the use command is more of an object substitution command, replacing the object (or objects in the case of one object being used with another) with zero or more other objects.  For instance, using a found key with a locked chest removes the key (from the user's inventory) and the locked chest (from the location) and replaces it with a closed chest (in the location).  Using the closed chest removes the closed chest from the location and replaces it with an open chest.  On examining the open chest, the user can find the items in the chest and pick them up accordingly.  So, even though our use command really serves one function, we can use this one function in a variety of creative ways for nearly endless possibilities.
Talk.  This command can only be used in conjunction with a character and causes the next available phrase that the character possesses to be given in response to the user.  When the character runs out of things to say, the user is informed that nothing is said in response.  (If you want, to make it so that the user cannot distinguish between what is a character and what is an object, you can allow them to talk to objects, and give them the standard "there is no response" message.  Is that statue alive or is it my imagination?  Doing this would make it harder to tell.)
Give.  This command can be used to give an object from the user's inventory to a character, thereby removing it from the user's inventory in the process.  If the character does not want the object, the user is informed that It has no need for the object and the object remains in the user's inventory.  (So, in this fashion, you can again choose to allow the give command to only work with characters or allow the user to try doing so with other objects as well, giving the generic refusal response.).  In response to an accepted object, the character may say something,  give something to user (with it automatically added to the user's inventory), and/or end the game.
Using these commands creatively, you can craft an interesting and elaborate experience with relatively simple building blocks.  Consider some additional example of things coming together:

Suppose you have a location with a locked brass door.  Having previously found a brass key, the user can use the brass key with the brass door.  Both of those elements are removed from the game and the door is replaced with a passage heading north.  The user can then go north through the newly found passageway.  (This is why treating connections between locations as objects that cannot be picked up can be handy.)
Similarly, the user could fine themselves in a location with a lever on the wall and no other way out.  Using the lever causes it to be removed with a hidden door sliding open to reveal a staircase leading down.  The user can then go down to leave the location.
The user enters a location that turns out to be a crypt.  The door they entered through slams shut behind them and with no handle on it, they cannot leave through it again.  There is no way out, but a coffin in the middle.  Examining the coffin, the lid appears stuck, but it seems like it could be pried open with something long enough to give leverage.  The user uses a pole collected earlier with the coffin, and since the pole has the "long" attribute, is pries the coffin open.  The pole and coffin are replaced with a very unhappy-looking vampire.  If the user had found garlic in the kitchen earlier, they could either use it with the vampire to drive it off -- it flees and smashes through a wall and so disappears and is replaced with a new passageway.    Alternatively, if the user used the knife they found earlier with a stick they also picked up, they could create a wooden stake that they could use with the vampire.  This would likewise remove the vampire, leaving this time some treasure and a secret passageway out of the room.  (So the use of something can leave multiple objects behind instead of just one.)
Turns and Turn Counting

As nothing happens in the game until the user selects and issues and command, the game is effectively turn-based, with each command or action taking a single turn.  As a means of keeping score, you will need to maintain a simple count of turns taken / commands executed and this will be displayed to the user in the interface.

Furthermore, as an option in your game data, you can specify a number of turns that the user has to complete the game before it ends automatically with the user losing.  If a turn limit is specified, you have two options:

Start counting turns remaining down to zero from the number specified with your game data.  (You will need to indicate that the turns displayed to the user is the number remaining.)
Indicate that the user has taken X of Y or X / Y turns, where X is the number of turns taken and Y is the number allotted for the game.
Which option you use for display is up to you when designing your interface.  If a turn limit is not specified, you can simply display something like "Score:  X" where X is the number of turns taken.  In such a case, the lower the score obtained, the better.

Interface

You need to provide a graphical interface for your application.  The ultimate design and layout of the interface is up to you, but it must do the following:

Show the name of the user's current location
Show the description the location 
Show the items in the location
Show the connections to other locations from this location
Show the picture of the location
Let the user select commands somehow (from a menu, drop-down list, or buttons)
Let the user see their inventory (this could always be on screen on only provided when the user uses an inventory command (see above)
Show the output from commands
Shows the starting message / story when the game is first launched
Display a turn count 
Allow the user to exit your application
With all of these elements, you will likely need to divide your interface into a number of sections, panels, and widgets.  The choice of elements is up to you, but you want to ensure the visibility of the above content, and the usability of the interface as a whole.

Game Data Storage

The data for your game is to be stored in a separate data file; if done correctly, your application should be able to support any number of different games simply by swapping which data file is used.  To do this, this means that your game data file must contain:

Data for each location in the game 
Data for each object in the game 
Data for each character in the game
Rules for how objects can be used 
Rules for how characters should react to objects given to them 
The data required for locations, objects and characters are given in their respective sections above.  For the most part, this data is simply strings of text.  Location pictures given in the location data are also strings -- strings indicating the file names / paths of where the pictures are stored and available to the application.

To define rules for using objects, you need to provide the following data In the game's data file:

The name of the object or object attribute being used
The name of the object or object attribute the first object is being used with (if any -- this could be empty if the first object is being used on its own)
Text describing what happened when the use action was executed (following one our earlier examples of a key unlocking a door, this could be something like:  "The key turned in the lock and the door slowly creaked open revealing a passageway leading off to the north."
A list of objects being produced from the use command being executed (and this could be empty)
Generally, if an object is being used on its own is in the user's inventory, then any resulting objects should be put into the user's inventory as well.  If an object in the user's inventory is used with another object also in the user's inventory, then any resulting objects should also be put into the user's inventory.  However, if any object involved in the use command is in the user's location and not in their inventory, then the resulting objects should also go into the location.  The objects used should also be removed from the user's inventory or location accordingly.

To define rules for how characters react to be given an object, you need to provide the following data in the game's data file:

The name of the character being given the object
The name of the object or object attribute being given
Text describing what happened when the give action was executed
A list of objects given to the user in response (and this list could be empty)
A boolean flag indicating if giving this object to the character in question should end the game
Suppose that a bedridden character tells the user that they are thirsty.  The user has a cup in their inventory and knows where a faucet is.  The user goes to that location and uses the cup with the faucet to receive a cup of water and a faucet again.  (Notice what we did here -- we want the faucet to be reusable, so when we use the faucet, it is removed, but a new one takes its place in the world again.  Sneaky!  Also note that since the faucet is in the location, both the faucet and cup of water are deposited into the location too.  The user will be need to pick it up before continuing.) The user returns to the bedridden character and gives them a cup of water.  The cup of water has a thirst-quenching attribute that the character is wanting, and so the appropriate rule is consulted.  The text for this rule has this text displayed to the user:  "The bedridden individual thanks you for the drink and says 'In return for your kindness, you might find this to be of use.' and hands you a brass key."  The brass key object is then added to the user's inventory and the cup of water is removed.  In this case, this isn't a game-ending situation and so the game continues.  If the main goal of the game is to find a magical artifact and give it to someone, then that act of giving could end the game.

To facilitate the creation and loading of your game data, you must store your data in either JSON or XML format.  JSON is likely the better way to do things these days, but XML is also quite suitable for this.  To test out your application you must create a game data file with at least ten locations, ten objects, and three characters, along with enough puzzles to make things interesting.

3.1.2  Optional Extensions for the Future

If you are looking for other things to take your project further, here are some additional features that you can look into for the future:

Persistence.  Allow users to save their progress and load it later to resume their game.
Additional commands.  Let the users turn things on or off, wear and remove objects, and more.
More character abilities.  Let them move around, have more complex conversations, and let take actions of their own.
More complex locations.  Locations that can change or be changed depending on what the user does.
etc.
Such things are optional and do not need to be delivered to receive full grades on the project.  They are listed here just in case you want to continue exploring this concept down the road.

3.2  Non-Functional Requirements

Your application will need to adhere to the following requirements, and these requirements will be taken into consideration in the assessment of your project.

The application must be developed in Java, designed to run on a user's desktop as a standalone application.
The application will need to use a Java graphical user interface of some kind, with Swing and JavaFX being the leading options; the choice of framework is up to you, though you will need to standardize across your group.
Your application is allowed to use an external library forJSON or XML parsing; the choice is library is up to you.
The application should not need to use any other libraries.  If you do wish to use another library, you must obtain written consent (in e-mail form) from the instructor prior to its use.
The application should perform well, without an excessive load time (to set up the game for playing) or excessive run time.
All code in the application must be commented using Javadoc.
You may choose as a team the coding conventions and styles you wish to adopt in your code (for naming things, indentation, etc.).  However, you must remain consistent in applying those conventions and styles across all files in the application.  Good rules to follow for this will be discussed in class.
The application should be executable on systems with a standard Java installation, and each team member must be able to compile it and run it from a development environment they have ready access to.  The choice of development environment is up to you.
The application must be well self-contained and not create, modify, or delete files outside of the directory in which the application is installed, and subdirectories of this directory.   The game data file and location pictures as necessary should be stored somewhere appropriate, such as off of the user's home directory.
The application must present a visible response to every user action.  Erroneous actions or actions that could not succeed for some reason must be met with a useful, professional error message.
The application must be designed with sound software engineering principles in mind.
Project code must be checked into the designated repository assigned to your team and members must commit and push code to the repository regularly.  Once groups have been set, we will be posting more information on the project management software to be used for the course on the course website.