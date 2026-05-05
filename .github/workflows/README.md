# AutoBuilder Mod - Advanced Schematic Builder for Minecraft

A professional, AI-powered automatic structure builder mod for Minecraft 1.20.1 (Forge). Features modern GUI, schematic parsing, intelligent pathfinding, and realistic human-like building behavior.

## Features

### Core Features
- **Schematic Support**: Load `.schem`, `.litematic`, and `.schematic` files
- **Intelligent Analysis**: Automatic structure analysis with block counts, dimensions, build order
- **Premium GUI**: Modern, futuristic dark-themed interface with smooth animations
- **Realistic Building**: Human-like placement with pathfinding, jumping, and natural movement
- **Build Control**: Pause, resume, and stop functionality with progress tracking
- **Inventory Management**: Auto-detection of missing materials with alerts

### Advanced Features
- **Pathfinding Algorithm**: A* pathfinding avoiding obstacles, lava, and cliffs
- **Automatic Scaffolding**: Smart scaffold placement for unreachable blocks
- **Multiple Build Speeds**: Slow, Normal, Fast, and Instant build modes
- **Ghost Preview**: See structure placement before building
- **Progress Tracking**: Real-time block count and estimated completion time
- **Rotation & Mirroring**: Transform structures before building
- **Terrain Adjustment**: Auto-clear grass, flowers, snow, and obstacles
- **Block Entity Support**: Preserves chest contents, signs, spawners, etc.
- **Survival Mode Compatible**: Works in both survival and creative mode

## Installation

1. **Prerequisites**:
   - Minecraft 1.20.1
   - Forge 47.2.0 or later
   - Java 17+

2. **Installation Steps**:
   - Download `autobuilder-1.0.0.jar`
   - Place in your `mods` folder
   - Launch Minecraft with Forge profile
   - The mod will appear in your mods list

3. **Getting the AutoBuilder Wand**:
   - Find in Creative Mode under "Tools & Utilities"
   - Or use command: `/give @s autobuilder:autobuilder_wand`

## Usage Guide

### Opening the GUI
1. Hold the AutoBuilder Wand
2. Shift + Right-click to open the main interface
3. Alternatively, the wand auto-opens GUI on right-click

### Uploading a Schematic
1. Click **"📂 Upload Schematic"** button
2. Navigate to your schematic file (`.schem`, `.litematic`, or `.schematic`)
3. The mod will automatically analyze the structure

### Understanding the Analysis
The analysis screen shows:
- **Total Blocks**: Number of blocks in the structure
- **Dimensions**: Width × Height × Length
- **Block Types**: Number of unique block types
- **Est. Time**: Estimated build time at current speed

### Defining the Build Area
1. Click **"▶ BUILD"** button
2. Enter Corner 1 coordinates (X, Y, Z) - one corner of build area
3. Enter Corner 2 coordinates - opposite corner
4. Click **"▶ START BUILD"**

The mod will:
- Load chunks as needed
- Navigate the player to each block position
- Place blocks in optimal order (bottom-up, gravity-aware)
- Display progress in real-time

### During Build
- **PAUSE**: Temporarily stop the build (player can move freely)
- **RESUME**: Continue from where you paused
- **STOP**: Cancel the build and remove scaffolding

## Configuration

Config file: `.minecraft/config/autobuilder-client.toml`

```toml
# Enable ghost preview of structures
enableGhostPreview = true

# Default build speed (1=Instant, 2=Fast, 3=Normal, 4=Slow)
defaultBuildSpeed = 3

# Automatically place scaffolding for unreachable blocks
enableScaffolding = true
```

## Building from Source

### Prerequisites
- Git
- Java 17+ JDK
- Gradle (included with wrapper)

### Build Steps
```bash
cd autobuilder-mod
./gradlew build
```

The compiled JAR will be in: `build/libs/autobuilder-1.0.0.jar`

## Architecture

### Module Structure
```
src/main/java/com/autobuilder/
├── AutoBuilderMod.java           # Main mod entry point
├── client/
│   └── gui/                       # GUI screens and components
├── common/
│   ├── schematic/                 # Schematic parsing & analysis
│   ├── build/                     # Build controller & engine
│   ├── pathfinding/               # A* pathfinding algorithm
│   ├── item/                      # Items (AutoBuilder Wand)
│   └── network/                   # Networking & packets
└── config/                        # Configuration classes
```

### Key Classes
- **SchematicParser**: Parses `.schem`, `.litematic`, `.schematic` formats
- **SchematicData**: Immutable schematic structure with analysis
- **BuildController**: Core build engine with state machine
- **PathFinder**: A* algorithm for navigation
- **AutoBuilderScreen**: Premium GUI interface

## Advanced Usage

### Optimizing Build Order
The mod automatically determines optimal build order:
1. Builds bottom-up (gravity-aware)
2. Places gravity blocks (sand, gravel) last in each layer
3. Minimizes player movement between blocks

### Handling Large Structures
- Chunks auto-load as the player approaches
- Scaffolding is automatically placed and removed
- Estimated time scales with build speed setting
- Can pause indefinitely without progress loss

### Inventory Management
- Auto-detects required blocks in inventory
- Pauses build if materials are missing
- Shows exact missing material counts
- Resume when materials are restocked

## Troubleshooting

### "Schematic file not found"
- Ensure file is in correct format (`.schem`, `.litematic`, or `.schematic`)
- Check file path is accessible
- Try different format if available

### Build is very slow
- Increase build speed in GUI (Fast or Instant mode)
- Check if lag is from world generation
- Reduce render distance for better performance

### Blocks are placed incorrectly
- Ensure terrain is reasonably flat at origin
- Verify corner coordinates are correct
- Check if blocks are obstructed by mobs or structures

### Missing materials dialog keeps appearing
- Ensure you have enough of each required block
- Check hotbar is not full
- Collect all required materials before resuming

## Limitations

- Maximum build dimension: 256 blocks (configurable)
- Schematic must fit within loaded world bounds
- Some block types with complex metadata may not preserve perfectly
- Requires sufficient inventory space for block types

## Future Enhancements

Planned features for future versions:
- World-Edit integration
- Block palette editor
- Multi-region support
- Custom pathfinding optimization
- Neural network-based placement order
- Multiplayer building support
- Voxel preview rendering
- Undo/Redo functionality

## Support & Feedback

For bug reports, feature requests, or questions:
- GitHub Issues: [GitHub Repository]
- Discord: [Discord Server]

## License

MIT License - See LICENSE file for details

## Credits

**Developed by**: AutoBuilder Team
**Minecraft Version**: 1.20.1
**Forge Version**: 47.2.0+
**Java**: 17+

---

**Version**: 1.0.0  
**Last Updated**: 2024
