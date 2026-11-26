package fr.shardaria.nemaria.common.config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public final class NemariaConfig {

    public static boolean debugMode = false;

    private NemariaConfig() {}

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        debugMode = configuration
            .getBoolean("debugMode", Configuration.CATEGORY_GENERAL, debugMode, "Enable Nemaria debug logging.");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}
