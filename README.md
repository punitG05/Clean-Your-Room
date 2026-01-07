# Clean Your Room - Adventure Game

A graphical adventure game in Java where you clean a messy room before time runs out. Features a pixel-art style UI with room exploration, puzzle solving, and character interactions.

## Overview

This project implements a GUI-based adventure game where players:
- Navigate through different locations (Bedroom, Kitchen, Bathroom, Living Room, etc.)
- Pick up and use objects to solve puzzles
- Interact with characters (Mom, Dog)
- Race against a turn-based timer with limited broom lives
- Use phone hints to get help from Mom

## Installation

### Prerequisites

- Java 11 or higher
- Maven 3.6+ (for building)

### Installing Java

**macOS:**
```bash
# Using Homebrew
brew install openjdk@11

# Or download from Oracle/Adoptium
# https://adoptium.net/
```

**Windows/Linux:**
- Download from [Adoptium](https://adoptium.net/) or [Oracle](https://www.oracle.com/java/technologies/downloads/)
- Follow platform-specific installation instructions
- Verify: `java -version`

### Installing Maven

**macOS (using Homebrew):**
```bash
brew install maven
```

**Windows:**
1. Download Maven from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi)
2. Extract the archive to a directory (e.g., `C:\Program Files\Apache\maven`)
3. Add `bin` directory to your PATH environment variable
4. Verify installation: `mvn --version`

**Linux (Ubuntu/Debian):**
```bash
sudo apt-get update
sudo apt-get install maven
```

**Linux (Fedora/RHEL):**
```bash
sudo dnf install maven
```

**Verify installation:**
```bash
mvn --version
```

### Setup

```bash
# Clone or navigate to the project directory
cd group17

# Build the project
mvn clean compile

# Create a runnable JAR (optional)
mvn package
```

## Running the Game

```bash
# Run with Maven (recommended)
mvn exec:java

# Or run the JAR directly
java -jar target/clean-your-room-1.0.0.jar

# Or run with custom data file
mvn exec:java -Dexec.args="data/game_config.json"
```

The game will start with a title screen and tutorial sequence.

## Game Features

### Controls
- **WASD / Arrow Keys**: Move character in room view
- **E**: Examine/Talk to objects or characters
- **P**: Pick up items
- **H**: Drop items (opens drop mode)
- **SPACE**: Enter exits/connections

### UI Features
- Pixel-art style interface with top/bottom banners
- Interactive room view with character movement
- Inventory panel with visual item slots
- Turn counter and broom lives display
- Phone hint system (talk to phone for Mom's tips)
- Title screen and tutorial sequence

### Game Mechanics
- Turn-based timer (50 turns)
- Broom life system (3 brooms, Mom takes one if no progress)
- Multiple locations to explore
- Puzzle-solving with object combinations
- Character interactions and dialogue

## Project Structure

```
group17/
├── pom.xml                    # Maven build configuration
├── README.md                  # This file
├── requirements.md            # Project requirements
├── use_cases.md               # Use case documentation
├── rename_objects.py          # Utility script for object renaming
├── remove_coordinate_descriptions.py  # Utility script
├── data/                      # Game data files (modular JSON format)
│   ├── game_config.json       # Main game configuration
│   ├── ui_config.json         # UI configuration
│   ├── locations/             # Location definitions (one JSON per room)
│   │   ├── bedroom.json
│   │   ├── bathroom.json
│   │   ├── kitchen.json
│   │   └── living_room.json
│   ├── objects.json           # Object definitions
│   ├── characters.json        # Character definitions
│   └── rules.json             # Game rules (useRules, giveRules)
├── docs/                      # Documentation files
│   ├── bedroom/               # Bedroom-specific docs
│   ├── bathroom/              # Bathroom-specific docs
│   ├── kitchen/               # Kitchen-specific docs
│   ├── living_room/           # Living room-specific docs
│   └── *.md                   # Various documentation files
├── src/main/java/
│   ├── Main.java              # Main entry point (launches title screen)
│   └── game/
│       ├── commands/          # Command pattern implementations
│       │   ├── CommandHandler.java
│       │   ├── DropCommand.java
│       │   ├── ExamineCommand.java
│       │   ├── GiveCommand.java
│       │   ├── GoCommand.java
│       │   ├── PickUpCommand.java
│       │   ├── SlideCommand.java
│       │   ├── TalkCommand.java
│       │   ├── UnlockCommand.java
│       │   └── UseCommand.java
│       ├── ending/            # Ending screen
│       │   └── EndingScreen.java
│       ├── model/             # Data models
│       │   ├── Character.java
│       │   ├── Furniture.java
│       │   ├── GameObject.java
│       │   ├── GiveRule.java
│       │   ├── Inventory.java
│       │   ├── Location.java
│       │   ├── LocationConnection.java
│       │   └── UseRule.java
│       ├── system/            # Core game engine
│       │   ├── Game.java
│       │   ├── GameLauncher.java
│       │   ├── GameLoader.java
│       │   ├── GameState.java
│       │   └── TurnCounter.java
│       ├── tutorial/          # Title screen and tutorial system
│       │   ├── PhoneOverlay.java
│       │   ├── StartScreenButton.java
│       │   ├── TitleScreen.java
│       │   ├── TutorialOverlay.java
│       │   └── TutorialSequence.java
│       ├── ui/                # GUI components (Swing-based)
│       │   ├── BottomBannerPanel.java
│       │   ├── CharacterStatusPanel.java
│       │   ├── CollisionDetector.java
│       │   ├── ControlButtonsPanel.java
│       │   ├── CutsceneManager.java
│       │   ├── GameUI.java
│       │   ├── ImageManager.java
│       │   ├── InteractionDetector.java
│       │   ├── InventoryPanel.java
│       │   ├── InventorySlot.java
│       │   ├── MapPanel.java
│       │   ├── MomPopupDialog.java
│       │   ├── PixelArtButton.java
│       │   ├── PixelatedBorder.java
│       │   ├── PlayerController.java
│       │   ├── RoomCoordinateManager.java
│       │   ├── RoomImageManager.java
│       │   ├── RoomRenderer.java
│       │   ├── RoomView.java
│       │   ├── TopBannerPanel.java
│       │   ├── UIAspectRatios.java
│       │   └── UIConfig.java
│       └── utils/             # Utility classes
└── src/main/resources/
    └── images/                # Game assets (PNG images)
        ├── bathroom/           # Bathroom room images
        ├── bedroom/            # Bedroom room images
        ├── kitchen/            # Kitchen room images
        ├── living room/        # Living room images
        ├── main_character/     # Player character sprites
        ├── mom_character/      # Mom character sprites
        ├── dog/                # Dog character sprites
        ├── messy_objects/      # Messy object sprites
        ├── game_frame_and_inventory/  # UI frame and inventory images
        └── *.png              # Various object/item images
```

## Dependencies

- **Gson** (2.10.1) - Google's JSON parsing library

## Recent Changes

- Added graphical user interface with pixel-art style
- Implemented room view with character movement (WASD controls)
- Added title screen and tutorial system
- Implemented phone hint system for gameplay assistance
- Added broom life system (Mom takes brooms if no progress)
- Modular game data structure (separate JSON files per location)
- Enhanced UI with inventory panel, banners, and status displays

This is Clean your Room

# Image Sources (Reference Only)
**All visual assets were created in Figma. No external artwork was used in the final game. However, some images were viewed for general inspiration, while others were referenced closely during design development.**

**Bathroom Furniture:**
Pixel Art Bathroom Set. GameDev Market. https://www.gamedevmarket.net/asset/pixel-art-bathroom-set-7-pieces-for-game-developmen

**Bedroom furniture:**
Pixel Art Bedroom Interior. GameDev Market.
https://www.gamedevmarket.net/asset/pixel-art-bedroom-interior-game-assets

**Bone:**
Jacob Bergholtz. ArtStation.
https://jacobbergholtz.artstation.com/projects/rRoRWe

**Broom:**
Pixel broom illustration. Freepik.
https://www.freepik.com/premium-vector/broom-pixel-art-style_21969548.htm

**Character style:**
Chibi Pixel Character. Dribbble.
https://dribbble.com/shots/22303720-Chibi-pixel-art-character

**Clothes:**
Pixel shirts search results. Shutterstock.
https://www.shutterstock.com/search/pixel-shirt?image_type=illustration

Pixel jeans illustration. Shutterstock.
https://www.shutterstock.com/image-vector/pixel-art-symbol-jeans-blue-denim-2223900541

Laundry basket pixel art. Dreamstime.
https://www.dreamstime.com/full-laundry-basket-colorful-clothes-house-chores-themed-drawing-pixel-art-retro-vintage-video-game-bit-vector-image312199051

**Dog:**
Dog walk cycle. atoms2603 (itch.io).
https://atoms2603.itch.io/dog-walk-cycle-sprite-sheet

**Key:**
“Golden key pixel art style.” Shutterstock.
https://www.shutterstock.com/image-illustration/golden-key-pixel-art-style-2509979205

**Kitchen furniture:**
Cozy Pixel Kitchen. GameDev Market.
https://www.gamedevmarket.net/asset/cozy-pixel-kitchen-game-assets-for-2d-cooking-scenes

**Label designs:**
Figma Community UI Labels.
https://www.figma.com/community/file/1011931045593978833

**Living room furniture:**
Cozy Living Room Pack. GameDev Market.
https://www.gamedevmarket.net/asset/pixel-cozy-living-room-pack

**Plates and lock:**
Cute Pixel Room Builder. lovebirdsnest (itch.io).
https://lovebirdsnest.itch.io/cute-pixel-room-builder

**Stain:**
Pixel dirt puddle. Alamy.
https://www.alamy.com/dirt-pixel-art-8-bit-dirty-puddle-vector-illustration-image220547191.html

**Stairs:**
Pokémon Red/Blue Hamster Maze. ScreenRant.
https://screenrant.com/pokemon-red-blue-hamster-maze/

**Toys:**
Pixel brick toy. Shutterstock.
https://www.shutterstock.com/image-vector/vector-pixel-art-brick-toy-isolated-1098873713

Toy box pixel art. Freepik.
https://www.freepik.com/premium-vector/toy-box-with-pixel-art-styl_19580698.htm

Pixel toy car. AC-illust.
https://en.ac-illust.com/clip-art/24439175/car-toy--pixel-art-

**Trash:**
Paper ball pixel art. SeekPNG.
https://www.seekpng.com/ipng/u2e6w7u2o0u2q8w7_paper-ball-pixel-art-100-square/

## Authors

Group 17
