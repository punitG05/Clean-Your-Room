USE CASE: CLEAN THE ROOM (HIGH LEVEL)



Field
Description




Name
Clean the Room


Primary actor
Player


Secondary actors
Mom (provides instructions/checks progress), Dog (may interfere), Sibling (may receive misplaced items)


Goal in context
The player’s main objective is to restore the room to an orderly state before the turn limit expires/when mom does her inspection.


Preconditions
- Player has entered the messy room (starting location). - Objects are scattered in locations. - Dog may be destroying the room until satisfied.


Trigger
The game begins and the player is tasked to clean the room.


Scenario
1. Player surveys the messy room (description + objects shown). 2. Player picks up clutter into inventory. 3. Player examines items for hints about where they belong. 4. Player places/gives objects in correct locations or to correct recipients (sibling, dog). 5. Player may use cleaning tools or call mom for hints. 6. As turns pass, mom occasionally checks progress, encouraging or warning the player. 7. Player continues cleaning until the room meets the completion condition (all objects organized, distractions resolved).


Alternatives
- Player ignores hints and cleans inefficiently, risking turn loss. - Dog is not pacified and keeps messing up the room until the bone is given.


Exceptions
- Player runs out of turns → blackout ending. - Player tries to clean with missing or wrong tools → action doesn't work. - Player drops objects incorrectly (wrong location) → system rejects or leaves messy.



Clean room is a high level use case that depicts how the other use cases interact with each other, the other diagrams are more specific.




USE CASE: PICK UP AN OBJECT (PICK UP COMMAND)



Field
Description



Name

Pick Up an Object



Primary actor

Player



Secondary actors

None



Goal in context

The player collects a movable object from the room and adds it to their inventory for later use (e.g., putting it away, giving it to someone).



Preconditions


- The player is in a location with at least one pickable object. - The object has been discovered (not hidden inside another object).




Trigger


Player selects the Pick Up command on an available object.




Scenario


1. Player surveys the room and sees an object (e.g., toy, book). 2. Player selects Pick Up → [Object]. 3. System checks if the object is pickable. 4. a) If valid, the object is removed from the room’s object list. b) Else returns that the object cannot be picked up, skip step 5 and 6.

The object is added to the player’s inventory.
System updates the display to reflect the new inventory and modified room state.





Alternatives


- If the object is fixed (e.g., phone, furniture), system responds with: “You can’t pick that up.” - If the object is hidden inside another container, the player must Examine first before pickup is possible.




Exceptions


- Inventory is full (if capacity is enforced). - Player tries to pick up an object already in their inventory.





USE CASE: DISCOVER HIDDEN OBJECT (EXAMINE COMMAND)



Field
Description



Name

Discover Hidden Object



Primary actor

Player



Secondary actors

None



Goal in context

The player inspects part of the room (a container object) and uncovers a hidden item, which becomes available for further interaction.



Preconditions


- A container object exists in the current location. - The hidden item has not already been revealed.




Trigger


Player selects the Inspect command on a container object.




Scenario


1. Player selects Inspect → [Container Object]. 2. System shows a descriptive message (e.g., “Lifting the floorboard, you spot a notebook”). 3. a) The hidden object is revealed and added to the location’s list of visible objects. b) System outputs that there is nothing to be found( e.g. Lifting the floorboard, nothing found)

Player may now interact with the revealed object (pick up, use, give).





Alternatives


- If the container requires a tool, the object remains hidden until the correct item is used.




Exceptions


- If the container has no hidden object, system only shows its description. - If the hidden object was already revealed, system shows “You already found everything here.”





USE CASE: DROP OBJECT (DROP COMMAND)



Field
Description



Name

Drop Object



Primary actor

Player



Secondary actors

None



Goal in context

The player removes an item from their inventory and places it into the current room, often to organize the space or return an object to its rightful place.



Preconditions


- Player has at least one item in their inventory. - The current location allows objects to be dropped.




Trigger


Player selects the Drop command and chooses an item from inventory.




Scenario


1. Player opens their inventory. 2. Player selects an object to drop. 3. System removes the object from inventory. 4. System adds the object to the room’s list of objects. 5. System updates the interface to show the new room state.




Alternatives


- If the object is dropped in the correct location (e.g., toy in toy box), system may mark it as “put away” and remove it from clutter. - If the object is dropped in the wrong place, it returns to the player's inventory.
- If the object is dropped in open space, it returns to the location.




Exceptions


- Inventory is empty → system blocks the command and shows “You have nothing to drop.” - Item is flagged as non-droppable (e.g., tools) → system shows “You can’t drop that.”





USE CASE: GO TO A LOCATION (GO COMMAND)




Field


Description




Primary actor

Player



Secondary actors

Mom (indirectly, since she instructed the player)



Goal in context

The player moves between locations in the room (e.g., bathroom, closet) to clean or retrieve objects.



Preconditions

The player is in a current location with at least one valid connection to another location.



Trigger


Player selects the Go command and chooses a location label.




Scenario


1. Player views current location options (bathroom, closet, etc.). 2. Player selects Go → Bathroom. 3. System updates the current location to the bathroom. 4. New description, objects, and characters for the bathroom are displayed.




Alternatives


- If the chosen connection is locked or blocked, system displays a refusal message.




Exceptions


- No available connections (player is stuck).





USE CASE: USE OBJECT (USE COMMAND)




Field
Description




Name
Use Object


Primary actor
Player


Secondary actors
None (though an object or character may be affected)


Goal in context
The player applies one object (from inventory or the room) either on its own or with another object to cause an effect, solve a puzzle, or make cleaning progress.


Preconditions
- The chosen object is available in inventory or in the current room. - At least one defined rule exists for how this object can be used (alone or with another object).


Trigger
Player selects the Use command and chooses the object (and optionally a second object).


Scenario
1. Player selects Use → [Object] (and optionally another target object). 2. System checks game data for a valid “use” rule. 3. If a match exists:   a. System displays descriptive feedback (e.g., “The brush scrubs the stain away”).   b. One or both objects may be removed (consumed).   c. New object(s) may appear (e.g., “clean desk” replaces “dirty desk”).   d. New state updates are reflected in inventory or room. 4. If no match exists, system outputs: “Nothing happens.” 5. Turn counter increases and play continues.


Alternatives
- Using a cleaning tool on a mess object clears it.


Exceptions
- Object is marked as non-usable (system rejects action).





USE CASE: PICK UP THE PHONE (TALK COMMAND)




Field
Description




Name
Pick Up the Phone (Request Hint)


Primary actor
Player


Secondary actors
Mom (provides the hint)


Goal in context
The player uses the phone to request a hint about how to proceed with cleaning the room.


Preconditions
- The phone is in the room (as a fixed object). - Player has discovered the phone (visible in location).


Trigger
Player selects the Talk command on the phone.


Scenario
1. Player notices the phone in the room. 2. Player selects Talk → Phone. 3. System initiates a “text” sequence to mom. 4. Mom provides a hint, such as guidance on which object to prioritize or where an item belongs. 5. System displays the hint text to the player. 6. Play resumes with updated knowledge.


Alternatives
- If the player has a special device/object (e.g., “charger”), they must combine it with the phone first before it works. - If hints are limited, the phone may stop working after a certain amount uses.


Exceptions
- Player tries to pick up the phone (not allowed) → system responds “You can’t pick up the phone.” - Phone is not usable until a certain condition is met (e.g., power restored).






USE CASE: GIVE PET A BONE/FISH (GIVE COMMAND)



Field
Description



Name

Give Pet a Bone/Fish



Primary actor

Player



Secondary actors

Dog/Cat



Goal in context

Stop the dog/cat from destroying the room by giving it a bone/treat and reducing obstacles to cleaning.



Preconditions


- Dog/Cat is in the room. - Player has found the bone (hidden somwehre) and it is in their inventory.




Trigger


Player selects the Give command and chooses Bone → Dog or Fish → Cat




Scenario


1. Player notices the dog making a mess in the room. 2. a) Player has previously discovered and picked up the bone.
2. b) Player has not discovered the bone/fish, the bone will be hidden within another object (ie. desk drawer, laundry basket) 
3. Player selects Give from the commands. 
4. Player chooses Bone from inventory. 
5. Player chooses Dog as the recipient. 
6. System checks if the bone/treat matches the dog/cat’s wanted objects (giving the dog a fish or the cat a bone will not work)
7. Dog accepts the bone. 
8. Dog stops destroying the room, and the system updates the game state, however, what was messed up by the dog will remain.
9. Player has a certain amount of turns to find the object and give to the dog, with each turn the room becomes more and more messy.




Alternatives


- Player tries to give a different item (e.g., toy, book) → Dog rejects it, system outputs “The dog isn’t interested in that,” and the item remains in inventory.




Exceptions


- Player does not have the bone in inventory → Give command has a message like “You don’t have that item.” - Pet has already been pacified → action is redundant; system outputs “The pet is happily chewing on their treat.”





USE CASE: MOM'S INSPECTION




Field
Description




Name
Mom’s Inspection


Primary actor
Mom


Secondary actors
Player


Goal in context
Mom inspects the player’s cleaning progress at regular intervals, giving warnings, encouragement, or penalizing the player by taking away brooms (life points)


Preconditions
- The game is in progress. - A fixed number of turns have passed since the last inspection.


Trigger
The turn counter reaches the inspection interval (e.g., every 10 turns).


Scenario
1. System tracks turns as the player takes actions. 2. When the inspection interval is reached, mom enters the room. 3. System evaluates the current room state:   a. If the room is still very messy, mom gives a warning.   b. If some progress is visible, mom gives encouragement.   c. If little to no progress has been made despite time passing, mom may take away a broom.4. Feedback is displayed to the player. 5. Mom leaves and play resumes.


Alternatives
- Mom could also leave behind a new hint when encouraging - A warning could shorten the amount of turns to the next inspection


Exceptions
- If the player has no brooms left, the user blacks out and the game ends.





USE CASE: GIVE OBJECT TO SIBLING (GIVE COMMAND)



Field
Description



Name

Give Object to Sibling



Primary actor

Player



Secondary actors

Sibling



Goal in context

The player gives an item to their sibling, either because it belongs to them or in hopes of receiving a hint or reward.



Preconditions


- Sibling is in the room. - Player has at least one item in their inventory.




Trigger


Player selects the Give command and chooses both an object and the sibling as the target.




Scenario


1. Sibling spawns in the room at random
2. Player notices sibling in the room.
3. Player selects Give Object. 
4. System prompts the player to choose an item from inventory. 
5. Player selects an item (e.g., toy, book). 
8. System checks if the item matches sibling’s wanted objects list. 
7. If yes: 
  a. Sibling accepts the item. 
  b. Sibling responds with dialogue (may include a hint). 
  c. Sibling may also give a reward or remove clutter from the room. 
8. If no: 
  a. Sibling rejects the item with dialogue like “That’s not mine” or “I don’t need this.” 
  b. Item stays in player’s inventory.




Alternatives


- If the object is especially meaningful, sibling might give an extra hint (e.g., “Oh, this was under mom’s bed last time. Maybe check there”).




Exceptions


- Player has no items → Give command fails with message: “You don’t have anything to give.” - Sibling has already accepted this object previously → system responds with: “You already gave me that.” - If sibling is not in the room → system blocks the action.





USE CASE: TALK TO SIBLING (TALK COMMAND)



Field
Description



Name

Talk to Sibling



Primary actor

Player



Secondary actors

Sibling



Goal in context

The player talks to their sibling to seek hints, encouragement, or just dialogue that adds depth to the game world.



Preconditions


- Sibling is in the current room.




Trigger


Player selects the Talk command on sibling.




Scenario


1. Sibling spawns in the room at random
2. Player notices sibling in the room. 
3. Player selects Talk → Sibling. 
4. System retrieves sibling’s next dialogue line from their list. 
5. System displays dialogue to player (e.g., “Mom told me the closet is where toys go”). 
6. If dialogue list is exhausted, system outputs: “Your sibling has nothing more to say.” 
7. Player may repeat Talk until all dialogue lines are cycled through.




Alternatives


- Some dialogue lines may only appear if sibling was given a specific item first. - Dialogue may mix hints and filler lines (e.g., “Don't bother me”).




Exceptions


- If sibling is absent from location, system blocks command. - If player tries to talk after list is exhausted, system repeats: “Your sibling stays quiet.” - If sibling is in a negative mood (e.g., after being given the wrong item repeatedly), they may refuse to talk.






USE CASE: PLAYER LOSES




Field
Description




Name
Blackout


Primary actor
Player


Goal in context
Condition where the player does not finish cleaning before the turn limit/mom’s inspection, ending the game negatively.


Preconditions
- The game is active. - Player has not completed all required cleaning tasks.


Trigger
System detects that stop condition (turn limit reached) has been met.


Scenario
1. Player continues taking turns. 2. Turn counter reaches zero or mom’s inspection forces a loss. 3. System checks progress against stop condition. 4. Once stop condition is satisfied, system displays a message: “You black out and wake up the next day.” 5. The game ends in blackout.


Alternatives
None — this condition always ends the game.


Exceptions
None





USE CASE: PLAYER WINS




Field
Description




Name
Victory


Primary actor
Player


Goal in context
Success condition where the player has cleaned the room before the turn limit expires, ending the game positively.


Preconditions
- The game is active. - All required cleaning tasks are completed (e.g., objects organized, obstacles resolved).


Trigger
System detects that success condition (room fully cleaned) has been met.


Scenario
1. Player performs cleaning actions (pick up, drop, give, use, inspect). 2. Player puts items in correct locations or gives them to correct characters. 3. Player removes messes or distractions using tools. 4. System checks progress against success condition. 5. Once condition is satisfied, system displays a message: “The room is spotless. You’ve succeeded!” 6. The game ends in victory.


Alternatives
- If player cleans beyond the minimum success condition, system may display an additional bonus or praise message.


Exceptions
None — once success condition is achieved, victory always triggers.





Use Case: Clean the Room



Field
Description




Name
Clean the Room


Primary actor
Player


Secondary actors
Mom (provides instructions/checks progress), Dog (may interfere), Sibling (may receive misplaced items)


Goal in context
The player’s main objective is to restore the room to an orderly state before the turn limit expires/when mom does her inspection.


Preconditions
- Player has entered the messy room (starting location). - Objects are scattered in locations. - Dog may be destroying the room until satisfied.


Trigger
The game begins and the player is tasked to clean the room.


Scenario
1. Player surveys the messy room (description + objects shown). 2. Player picks up clutter into inventory. 3. Player examines items for hints about where they belong. 4. Player places/gives objects in correct locations or to correct recipients (sibling, dog). 5. Player may use cleaning tools or call mom for hints. 6. As turns pass, mom occasionally checks progress, encouraging or warning the player. 7. Player continues cleaning until the room meets the completion condition (all objects organized, distractions resolved).


Alternatives
- Player ignores hints and cleans inefficiently, risking turn loss. - Dog is not pacified and keeps messing up the room until the bone is given.


Exceptions
- Player runs out of turns → blackout ending. - Player tries to clean with missing or wrong tools → action doesn't work. - Player drops objects incorrectly (wrong location) → system rejects or leaves messy.



Use Case: Pick Up an Object (pick up command)


Field
Description



Name

Pick Up an Object



Primary actor

Player



Secondary actors

None



Goal in context

The player collects a movable object from the room and adds it to their inventory for later use (e.g., putting it away, giving it to someone).



Preconditions


- The player is in a location with at least one pickable object. - The object has been discovered (not hidden inside another object).




Trigger


Player selects the Pick Up command on an available object.




Scenario


1. Player surveys the room and sees an object (e.g., toy, book). 2. Player selects Pick Up → [Object]. 3. System checks if the object is pickable. 4. a) If valid, the object is removed from the room’s object list.

b) Else returns that the object cannot be picked up, skip step 5 and 6. \



The object is added to the player’s inventory. \
System updates the display to reflect the new inventory and modified room state.





Alternatives


- If the object is fixed (e.g., phone, furniture), system responds with: “You can’t pick that up.” - If the object is hidden inside another container, the player must Examine first before pickup is possible.




Exceptions


- Inventory is full (if capacity is enforced). - Player tries to pick up an object already in their inventory.



Use Case: Discover Hidden Object (examine command)


Field
Description



Name

Discover Hidden Object



Primary actor

Player



Secondary actors

None



Goal in context

The player inspects part of the room (a container object) and uncovers a hidden item, which becomes available for further interaction.



Preconditions


- A container object exists in the current location. - The hidden item has not already been revealed.




Trigger


Player selects the Inspect command on a container object.




Scenario


1. Player selects Inspect → [Container Object]. 2. System shows a descriptive message (e.g., “Lifting the floorboard, you spot a notebook”). 3. a) The hidden object is revealed and added to the location’s list of visible objects.

b) System outputs that there is nothing to be found( e.g. Lifting the floorboard, nothing found)\



Player may now interact with the revealed object (pick up, use, give).





Alternatives


- If the container requires a tool, the object remains hidden until the correct item is used.




Exceptions


- If the container has no hidden object, system only shows its description. - If the hidden object was already revealed, system shows “You already found everything here.”



Use Case: Drop Object (drop command)


Field
Description



Name

Drop Object



Primary actor

Player



Secondary actors

None



Goal in context

The player removes an item from their inventory and places it into the current room, often to organize the space or return an object to its rightful place.



Preconditions


- Player has at least one item in their inventory. - The current location allows objects to be dropped.




Trigger


Player selects the Drop command and chooses an item from inventory.




Scenario


1. Player opens their inventory. 2. Player selects an object to drop. 3. System removes the object from inventory. 4. System adds the object to the room’s list of objects. 5. System updates the interface to show the new room state.




Alternatives


- If the object is dropped in the correct location (e.g., toy in toy box), system may mark it as “put away” and remove it from clutter. - If the object is dropped in the wrong place, it returns to the player's inventory.
- If the object is dropped in open space, it returns to the location.




Exceptions


- Inventory is empty → system blocks the command and shows “You have nothing to drop.” - Item is flagged as non-droppable (e.g., tools) → system shows “You can’t drop that.”



Use Case : Go to a Location (go command)



Field


Description




Primary actor

Player



Secondary actors

Mom (indirectly, since she instructed the player)



Goal in context

The player moves between locations in the room (e.g., bathroom, closet) to clean or retrieve objects.



Preconditions

The player is in a current location with at least one valid connection to another location.



Trigger


Player selects the Go command and chooses a location label.




Scenario


1. Player views current location options (bathroom, closet, etc.). 2. Player selects Go → Bathroom. 3. System updates the current location to the bathroom. 4. New description, objects, and characters for the bathroom are displayed.




Alternatives


- If the chosen connection is locked or blocked, system displays a refusal message.




Exceptions


- No available connections (player is stuck).



Use Case: Use Object (use command)



Field
Description




Name
Use Object


Primary actor
Player


Secondary actors
None (though an object or character may be affected)


Goal in context
The player applies one object (from inventory or the room) either on its own or with another object to cause an effect, solve a puzzle, or make cleaning progress.


Preconditions
- The chosen object is available in inventory or in the current room. - At least one defined rule exists for how this object can be used (alone or with another object).


Trigger
Player selects the Use command and chooses the object (and optionally a second object).


Scenario
1. Player selects Use → [Object] (and optionally another target object). 2. System checks game data for a valid “use” rule. 3. If a match exists:   a. System displays descriptive feedback (e.g., “The brush scrubs the stain away”).   b. One or both objects may be removed (consumed).   c. New object(s) may appear (e.g., “clean desk” replaces “dirty desk”).   d. New state updates are reflected in inventory or room. 4. If no match exists, system outputs: “Nothing happens.” 5. Turn counter increases and play continues.


Alternatives
- Using a cleaning tool on a mess object clears it.


Exceptions
- Object is marked as non-usable (system rejects action).



Use Case: Pick Up the Phone (talk command)



Field
Description




Name
Pick Up the Phone (Request Hint)


Primary actor
Player


Secondary actors
Mom (provides the hint)


Goal in context
The player uses the phone to request a hint about how to proceed with cleaning the room.


Preconditions
- The phone is in the room (as a fixed object). - Player has discovered the phone (visible in location).


Trigger
Player selects the Talk command on the phone.


Scenario
1. Player notices the phone in the room. 2. Player selects Talk → Phone. 3. System initiates a “text” sequence to mom. 4. Mom provides a hint, such as guidance on which object to prioritize or where an item belongs. 5. System displays the hint text to the player. 6. Play resumes with updated knowledge.


Alternatives
- If the player has a special device/object (e.g., “charger”), they must combine it with the phone first before it works. - If hints are limited, the phone may stop working after a certain amount uses.


Exceptions
- Player tries to pick up the phone (not allowed) → system responds “You can’t pick up the phone.” - Phone is not usable until a certain condition is met (e.g., power restored).



Use Case: Give Pet a Bone/Fish (give command)


Field
Description



Name

Give Pet a Bone/Fish



Primary actor

Player



Secondary actors

Dog/Cat



Goal in context

Stop the dog/cat from destroying the room by giving it a bone/treat and reducing obstacles to cleaning.



Preconditions


- Dog/Cat is in the room. - Player has found the bone (hidden somwehre) and it is in their inventory.




Trigger


Player selects the Give command and chooses Bone → Dog or Fish → Cat




Scenario


1. Player notices the dog making a mess in the room. 2. a) Player has previously discovered and picked up the bone.
2. b) Player has not discovered the bone/fish, the bone will be hidden within another object (ie. desk drawer, laundry basket) 
3. Player selects Give from the commands. 
4. Player chooses Bone from inventory. 
5. Player chooses Dog as the recipient. 
6. System checks if the bone/treat matches the dog/cat’s wanted objects (giving the dog a fish or the cat a bone will not work)
7. Dog accepts the bone. 
8. Dog stops destroying the room, and the system updates the game state, however, what was messed up by the dog will remain.
9. Player has a certain amount of turns to find the object and give to the dog, with each turn the room becomes more and more messy.




Alternatives


- Player tries to give a different item (e.g., toy, book) → Dog rejects it, system outputs “The dog isn’t interested in that,” and the item remains in inventory.




Exceptions


- Player does not have the bone in inventory → Give command has a message like “You don’t have that item.” - Pet has already been pacified → action is redundant; system outputs “The pet is happily chewing on their treat.”



Use Case: Mom’s Inspection



Field
Description




Name
Mom’s Inspection


Primary actor
Mom


Secondary actors
Player


Goal in context
Mom inspects the player’s cleaning progress at regular intervals, giving warnings, encouragement, or penalizing the player by taking away brooms (life points)


Preconditions
- The game is in progress. - A fixed number of turns have passed since the last inspection.


Trigger
The turn counter reaches the inspection interval (e.g., every 10 turns).


Scenario
1. System tracks turns as the player takes actions. 2. When the inspection interval is reached, mom enters the room. 3. System evaluates the current room state:   a. If the room is still very messy, mom gives a warning.   b. If some progress is visible, mom gives encouragement.   c. If little to no progress has been made despite time passing, mom may take away a broom.4. Feedback is displayed to the player. 5. Mom leaves and play resumes.


Alternatives
- Mom could also leave behind a new hint when encouraging - A warning could shorten the amount of turns to the next inspection


Exceptions
- If the player has no brooms left, the user blacks out and the game ends.



Use Case: Give Object to Sibling (give command)


Field
Description



Name

Give Object to Sibling



Primary actor

Player



Secondary actors

Sibling



Goal in context

The player gives an item to their sibling, either because it belongs to them or in hopes of receiving a hint or reward.



Preconditions


- Sibling is in the room. - Player has at least one item in their inventory.




Trigger


Player selects the Give command and chooses both an object and the sibling as the target.




Scenario


1. Sibling spawns in the room at random
2. Player notices sibling in the room.
3. Player selects Give Object. 
4. System prompts the player to choose an item from inventory. 
5. Player selects an item (e.g., toy, book). 
8. System checks if the item matches sibling’s wanted objects list. 
7. If yes: 
  a. Sibling accepts the item. 
  b. Sibling responds with dialogue (may include a hint). 
  c. Sibling may also give a reward or remove clutter from the room. 
8. If no: 
  a. Sibling rejects the item with dialogue like “That’s not mine” or “I don’t need this.” 
  b. Item stays in player’s inventory.




Alternatives


- If the object is especially meaningful, sibling might give an extra hint (e.g., “Oh, this was under mom’s bed last time. Maybe check there”).




Exceptions


- Player has no items → Give command fails with message: “You don’t have anything to give.” - Sibling has already accepted this object previously → system responds with: “You already gave me that.” - If sibling is not in the room → system blocks the action.




Use Case: Talk to Sibling (talk command)


Field
Description



Name

Talk to Sibling



Primary actor

Player



Secondary actors

Sibling



Goal in context

The player talks to their sibling to seek hints, encouragement, or just dialogue that adds depth to the game world.



Preconditions


- Sibling is in the current room.




Trigger


Player selects the Talk command on sibling.




Scenario


1. Sibling spawns in the room at random
2. Player notices sibling in the room. 
3. Player selects Talk → Sibling. 
4. System retrieves sibling’s next dialogue line from their list. 
5. System displays dialogue to player (e.g., “Mom told me the closet is where toys go”). 
6. If dialogue list is exhausted, system outputs: “Your sibling has nothing more to say.” 
7. Player may repeat Talk until all dialogue lines are cycled through.




Alternatives


- Some dialogue lines may only appear if sibling was given a specific item first. - Dialogue may mix hints and filler lines (e.g., “Don't bother me”).




Exceptions


- If sibling is absent from location, system blocks command. - If player tries to talk after list is exhausted, system repeats: “Your sibling stays quiet.” - If sibling is in a negative mood (e.g., after being given the wrong item repeatedly), they may refuse to talk.



Use Case: Player Loses



Field
Description




Name
Blackout


Primary actor
Player


Goal in context
Condition where the player does not finish cleaning before the turn limit/mom’s inspection, ending the game negatively.


Preconditions
- The game is active. - Player has not completed all required cleaning tasks.


Trigger
System detects that stop condition (turn limit reached) has been met.


Scenario
1. Player continues taking turns. 2. Turn counter reaches zero or mom’s inspection forces a loss. 3. System checks progress against stop condition. 4. Once stop condition is satisfied, system displays a message: “You black out and wake up the next day.” 5. The game ends in blackout.


Alternatives
None — this condition always ends the game.


Exceptions
None



Use Case: Player Wins



Field
Description




Name
Victory


Primary actor
Player


Goal in context
Success condition where the player has cleaned the room before the turn limit expires, ending the game positively.


Preconditions
- The game is active. - All required cleaning tasks are completed (e.g., objects organized, obstacles resolved).


Trigger
System detects that success condition (room fully cleaned) has been met.


Scenario
1. Player performs cleaning actions (pick up, drop, give, use, inspect). 2. Player puts items in correct locations or gives them to correct characters. 3. Player removes messes or distractions using tools. 4. System checks progress against success condition. 5. Once condition is satisfied, system displays a message: “The room is spotless. You’ve succeeded!” 6. The game ends in victory.


Alternatives
- If player cleans beyond the minimum success condition, system may display an additional bonus or praise message.


Exceptions
None — once success condition is achieved, victory always triggers.





 

