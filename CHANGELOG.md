# Changelog - Potayto Mod

## Version 1.0.0 - Initial Release

### ✅ **Implemented Features**
- **Floatater Block**: Fully functional block that moves connected blocks in real-time
- **Redstone Integration**: Powers on/off with redstone signals
- **Directional Placement**: Can face any of the 6 directions (up, down, north, south, east, west)
- **Smart Block Detection**: Uses flood-fill algorithm to find up to 12 connected blocks
- **Official Assets**: Uses authentic textures and models from the 24w14potato snapshot

### 🔧 **Technical Implementation**
- **Clean Architecture**: Simplified from original over-engineered approach
- **Minimal Access Widener**: Reduced from 40 entries to just 1 essential entry
- **Standard APIs**: Uses Minecraft's standard block manipulation instead of portal system
- **Performance Optimized**: Efficient block movement with conflict prevention

### 🎯 **Key Improvements Over Original**
- **Actually Functional**: Original mod had disabled Floatater, ours is fully working
- **Cleaner Code**: Removed unnecessary portal system dependencies
- **Better Performance**: Simplified movement logic with proper validation
- **Safer Movement**: Prevents moving Floatater blocks and handles edge cases

### 📋 **Access Widener Cleanup**
**Before**: 40 entries accessing portal systems, entity internals, GUI components
**After**: 1 entry for server state checking

**Removed Unnecessary Access**:
- Portal/teleportation system (24 entries)
- Entity movement internals (8 entries) 
- GUI/rendering components (4 entries)
- World generation systems (3 entries)

**Kept Essential Access**:
- `MinecraftServer.running` - Ensures server is active before moving blocks

### 🚀 **Movement Algorithm**
1. **Detection Phase**: Flood-fill algorithm finds connected blocks
2. **Validation Phase**: Checks if blocks can be moved to new positions
3. **Movement Phase**: Two-phase movement (clear old → place new) prevents conflicts
4. **Update Phase**: Updates internal tracking for next movement cycle

### 🎮 **Usage**
1. Place Floatater facing desired movement direction
2. Power with redstone (lever, button, redstone dust, etc.)
3. Connected blocks will move continuously while powered
4. Remove power to stop movement

### 🔄 **Compatibility**
- **Minecraft**: 1.21.4
- **Fabric Loader**: 0.16.9+
- **Fabric API**: 0.119.2+
- **Fabric Loom**: 1.11-SNAPSHOT
- **Gradle**: 8.12.1