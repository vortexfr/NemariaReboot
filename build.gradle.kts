
plugins {
    id("com.gtnewhorizons.gtnhconvention")
}

minecraft {
    injectedTags.put("MOD_ID", "nemaria")
    injectedTags.put("MOD_NAME", "Nemaria")
    injectedTags.put("MOD_GROUP", "fr.shardaria.nemaria")
    injectedTags.put("SNAPSHOT_BUILD", "false")
    injectedTags.put("STABLE_BUILD", "true")
    injectedTags.put("MC_ASSET_VER", "mc_modern")
}
