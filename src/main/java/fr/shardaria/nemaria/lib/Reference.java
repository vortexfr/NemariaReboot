package fr.shardaria.nemaria.lib;

import fr.shardaria.nemaria.Tags;
import net.minecraft.launchwrapper.Launch;

public class Reference {
	public static final String DEPENDENCIES =
			"required-after:Forge@[10.13.4.1614,);";
	public static final boolean TESTING = Boolean.getBoolean("nemaria.testing");
	public static final boolean DEV_ENVIRONMENT = (Boolean) Launch.blackboard.get("fml.deobfuscatedEnvironment");
	public static final String VERSION_URL = System.getProperty("nemaria.versionUrl",
			"");

	public static final String ITEM_BLOCK_TEXTURE_PATH = Tags.MOD_ID + ":";
	public static final String ARMOUR_TEXTURE_PATH = ITEM_BLOCK_TEXTURE_PATH + "textures/models/armor/";
	public static final String ENTITY_TEXTURE_PATH = ITEM_BLOCK_TEXTURE_PATH + "textures/entities/";

	public static boolean launchConfigWarning;

	@SuppressWarnings("ConstantValue")
	public static final boolean SNAPSHOT_BUILD = Boolean.parseBoolean(Tags.SNAPSHOT_BUILD);
	@SuppressWarnings("ConstantValue")
	public static final boolean STABLE_BUILD = Boolean.parseBoolean(Tags.STABLE_BUILD);
}
