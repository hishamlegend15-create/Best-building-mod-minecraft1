# AutoBuilder Mod - Installation & Getting Started Guide

## 📦 What is AutoBuilder?

AutoBuilder is a professional, AI-powered automatic structure builder mod for Minecraft 1.20.1. It allows you to:

- ✅ Upload schematic files (`.schem`, `.litematic`, `.schematic`)
- ✅ Get intelligent structure analysis (blocks, dimensions, estimated time)
- ✅ Automatically build structures with realistic human-like behavior
- ✅ Control build speed and progress
- ✅ Pause, resume, or stop builds at any time
- ✅ Intelligent pathfinding around obstacles
- ✅ Automatic material detection and alerts

## 🎮 System Requirements

- **Minecraft Version**: 1.20.1
- **Forge Version**: 47.2.0 or later
- **Java**: Java 17 or newer
- **RAM**: At least 2GB allocated to Minecraft
- **Disk Space**: ~500MB for mod and dependencies

## 📥 Installation Steps

### Step 1: Install Forge (if not already installed)

1. Visit: https://files.minecraftforge.net/
2. Click on **"1.20.1"**
3. Download the **"Installer"** version (not "Source" or "MDK")
4. Run the installer
5. Select **"Install client"** and click Install
6. Forge is now installed!

### Step 2: Download AutoBuilder Mod

1. Download `autobuilder-1.0.0.jar` from releases
2. Save it to a convenient location

### Step 3: Install AutoBuilder

#### Windows
1. Press `Windows Key + R`
2. Type: `%appdata%\.minecraft`
3. Click OK
4. If `mods` folder doesn't exist, create it
5. Place `autobuilder-1.0.0.jar` in the `mods` folder

#### Mac
1. Open Finder
2. Press `Cmd + Shift + G`
3. Paste: `~/Library/Application Support/minecraft`
4. Find or create `mods` folder
5. Place `autobuilder-1.0.0.jar` inside

#### Linux
1. Open file manager
2. Go to: `~/.minecraft/mods/`
3. Create `mods` folder if it doesn't exist
4. Place `autobuilder-1.0.0.jar` inside

### Step 4: Launch Minecraft

1. Open Minecraft Launcher
2. Select the **Forge 1.20.1** profile
3. Click **Play**
4. Wait for game to load
5. You should see "AutoBuilder" in the mod list (Escape > Mods)

## 🚀 Getting Started

### Finding the AutoBuilder Wand

**In Creative Mode:**
1. Press `E` to open inventory
2. Search for "AutoBuilder" in search box
3. Find "AutoBuilder Wand" item
4. Click and drag to hotbar

**In Survival Mode:**
1. In a creative/admin world, use command:
   ```
   /give @s autobuilder:autobuilder_wand
   ```
2. Or craft recipe (if available)
3. The wand will appear in your inventory

### Opening the GUI

1. **Hold** the AutoBuilder Wand in your hand
2. **Shift + Right-Click** to open the main interface
3. The beautiful AutoBuilder GUI will appear!

## 🎯 Step-by-Step Build Tutorial

### Step 1: Upload Your Schematic

1. Click the **"📂 Upload Schematic"** button
2. Navigate to your schematic file
   - Supported formats: `.schem`, `.litematic`, `.schematic`
   - Don't have one? Find them on:
     - PlanetMinecraft.com
     - SchematicShare.com
     - GitHub schematic repos
3. Select the file and confirm
4. The mod will automatically analyze it!

### Step 2: Review the Analysis

The analysis screen shows:

```
📦 Total Blocks: 1,250
📐 Dimensions: 32W × 20H × 28L
🧱 Block Types: 12
⏱️ Est. Time: 2m 30s
```

This information helps you understand:
- How many blocks will be placed
- The size of the structure
- How long it will take to build
- Complexity of the build

### Step 3: Define Build Location

1. Click **"▶ BUILD"** button
2. Enter **Corner 1** coordinates (X, Y, Z)
   - This is one corner of your build area
   - Stand at the location and note your coordinates (press F3 to see them)
   - Enter: X value, Y value, Z value
3. Enter **Corner 2** coordinates
   - This is the opposite corner
   - Can be anywhere, mod will calculate the area
4. Click **"▶ START BUILD"**

**Example:**
```
Corner 1: X: 100, Y: 64, Z: 200
Corner 2: X: 132, Y: 84, Z: 228

This creates a build area from (100,64,200) to (132,84,228)
```

### Step 4: Watch the Build

Once you click "START BUILD":
1. Your player will automatically navigate to the build site
2. Blocks will be placed one by one in optimal order
3. A progress bar shows build percentage
4. Estimated time remaining is displayed
5. Real-time block count updates

**During the build you can:**
- ⏸️ **PAUSE** - Freeze the build, move freely
- ▶️ **RESUME** - Continue from where you paused
- ⏹️ **STOP** - Cancel and remove scaffolding

## ⚙️ Settings & Configuration

### In-Game Settings

Open AutoBuilder GUI and adjust:
- **Build Speed**: Slow, Normal, Fast, Instant
- **Ghost Preview**: Toggle structure preview
- **Scaffolding**: Enable/disable auto-scaffolding

### Configuration File

**Location:**
- Windows: `%appdata%\.minecraft\config\autobuilder-client.toml`
- Mac/Linux: `~/.minecraft/config/autobuilder-client.toml`

**Options:**
```toml
# Show transparent preview of structure
enableGhostPreview = true

# Build speed (1=Instant, 2=Fast, 3=Normal, 4=Slow)
defaultBuildSpeed = 3

# Auto-place scaffolding for high blocks
enableScaffolding = true
```

## 🔧 Troubleshooting

### Mod Won't Load

**Problem**: AutoBuilder doesn't appear in mod list

**Solutions**:
1. ✅ Check Forge version is 47.2.0+
   - Launcher > Edit Profile > Version: "forge-47.2.0" or higher
2. ✅ Verify Java version is 17+
   - Windows Key + Pause > Advanced > Environment Variables
   - Check JAVA_HOME points to Java 17+
3. ✅ Delete `.gradle` folder and reinstall
4. ✅ Check mod is in correct folder: `.minecraft/mods/`

### Schematic File Not Found

**Problem**: Can't find schematic files to upload

**Solutions**:
1. ✅ Ensure file has correct extension (`.schem`, `.litematic`, `.schematic`)
2. ✅ File should be readable (not corrupted)
3. ✅ Try creating `schematics` folder in `.minecraft/` and place files there
4. ✅ Use different schematic format if available

### Build is Extremely Slow

**Problem**: Blocks take forever to place

**Solutions**:
1. ✅ Change Build Speed to "Fast" or "Instant"
   - AutoBuilder GUI > Speed selector
2. ✅ Allocate more RAM to Minecraft
   - Launcher > Edit Profile > JVM Arguments
   - Change `-Xmx2G` to `-Xmx4G` (for 4GB)
3. ✅ Reduce render distance in Video Settings
   - Settings > Video > Render Distance: 8-12 chunks
4. ✅ Close background applications

### Blocks Are Placing in Wrong Location

**Problem**: Blocks appear offset from where you specified

**Solutions**:
1. ✅ Double-check Corner coordinates
   - Use F3 key to verify exact coordinates
   - Press F3+G to show chunk boundaries
2. ✅ Ensure build area is not in water/lava
3. ✅ Clear any existing blocks at the location first
4. ✅ Try on flat terrain first

### Build Keeps Pausing for Missing Materials

**Problem**: "Waiting for Materials" message appears repeatedly

**Solutions**:
1. ✅ Gather all required materials before building
   - GUI shows all needed block types
   - Create a checklist as you collect them
2. ✅ Ensure inventory is not completely full
   - Leave 2-3 empty slots
3. ✅ For large builds, use creative mode
   - Infinite materials and no inventory limits
4. ✅ Use multiple stacks of each block type

### Player Won't Move / Building Stops

**Problem**: Player doesn't navigate to build location

**Solutions**:
1. ✅ Ensure there's a path to the build location
   - Fill in holes, remove obstacles
   - Build a simple platform if needed
2. ✅ Check build location isn't underground/blocked
3. ✅ Verify chunks are loading properly
   - Check that you have sufficient render distance
4. ✅ Restart the build (Stop and Start again)

## 📝 Tips & Best Practices

### Optimal Build Settings

1. **For Small Builds** (< 100 blocks)
   - Build Speed: Fast or Instant
   - Ghost Preview: On
   - Scaffolding: Auto

2. **For Medium Builds** (100-1000 blocks)
   - Build Speed: Normal
   - Ghost Preview: On for visualization
   - Scaffolding: On for safety

3. **For Large Builds** (1000+ blocks)
   - Build Speed: Slow or Normal
   - Allocate 4GB+ RAM
   - Run on dedicated flat area
   - Build in creative mode if possible

### Preparation Checklist

Before starting a build:
- ☑️ Schematic file downloaded and saved
- ☑️ Build location is accessible
- ☑️ Enough inventory space (drop items if needed)
- ☑️ Sufficient RAM allocated (check Launcher settings)
- ☑️ No aggressive mobs in build area
- ☑️ Backup your world (just in case!)

### Finding Good Schematics

1. **PlanetMinecraft.com**
   - Largest community schematic library
   - Filtered by size and difficulty

2. **Schematica/Litematica Websites**
   - Specialized schematic repositories
   - Pre-tested schematics

3. **Building Mods**
   - Schematica
   - Litematica
   - WorldEdit (can export to schematic)

## 🎓 Advanced Features

### Build Speed Modes

| Speed | Build Time Modifier | Best For |
|-------|-------------------|----------|
| Instant | 1x (fastest) | Testing, previewing |
| Fast | 2.5x | Small builds |
| Normal | 5x | Medium builds |
| Slow | 10x | Detailed observation |

### Schematic Transformations

Before building, you can:
- **Rotate 90°**: Spin structure clockwise
- **Mirror X**: Flip left-right
- **Mirror Z**: Flip front-back
- Use for customization and variations

### Inventory Management

AutoBuilder automatically:
- ✅ Detects required blocks in inventory
- ✅ Selects correct hotbar slot
- ✅ Shows missing material counts
- ✅ Pauses when materials run out
- ✅ Resumes when you gather more

## ❓ FAQ

**Q: Can I pause forever and continue later?**
A: Yes! The build progress is saved. You can pause, log out, and resume the same build anytime.

**Q: Does it work in multiplayer?**
A: Yes, but you need admin rights on the server to use some features.

**Q: Can I use this in Survival mode?**
A: Yes! It works perfectly in survival (you need the materials though).

**Q: What if I mess up the coordinates?**
A: Just stop the build, remove the blocks, and start again!

**Q: Is the mod safe?**
A: Yes! The mod is open-source and doesn't modify game files permanently.

## 📞 Support & Help

### Getting Help

1. **Read the README.md** in the mod folder
2. **Check BUILD_GUIDE.md** for technical help
3. **Search GitHub Issues** for your problem
4. **Visit Discord** community servers

### Reporting Bugs

If you find a bug:
1. Note the exact error message
2. Check latest.log for details
   - Location: `.minecraft/logs/latest.log`
3. Report with:
   - Minecraft version
   - Forge version
   - Schematic file that caused issue
   - Steps to reproduce

## 🎉 You're Ready!

Congratulations! You now have everything you need to start using AutoBuilder!

**Next Steps:**
1. ✅ Download a schematic (or create one)
2. ✅ Open AutoBuilder GUI with your Wand
3. ✅ Upload and analyze the schematic
4. ✅ Define your build location
5. ✅ Watch your structure come to life! 🎊

---

**Happy Building!** ✨

For more info, see the full README.md and BUILD_GUIDE.md included with the mod.

**Version**: 1.0.0  
**Last Updated**: 2024
