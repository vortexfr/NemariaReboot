package fr.shardaria.nemaria.world.structure;

import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.core.utils.structurenbt.BlockStateConverter;
import fr.shardaria.nemaria.core.utils.structurenbt.NBTStructure;
import net.minecraft.block.Block;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MapGenModernVillage extends MapGenVillage {

    public enum VillageBiome {
        PLAINS("plains"),
        DESERT("desert"),
        SAVANNA("savanna"),
        SNOWY("snowy"),
        TAIGA("taiga");

        public final String folder;

        VillageBiome(String folder) {
            this.folder = folder;
        }

        public static VillageBiome fromBiome(BiomeGenBase biome) {
            if (biome == null) return PLAINS;
            if (BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)) return SNOWY;
            if (BiomeDictionary.isBiomeOfType(biome, Type.SANDY) && BiomeDictionary.isBiomeOfType(biome, Type.HOT)) return DESERT;
            if (BiomeDictionary.isBiomeOfType(biome, Type.SAVANNA)) return SAVANNA;
            if (BiomeDictionary.isBiomeOfType(biome, Type.CONIFEROUS)) return TAIGA;
            return PLAINS;
        }
    }

    private static final class VillageBlockConverter extends BlockStateConverter {
        static final VillageBlockConverter INSTANCE = new VillageBlockConverter();

        @Override
        public Block getBlockFromNamespace(String name, Map<String, String> properties) {
            if ("minecraft:air".equals(name) || "minecraft:cave_air".equals(name) || "minecraft:jigsaw".equals(name)) {
                return Blocks.air;
            }
            if ("minecraft:structure_void".equals(name)) {
                return null;
            }
            if ("minecraft:bell".equals(name) && ModBlocks.BELL.isEnabled()) return ModBlocks.BELL.get();
            if ("minecraft:campfire".equals(name) && ModBlocks.CAMPFIRE.isEnabled()) return ModBlocks.CAMPFIRE.get();
            if ("minecraft:lectern".equals(name) && ModBlocks.LECTERN.isEnabled()) return ModBlocks.LECTERN.get();
            if ("minecraft:grindstone".equals(name) && ModBlocks.GRINDSTONE.isEnabled()) return ModBlocks.GRINDSTONE.get();
            if ("minecraft:barrel".equals(name) && ModBlocks.BARREL.isEnabled()) return ModBlocks.BARREL.get();
            if ("minecraft:smoker".equals(name) && ModBlocks.SMOKER.isEnabled()) return ModBlocks.SMOKER.get();
            if ("minecraft:blast_furnace".equals(name) && ModBlocks.BLAST_FURNACE.isEnabled()) return ModBlocks.BLAST_FURNACE.get();
            if ("minecraft:composter".equals(name) && ModBlocks.COMPOSTER.isEnabled()) return ModBlocks.COMPOSTER.get();
            if ("minecraft:cartography_table".equals(name) && ModBlocks.CARTOGRAPHY_TABLE.isEnabled()) return ModBlocks.CARTOGRAPHY_TABLE.get();
            if ("minecraft:fletching_table".equals(name) && ModBlocks.FLETCHING_TABLE.isEnabled()) return ModBlocks.FLETCHING_TABLE.get();
            if ("minecraft:loom".equals(name) && ModBlocks.LOOM.isEnabled()) return ModBlocks.LOOM.get();
            if ("minecraft:stonecutter".equals(name) && ModBlocks.STONECUTTER.isEnabled()) return ModBlocks.STONECUTTER.get();
            if ("minecraft:lantern".equals(name) && ModBlocks.LANTERN.isEnabled()) return ModBlocks.LANTERN.get();
            if ("minecraft:smooth_stone".equals(name) && ModBlocks.SMOOTH_STONE.isEnabled()) return ModBlocks.SMOOTH_STONE.get();
            if (("minecraft:dirt_path".equals(name) || "minecraft:grass_path".equals(name)) && ModBlocks.GRASS_PATH.isEnabled()) return ModBlocks.GRASS_PATH.get();
            if ("minecraft:stripped_oak_log".equals(name) || "minecraft:stripped_spruce_log".equals(name)
                    || "minecraft:stripped_birch_log".equals(name) || "minecraft:stripped_jungle_log".equals(name)) {
                return ModBlocks.LOG_STRIPPED.isEnabled() ? ModBlocks.LOG_STRIPPED.get() : Blocks.log;
            }
            if ("minecraft:stripped_acacia_log".equals(name) || "minecraft:stripped_dark_oak_log".equals(name)) {
                return ModBlocks.LOG2_STRIPPED.isEnabled() ? ModBlocks.LOG2_STRIPPED.get() : Blocks.log2;
            }
            return super.getBlockFromNamespace(name, properties);
        }
    }

    private static final Map<VillageBiome, NBTStructure[]> CENTERS = new EnumMap<>(VillageBiome.class);
    private static final Map<VillageBiome, NBTStructure[]> HOUSES = new EnumMap<>(VillageBiome.class);
    private static final Map<VillageBiome, NBTStructure> LAMPS = new EnumMap<>(VillageBiome.class);
    private static boolean registered;

    public static void registerStructurePieces() {
        if (!registered) {
            MapGenStructureIO.registerStructure(Start.class, "ModernVillage");
            MapGenStructureIO.func_143031_a(ModernVillagePiece.class, "MVP");
            registered = true;
        }
    }

    private static NBTStructure load(String path) {
        return new NBTStructure(path, VillageBlockConverter.INSTANCE);
    }

    private static synchronized void ensureLoaded(VillageBiome vb) {
        if (CENTERS.containsKey(vb)) {
            return;
        }
        String f = vb.folder;
        switch (vb) {
            case DESERT:
                CENTERS.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/desert/town_centers/desert_meeting_point_1.nbt"),
                    load("/data/minecraft/structure/village/desert/town_centers/desert_meeting_point_2.nbt"),
                    load("/data/minecraft/structure/village/desert/town_centers/desert_meeting_point_3.nbt")
                });
                HOUSES.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/desert/houses/desert_small_house_1.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_small_house_2.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_small_house_3.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_medium_house_1.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_armorer_1.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_butcher_shop_1.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_library_1.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_temple_1.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_farm_1.nbt"),
                    load("/data/minecraft/structure/village/desert/houses/desert_weaponsmith_1.nbt")
                });
                LAMPS.put(vb, load("/data/minecraft/structure/village/desert/desert_lamp_1.nbt"));
                break;
            case SAVANNA:
                CENTERS.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/savanna/town_centers/savanna_meeting_point_1.nbt"),
                    load("/data/minecraft/structure/village/savanna/town_centers/savanna_meeting_point_2.nbt"),
                    load("/data/minecraft/structure/village/savanna/town_centers/savanna_meeting_point_3.nbt")
                });
                HOUSES.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/savanna/houses/savanna_small_house_1.nbt"),
                    load("/data/minecraft/structure/village/savanna/houses/savanna_small_house_2.nbt"),
                    load("/data/minecraft/structure/village/savanna/houses/savanna_medium_house_1.nbt"),
                    load("/data/minecraft/structure/village/savanna/houses/savanna_armorer_1.nbt"),
                    load("/data/minecraft/structure/village/savanna/houses/savanna_butcher_shop_1.nbt"),
                    load("/data/minecraft/structure/village/savanna/houses/savanna_library_1.nbt"),
                    load("/data/minecraft/structure/village/savanna/houses/savanna_temple_1.nbt"),
                    load("/data/minecraft/structure/village/savanna/houses/savanna_large_farm_1.nbt"),
                    load("/data/minecraft/structure/village/savanna/houses/savanna_weaponsmith_1.nbt")
                });
                LAMPS.put(vb, load("/data/minecraft/structure/village/savanna/savanna_lamp_post_01.nbt"));
                break;
            case SNOWY:
                CENTERS.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/snowy/town_centers/snowy_meeting_point_1.nbt"),
                    load("/data/minecraft/structure/village/snowy/town_centers/snowy_meeting_point_2.nbt"),
                    load("/data/minecraft/structure/village/snowy/town_centers/snowy_meeting_point_3.nbt")
                });
                HOUSES.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/snowy/houses/snowy_small_house_1.nbt"),
                    load("/data/minecraft/structure/village/snowy/houses/snowy_small_house_2.nbt"),
                    load("/data/minecraft/structure/village/snowy/houses/snowy_medium_house_1.nbt"),
                    load("/data/minecraft/structure/village/snowy/houses/snowy_armorer_house_1.nbt"),
                    load("/data/minecraft/structure/village/snowy/houses/snowy_butcher_shop_1.nbt"),
                    load("/data/minecraft/structure/village/snowy/houses/snowy_library_1.nbt"),
                    load("/data/minecraft/structure/village/snowy/houses/snowy_temple_1.nbt"),
                    load("/data/minecraft/structure/village/snowy/houses/snowy_farm_1.nbt"),
                    load("/data/minecraft/structure/village/snowy/houses/snowy_weapon_smith_1.nbt")
                });
                LAMPS.put(vb, load("/data/minecraft/structure/village/snowy/snowy_lamp_post_01.nbt"));
                break;
            case TAIGA:
                CENTERS.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/taiga/town_centers/taiga_meeting_point_1.nbt"),
                    load("/data/minecraft/structure/village/taiga/town_centers/taiga_meeting_point_2.nbt")
                });
                HOUSES.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/taiga/houses/taiga_small_house_1.nbt"),
                    load("/data/minecraft/structure/village/taiga/houses/taiga_small_house_2.nbt"),
                    load("/data/minecraft/structure/village/taiga/houses/taiga_medium_house_1.nbt"),
                    load("/data/minecraft/structure/village/taiga/houses/taiga_armorer_house_1.nbt"),
                    load("/data/minecraft/structure/village/taiga/houses/taiga_butcher_shop_1.nbt"),
                    load("/data/minecraft/structure/village/taiga/houses/taiga_library_1.nbt"),
                    load("/data/minecraft/structure/village/taiga/houses/taiga_temple_1.nbt"),
                    load("/data/minecraft/structure/village/taiga/houses/taiga_small_farm_1.nbt"),
                    load("/data/minecraft/structure/village/taiga/houses/taiga_weaponsmith_1.nbt")
                });
                LAMPS.put(vb, load("/data/minecraft/structure/village/taiga/taiga_lamp_post_1.nbt"));
                break;
            case PLAINS:
            default:
                CENTERS.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/plains/town_centers/plains_meeting_point_1.nbt"),
                    load("/data/minecraft/structure/village/plains/town_centers/plains_meeting_point_2.nbt"),
                    load("/data/minecraft/structure/village/plains/town_centers/plains_meeting_point_3.nbt"),
                    load("/data/minecraft/structure/village/plains/town_centers/plains_fountain_01.nbt")
                });
                HOUSES.put(vb, new NBTStructure[]{
                    load("/data/minecraft/structure/village/plains/houses/plains_small_house_1.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_small_house_2.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_small_house_3.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_medium_house_1.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_armorer_house_1.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_butcher_shop_1.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_library_1.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_temple_3.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_large_farm_1.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_weaponsmith_1.nbt"),
                    load("/data/minecraft/structure/village/plains/houses/plains_cartographer_1.nbt")
                });
                LAMPS.put(vb, load("/data/minecraft/structure/village/plains/plains_lamp_1.nbt"));
                break;
        }
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        return new Start(this.worldObj, this.rand, chunkX, chunkZ);
    }

    public static class Start extends StructureStart {
        public Start() {
        }

        @SuppressWarnings("unchecked")
        public Start(World world, Random rand, int chunkX, int chunkZ) {
            super(chunkX, chunkZ);
            registerStructurePieces();
            int cx = (chunkX << 4) + 8;
            int cz = (chunkZ << 4) + 8;
            VillageBiome vb = VillageBiome.fromBiome(world.getBiomeGenForCoords(cx, cz));
            ensureLoaded(vb);

            NBTStructure[] centers = CENTERS.get(vb);
            NBTStructure[] houses = HOUSES.get(vb);
            NBTStructure center = centers[rand.nextInt(centers.length)];

            // Town Center at (cx, cz)
            this.components.add(new ModernVillagePiece(vb, 0, rand.nextInt(centers.length), cx, cz, 0, true));

            // Arrange 8 houses in a neat town ring around the center
            int[][] offsets = {
                {-22, 0, 3}, {22, 0, 2}, {0, -22, 1}, {0, 22, 0},
                {-20, -20, 3}, {20, -20, 2}, {-20, 20, 3}, {20, 20, 2}
            };
            for (int[] off : offsets) {
                if (rand.nextInt(5) != 0) {
                    int idx = rand.nextInt(houses.length);
                    this.components.add(new ModernVillagePiece(vb, 1, idx, cx + off[0], cz + off[1], off[2], false));
                }
            }
            // Add 2 lamp posts near center
            this.components.add(new ModernVillagePiece(vb, 2, 0, cx - 8, cz - 8, 0, false));
            this.components.add(new ModernVillagePiece(vb, 2, 0, cx + 8, cz + 8, 0, false));

            this.updateBoundingBox();
        }

        @Override
        public boolean isSizeableStructure() {
            return true;
        }
    }

    public static class ModernVillagePiece extends StructureComponent {
        private VillageBiome biome = VillageBiome.PLAINS;
        private int kind; // 0 = center, 1 = house, 2 = lamp
        private int index;
        private int px;
        private int pz;
        private int dir;
        private boolean isCenter;
        private boolean placed;

        public ModernVillagePiece() {
        }

        public ModernVillagePiece(VillageBiome biome, int kind, int index, int px, int pz, int dir, boolean isCenter) {
            super(0);
            this.biome = biome;
            this.kind = kind;
            this.index = index;
            this.px = px;
            this.pz = pz;
            this.dir = dir;
            this.isCenter = isCenter;
            this.coordBaseMode = dir;
            this.boundingBox = new StructureBoundingBox(px - 12, 1, pz - 12, px + 12, 250, pz + 12);
        }

        @Override
        protected void func_143012_a(NBTTagCompound nbt) {
            nbt.setString("VB", this.biome.name());
            nbt.setInteger("Kind", this.kind);
            nbt.setInteger("Idx", this.index);
            nbt.setInteger("PX", this.px);
            nbt.setInteger("PZ", this.pz);
            nbt.setInteger("Dir", this.dir);
            nbt.setBoolean("Center", this.isCenter);
            nbt.setBoolean("Placed", this.placed);
        }

        @Override
        protected void func_143011_b(NBTTagCompound nbt) {
            this.biome = VillageBiome.valueOf(nbt.getString("VB"));
            this.kind = nbt.getInteger("Kind");
            this.index = nbt.getInteger("Idx");
            this.px = nbt.getInteger("PX");
            this.pz = nbt.getInteger("PZ");
            this.dir = nbt.getInteger("Dir");
            this.isCenter = nbt.getBoolean("Center");
            this.placed = nbt.getBoolean("Placed");
        }

        @Override
        public boolean addComponentParts(World world, Random rand, StructureBoundingBox bb) {
            if (this.placed || world.isRemote) {
                return true;
            }
            // Wait until the center chunk of this piece is within bb
            if (!bb.isVecInside(this.px, 64, this.pz)) {
                return true;
            }
            this.placed = true;
            ensureLoaded(this.biome);

            NBTStructure struct;
            if (this.kind == 0) {
                NBTStructure[] arr = CENTERS.get(this.biome);
                struct = arr[this.index % arr.length];
            } else if (this.kind == 2) {
                struct = LAMPS.get(this.biome);
            } else {
                NBTStructure[] arr = HOUSES.get(this.biome);
                struct = arr[this.index % arr.length];
            }

            int groundY = world.getTopSolidOrLiquidBlock(this.px, this.pz);
            if (groundY < 62) {
                return true; // Skip buildings over deep water
            }

            ForgeDirection facing = struct.getFacingFromInt(this.dir);
            int sx = struct.getSize(facing).getX();
            int sz = struct.getSize(facing).getZ();
            int ox = this.px - sx / 2;
            int oz = this.pz - sz / 2;

            // Level terrain foundation under building
            Block fill = (this.biome == VillageBiome.DESERT) ? Blocks.sandstone : Blocks.dirt;
            Block top = (this.biome == VillageBiome.DESERT) ? Blocks.sand : (this.biome == VillageBiome.TAIGA ? Blocks.grass : Blocks.grass);
            for (int dx = 0; dx < sx; dx++) {
                for (int dz = 0; dz < sz; dz++) {
                    int wx = ox + dx;
                    int wz = oz + dz;
                    for (int y = groundY - 1; y >= groundY - 8 && y > 4; y--) {
                        if (!world.getBlock(wx, y, wz).getMaterial().isSolid()) {
                            world.setBlock(wx, y, wz, (y == groundY - 1) ? top : fill, 0, 2);
                        } else {
                            break;
                        }
                    }
                    for (int y = groundY + 1; y <= groundY + 10; y++) {
                        world.setBlockToAir(wx, y, wz);
                    }
                }
            }

            struct.placeStructure(world, rand, ox, groundY, oz, facing);

            // Spawn villagers & iron golem
            if (this.kind == 0) {
                EntityIronGolem golem = new EntityIronGolem(world);
                golem.setPlayerCreated(false);
                golem.setLocationAndAngles(this.px + 0.5D, groundY + 1.5D, this.pz + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
                world.spawnEntityInWorld(golem);
                // Path ring around center
                Block pathBlock = (this.biome == VillageBiome.DESERT) ? Blocks.sandstone : (ModBlocks.GRASS_PATH.isEnabled() ? ModBlocks.GRASS_PATH.get() : Blocks.gravel);
                for (int r = -18; r <= 18; r++) {
                    setPathIfGround(world, this.px + r, this.pz, pathBlock);
                    setPathIfGround(world, this.px, this.pz + r, pathBlock);
                }
            }
            if (this.kind != 2) {
                int count = this.isCenter ? 2 : 1;
                for (int i = 0; i < count; i++) {
                    EntityVillager villager = new EntityVillager(world, rand.nextInt(5));
                    villager.setLocationAndAngles(this.px + 0.5D, groundY + 1.5D, this.pz + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
                    world.spawnEntityInWorld(villager);
                }
            }
            return true;
        }

        private void setPathIfGround(World world, int x, int z, Block pathBlock) {
            int y = world.getTopSolidOrLiquidBlock(x, z) - 1;
            Block b = world.getBlock(x, y, z);
            if (b == Blocks.grass || b == Blocks.sand || b == Blocks.dirt) {
                world.setBlock(x, y, z, pathBlock, 0, 2);
            }
        }
    }
}
