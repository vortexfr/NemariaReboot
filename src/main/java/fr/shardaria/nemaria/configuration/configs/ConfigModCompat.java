package fr.shardaria.nemaria.configuration.configs;

import java.io.File;
import java.util.Collections;
import java.util.List;

import fr.shardaria.nemaria.configuration.ConfigBase;

public class ConfigModCompat extends ConfigBase {

    public static int elytraBaublesExpandedCompat = 0;
    public static boolean baublesMending = false;
    public static boolean shulkerBoxesIronChest = false;
    public static boolean shulkerBoxesIronChestUpgradeItem = false;
    public static boolean barrelIronChest = false;
    public static boolean barrelIronChestUpgradeItem = false;
    public static boolean shulkerUpgradeReturnsShell = false;

    public static boolean moddedRawOres = false;
    public static List<String> moddedRawOresBlacklist = Collections.emptyList();
    public static boolean moddedDeepslateOres = false;
    public static List<String> moddedDeepslateOresBlacklist = Collections.emptyList();

    public static boolean disableBaseBountifulStonesOnly = false;
    public static boolean disableCopperOreAndIngotOnly = false;

    public static short soulFireColor = 0x49A;

    public ConfigModCompat(File file) {
        super(file);
    }

    @Override
    protected void syncConfigOptions() {}
}
