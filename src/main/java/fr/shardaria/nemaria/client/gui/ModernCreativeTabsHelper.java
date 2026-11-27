package fr.shardaria.nemaria.client.gui;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockMushroom;
import net.minecraft.block.BlockOre;
import net.minecraft.block.BlockPressurePlate;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBoat;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.ModItems;
import fr.shardaria.nemaria.blocks.BaseDoor;
import fr.shardaria.nemaria.blocks.BaseFlower;
import fr.shardaria.nemaria.blocks.BaseLeaves;
import fr.shardaria.nemaria.blocks.BaseLog;
import fr.shardaria.nemaria.blocks.BaseSlab;
import fr.shardaria.nemaria.blocks.BaseTrapdoor;
import fr.shardaria.nemaria.blocks.BaseWall;
import fr.shardaria.nemaria.blocks.BlockDyedBed;
import fr.shardaria.nemaria.blocks.BlockGlazedTerracotta;
import fr.shardaria.nemaria.blocks.BlockLantern;
import fr.shardaria.nemaria.blocks.BlockModernSapling;
import fr.shardaria.nemaria.blocks.BlockWoodButton;
import fr.shardaria.nemaria.blocks.BlockWoodFence;
import fr.shardaria.nemaria.blocks.BlockWoodFenceGate;
import fr.shardaria.nemaria.blocks.BlockWoodPressurePlate;
import fr.shardaria.nemaria.blocks.ores.BaseDeepslateOre;
import fr.shardaria.nemaria.items.ItemArmorStand;
import fr.shardaria.nemaria.items.ItemArrowTipped;
import fr.shardaria.nemaria.items.ItemEndCrystal;
import fr.shardaria.nemaria.items.ItemNemariaRecord;
import fr.shardaria.nemaria.items.ItemGoatHorn;
import fr.shardaria.nemaria.items.ItemLingeringPotion;
import fr.shardaria.nemaria.items.ItemNewBoat;
import fr.shardaria.nemaria.items.ItemSpectralArrow;
import fr.shardaria.nemaria.items.ItemWoodSign;
import fr.shardaria.nemaria.items.equipment.ItemArmorElytra;
import fr.shardaria.nemaria.items.equipment.ItemEFRArmour;
import fr.shardaria.nemaria.items.equipment.ItemEFRSword;

public final class ModernCreativeTabsHelper {

    public static final int TAB_BUILDING = 0;
    public static final int TAB_COLORED = 1;
    public static final int TAB_NATURAL = 2;
    public static final int TAB_FUNCTIONAL = 3;
    public static final int TAB_REDSTONE = 4;
    public static final int TAB_TOOLS = 6;
    public static final int TAB_COMBAT = 7;
    public static final int TAB_FOOD = 8;
    public static final int TAB_INGREDIENTS = 9;
    public static final int TAB_SPAWN_EGGS = 10;

    private ModernCreativeTabsHelper() {}

    public static String getModernLabel(int tabIndex) {
        switch (tabIndex) {
            case TAB_BUILDING:
                return "itemGroup.buildingBlocks";
            case TAB_COLORED:
                return "itemGroup.coloredBlocks";
            case TAB_NATURAL:
                return "itemGroup.natural";
            case TAB_FUNCTIONAL:
                return "itemGroup.functional";
            case TAB_REDSTONE:
                return "itemGroup.redstone";
            case TAB_TOOLS:
                return "itemGroup.tools";
            case TAB_COMBAT:
                return "itemGroup.combat";
            case TAB_FOOD:
                return "itemGroup.food";
            case TAB_INGREDIENTS:
                return "itemGroup.ingredients";
            case TAB_SPAWN_EGGS:
                return "itemGroup.spawnEggs";
            default:
                return null;
        }
    }

    public static ItemStack getModernIcon(int tabIndex) {
        switch (tabIndex) {
            case TAB_BUILDING:
                return new ItemStack(Blocks.brick_block);
            case TAB_COLORED:
                return new ItemStack(Blocks.wool, 1, 14);
            case TAB_NATURAL:
                return new ItemStack(Blocks.grass);
            case TAB_FUNCTIONAL:
                return new ItemStack(Items.sign);
            case TAB_REDSTONE:
                return new ItemStack(Items.redstone);
            case TAB_TOOLS:
                return new ItemStack(Items.diamond_pickaxe);
            case TAB_COMBAT:
                return new ItemStack(Items.diamond_sword);
            case TAB_FOOD:
                return new ItemStack(Items.apple);
            case TAB_INGREDIENTS:
                return new ItemStack(Items.iron_ingot);
            case TAB_SPAWN_EGGS:
                return new ItemStack(Items.spawn_egg, 1, 50);
            default:
                return null;
        }
    }

    public static boolean populateTab(CreativeTabs tab, List<ItemStack> out) {
        int tabIndex = tab.getTabIndex();
        if (tabIndex == 5 || tabIndex == 11 || tabIndex > 11) {
            return false;
        }

        for (Object obj : Item.itemRegistry) {
            Item item = (Item) obj;
            if (item == null || item.getCreativeTab() == null) {
                continue;
            }
            if (classifyItem(item) == tabIndex) {
                item.getSubItems(item, item.getCreativeTab(), out);
            }
        }

        if (tabIndex == TAB_INGREDIENTS) {
            tab.addEnchantmentBooksToList(out, EnumEnchantmentType.values());
        }
        return true;
    }

    private static int classifyItem(Item item) {
        if (item instanceof ItemMonsterPlacer) {
            return TAB_SPAWN_EGGS;
        }
        if (item instanceof ItemArmorElytra) {
            return TAB_TOOLS;
        }
        if (item instanceof ItemSword || item instanceof ItemEFRSword
            || item instanceof ItemBow
            || item instanceof ItemArmor
            || item instanceof ItemEFRArmour
            || item == Items.arrow
            || item instanceof ItemSpectralArrow
            || item instanceof ItemArrowTipped
            || item == Items.snowball
            || item == Items.egg
            || item == Items.fire_charge
            || (ModItems.TOTEM_OF_UNDYING.isEnabled() && item == ModItems.TOTEM_OF_UNDYING.get())) {
            return TAB_COMBAT;
        }
        if (item instanceof ItemTool || item instanceof ItemHoe
            || item instanceof ItemShears
            || item instanceof ItemFishingRod
            || item instanceof ItemBucket
            || item instanceof ItemMinecart
            || item instanceof ItemBoat
            || item instanceof ItemNewBoat
            || item instanceof fr.shardaria.nemaria.items.ItemFishBucket
            || item instanceof ItemRecord
            || item instanceof ItemNemariaRecord
            || item instanceof ItemGoatHorn
            || item == Items.flint_and_steel
            || item == Items.compass
            || item == Items.clock
            || item == Items.lead
            || item == Items.name_tag
            || item == Items.saddle
            || item == Items.iron_horse_armor
            || item == Items.golden_horse_armor
            || item == Items.diamond_horse_armor
            || item == Items.map
            || item == Items.writable_book
            || item == Items.written_book) {
            return TAB_TOOLS;
        }
        if (item instanceof ItemFood || item instanceof ItemSoup
            || item instanceof ItemPotion
            || item instanceof ItemLingeringPotion
            || item == Items.cake
            || item == Items.milk_bucket) {
            return TAB_FOOD;
        }
        if (ModBlocks.BANNER.isEnabled() && item == ModBlocks.BANNER.getItem()) {
            return TAB_COLORED;
        }
        if (item instanceof ItemArmorStand || item instanceof ItemEndCrystal
            || item instanceof ItemWoodSign
            || item == Items.sign
            || item == Items.bed
            || item == Items.painting
            || item == Items.item_frame
            || item == Items.flower_pot
            || item == Items.skull
            || item == Items.cauldron
            || item == Items.brewing_stand) {
            return TAB_FUNCTIONAL;
        }
        if (item == Items.redstone || item == Items.repeater || item == Items.comparator) {
            return TAB_REDSTONE;
        }
        if (item instanceof ItemSeeds || item == Items.reeds
            || item instanceof fr.shardaria.nemaria.items.ItemOceanPlant
            || (ModItems.BEETROOT_SEEDS.isEnabled() && item == ModItems.BEETROOT_SEEDS.get())
            || (ModItems.BAMBOO.isEnabled() && item == ModItems.BAMBOO.get())) {
            return TAB_NATURAL;
        }
        if (item == Items.wooden_door || item == Items.iron_door) {
            return TAB_BUILDING;
        }

        Block block = Block.getBlockFromItem(item);
        if (block != null && block != Blocks.air) {
            return classifyBlock(block);
        }

        if (item == Items.coal || item == Items.iron_ingot
            || item == Items.gold_ingot
            || item == Items.diamond
            || item == Items.emerald
            || item == Items.quartz
            || item == Items.gold_nugget
            || item == Items.clay_ball
            || item == Items.brick
            || item == Items.netherbrick
            || item == Items.flint
            || item == Items.wheat
            || item == Items.string
            || item == Items.feather
            || item == Items.gunpowder
            || item == Items.glowstone_dust
            || item == Items.leather
            || item == Items.dye
            || item == Items.sugar
            || item == Items.blaze_rod
            || item == Items.blaze_powder
            || item == Items.ghast_tear
            || item == Items.magma_cream
            || item == Items.fermented_spider_eye
            || item == Items.spider_eye
            || item == Items.nether_wart
            || item == Items.speckled_melon
            || item == Items.slime_ball
            || item == Items.ender_pearl
            || item == Items.ender_eye
            || item == Items.glass_bottle
            || item == Items.experience_bottle
            || item == Items.paper
            || item == Items.book
            || item == Items.bone
            || item == Items.bowl
            || item == Items.stick
            || item == Items.firework_charge
            || item == Items.enchanted_book) {
            return TAB_INGREDIENTS;
        }

        return mapFallbackTab(item.getCreativeTab());
    }

    private static int classifyBlock(Block block) {
        if (block == Blocks.wool || block == Blocks.stained_hardened_clay
            || block == Blocks.hardened_clay
            || block == Blocks.stained_glass
            || block == Blocks.stained_glass_pane
            || block == Blocks.carpet
            || block instanceof BlockDyedBed
            || block instanceof BlockGlazedTerracotta
            || (ModBlocks.CONCRETE.isEnabled() && block == ModBlocks.CONCRETE.get())
            || (ModBlocks.CONCRETE_POWDER.isEnabled() && block == ModBlocks.CONCRETE_POWDER.get())
            || (ModBlocks.SHULKER_BOX.isEnabled() && block == ModBlocks.SHULKER_BOX.get())
            || (ModBlocks.TINTED_GLASS.isEnabled() && block == ModBlocks.TINTED_GLASS.get())) {
            return TAB_COLORED;
        }
        if (block == Blocks.redstone_torch || block == Blocks.redstone_block
            || block == Blocks.lever
            || block == Blocks.stone_button
            || block == Blocks.wooden_button
            || block instanceof BlockButton
            || block instanceof BlockWoodButton
            || block == Blocks.stone_pressure_plate
            || block == Blocks.wooden_pressure_plate
            || block instanceof BlockPressurePlate
            || block instanceof BlockWoodPressurePlate
            || block == Blocks.heavy_weighted_pressure_plate
            || block == Blocks.light_weighted_pressure_plate
            || block == Blocks.piston
            || block == Blocks.sticky_piston
            || (ModBlocks.SLIME.isEnabled() && block == ModBlocks.SLIME.get())
            || (ModBlocks.HONEY_BLOCK.isEnabled() && block == ModBlocks.HONEY_BLOCK.get())
            || (ModBlocks.OBSERVER.isEnabled() && block == ModBlocks.OBSERVER.get())
            || (ModBlocks.TARGET.isEnabled() && block == ModBlocks.TARGET.get())
            || (ModBlocks.LIGHTNING_ROD.isEnabled() && block == ModBlocks.LIGHTNING_ROD.get())
            || block == Blocks.dispenser
            || block == Blocks.dropper
            || block == Blocks.hopper
            || block == Blocks.trapped_chest
            || block == Blocks.tripwire_hook
            || block == Blocks.daylight_detector
            || block == Blocks.redstone_lamp
            || block == Blocks.tnt
            || block == Blocks.noteblock
            || block == Blocks.trapdoor
            || block instanceof BlockTrapDoor
            || block instanceof BaseTrapdoor
            || block instanceof BlockRailBase) {
            return TAB_REDSTONE;
        }
        if (block == Blocks.torch || block == Blocks.glowstone
            || block instanceof BlockLantern
            || block == Blocks.crafting_table
            || block == Blocks.furnace
            || block == Blocks.chest
            || block == Blocks.ender_chest
            || block == Blocks.enchanting_table
            || block == Blocks.anvil
            || block == Blocks.bookshelf
            || block == Blocks.jukebox
            || block == Blocks.ladder
            || block == Blocks.iron_bars
            || block == Blocks.beacon
            || block == Blocks.command_block
            || block == Blocks.mob_spawner
            || (ModBlocks.END_ROD.isEnabled() && block == ModBlocks.END_ROD.get())
            || (ModBlocks.SEA_LANTERN.isEnabled() && block == ModBlocks.SEA_LANTERN.get())
            || (ModBlocks.SOUL_TORCH.isEnabled() && block == ModBlocks.SOUL_TORCH.get())
            || (ModBlocks.BARREL.isEnabled() && block == ModBlocks.BARREL.get())
            || (ModBlocks.SMOKER.isEnabled() && block == ModBlocks.SMOKER.get())
            || (ModBlocks.BLAST_FURNACE.isEnabled() && block == ModBlocks.BLAST_FURNACE.get())
            || (ModBlocks.SMITHING_TABLE.isEnabled() && block == ModBlocks.SMITHING_TABLE.get())
            || (ModBlocks.STONECUTTER.isEnabled() && block == ModBlocks.STONECUTTER.get())
            || (ModBlocks.FLETCHING_TABLE.isEnabled() && block == ModBlocks.FLETCHING_TABLE.get())
            || (ModBlocks.CARTOGRAPHY_TABLE.isEnabled() && block == ModBlocks.CARTOGRAPHY_TABLE.get())
            || (ModBlocks.LOOM.isEnabled() && block == ModBlocks.LOOM.get())
            || (ModBlocks.COMPOSTER.isEnabled() && block == ModBlocks.COMPOSTER.get())
            || (ModBlocks.BEEHIVE.isEnabled() && block == ModBlocks.BEEHIVE.get())
            || (ModBlocks.BEE_NEST.isEnabled() && block == ModBlocks.BEE_NEST.get())
            || (ModBlocks.BREWING_STAND.isEnabled() && block == ModBlocks.BREWING_STAND.get())
            || (ModBlocks.BEACON.isEnabled() && block == ModBlocks.BEACON.get())
            || (ModBlocks.ENCHANTMENT_TABLE.isEnabled() && block == ModBlocks.ENCHANTMENT_TABLE.get())
            || (ModBlocks.ANVIL.isEnabled() && block == ModBlocks.ANVIL.get())
            || block instanceof fr.shardaria.nemaria.blocks.BlockBell
            || block instanceof fr.shardaria.nemaria.blocks.BlockCampfire
            || block instanceof fr.shardaria.nemaria.blocks.BlockGrindstone
            || block instanceof fr.shardaria.nemaria.blocks.BlockLectern) {
            return TAB_FUNCTIONAL;
        }
        if (block == Blocks.grass || block == Blocks.dirt
            || block == Blocks.mycelium
            || block == Blocks.sand
            || block == Blocks.gravel
            || block == Blocks.clay
            || block == Blocks.ice
            || block == Blocks.packed_ice
            || block == Blocks.snow
            || block == Blocks.snow_layer
            || block instanceof BlockOre
            || block instanceof BaseDeepslateOre
            || block instanceof fr.shardaria.nemaria.blocks.BlockKelp
            || block instanceof fr.shardaria.nemaria.blocks.BlockSeagrass
            || block instanceof fr.shardaria.nemaria.blocks.BlockSeaPickle
            || block instanceof fr.shardaria.nemaria.blocks.BlockCoralPlant
            || block == Blocks.obsidian
            || block == Blocks.bedrock
            || block == Blocks.netherrack
            || block == Blocks.soul_sand
            || block == Blocks.end_stone
            || block == Blocks.sponge
            || block instanceof BlockLog
            || block instanceof BaseLog
            || block instanceof BlockLeaves
            || block instanceof BaseLeaves
            || block instanceof BlockSapling
            || block instanceof BlockModernSapling
            || block instanceof BlockFlower
            || block instanceof BaseFlower
            || block instanceof BlockTallGrass
            || block instanceof BlockDoublePlant
            || block == Blocks.vine
            || block == Blocks.waterlily
            || block instanceof BlockMushroom
            || block == Blocks.cactus
            || block == Blocks.pumpkin
            || block == Blocks.melon_block
            || block == Blocks.brown_mushroom_block
            || block == Blocks.red_mushroom_block
            || block == Blocks.web
            || block == Blocks.deadbush
            || (ModBlocks.COARSE_DIRT.isEnabled() && block == ModBlocks.COARSE_DIRT.get())
            || (ModBlocks.GRASS_PATH.isEnabled() && block == ModBlocks.GRASS_PATH.get())
            || (ModBlocks.SPONGE.isEnabled() && block == ModBlocks.SPONGE.get())
            || (ModBlocks.CHORUS_PLANT.isEnabled() && block == ModBlocks.CHORUS_PLANT.get())
            || (ModBlocks.CHORUS_FLOWER.isEnabled() && block == ModBlocks.CHORUS_FLOWER.get())
            || (ModBlocks.DEEPSLATE.isEnabled() && block == ModBlocks.DEEPSLATE.get())
            || (ModBlocks.TUFF.isEnabled() && block == ModBlocks.TUFF.get())
            || (ModBlocks.CALCITE.isEnabled() && block == ModBlocks.CALCITE.get())
            || (ModBlocks.DRIPSTONE_BLOCK.isEnabled() && block == ModBlocks.DRIPSTONE_BLOCK.get())
            || (ModBlocks.POINTED_DRIPSTONE.isEnabled() && block == ModBlocks.POINTED_DRIPSTONE.get())
            || (ModBlocks.MUD.isEnabled() && block == ModBlocks.MUD.get())
            || (ModBlocks.MOSS_BLOCK.isEnabled() && block == ModBlocks.MOSS_BLOCK.get())
            || (ModBlocks.MOSS_CARPET.isEnabled() && block == ModBlocks.MOSS_CARPET.get())
            || (ModBlocks.AZALEA.isEnabled() && block == ModBlocks.AZALEA.get())
            || (ModBlocks.MANGROVE_ROOTS.isEnabled() && block == ModBlocks.MANGROVE_ROOTS.get())
            || (ModBlocks.MUDDY_MANGROVE_ROOTS.isEnabled() && block == ModBlocks.MUDDY_MANGROVE_ROOTS.get())
            || (ModBlocks.PINK_PETALS.isEnabled() && block == ModBlocks.PINK_PETALS.get())
            || (ModBlocks.GLOW_LICHEN.isEnabled() && block == ModBlocks.GLOW_LICHEN.get())
            || (ModBlocks.COPPER_ORE.isEnabled() && block == ModBlocks.COPPER_ORE.get())
            || (ModBlocks.DEEPSLATE_COPPER_ORE.isEnabled() && block == ModBlocks.DEEPSLATE_COPPER_ORE.get())
            || (ModBlocks.NETHER_GOLD_ORE.isEnabled() && block == ModBlocks.NETHER_GOLD_ORE.get())
            || (ModBlocks.ANCIENT_DEBRIS.isEnabled() && block == ModBlocks.ANCIENT_DEBRIS.get())
            || (ModBlocks.AMETHYST_BLOCK.isEnabled() && block == ModBlocks.AMETHYST_BLOCK.get())
            || (ModBlocks.BUDDING_AMETHYST.isEnabled() && block == ModBlocks.BUDDING_AMETHYST.get())
            || (ModBlocks.AMETHYST_CLUSTER_1.isEnabled() && block == ModBlocks.AMETHYST_CLUSTER_1.get())
            || (ModBlocks.AMETHYST_CLUSTER_2.isEnabled() && block == ModBlocks.AMETHYST_CLUSTER_2.get())) {
            return TAB_NATURAL;
        }
        if (block == Blocks.stone
            || block == Blocks.cobblestone
            || block == Blocks.mossy_cobblestone
            || block == Blocks.stonebrick
            || block == Blocks.brick_block
            || block == Blocks.nether_brick
            || block == Blocks.sandstone
            || block == Blocks.planks
            || block instanceof BlockSlab
            || block instanceof BaseSlab
            || block instanceof BlockStairs
            || block instanceof BlockFence
            || block instanceof BlockWoodFence
            || block instanceof BlockFenceGate
            || block instanceof BlockWoodFenceGate
            || block instanceof BlockDoor
            || block instanceof BaseDoor
            || block instanceof BlockWall
            || block instanceof BaseWall
            || block == Blocks.iron_block
            || block == Blocks.gold_block
            || block == Blocks.diamond_block
            || block == Blocks.emerald_block
            || block == Blocks.lapis_block
            || block == Blocks.coal_block
            || block == Blocks.quartz_block
            || block == Blocks.glass
            || block == Blocks.glass_pane
            || block == Blocks.hay_block
            || block == Blocks.lit_pumpkin) {
            return TAB_BUILDING;
        }

        Item item = Item.getItemFromBlock(block);
        return item != null && item.getCreativeTab() != null ? mapFallbackTab(item.getCreativeTab()) : TAB_BUILDING;
    }

    private static int mapFallbackTab(CreativeTabs tab) {
        if (tab == CreativeTabs.tabBlock) return TAB_BUILDING;
        if (tab == CreativeTabs.tabDecorations) return TAB_FUNCTIONAL;
        if (tab == CreativeTabs.tabRedstone) return TAB_REDSTONE;
        if (tab == CreativeTabs.tabTransport) return TAB_TOOLS;
        if (tab == CreativeTabs.tabFood) return TAB_FOOD;
        if (tab == CreativeTabs.tabTools) return TAB_TOOLS;
        if (tab == CreativeTabs.tabCombat) return TAB_COMBAT;
        if (tab == CreativeTabs.tabBrewing) return TAB_FOOD;
        if (tab == CreativeTabs.tabMaterials) return TAB_INGREDIENTS;
        return TAB_INGREDIENTS;
    }
}
