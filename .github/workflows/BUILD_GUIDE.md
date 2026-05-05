# AutoBuilder Mod - Complete Build & Setup Guide

## Quick Start

This package contains a complete, production-ready Minecraft mod for Minecraft 1.20.1 Forge.

### Option 1: Using Pre-built JAR (Easiest)

1. Download the latest `autobuilder-1.0.0.jar` from the releases
2. Place it in your `.minecraft/mods/` folder
3. Launch Minecraft with Forge 1.20.1 (47.2.0+)
4. The mod will be loaded automatically

### Option 2: Building from Source

#### Requirements
- Java 17+ JDK (https://www.oracle.com/java/technologies/downloads/)
- Git (https://git-scm.com/)
- Gradle (included with project)

#### Windows Build
```batch
cd autobuilder-mod
gradlew.bat build
```

#### Linux/Mac Build
```bash
cd autobuilder-mod
./gradlew build
```

The compiled JAR will be located at:
```
build/libs/autobuilder-1.0.0.jar
```

Copy to your mods folder:
```
~/.minecraft/mods/autobuilder-1.0.0.jar
```

#### Troubleshooting Build Issues

**Error: "JAVA_HOME is not set"**
- Windows: Set JAVA_HOME to your JDK installation
- Linux/Mac: `export JAVA_HOME=/path/to/jdk`

**Error: "Permission denied" (Linux/Mac)**
```bash
chmod +x gradlew
./gradlew build
```

**Error: "Gradle build failed"**
- Delete `.gradle` folder and try again
- Ensure you have 4GB+ RAM available
- Check internet connection (downloads dependencies)

## IDE Setup

### IntelliJ IDEA

1. Open project folder
2. Select "Import Gradle Project" when prompted
3. Click "OK" to accept defaults
4. Wait for Gradle sync to complete
5. Set up run configurations:
   - Run > Edit Configurations
   - Click "+" and select "Gradle"
   - Name: "Minecraft Client"
   - Tasks: `runClient`
   - Click "Apply"
6. Run the configuration to test

### Eclipse

1. File > Import > Gradle > Existing Gradle Project
2. Select the project root folder
3. Click Finish
4. Right-click project > Gradle > Refresh Gradle Project
5. Create run configuration:
   - Run > Run Configurations > Gradle
   - Working Directory: project root
   - Gradle Tasks: `runClient`

### Visual Studio Code

1. Install Extension Pack for Java
2. Install Gradle for Java extension
3. Open project folder
4. VS Code will auto-detect Gradle build
5. Run tasks via Terminal > Run Build Task

## Development Workflow

### Code Structure

```
autobuilder-mod/
├── src/main/
│   ├── java/com/autobuilder/
│   │   ├── AutoBuilderMod.java          # Mod entry point
│   │   ├── client/gui/                   # GUI screens
│   │   │   ├── AutoBuilderScreen.java   # Main menu
│   │   │   └── BuildProgressScreen.java # Build progress HUD
│   │   ├── common/
│   │   │   ├── schematic/               # Schematic parsing
│   │   │   │   ├── SchematicParser.java # Multi-format parser
│   │   │   │   ├── SchematicData.java   # Data model
│   │   │   │   └── SchematicParseException.java
│   │   │   ├── build/                   # Build engine
│   │   │   │   └── BuildController.java # Core logic
│   │   │   ├── pathfinding/             # Navigation
│   │   │   │   └── PathFinder.java      # A* algorithm
│   │   │   ├── item/                    # Items
│   │   │   │   └── AutoBuilderWand.java # Tool item
│   │   │   └── network/                 # Networking
│   │   │       └── NetworkHandler.java  # Packet registry
│   │   └── config/
│   │       └── AutoBuilderConfig.java   # Config system
│   └── resources/
│       ├── META-INF/mods.toml          # Forge manifest
│       └── assets/autobuilder/
│           └── lang/en_us.json         # Translations
├── build.gradle                        # Build configuration
├── gradle.properties                   # Gradle settings
├── settings.gradle                     # Project settings
└── README.md                           # User guide
```

### Adding New Features

#### Adding a New Screen

1. Create new class in `client/gui/`
```java
public class MyNewScreen extends Screen {
    public MyNewScreen() {
        super(Component.literal("My Screen"));
    }
    
    @Override
    protected void init() {
        // Add widgets here
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Render logic
    }
}
```

2. Open it from another screen:
```java
this.minecraft.setScreen(new MyNewScreen());
```

#### Adding Configuration Options

1. Add to `AutoBuilderConfig.java`:
```java
public final ForgeConfigSpec.BooleanValue myOption = builder
    .comment("Description of my option")
    .define("myOption", true);
```

2. Access in code:
```java
if (AutoBuilderConfig.CLIENT.myOption.get()) {
    // Do something
}
```

#### Adding a Network Packet

1. Create packet class:
```java
public class MyPacket {
    public MyPacket(FriendlyByteBuf buf) { }
    public void toBytes(FriendlyByteBuf buf) { }
    
    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        return true;
    }
}
```

2. Register in `NetworkHandler.java`:
```java
INSTANCE.messageBuilder(MyPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
    .decoder(MyPacket::new)
    .encoder(MyPacket::toBytes)
    .consumerMainThread(MyPacket::handle)
    .add();
```

## Testing & Debugging

### Running in Development Environment

**Client Mode** (with GUI):
```bash
./gradlew runClient
```

**Server Mode** (dedicated server):
```bash
./gradlew runServer
```

### Debugging Tips

1. **Enable Debug Logging**
   Add to `log4j2.xml`:
   ```xml
   <Logger name="com.autobuilder" level="DEBUG" />
   ```

2. **Set Breakpoints**
   - IntelliJ: Click left margin on line
   - Right-click > Debug 'Minecraft Client'
   - Use Step Into (F7), Step Over (F8)

3. **Console Logging**
   ```java
   LOGGER.info("Message: {}", value);
   LOGGER.error("Error: {}", error);
   ```

4. **Client-Side Only Code**
   ```java
   if (Minecraft.getInstance().level != null) {
       // Safe to access client data
   }
   ```

## Performance Optimization

### For Building Large Structures

1. **Reduce Render Distance**
   - Settings > Video Settings > Render Distance: 8 chunks

2. **Increase Build Speed**
   - Mod GUI > Build Speed: Fast or Instant

3. **Disable Ghost Preview**
   - Config > enableGhostPreview: false

4. **Allocate More RAM**
   - Launcher > Edit Profile > JVM Arguments
   - Add: `-Xmx4G` (for 4GB RAM)

### Code Performance

- Use concurrent data structures for thread safety
- Cache analysis results
- Minimize pathfinding iterations
- Batch block placements where possible

## Packaging for Release

### Create Release JAR

```bash
./gradlew build
```

Output: `build/libs/autobuilder-1.0.0.jar`

### Sign JAR (Optional)

```bash
jarsigner -keystore my.keystore autobuilder-1.0.0.jar mykey
```

### Upload to CurseForge

1. Go to https://www.curseforge.com/minecraft/mods
2. Create new project
3. Upload JAR file
4. Set requirements:
   - Minecraft: 1.20.1
   - Forge: 47.2.0+
   - Categories: Tools, Utility

## Common Issues & Solutions

### "Schematic file not found"
- Ensure file has correct extension (`.schem`, `.litematic`, `.schematic`)
- Check file path is accessible
- Try placing in `.minecraft/schematics/` folder

### Build process is slow
- Check available RAM (allocate more if needed)
- Disable background processes
- Ensure GPU is utilized

### Blocks place incorrectly
- Verify corner coordinates
- Ensure terrain is accessible
- Check for collision with existing blocks

### Mod won't load
- Verify Forge version 47.2.0+
- Check Java version is 17+
- Inspect latest.log for errors
- Delete `.gradle` folder and rebuild

## Code Style Guidelines

### Naming Conventions
- Classes: `PascalCase` (e.g., `AutoBuilderScreen`)
- Methods: `camelCase` (e.g., `onClientTick`)
- Constants: `UPPER_SNAKE_CASE`
- Variables: `camelCase`

### Comments & Documentation
```java
/**
 * Brief description of what this does.
 * 
 * @param param1 Description of param1
 * @return What is returned
 * @throws ExceptionType When this exception occurs
 */
public void myMethod(String param1) {
    // Inline comment for complex logic
}
```

### Code Organization
- Keep methods under 100 lines
- Use meaningful variable names
- Extract complex logic to separate methods
- Add TODO comments for future work

## Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature/my-feature`
3. Make changes and commit: `git commit -m "Add my feature"`
4. Push to branch: `git push origin feature/my-feature`
5. Create Pull Request

## Support & Resources

- **Official Minecraft Forums**: forums.minecraftforge.net
- **Discord Server**: discord.gg/forge
- **GitHub Issues**: Report bugs here
- **Wiki**: Complete documentation

## License

MIT License - Free for personal and commercial use

## Version History

### v1.0.0 (Initial Release)
- Schematic parser (`.schem`, `.litematic`, `.schematic`)
- Premium GUI with dark theme
- Automatic building with pathfinding
- Build speed controls
- Progress tracking
- Pause/Resume/Stop functionality
- Scaffolding system
- Real-time analysis

## Next Steps

1. **Install the mod** using Option 1 or 2 above
2. **Create/find a schematic** file
3. **Launch Minecraft** with the mod
4. **Use AutoBuilder Wand** to open GUI
5. **Upload and build** your first structure!

---

**Enjoy building with AutoBuilder!** 🚀✨

For questions or issues, please visit the support channels listed above.
