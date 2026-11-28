package fr.shardaria.nemaria.core.proxy;

import java.io.File;

import com.mojang.authlib.minecraft.MinecraftSessionService;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.ModItems;
import fr.shardaria.nemaria.api.event.GlowLichenHighlightEvent;
import fr.shardaria.nemaria.client.model.ModelFish;
import fr.shardaria.nemaria.client.model.ModelShulker;
import fr.shardaria.nemaria.client.renderer.GlowingEffectRenderer;
import fr.shardaria.nemaria.client.renderer.RenderWorldBorder;
import fr.shardaria.nemaria.client.renderer.block.BlockAmethystClusterRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockAzaleaRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockBambooRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockBarrelRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockBubbleColumnRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockCampfireRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockChainRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockChestRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockChorusFlowerRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockChorusPlantRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockColoredWaterCauldronRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockComposterRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockDoorRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockDoubleCubeRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockEmissiveLayerRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockEndRodRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockExtendedCrossedSquaresRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockGlazedTerracottaRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockGlowLichenRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockGrindstoneRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockLanternRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockLavaCauldronRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockLecternRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockLoomRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockMangroveRootsRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockNewFenceRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockObserverRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockPinkPetalsRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockPointedDripstoneRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockSeaPickleRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockStonecutterRenderer;
import fr.shardaria.nemaria.client.renderer.block.BlockTrapDoorRenderer;
import fr.shardaria.nemaria.client.renderer.entity.ArmourStandRenderer;
import fr.shardaria.nemaria.client.renderer.entity.BeeRenderer;
import fr.shardaria.nemaria.client.renderer.entity.BrownMooshroomRenderer;
import fr.shardaria.nemaria.client.renderer.entity.ChestBoatRenderer;
import fr.shardaria.nemaria.client.renderer.entity.EndermiteRenderer;
import fr.shardaria.nemaria.client.renderer.entity.FallingDripstoneRenderer;
import fr.shardaria.nemaria.client.renderer.entity.FoxRenderer;
import fr.shardaria.nemaria.client.renderer.entity.GoatRenderer;
import fr.shardaria.nemaria.client.renderer.entity.HuskRenderer;
import fr.shardaria.nemaria.client.renderer.entity.LingeringEffectRenderer;
import fr.shardaria.nemaria.client.renderer.entity.LingeringPotionRenderer;
import fr.shardaria.nemaria.client.renderer.entity.NewBoatRenderer;
import fr.shardaria.nemaria.client.renderer.entity.NewSnowGolemRenderer;
import fr.shardaria.nemaria.client.renderer.entity.PlacedEndCrystalRenderer;
import fr.shardaria.nemaria.client.renderer.entity.PolarBearRenderer;
import fr.shardaria.nemaria.client.renderer.entity.RabbitRenderer;
import fr.shardaria.nemaria.client.renderer.entity.RenderCreaking;
import fr.shardaria.nemaria.client.renderer.entity.RenderFish;
import fr.shardaria.nemaria.client.renderer.entity.RenderGuardian;
import fr.shardaria.nemaria.client.renderer.entity.RenderModernVillager;
import fr.shardaria.nemaria.client.renderer.entity.ShulkerBulletRenderer;
import fr.shardaria.nemaria.client.renderer.entity.ShulkerRenderer;
import fr.shardaria.nemaria.client.renderer.entity.SpectralArrowRenderer;
import fr.shardaria.nemaria.client.renderer.entity.StrayRenderer;
import fr.shardaria.nemaria.client.renderer.entity.TechnobladeCrownRenderer;
import fr.shardaria.nemaria.client.renderer.entity.VillagerZombieRenderer;
import fr.shardaria.nemaria.client.renderer.item.Item3DBedRenderer;
import fr.shardaria.nemaria.client.renderer.item.ItemBannerRenderer;
import fr.shardaria.nemaria.client.renderer.item.ItemBellRenderer;
import fr.shardaria.nemaria.client.renderer.item.ItemBowRenderer;
import fr.shardaria.nemaria.client.renderer.item.ItemGoatHornRenderer;
import fr.shardaria.nemaria.client.renderer.item.ItemShulkerBoxRenderer;
import fr.shardaria.nemaria.client.renderer.item.ItemSkullRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityBannerRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityBellRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityCampfireRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityFancySkullRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityGatewayRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityLecternRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityNewBeaconRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityShulkerBoxRenderer;
import fr.shardaria.nemaria.client.renderer.tileentity.TileEntityWoodSignRenderer;
import fr.shardaria.nemaria.client.skins.NewRenderPlayer;
import fr.shardaria.nemaria.client.skins.NewSkinManager;
import fr.shardaria.nemaria.client.subtitle.GuiSubtitles;
import fr.shardaria.nemaria.configuration.configs.ConfigFunctions;
import fr.shardaria.nemaria.configuration.configs.ConfigMixins;
import fr.shardaria.nemaria.core.handlers.client.ArmorSoundEventHandler;
import fr.shardaria.nemaria.core.handlers.client.ClientEventHandler;
import fr.shardaria.nemaria.core.handlers.client.SpectatorEventHandlerClient;
import fr.shardaria.nemaria.entities.EntityArmourStand;
import fr.shardaria.nemaria.entities.EntityBee;
import fr.shardaria.nemaria.entities.EntityBrownMooshroom;
import fr.shardaria.nemaria.entities.EntityCod;
import fr.shardaria.nemaria.entities.EntityCreaking;
import fr.shardaria.nemaria.entities.EntityEndermite;
import fr.shardaria.nemaria.entities.EntityFallingDripstone;
import fr.shardaria.nemaria.entities.EntityFox;
import fr.shardaria.nemaria.entities.EntityGoat;
import fr.shardaria.nemaria.entities.EntityGuardian;
import fr.shardaria.nemaria.entities.EntityHusk;
import fr.shardaria.nemaria.entities.EntityLingeringEffect;
import fr.shardaria.nemaria.entities.EntityLingeringPotion;
import fr.shardaria.nemaria.entities.EntityNewBoat;
import fr.shardaria.nemaria.entities.EntityNewBoatWithChest;
import fr.shardaria.nemaria.entities.EntityNewSnowGolem;
import fr.shardaria.nemaria.entities.EntityPlacedEndCrystal;
import fr.shardaria.nemaria.entities.EntityPolarBear;
import fr.shardaria.nemaria.entities.EntityPufferfish;
import fr.shardaria.nemaria.entities.EntityRabbit;
import fr.shardaria.nemaria.entities.EntitySalmon;
import fr.shardaria.nemaria.entities.EntityShulker;
import fr.shardaria.nemaria.entities.EntityShulkerBullet;
import fr.shardaria.nemaria.entities.EntitySpectralArrow;
import fr.shardaria.nemaria.entities.EntityStray;
import fr.shardaria.nemaria.entities.EntityTropicalFish;
import fr.shardaria.nemaria.entities.EntityZombieVillager;
import fr.shardaria.nemaria.lib.RenderIDs;
import fr.shardaria.nemaria.tileentities.TileEntityBanner;
import fr.shardaria.nemaria.tileentities.TileEntityBell;
import fr.shardaria.nemaria.tileentities.TileEntityCampfire;
import fr.shardaria.nemaria.tileentities.TileEntityGateway;
import fr.shardaria.nemaria.tileentities.TileEntityLectern;
import fr.shardaria.nemaria.tileentities.TileEntityNewBeacon;
import fr.shardaria.nemaria.tileentities.TileEntityShulkerBox;
import fr.shardaria.nemaria.tileentities.TileEntityWoodSign;
import fr.shardaria.nemaria.world.nether.biome.utils.BiomeFogEventHandler;
import net.minecraft.block.BlockBed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {

	public static boolean isRenderingInventoryPlayer = false;

	@Override
	public void registerEvents() {
		super.registerEvents();
		FMLCommonHandler.instance().bus().register(ClientEventHandler.INSTANCE);
		MinecraftForge.EVENT_BUS.register(ClientEventHandler.INSTANCE);

		if (ConfigFunctions.enableSubtitles) {
			GuiSubtitles.INSTANCE = new GuiSubtitles(FMLClientHandler.instance().getClient());
			MinecraftForge.EVENT_BUS.register(GuiSubtitles.INSTANCE);
		}
		
		MinecraftForge.EVENT_BUS.register(new GlowLichenHighlightEvent());
		MinecraftForge.EVENT_BUS.register(BiomeFogEventHandler.INSTANCE);
		MinecraftForge.EVENT_BUS.register(new GlowingEffectRenderer());
		MinecraftForge.EVENT_BUS.register(new RenderWorldBorder());
		MinecraftForge.EVENT_BUS.register(ArmorSoundEventHandler.INSTANCE);
		FMLCommonHandler.instance().bus().register(fr.shardaria.nemaria.client.gui.TitleOverlayHandler.INSTANCE);
		MinecraftForge.EVENT_BUS.register(fr.shardaria.nemaria.client.gui.TitleOverlayHandler.INSTANCE);
		if (ConfigMixins.enableSpectatorMode) {
			MinecraftForge.EVENT_BUS.register(SpectatorEventHandlerClient.INSTANCE);
		}
	}

	@Override
	public void registerRenderers() {
		registerItemRenderers();
		registerBlockRenderers();
		registerEntityRenderers();
	}

	private void registerItemRenderers() {
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ModBlocks.BANNER.get()), new ItemBannerRenderer());
		MinecraftForgeClient.registerItemRenderer(Items.skull, new ItemSkullRenderer());
		MinecraftForgeClient.registerItemRenderer(Items.bow, new ItemBowRenderer());
		if (ModItems.GOAT_HORN.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModItems.GOAT_HORN.get(), new ItemGoatHornRenderer());
		}
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ModBlocks.SHULKER_BOX.get()), new ItemShulkerBoxRenderer());
		if (ConfigFunctions.inventoryBedModels) {
			MinecraftForgeClient.registerItemRenderer(Items.bed, new Item3DBedRenderer((BlockBed) Blocks.bed));
			for (ModBlocks bed : ModBlocks.BEDS) {
				if (bed.isEnabled()) {
					MinecraftForgeClient.registerItemRenderer(bed.getItem(), new Item3DBedRenderer((BlockBed) bed.get()));
				}
			}
		}
	}

	private void registerBlockRenderers() {
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityWoodSign.class, new TileEntityWoodSignRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBanner.class, new TileEntityBannerRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySkull.class, new TileEntityFancySkullRenderer());
		// Replace the vanilla skull renderer singleton with our dragon-head-aware subclass.
		// This intercepts worn-on-player skull rendering (called from RenderBiped.renderEquippedItems)
		// and renders the dragon head model for skull type 5, delegating to vanilla for all other types.
		// new DragonHeadSkullRenderer().func_147497_a(TileEntityRendererDispatcher.instance);
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNewBeacon.class, new TileEntityNewBeaconRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShulkerBox.class, new TileEntityShulkerBoxRenderer(new ModelShulker()));
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityGateway.class, new TileEntityGatewayRenderer());

		RenderingRegistry.registerBlockHandler(new BlockExtendedCrossedSquaresRenderer());
		RenderingRegistry.registerBlockHandler(new BlockNewFenceRenderer());
		RenderingRegistry.registerBlockHandler(new BlockTrapDoorRenderer(RenderIDs.TRAPDOOR));
		RenderingRegistry.registerBlockHandler(new BlockDoorRenderer(RenderIDs.DOOR));
		RenderingRegistry.registerBlockHandler(new BlockDoubleCubeRenderer(13, RenderIDs.SLIME_BLOCK));
		RenderingRegistry.registerBlockHandler(new BlockEndRodRenderer(RenderIDs.END_ROD));
		RenderingRegistry.registerBlockHandler(new BlockChorusFlowerRenderer(RenderIDs.CHORUS_FLOWER));
		RenderingRegistry.registerBlockHandler(new BlockChorusPlantRenderer(RenderIDs.CHORUS_PLANT));
		RenderingRegistry.registerBlockHandler(new BlockLanternRenderer(RenderIDs.LANTERN));
		RenderingRegistry.registerBlockHandler(new BlockBarrelRenderer(RenderIDs.BARREL));
		RenderingRegistry.registerBlockHandler(new BlockGlazedTerracottaRenderer(RenderIDs.GLAZED_TERRACOTTA));
		RenderingRegistry.registerBlockHandler(new BlockLavaCauldronRenderer(RenderIDs.LAVA_CAULDRON));
		RenderingRegistry.registerBlockHandler(new BlockStonecutterRenderer(RenderIDs.STONECUTTER));
		RenderingRegistry.registerBlockHandler(new BlockComposterRenderer(RenderIDs.COMPOSTER));
		RenderingRegistry.registerBlockHandler(new BlockLoomRenderer(RenderIDs.LOOM));
		RenderingRegistry.registerBlockHandler(new BlockAmethystClusterRenderer(RenderIDs.AMETHYST_CLUSTER));
		RenderingRegistry.registerBlockHandler(new BlockPointedDripstoneRenderer(RenderIDs.POINTED_DRIPSTONE));
		RenderingRegistry.registerBlockHandler(new BlockColoredWaterCauldronRenderer(RenderIDs.COLORED_CAULDRON));
		RenderingRegistry.registerBlockHandler(new BlockChestRenderer());
		RenderingRegistry.registerBlockHandler(new BlockObserverRenderer(RenderIDs.OBSERVER));
		RenderingRegistry.registerBlockHandler(new BlockDoubleCubeRenderer(15, RenderIDs.HONEY_BLOCK));
		RenderingRegistry.registerBlockHandler(new BlockChainRenderer(RenderIDs.CHAIN));
		RenderingRegistry.registerBlockHandler(new BlockAzaleaRenderer(RenderIDs.AZALEA));
		RenderingRegistry.registerBlockHandler(new BlockMangroveRootsRenderer(RenderIDs.MANGROVE_ROOTS));
		RenderingRegistry.registerBlockHandler(new BlockPinkPetalsRenderer(RenderIDs.PINK_PETALS));
		RenderingRegistry.registerBlockHandler(new BlockBambooRenderer(RenderIDs.BAMBOO));
		RenderingRegistry.registerBlockHandler(new BlockBubbleColumnRenderer(RenderIDs.BUBBLE_COLUMN));
		RenderingRegistry.registerBlockHandler(new BlockGlowLichenRenderer(RenderIDs.GLOW_LICHEN));
		MinecraftForgeClient.registerItemRenderer(ModBlocks.BELL.getItem(), new ItemBellRenderer());
		RenderingRegistry.registerBlockHandler(new BlockSeaPickleRenderer(RenderIDs.SEA_PICKLE));
		RenderingRegistry.registerBlockHandler(new BlockCampfireRenderer(RenderIDs.CAMPFIRE));
		RenderingRegistry.registerBlockHandler(new BlockGrindstoneRenderer(RenderIDs.GRINDSTONE));
		RenderingRegistry.registerBlockHandler(new BlockLecternRenderer(RenderIDs.LECTERN));
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBell.class, new TileEntityBellRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCampfire.class, new TileEntityCampfireRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLectern.class, new TileEntityLecternRenderer());

		RenderingRegistry.registerBlockHandler(new BlockEmissiveLayerRenderer(RenderIDs.EMISSIVE_DOUBLE_LAYER));
	}

	private void registerEntityRenderers() {
		RenderingRegistry.registerEntityRenderingHandler(EntityGuardian.class, new RenderGuardian());
		RenderingRegistry.registerEntityRenderingHandler(EntityCod.class, new RenderFish(ModelFish.Kind.COD));
		RenderingRegistry.registerEntityRenderingHandler(EntitySalmon.class, new RenderFish(ModelFish.Kind.SALMON));
		RenderingRegistry.registerEntityRenderingHandler(EntityPufferfish.class, new RenderFish(ModelFish.Kind.PUFFERFISH));
		RenderingRegistry.registerEntityRenderingHandler(EntityTropicalFish.class, new RenderFish(ModelFish.Kind.TROPICAL));
		RenderingRegistry.registerEntityRenderingHandler(EntityArmourStand.class, new ArmourStandRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityEndermite.class, new EndermiteRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityRabbit.class, new RabbitRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityHusk.class, new HuskRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityStray.class, new StrayRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityLingeringPotion.class, new LingeringPotionRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityLingeringEffect.class, new LingeringEffectRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityZombieVillager.class, new VillagerZombieRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityPlacedEndCrystal.class, new PlacedEndCrystalRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityBrownMooshroom.class, new BrownMooshroomRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityNewBoat.class, new NewBoatRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityNewBoatWithChest.class, new ChestBoatRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityShulker.class, new ShulkerRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityShulkerBullet.class, new ShulkerBulletRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityBee.class, new BeeRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityNewSnowGolem.class, new NewSnowGolemRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityFox.class, new FoxRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityPolarBear.class, new PolarBearRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityGoat.class, new GoatRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntitySpectralArrow.class, new SpectralArrowRenderer());

		RenderingRegistry.registerEntityRenderingHandler(EntityPig.class, new TechnobladeCrownRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityVillager.class, new RenderModernVillager());

		RenderingRegistry.registerEntityRenderingHandler(EntityFallingDripstone.class, new FallingDripstoneRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityCreaking.class, new RenderCreaking());

		if (ConfigFunctions.enablePlayerSkinOverlay) {
			TextureManager texManager = Minecraft.getMinecraft().renderEngine;
			File skinFolder = new File(Minecraft.getMinecraft().fileAssets, "skins");
			MinecraftSessionService sessionService = Minecraft.getMinecraft().func_152347_ac(); // getSessionService
			Minecraft.getMinecraft().field_152350_aA/*skinManager*/ = new NewSkinManager(Minecraft.getMinecraft().func_152342_ad()/*getSkinManager*/, texManager, skinFolder, sessionService);

			RenderManager.instance.entityRenderMap.put(EntityPlayer.class, new NewRenderPlayer());
		}
	}
}
