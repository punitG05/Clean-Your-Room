{
  "name": "living_room",
  "description": "A cozy living room with comfortable seating, a coffee table, and bookshelves lining the walls. Natural light streams through the windows, creating a warm and inviting atmosphere.",
  "imagePath": "images/living room/living_room_background.png",
  "isStartingLocation": false,
  "isEndingLocation": false,
  "objects": [
    {
      "name": "big sofa",
      "description": "A large, comfortable sofa perfect for relaxing or reading.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "seating"
      ],
      "containedObjects": []
    },
    {
      "name": "sofa right",
      "description": "A smaller sofa positioned to the right. It complements the main seating area.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "seating"
      ],
      "containedObjects": []
    },
    {
      "name": "sofa left",
      "description": "A smaller sofa positioned to the left. It complements the main seating area.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "seating"
      ],
      "containedObjects": []
    },
    {
      "name": "coffee table",
      "description": "A coffee table in the center of the seating area. Perfect for placing items or displaying decorations.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "table"
      ],
      "containedObjects": []
    },
    {
      "name": "bookshelf",
      "description": "Tall bookshelves filled with books of various sizes and colors.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "container",
        "storage"
      ],
      "containedObjects": []
    },
    {
      "name": "desk",
      "description": "A wooden desk in the corner. It's a quiet spot for work or study.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "desk"
      ],
      "containedObjects": []
    },
    {
      "name": "desk chair",
      "description": "A chair positioned at the desk.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "chair"
      ],
      "containedObjects": []
    },
    {
      "name": "plant",
      "description": "A potted plant that adds a touch of greenery to the room.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "decoration"
      ],
      "containedObjects": []
    },
    {
      "name": "trash can",
      "description": "A small trash can for disposing of items.",
      "canPickup": false,
      "attributes": [
        "furniture",
        "container",
        "storage"
      ],
      "containedObjects": []
    }
  ],
  "connections": [
    {
      "label": "Bedroom",
      "targetLocation": "bedroom"
    },
    {
      "label": "Kitchen",
      "targetLocation": "kitchen"
    }
  ],
  "characters": [],
  "coordinates": {
    "roomDimensions": {
      "width": 1299,
      "imagePath": "images/living room/living_room_background.png",
      "description": "Reference width in pixels; height is calculated from background image aspect ratio"
    },
    "walkableArea": {
      "minX": 0,
      "maxX": "width",
      "minY": 95,
      "maxY": "height-15",
      "description": "Player can walk to left/right/bottom borders, but not at the top wall area. maxX references room width, maxY references room height."
    },
    "furniture": {
      "shelf3": {
        "name": "bookshelf",
        "x": 300,
        "y": 138,
        "displayWidth": 122,
        "imagePath": "images/living room/bookshelf_3.png",
        "description": "Tall bookshelf against the wall"
      },
      "shelf4": {
        "name": "bookshelf",
        "x": 436,
        "y": 138,
        "displayWidth": 122,
        "imagePath": "images/living room/bookshelf_4.png",
        "description": "Tall bookshelf against the wall"
      },
      "shelf5": {
        "name": "bookshelf",
        "x": 572,
        "y": 138,
        "displayWidth": 122,
        "imagePath": "images/living room/bookshelf_5.png",
        "description": "Tall bookshelf against the wall"
      },
      "plant": {
        "name": "plant",
        "x": 718,
        "y": 177,
        "displayWidth": 89,
        "imagePath": "images/living room/plant.png",
        "z": 1,
        "description": "Potted plant"
      },
      "big_sofa": {
        "name": "big sofa",
        "x": 373,
        "y": 352,
        "displayWidth": 168,
        "imagePath": "images/living room/big_sofa.png",
        "z": 1,
        "description": "Large sofa in the center of the room"
      },
      "coffee_table": {
        "name": "coffee table",
        "x": 379,
        "y": 509,
        "displayWidth": 150,
        "imagePath": "images/living room/coffee_table.png",
        "z": 2,
        "description": "Coffee table in front of the sofas"
      },
      "sofa_right": {
        "name": "sofa right",
        "x": 220,
        "y": 524,
        "displayWidth": 84,
        "imagePath": "images/living room/sofa_right.png",
        "z": 1,
        "description": "Smaller sofa to the right"
      },
      "sofa_left": {
        "name": "sofa left",
        "x": 595,
        "y": 519,
        "displayWidth": 84,
        "imagePath": "images/living room/sofa_left.png",
        "z": 1,
        "description": "Smaller sofa to the left"
      },
      "desk": {
        "name": "desk",
        "x": 1096,
        "y": 209,
        "displayWidth": 117,
        "imagePath": "images/living room/desk.png",
        "description": "Desk in the corner"
      },
      "desk_chair": {
        "name": "desk chair",
        "x": 1019,
        "y": 233,
        "displayWidth": 65,
        "imagePath": "images/living room/desk_chair.png",
        "description": "Chair at the desk"
      }
    },
    "scatteredItems": {
      "description": "Items that appear when room is messy"
    },
    "exitZones": {
      "Bedroom": {
        "x": 200,
        "y": 280,
        "width": 100,
        "height": 70,
        "description": "Exit to Bedroom at bottom left (stairs area)"
      },
      "Kitchen": {
        "x": 450,
        "y": 280,
        "width": 100,
        "height": 70,
        "description": "Exit to Kitchen at bottom right"
      }
    },
    "notes": {
      "coordinateSystem": "Top-left is (0,0), x increases right, y increases down",
      "sizes": "displayWidth specifies the actual rendering width for sprites in pixels; height is automatically calculated from the image's aspect ratio to maintain proportions.",
      "zCoordinate": "Higher z values render on top (e.g., items on tables have z: 1 or higher)",
      "relativePositions": "Some items are positioned relative to others (e.g., chairs around desk)",
      "wallThickness": "Top/bottom walls: 20px, bottom wall thicker: 50px for UI",
      "playerBounds": "Player can move between x: 25 to (width-57), y: 25 to (height-97)",
      "sizingReference": "Sizes are based on the living_room_background.png image proportions and should match the visual appearance in the game",
      "exitZones": "Exit zones define where players can interact to navigate to other rooms. Coordinates are unscaled and will be scaled automatically.",
      "conversionNote": "Coordinates converted from design tool format (room origin: left: -2201px, top: 1479px) to game coordinate system"
    }
  }
}
