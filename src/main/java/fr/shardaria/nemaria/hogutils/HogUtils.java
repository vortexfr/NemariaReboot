package fr.shardaria.nemaria.hogutils;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.relauncher.Side;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import fr.shardaria.nemaria.hogutils.api.hogtags.helpers.BiomeTags;
import fr.shardaria.nemaria.hogutils.proxy.ClientProxy;
import fr.shardaria.nemaria.hogutils.proxy.CommonProxy;

import java.util.Map;

public class HogUtils {

    public static final Logger LOG = LogManager.getLogger(HogUtilsTags.MOD_ID);

    public static final CommonProxy proxy = FMLCommonHandler.instance().getSide() == Side.CLIENT
        ? new ClientProxy()
        : new CommonProxy();

    public static final HogUtils instance = new HogUtils();

    /// Used to detect registry replacement and transfer tags over.
    private final Map<BiomeGenBase, Integer> vanillaBiomes = new Object2IntOpenHashMap<>();

    public void onConstructing(FMLConstructionEvent event) {
        proxy.onConstructing(event);
        listenForRegistryReplacement();
    }

    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        registerBiomeTags();
    }

    public void doIMC(FMLInterModComms.IMCEvent event) {
    }

    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    public void onLoadComplete(FMLLoadCompleteEvent event) {
        proxy.onLoadComplete(event);
    }

    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
        detectBiomeRegistryReplacement();
    }

    //TODO: Register more tags via these functions

    public void registerBiomeTags() {
        BiomeTags.addInheritors("c:is_dry/end", "c:is_dry");
        BiomeTags.addInheritors("c:is_dry/nether", "c:is_dry");
        BiomeTags.addInheritors("c:is_dry/overworld", "c:is_dry");

        for(BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if(biome != null) {
                BiomeDictionary.Type[] types = BiomeDictionary.getTypesForBiome(biome);
                if (ArrayUtils.contains(types, BiomeDictionary.Type.NETHER)) {
                    BiomeTags.addTags(biome, "c:is_nether");
                    continue;
                }
                if (ArrayUtils.contains(types, BiomeDictionary.Type.END)) {
                    BiomeTags.addTags(biome, "c:is_end");
                    continue;
                }
            }
        }
    }

    private void listenForRegistryReplacement() {
//         Set up registry replacement detection to transfer the tags to the replacement biome
        for(BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if(biome != null && biome.getClass().getName().startsWith("net.minecraft.world.Biome")) {
                vanillaBiomes.put(biome, biome.biomeID);
            }
        }
    }

    /// Finds biomes that have been registry replaced by a mod and transfer all the tags to the new one
    private void detectBiomeRegistryReplacement() {
        for(Map.Entry<BiomeGenBase, Integer> biome : vanillaBiomes.entrySet()) {
            if(BiomeGenBase.getBiomeGenArray()[biome.getValue()] != biome.getKey()) {
                LOG.info("A mod has registry replaced the biome " + biome.getKey().biomeName + ", transferring tags over to "
                    + BiomeGenBase.getBiomeGenArray()[biome.getValue()].getClass() + " from " + biome.getKey().getClass() + "...");
                String[] tags = BiomeTags.getTags(biome.getKey()).toArray(new String[]{});
                BiomeTags.addTags(BiomeGenBase.getBiomeGenArray()[biome.getValue()], tags);
            }
        }
    }

    public static void registerTagDynamicBlock(Block block) {

    }

    public static void registerTagDynamicItem(Item item) {

    }
}
