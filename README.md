# Potayto - Floatater Mod

A Fabric mod for Minecraft 1.21.4 that adds the Floatater block from the Poisonous Potato snapshot (24w14potato).

## Features

- **Floatater Block**: A redstone-powered block that moves all connected blocks in the direction it's facing
- **Real-time Movement**: When powered with redstone, the Floatater continuously moves connected blocks
- **Smart Detection**: Automatically detects and moves up to 12 connected blocks
- **Directional**: Can be placed facing any direction (up, down, north, south, east, west)

## How it Works

1. Place the Floatater block facing the direction you want blocks to move
2. Power it with redstone (redstone dust, lever, button, etc.)
3. All blocks connected to the face of the Floatater will start moving in that direction
4. The movement continues as long as the Floatater remains powered

## Crafting Recipe

```
CCC
COC
CRC
```

Where:
- C = Cobblestone
- O = Observer
- R = Redstone

## Installation

1. Install Fabric Loader 0.16.9 or later
2. Install Fabric API 0.119.2 or later
3. Place the mod JAR file in your mods folder

## Technical Details

- **Mod ID**: `potayto`
- **Maven Group**: `com.bvhfve.potayto`
- **Minecraft Version**: 1.21.4
- **Fabric Loader**: 0.16.9+
- **Fabric API**: 0.119.2+

## Building from Source

1. Clone this repository
2. Run `./gradlew build`
3. The built JAR will be in `build/libs/`

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Credits

Based on the Floatater block from Minecraft snapshot 24w14potato (Poisonous Potato update).

## Notes

- Texture files are currently placeholders. Replace them with actual 16x16 PNG textures for the final version.
- The mod uses access wideners to interact with Minecraft's internal systems for block movement.
- Maximum of 12 blocks can be moved at once to prevent performance issues.