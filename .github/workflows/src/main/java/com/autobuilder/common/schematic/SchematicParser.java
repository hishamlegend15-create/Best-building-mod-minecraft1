package com.autobuilder.common.schematic;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.zip.GZIPInputStream;

/**
 * Handles parsing of multiple schematic formats:
 * - .schem (Sponge Schematic v2/v3)
 * - .litematic (Litematica format)
 * - .schematic (MCEdit legacy format)
 */
public class SchematicParser {

    private static final Logger LOGGER = LogManager.getLogger("AutoBuilder/SchematicParser");

    public enum SchematicFormat {
        SPONGE_V2,
        SPONGE_V3,
        LITEMATIC,
        MCEDIT_LEGACY,
        UNKNOWN
    }

    /**
     * Parse a schematic file and return a SchematicData object
     */
    public static SchematicData parse(File file) throws SchematicParseException {
        try {
            CompoundTag nbt = NbtIo.readCompressed(file.toPath());
            SchematicFormat format = detectFormat(nbt);
            LOGGER.info("Detected schematic format: {}", format);

            return switch (format) {
                case SPONGE_V2, SPONGE_V3 -> parseSpongeSchematic(nbt, format);
                case LITEMATIC -> parseLitematic(nbt);
                case MCEDIT_LEGACY -> parseLegacySchematic(nbt);
                default -> throw new SchematicParseException("Unknown or unsupported schematic format");
            };
        } catch (IOException e) {
            throw new SchematicParseException("Failed to read schematic file: " + e.getMessage(), e);
        }
    }

    /**
     * Parse from raw bytes (for GUI drag-drop)
     */
    public static SchematicData parseBytes(byte[] data, String filename) throws SchematicParseException {
        try {
            File tempFile = File.createTempFile("autobuilder_", "_" + filename);
            tempFile.deleteOnExit();
            java.nio.file.Files.write(tempFile.toPath(), data);
            return parse(tempFile);
        } catch (IOException e) {
            throw new SchematicParseException("Failed to process schematic data", e);
        }
    }

    private static SchematicFormat detectFormat(CompoundTag nbt) {
        if (nbt.contains("Regions")) return SchematicFormat.LITEMATIC;
        if (nbt.contains("Version")) {
            int version = nbt.getInt("Version");
            if (version == 2) return SchematicFormat.SPONGE_V2;
            if (version == 3) return SchematicFormat.SPONGE_V3;
        }
        if (nbt.contains("Blocks") && nbt.contains("Width")) return SchematicFormat.MCEDIT_LEGACY;
        return SchematicFormat.UNKNOWN;
    }

    // ==================== SPONGE SCHEMATIC PARSER ====================
    private static SchematicData parseSpongeSchematic(CompoundTag nbt, SchematicFormat format) throws SchematicParseException {
        try {
            int width = nbt.getShort("Width") & 0xFFFF;
            int height = nbt.getShort("Height") & 0xFFFF;
            int length = nbt.getShort("Length") & 0xFFFF;

            // Parse palette
            CompoundTag paletteTag = nbt.getCompound("Palette");
            Map<Integer, BlockState> palette = new HashMap<>();

            for (String key : paletteTag.getAllKeys()) {
                int id = paletteTag.getInt(key);
                BlockState state = parseBlockState(key);
                palette.put(id, state);
            }

            // Parse block data
            byte[] blockData = nbt.getByteArray("BlockData");
            BlockState[][][] blocks = new BlockState[width][height][length];

            int index = 0;
            int[] varIntBuffer = new int[1];
            int varIntPos = 0;

            for (int y = 0; y < height && index < blockData.length; y++) {
                for (int z = 0; z < length; z++) {
                    for (int x = 0; x < width; x++) {
                        // Read VarInt
                        int value = 0;
                        int bitOffset = 0;
                        byte read;
                        do {
                            read = blockData[index++];
                            value |= (read & 0x7F) << bitOffset;
                            bitOffset += 7;
                        } while ((read & 0x80) != 0 && index < blockData.length);

                        blocks[x][y][z] = palette.getOrDefault(value, Blocks.AIR.defaultBlockState());
                    }
                }
            }

            // Parse block entities
            List<SchematicData.BlockEntityData> blockEntities = new ArrayList<>();
            if (nbt.contains("BlockEntities")) {
                ListTag beList = nbt.getList("BlockEntities", 10);
                for (int i = 0; i < beList.size(); i++) {
                    CompoundTag be = beList.getCompound(i);
                    int[] pos = be.getIntArray("Pos");
                    if (pos.length == 3) {
                        blockEntities.add(new SchematicData.BlockEntityData(
                            new BlockPos(pos[0], pos[1], pos[2]),
                            be.copy()
                        ));
                    }
                }
            }

            return new SchematicData(width, height, length, blocks, blockEntities, format.name());
        } catch (Exception e) {
            throw new SchematicParseException("Failed to parse Sponge schematic: " + e.getMessage(), e);
        }
    }

    // ==================== LITEMATIC PARSER ====================
    private static SchematicData parseLitematic(CompoundTag nbt) throws SchematicParseException {
        try {
            CompoundTag regions = nbt.getCompound("Regions");
            if (regions.isEmpty()) throw new SchematicParseException("No regions found in litematic");

            // Use first region
            String regionName = regions.getAllKeys().iterator().next();
            CompoundTag region = regions.getCompound(regionName);

            CompoundTag size = region.getCompound("Size");
            int width = Math.abs(size.getInt("x"));
            int height = Math.abs(size.getInt("y"));
            int length = Math.abs(size.getInt("z"));

            // Parse block state palette
            ListTag paletteList = region.getList("BlockStatePalette", 10);
            BlockState[] palette = new BlockState[paletteList.size()];
            for (int i = 0; i < paletteList.size(); i++) {
                CompoundTag entry = paletteList.getCompound(i);
                String name = entry.getString("Name");
                BlockState state = parseBlockStateFromTag(name, entry.contains("Properties") ? entry.getCompound("Properties") : null);
                palette[i] = state;
            }

            // Parse packed block states
            long[] blockStates = region.getLongArray("BlockStates");
            int bitsPerEntry = Math.max(2, (int) Math.ceil(Math.log(palette.length) / Math.log(2)));

            BlockState[][][] blocks = new BlockState[width][height][length];
            int totalBlocks = width * height * length;

            for (int i = 0; i < totalBlocks; i++) {
                int bitIndex = i * bitsPerEntry;
                int longIndex = bitIndex >> 6;
                int bitOffset = bitIndex & 63;

                long value = longIndex < blockStates.length ? blockStates[longIndex] : 0;
                int paletteIndex = (int) ((value >> bitOffset) & ((1L << bitsPerEntry) - 1));

                if (bitOffset + bitsPerEntry > 64 && longIndex + 1 < blockStates.length) {
                    long overflow = blockStates[longIndex + 1];
                    paletteIndex |= (int) (overflow << (64 - bitOffset)) & ((1 << bitsPerEntry) - 1);
                }

                if (paletteIndex >= palette.length) paletteIndex = 0;

                int x = i % width;
                int y = (i / width) % height;
                int z = i / (width * height);

                if (x < width && y < height && z < length) {
                    blocks[x][y][z] = palette[paletteIndex];
                }
            }

            return new SchematicData(width, height, length, blocks, new ArrayList<>(), "LITEMATIC");
        } catch (Exception e) {
            throw new SchematicParseException("Failed to parse Litematic: " + e.getMessage(), e);
        }
    }

    // ==================== LEGACY MCEDIT PARSER ====================
    private static SchematicData parseLegacySchematic(CompoundTag nbt) throws SchematicParseException {
        try {
            short width = nbt.getShort("Width");
            short height = nbt.getShort("Height");
            short length = nbt.getShort("Length");

            byte[] blockIds = nbt.getByteArray("Blocks");
            byte[] blockData = nbt.getByteArray("Data");

            BlockState[][][] blocks = new BlockState[width][height][length];

            for (int y = 0; y < height; y++) {
                for (int z = 0; z < length; z++) {
                    for (int x = 0; x < width; x++) {
                        int index = (y * length + z) * width + x;
                        int blockId = blockIds[index] & 0xFF;
                        // Legacy ID mapping - simplified for demonstration
                        blocks[x][y][z] = getLegacyBlockState(blockId);
                    }
                }
            }

            return new SchematicData(width, height, length, blocks, new ArrayList<>(), "MCEDIT_LEGACY");
        } catch (Exception e) {
            throw new SchematicParseException("Failed to parse legacy schematic: " + e.getMessage(), e);
        }
    }

    private static BlockState parseBlockState(String stateString) {
        try {
            String[] parts = stateString.split("\\[", 2);
            String blockName = parts[0];

            // Find block by registry name
            Block block = ForgeRegistries.BLOCKS.getValue(
                new net.minecraft.resources.ResourceLocation(blockName)
            );

            if (block == null || block == Blocks.AIR) {
                return Blocks.AIR.defaultBlockState();
            }

            BlockState state = block.defaultBlockState();

            // Parse properties if present
            if (parts.length > 1) {
                String propsStr = parts[1].replace("]", "");
                String[] props = propsStr.split(",");
                for (String prop : props) {
                    String[] kv = prop.split("=");
                    if (kv.length == 2) {
                        state = applyProperty(state, kv[0].trim(), kv[1].trim());
                    }
                }
            }

            return state;
        } catch (Exception e) {
            return Blocks.AIR.defaultBlockState();
        }
    }

    private static BlockState parseBlockStateFromTag(String name, CompoundTag properties) {
        BlockState state = parseBlockState(name);
        if (properties != null && state.getBlock() != Blocks.AIR) {
            for (String key : properties.getAllKeys()) {
                state = applyProperty(state, key, properties.getString(key));
            }
        }
        return state;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState applyProperty(BlockState state, String key, String value) {
        try {
            for (net.minecraft.world.level.block.state.properties.Property<?> prop : state.getProperties()) {
                if (prop.getName().equals(key)) {
                    Optional<?> optValue = prop.getValue(value);
                    if (optValue.isPresent()) {
                        state = state.setValue((net.minecraft.world.level.block.state.properties.Property) prop, (Comparable) optValue.get());
                    }
                    break;
                }
            }
        } catch (Exception ignored) {}
        return state;
    }

    private static BlockState getLegacyBlockState(int id) {
        // Simplified legacy ID to modern block mapping
        return switch (id) {
            case 0 -> Blocks.AIR.defaultBlockState();
            case 1 -> Blocks.STONE.defaultBlockState();
            case 2 -> Blocks.GRASS_BLOCK.defaultBlockState();
            case 3 -> Blocks.DIRT.defaultBlockState();
            case 4 -> Blocks.COBBLESTONE.defaultBlockState();
            case 5 -> Blocks.OAK_PLANKS.defaultBlockState();
            case 7 -> Blocks.BEDROCK.defaultBlockState();
            case 8, 9 -> Blocks.WATER.defaultBlockState();
            case 10, 11 -> Blocks.LAVA.defaultBlockState();
            case 12 -> Blocks.SAND.defaultBlockState();
            case 13 -> Blocks.GRAVEL.defaultBlockState();
            case 14 -> Blocks.GOLD_ORE.defaultBlockState();
            case 15 -> Blocks.IRON_ORE.defaultBlockState();
            case 16 -> Blocks.COAL_ORE.defaultBlockState();
            case 17 -> Blocks.OAK_LOG.defaultBlockState();
            case 18 -> Blocks.OAK_LEAVES.defaultBlockState();
            case 20 -> Blocks.GLASS.defaultBlockState();
            case 24 -> Blocks.SANDSTONE.defaultBlockState();
            case 35 -> Blocks.WHITE_WOOL.defaultBlockState();
            case 41 -> Blocks.GOLD_BLOCK.defaultBlockState();
            case 42 -> Blocks.IRON_BLOCK.defaultBlockState();
            case 45 -> Blocks.BRICKS.defaultBlockState();
            case 48 -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case 49 -> Blocks.OBSIDIAN.defaultBlockState();
            case 57 -> Blocks.DIAMOND_BLOCK.defaultBlockState();
            case 73, 74 -> Blocks.REDSTONE_ORE.defaultBlockState();
            case 80 -> Blocks.SNOW_BLOCK.defaultBlockState();
            case 82 -> Blocks.CLAY.defaultBlockState();
            case 86 -> Blocks.CARVED_PUMPKIN.defaultBlockState();
            case 87 -> Blocks.NETHERRACK.defaultBlockState();
            case 88 -> Blocks.SOUL_SAND.defaultBlockState();
            case 89 -> Blocks.GLOWSTONE.defaultBlockState();
            case 98 -> Blocks.STONE_BRICKS.defaultBlockState();
            case 112 -> Blocks.NETHER_BRICKS.defaultBlockState();
            default -> Blocks.STONE.defaultBlockState();
        };
    }
}
