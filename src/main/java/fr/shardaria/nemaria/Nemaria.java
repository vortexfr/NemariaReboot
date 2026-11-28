package fr.shardaria.nemaria;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms.IMCEvent;
import cpw.mods.fml.common.event.FMLInterModComms.IMCMessage;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import fr.shardaria.nemaria.api.BeePlantRegistry;
import fr.shardaria.nemaria.api.BrewingFuelRegistry;
import fr.shardaria.nemaria.api.CompostingRegistry;
import fr.shardaria.nemaria.api.DeepslateOreRegistry;
import fr.shardaria.nemaria.api.DripOperationRegistry;
import fr.shardaria.nemaria.api.PistonBehaviorRegistry;
import fr.shardaria.nemaria.api.RawOreRegistry;
import fr.shardaria.nemaria.api.StrippedLogRegistry;
import fr.shardaria.nemaria.client.BuiltInResourcePack;
import fr.shardaria.nemaria.client.DynamicSoundsResourcePack;
import fr.shardaria.nemaria.client.GrayscaleWaterResourcePack;
import fr.shardaria.nemaria.client.sound.ModSounds;
import fr.shardaria.nemaria.command.CommandFill;
import fr.shardaria.nemaria.command.CommandLocateEndCity;
import fr.shardaria.nemaria.command.CommandTitle;
import fr.shardaria.nemaria.command.CommandWorldBorder;
import fr.shardaria.nemaria.network.PacketTitle;
import fr.shardaria.nemaria.configuration.ConfigBase;
import fr.shardaria.nemaria.configuration.configs.ConfigBlocksItems;
import fr.shardaria.nemaria.configuration.configs.ConfigExperiments;
import fr.shardaria.nemaria.configuration.configs.ConfigFunctions;
import fr.shardaria.nemaria.configuration.configs.ConfigSounds;
import fr.shardaria.nemaria.core.handlers.RegistryIterateEventHandler;
import fr.shardaria.nemaria.core.handlers.WorldEventHandler;
import fr.shardaria.nemaria.core.proxy.CommonProxy;
import fr.shardaria.nemaria.core.utils.IInitAction;
import fr.shardaria.nemaria.entities.ModEntityList;
import fr.shardaria.nemaria.hogutils.HogUtils;
import fr.shardaria.nemaria.items.ItemWoodSign;
import fr.shardaria.nemaria.lib.Reference;
import fr.shardaria.nemaria.network.ArmourStandInteractHandler;
import fr.shardaria.nemaria.network.ArmourStandInteractMessage;
import fr.shardaria.nemaria.network.AttackYawHandler;
import fr.shardaria.nemaria.network.AttackYawMessage;
import fr.shardaria.nemaria.network.BlackHeartParticlesHandler;
import fr.shardaria.nemaria.network.BlackHeartParticlesMessage;
import fr.shardaria.nemaria.network.BoatMoveHandler;
import fr.shardaria.nemaria.network.BoatMoveMessage;
import fr.shardaria.nemaria.network.ChestBoatOpenInventoryHandler;
import fr.shardaria.nemaria.network.ChestBoatOpenInventoryMessage;
import fr.shardaria.nemaria.network.PacketSweepParticles;
import fr.shardaria.nemaria.network.PacketWorldBorder;
import fr.shardaria.nemaria.network.StartElytraFlyingHandler;
import fr.shardaria.nemaria.network.StartElytraFlyingMessage;
import fr.shardaria.nemaria.network.WoodSignOpenHandler;
import fr.shardaria.nemaria.network.WoodSignOpenMessage;
import fr.shardaria.nemaria.potion.ModPotions;
import fr.shardaria.nemaria.recipes.ModRecipes;
import fr.shardaria.nemaria.recipes.ModTagging;
import fr.shardaria.nemaria.recipes.SmithingTableRecipes;
import fr.shardaria.nemaria.core.spectator.SpectatorMode;
import fr.shardaria.nemaria.world.NemariaEarlyWorldGenerator;
import fr.shardaria.nemaria.world.NemariaLateWorldGenerator;
import fr.shardaria.nemaria.world.NemariaLootTables;
import fr.shardaria.nemaria.world.NemariaWorldGenerator;
import fr.shardaria.nemaria.world.end.dimension.DimensionProviderEFREnd;
import fr.shardaria.nemaria.world.end.gen.EndCityPieces;
import fr.shardaria.nemaria.world.end.gen.MapGenEndCity;
import fr.shardaria.nemaria.world.nether.biome.utils.NetherBiomeManager;
import fr.shardaria.nemaria.world.nether.dimension.DimensionProviderEFRNether;
import fr.shardaria.nemaria.world.structure.OceanMonument;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@Mod(
    modid = Nemaria.MODID,
    version = Tags.VERSION,
    name = Nemaria.NAME,
    dependencies = Reference.DEPENDENCIES,
    acceptedMinecraftVersions = "[1.7.10]")
public class Nemaria {

    public static final String MODID = "nemaria";
    public static final String NAME = "Nemaria";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static Nemaria instance;

    @SidedProxy(
        clientSide = "fr.shardaria.nemaria.core.proxy.ClientProxy",
        serverSide = "fr.shardaria.nemaria.core.proxy.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper networkWrapper;

    public static CreativeTabs creativeTabItems = CreativeTabs.tabMisc;

    public static CreativeTabs creativeTabBlocks = CreativeTabs.tabBlock;

    static final String NETHER_FORTRESS = "netherFortress";
    private static Field fortressWeightedField;

    @Mod.EventHandler
    public void onConstruction(FMLConstructionEvent event) {
        HogUtils.instance.onConstructing(event);

        ConfigBase.onConstructing();

        FMLCommonHandler.instance().bus().register(RegistryIterateEventHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(RegistryIterateEventHandler.INSTANCE);

        ModTagging.registerEarlyHogTags();
    }

    @Mod.EventHandler
    @SuppressWarnings("unchecked")
    public void preInit(FMLPreInitializationEvent event) {
        HogUtils.instance.preInit(event);
        try {
            Field chestInfo = ChestGenHooks.class.getDeclaredField("chestInfo");
            chestInfo.setAccessible(true);
            if (!((HashMap<String, ChestGenHooks>) chestInfo.get(null)).containsKey(NETHER_FORTRESS)) {
                fortressWeightedField = Class.forName("net.minecraft.world.gen.structure.StructureNetherBridgePieces$Piece").getDeclaredField("field_111019_a");
                fortressWeightedField.setAccessible(true);
                ((HashMap<String, ChestGenHooks>) chestInfo.get(null)).put(NETHER_FORTRESS, new ChestGenHooks(NETHER_FORTRESS, (WeightedRandomChestContent[]) fortressWeightedField.get(null), 2, 5));
            }
        } catch (Exception e) {
            System.out.println("Failed to get Nether fortress loot table:");
            e.printStackTrace();
        }

        ModBlocks.init();
        ModItems.init();
        ModEnchantments.init();
        ModPotions.init();
        SpectatorMode.init();

        for (ModBlocks block : ModBlocks.values()) {
            if (block.isEnabled() && block.get() instanceof IInitAction) {
                ((IInitAction) block.get()).preInitAction();
            }
        }
        for (ModItems item : ModItems.values()) {
            if (item.isEnabled() && item.get() instanceof IInitAction) {
                ((IInitAction) item.get()).preInitAction();
            }
        }

        if (event.getSide() == Side.CLIENT) {
            if (ConfigFunctions.enableNewTextures || ConfigFunctions.enableLangReplacements) {
                BuiltInResourcePack.register("vanilla_overrides");
            }

            GrayscaleWaterResourcePack.inject();

            DynamicSoundsResourcePack.inject();
        }

        if (ConfigExperiments.netherDimensionProvider) {
            NetherBiomeManager.init();
        }

        GameRegistry.registerWorldGenerator(NemariaEarlyWorldGenerator.INSTANCE, Integer.MIN_VALUE);
        GameRegistry.registerWorldGenerator(NemariaWorldGenerator.INSTANCE, 0);
        GameRegistry.registerWorldGenerator(NemariaLateWorldGenerator.INSTANCE, Integer.MAX_VALUE);

        OceanMonument.makeMap();

        NetworkRegistry.INSTANCE.registerGuiHandler(instance, proxy);
        networkWrapper = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
        networkWrapper.registerMessage(ArmourStandInteractHandler.class, ArmourStandInteractMessage.class, 0, Side.SERVER);
        networkWrapper.registerMessage(BlackHeartParticlesHandler.class, BlackHeartParticlesMessage.class, 1, Side.CLIENT);
        networkWrapper.registerMessage(WoodSignOpenHandler.class, WoodSignOpenMessage.class, 3, Side.CLIENT);
        networkWrapper.registerMessage(BoatMoveHandler.class, BoatMoveMessage.class, 4, Side.SERVER);
        networkWrapper.registerMessage(ChestBoatOpenInventoryHandler.class, ChestBoatOpenInventoryMessage.class, 5, Side.SERVER);
        networkWrapper.registerMessage(StartElytraFlyingHandler.class, StartElytraFlyingMessage.class, 6, Side.SERVER);
        networkWrapper.registerMessage(AttackYawHandler.class, AttackYawMessage.class, 7, Side.CLIENT);
        networkWrapper.registerMessage(PacketWorldBorder.Handler.class, PacketWorldBorder.class, 8, Side.CLIENT);
        networkWrapper.registerMessage(PacketSweepParticles.Handler.class, PacketSweepParticles.class, 9, Side.CLIENT);
        networkWrapper.registerMessage(PacketTitle.Handler.class, PacketTitle.class, 10, Side.CLIENT);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        HogUtils.instance.init(event);
        for (ModBlocks block : ModBlocks.values()) {
            if (block.isEnabled() && block.get() instanceof IInitAction) {
                ((IInitAction) block.get()).initAction();
            }
        }
        for (ModItems item : ModItems.values()) {
            if (item.isEnabled() && item.get() instanceof IInitAction) {
                ((IInitAction) item.get()).initAction();
            }
        }

        proxy.registerEvents();
        proxy.registerEntities();
        proxy.registerRenderers();

        ConfigBase.init();
    }

    @Mod.EventHandler
    public void processIMCRequests(IMCEvent event) {
        for (IMCMessage message : event.getMessages()) {
            if (message.key.equals("register-brewing-fuel")) {
                NBTTagCompound nbt = message.getNBTValue();
                ItemStack stack = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Fuel"));
                int brews = nbt.getInteger("Brews");
                BrewingFuelRegistry.registerFuel(stack, brews);
            }
        }
    }

    @Mod.EventHandler
    @SuppressWarnings("unchecked")
    public void postInit(FMLPostInitializationEvent event) {
        HogUtils.instance.postInit(event);
        if (ConfigFunctions.enableUpdatedFoodValues) {
            ((ItemFood) Items.carrot).healAmount = 3;
            ((ItemFood) Items.baked_potato).healAmount = 5;
        }

        if (ConfigFunctions.enableUpdatedHarvestLevels) {
            Blocks.packed_ice.setHarvestLevel("pickaxe", 0);
            Blocks.ladder.setHarvestLevel("axe", 0);
            Blocks.melon_block.setHarvestLevel("axe", 0);
        }

        if (ConfigFunctions.enableFloatingTrapDoors) {
            BlockTrapDoor.disableValidation = true;
        }

        Items.blaze_rod.setFull3D();
        Blocks.trapped_chest.setCreativeTab(CreativeTabs.tabRedstone);

        if (ConfigBlocksItems.enableOtherside) {
            ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.OTHERSIDE_RECORD.get(), 0, 1, 1, 1));
            ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.OTHERSIDE_RECORD.get(), 0, 1, 1, 1));
        }

        if (ConfigBlocksItems.enablePrecipice) {
            ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.PRECIPICE_RECORD.get(), 0, 1, 1, 1));
            ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.PRECIPICE_RECORD.get(), 0, 1, 1, 1));
        }

        if (ConfigBlocksItems.enableCreatorMusicBox) {
            ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.CREATOR_MUSIC_BOX_RECORD.get(), 0, 1, 1, 1));
            ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.CREATOR_MUSIC_BOX_RECORD.get(), 0, 1, 1, 1));
        }

        if (ConfigBlocksItems.enableCreator) {
            ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.CREATOR_RECORD.get(), 0, 1, 1, 1));
            ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.CREATOR_RECORD.get(), 0, 1, 1, 1));
        }

        if (ConfigBlocksItems.enable5) {
            ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.DISC_FRAGMENT_5.get(), 0, 1, 1, 1));
            ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.DISC_FRAGMENT_5.get(), 0, 1, 1, 1));
        }

        if (ConfigBlocksItems.enablePigstep) {
            ChestGenHooks.addItem(NETHER_FORTRESS, new WeightedRandomChestContent(ModItems.PIGSTEP_RECORD.get(), 0, 1, 1, 5));

            if (fortressWeightedField != null) {
                try {
                    Field contents = ChestGenHooks.class.getDeclaredField("contents");
                    contents.setAccessible(true);
                    ArrayList<WeightedRandomChestContent> fortressContentList =
                        (ArrayList<WeightedRandomChestContent>) contents.get(ChestGenHooks.getInfo("netherFortress"));
                    if (!fortressContentList.isEmpty()) {
                        WeightedRandomChestContent[] fortressChest = new WeightedRandomChestContent[fortressContentList.size()];
                        for (int i = 0; i < fortressContentList.size(); i++) {
                            fortressChest[i] = fortressContentList.get(i);
                        }
                        fortressWeightedField.set(null, fortressChest);
                    }
                } catch (Exception e) {
                    System.out.println("Failed to fill Nether fortress loot table:");
                    e.printStackTrace();
                }
            }
        }

        for (ModBlocks block : ModBlocks.values()) {
            if (block.isEnabled() && block.get() instanceof IInitAction) {
                ((IInitAction) block.get()).postInitAction();
            }
        }
        for (ModItems item : ModItems.values()) {
            if (item.isEnabled() && item.get() instanceof IInitAction) {
                ((IInitAction) item.get()).postInitAction();
            }
        }

        NemariaLootTables.init();
        if (ConfigExperiments.enableEndCities) {
            MapGenStructureIO.registerStructure(MapGenEndCity.Start.class, "EndCity");
            MapGenStructureIO.func_143031_a(EndCityPieces.EndCityPiece.class, "ECP");
        }
        ModRecipes.init();
        DeepslateOreRegistry.init();
        StrippedLogRegistry.init();
        RawOreRegistry.init();
        SmithingTableRecipes.init();
        CompostingRegistry.init();
        BeePlantRegistry.init();
        PistonBehaviorRegistry.init();
        DripOperationRegistry.init();

        if (ConfigExperiments.enableMangroveBlocks && fr.shardaria.nemaria.configuration.configs.ConfigWorld.mangroveSwampID >= 0) {
            int biomeId = fr.shardaria.nemaria.configuration.configs.ConfigWorld.mangroveSwampID;
            net.minecraft.world.biome.BiomeGenBase[] arr = net.minecraft.world.biome.BiomeGenBase.getBiomeGenArray();
            if (biomeId < arr.length && arr[biomeId] != null) {
                for (int i = 40; i < arr.length; i++) {
                    if (arr[i] == null) {
                        biomeId = i;
                        break;
                    }
                }
            }
            if (biomeId >= 0 && biomeId < arr.length && arr[biomeId] == null) {
                fr.shardaria.nemaria.world.biome.BiomeMangroveSwamp mangroveSwamp = new fr.shardaria.nemaria.world.biome.BiomeMangroveSwamp(biomeId);
                net.minecraftforge.common.BiomeManager.addBiome(net.minecraftforge.common.BiomeManager.BiomeType.WARM,
                        new net.minecraftforge.common.BiomeManager.BiomeEntry(mangroveSwamp, fr.shardaria.nemaria.configuration.configs.ConfigWorld.mangroveSwampWeight));
                net.minecraftforge.common.BiomeManager.addSpawnBiome(mangroveSwamp);
                net.minecraftforge.common.BiomeDictionary.registerBiomeType(mangroveSwamp,
                        net.minecraftforge.common.BiomeDictionary.Type.SWAMP,
                        net.minecraftforge.common.BiomeDictionary.Type.WET,
                        net.minecraftforge.common.BiomeDictionary.Type.HOT);
            }
        }

        if (fr.shardaria.nemaria.configuration.configs.ConfigWorld.paleGardenID >= 0) {
            int biomeId = fr.shardaria.nemaria.configuration.configs.ConfigWorld.paleGardenID;
            net.minecraft.world.biome.BiomeGenBase[] arr = net.minecraft.world.biome.BiomeGenBase.getBiomeGenArray();
            if (biomeId < arr.length && arr[biomeId] != null) {
                for (int i = 40; i < arr.length; i++) {
                    if (arr[i] == null) {
                        biomeId = i;
                        break;
                    }
                }
            }
            if (biomeId >= 0 && biomeId < arr.length && arr[biomeId] == null) {
                fr.shardaria.nemaria.world.biome.BiomePaleGarden paleGarden = new fr.shardaria.nemaria.world.biome.BiomePaleGarden(biomeId);
                net.minecraftforge.common.BiomeManager.addBiome(net.minecraftforge.common.BiomeManager.BiomeType.COOL,
                        new net.minecraftforge.common.BiomeManager.BiomeEntry(paleGarden, fr.shardaria.nemaria.configuration.configs.ConfigWorld.paleGardenWeight));
                net.minecraftforge.common.BiomeManager.addBiome(net.minecraftforge.common.BiomeManager.BiomeType.WARM,
                        new net.minecraftforge.common.BiomeManager.BiomeEntry(paleGarden, fr.shardaria.nemaria.configuration.configs.ConfigWorld.paleGardenWeight));
                net.minecraftforge.common.BiomeManager.addSpawnBiome(paleGarden);
                net.minecraftforge.common.BiomeDictionary.registerBiomeType(paleGarden,
                        net.minecraftforge.common.BiomeDictionary.Type.FOREST,
                        net.minecraftforge.common.BiomeDictionary.Type.SPOOKY,
                        net.minecraftforge.common.BiomeDictionary.Type.DENSE);
            }
        }
    }

    @Mod.EventHandler
    public void onLoadComplete(FMLLoadCompleteEvent e) {
        HogUtils.instance.onLoadComplete(e);
        for (ModBlocks block : ModBlocks.values()) {
            if (block.isEnabled() && block.get() instanceof IInitAction) {
                ((IInitAction) block.get()).onLoadAction();
            }
        }
        for (ModItems item : ModItems.values()) {
            if (item.isEnabled() && item.get() instanceof IInitAction) {
                ((IInitAction) item.get()).onLoadAction();
            }
        }

        NemariaWorldGenerator.INSTANCE.postInit();
        WorldEventHandler.INSTANCE.postInit();

        if (ConfigSounds.newBlockSounds) {
            Blocks.jukebox.setStepSound(Block.soundTypeWood);
            Blocks.noteblock.setStepSound(Block.soundTypeWood);
            Blocks.heavy_weighted_pressure_plate.setStepSound(Block.soundTypeMetal);
            Blocks.light_weighted_pressure_plate.setStepSound(Block.soundTypeMetal);
            Blocks.tripwire_hook.setStepSound(Block.soundTypeWood);
            Blocks.lever.setStepSound(Block.soundTypeStone);
            Blocks.powered_repeater.setStepSound(Block.soundTypeStone);
            Blocks.unpowered_repeater.setStepSound(Block.soundTypeStone);
            Blocks.powered_comparator.setStepSound(Block.soundTypeStone);
            Blocks.unpowered_comparator.setStepSound(Block.soundTypeStone);
            Blocks.sponge.setStepSound(ModSounds.soundSponge);
        }
        if (ConfigSounds.paintingItemFramePlacing) {
            Block block = GameRegistry.findBlock("torchLevers", "paintingDoor");
            if (block != null) {
                block.stepSound = ModSounds.soundPainting;
            }
        }
        if (ConfigBlocksItems.enableDyedBeds) {
            Blocks.bed.blockMaterial = Material.wood;
            Blocks.bed.setStepSound(Block.soundTypeWood);
        }

        if (ConfigExperiments.netherDimensionProvider) {
            DimensionProviderEFRNether.init();
        }

        if (ConfigExperiments.endDimensionProvider) {
            DimensionProviderEFREnd.init();
        }
    }

    @Mod.EventHandler
    public void onMissingMapping(FMLMissingMappingsEvent e) {
        for (FMLMissingMappingsEvent.MissingMapping mapping : e.getAll()) {
            if (mapping.name.startsWith("etfuturum")) {
                if (mapping.type == GameRegistry.Type.ITEM) {
                    if (Block.getBlockById(mapping.id) != null) {
                        mapping.ignore();
                        ReflectionHelper.setPrivateValue(FMLMissingMappingsEvent.MissingMapping.class, mapping, FMLMissingMappingsEvent.Action.BLOCKONLY, "action");
                    }
                }
            }
            if (mapping.name.equals("nemaria:glow_berries")) {
                mapping.ignore();
            }
        }
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        HogUtils.instance.serverStarting(event);
        if (ConfigFunctions.enableFillCommand) {
            event.registerServerCommand(new CommandFill());
        }
        if (ConfigExperiments.enableEndCities) {
            event.registerServerCommand(new CommandLocateEndCity());
        }
        event.registerServerCommand(new CommandWorldBorder());
        event.registerServerCommand(new CommandTitle());
        event.registerServerCommand(new fr.shardaria.nemaria.command.CommandLocate());
    }

    /**
     * Utility for running string.contains() on a list of strings.
     */
    public static boolean stringListContainsPhrase(Set<String> set, String string) {
        for (String stringInSet : set) {
            if (string.contains(stringInSet)) {
                return true;
            }
        }
        return false;
    }

    public static List<String> getOreStrings(ItemStack stack) {
        final List<String> list = new ArrayList<>();
        for (int oreID : OreDictionary.getOreIDs(stack)) {
            list.add(OreDictionary.getOreName(oreID));
        }
        return list;
    }

    public static boolean hasDictTag(Block block, String... tags) {
        return hasDictTag(new ItemStack(block), tags);
    }

    public static boolean hasDictTag(Item item, String... tags) {
        return hasDictTag(new ItemStack(item), tags);
    }

    public static boolean hasDictTag(ItemStack stack, String... tags) {
        for (String oreName : getOreStrings(stack)) {
            if (ArrayUtils.contains(tags, oreName)) {
                return true;
            }
        }
        return false;
    }

    public static boolean dictTagsStartWith(Block block, String stringToFind) {
        return dictTagsContain(new ItemStack(block), stringToFind);
    }

    public static boolean dictTagsStartWith(Item item, String stringToFind) {
        return dictTagsContain(new ItemStack(item), stringToFind);
    }

    public static boolean dictTagsStartWith(ItemStack stack, String stringToFind) {
        for (String oreName : getOreStrings(stack)) {
            if (oreName.startsWith(stringToFind)) {
                return true;
            }
        }
        return false;
    }

    public static boolean dictTagsContain(Block block, String stringToFind) {
        return dictTagsContain(new ItemStack(block), stringToFind);
    }

    public static boolean dictTagsContain(Item item, String stringToFind) {
        return dictTagsContain(new ItemStack(item), stringToFind);
    }

    public static boolean dictTagsContain(ItemStack stack, String stringToFind) {
        for (String oreName : getOreStrings(stack)) {
            if (oreName.contains(stringToFind)) {
                return true;
            }
        }
        return false;
    }

    public static PotionEffect getSuspiciousStewEffect(ItemStack stack) {
        if (stack == null)
            return null;

        Item item = stack.getItem();

        if (item == Item.getItemFromBlock(Blocks.red_flower)) {
            switch (stack.getItemDamage()) {
                default:
                case 0:
                    return new PotionEffect(Potion.nightVision.id, 100, 0);
                case 1:
                    return new PotionEffect(Potion.field_76443_y.id, 7, 0); // saturation
                case 2:
                    return new PotionEffect(Potion.fireResistance.id, 80, 0);
                case 3:
                    return new PotionEffect(Potion.blindness.id, 160, 0);
                case 4:
                case 5:
                case 6:
                case 7:
                    return new PotionEffect(Potion.weakness.id, 180, 0);
                case 8:
                    return new PotionEffect(Potion.regeneration.id, 160, 0);
            }
        }

        if (item == Item.getItemFromBlock(Blocks.yellow_flower)) {
            return new PotionEffect(Potion.field_76443_y.id, 7, 0); // saturation
        }

        if (item == Item.getItemFromBlock(ModBlocks.CORNFLOWER.get())) {
            return new PotionEffect(Potion.jump.id, 120, 0);
        }

        if (item == Item.getItemFromBlock(ModBlocks.LILY_OF_THE_VALLEY.get())) {
            return new PotionEffect(Potion.poison.id, 240, 0);
        }

        if (item == Item.getItemFromBlock(ModBlocks.WITHER_ROSE.get())) {
            return new PotionEffect(Potion.wither.id, 160, 0);
        }
        return null;
    }
}
