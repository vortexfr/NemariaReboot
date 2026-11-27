package fr.shardaria.nemaria.client.renderer.entity;

import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import org.lwjgl.opengl.GL11;

public class RenderModernVillager extends RenderVillager {

    private static final ResourceLocation BASE_TEX = new ResourceLocation("nemaria:textures/entity/villager/villager.png");

    private static final ResourceLocation TYPE_PLAINS = new ResourceLocation("nemaria:textures/entity/villager/type/plains.png");
    private static final ResourceLocation TYPE_DESERT = new ResourceLocation("nemaria:textures/entity/villager/type/desert.png");
    private static final ResourceLocation TYPE_SAVANNA = new ResourceLocation("nemaria:textures/entity/villager/type/savanna.png");
    private static final ResourceLocation TYPE_TAIGA = new ResourceLocation("nemaria:textures/entity/villager/type/taiga.png");
    private static final ResourceLocation TYPE_SNOW = new ResourceLocation("nemaria:textures/entity/villager/type/snow.png");
    private static final ResourceLocation TYPE_JUNGLE = new ResourceLocation("nemaria:textures/entity/villager/type/jungle.png");
    private static final ResourceLocation TYPE_SWAMP = new ResourceLocation("nemaria:textures/entity/villager/type/swamp.png");

    private static final ResourceLocation PROF_FARMER = new ResourceLocation("nemaria:textures/entity/villager/profession/farmer.png");
    private static final ResourceLocation PROF_FISHERMAN = new ResourceLocation("nemaria:textures/entity/villager/profession/fisherman.png");
    private static final ResourceLocation PROF_SHEPHERD = new ResourceLocation("nemaria:textures/entity/villager/profession/shepherd.png");
    private static final ResourceLocation PROF_FLETCHER = new ResourceLocation("nemaria:textures/entity/villager/profession/fletcher.png");
    private static final ResourceLocation PROF_LIBRARIAN = new ResourceLocation("nemaria:textures/entity/villager/profession/librarian.png");
    private static final ResourceLocation PROF_CARTOGRAPHER = new ResourceLocation("nemaria:textures/entity/villager/profession/cartographer.png");
    private static final ResourceLocation PROF_CLERIC = new ResourceLocation("nemaria:textures/entity/villager/profession/cleric.png");
    private static final ResourceLocation PROF_ARMORER = new ResourceLocation("nemaria:textures/entity/villager/profession/armorer.png");
    private static final ResourceLocation PROF_WEAPONSMITH = new ResourceLocation("nemaria:textures/entity/villager/profession/weaponsmith.png");
    private static final ResourceLocation PROF_TOOLSMITH = new ResourceLocation("nemaria:textures/entity/villager/profession/toolsmith.png");
    private static final ResourceLocation PROF_BUTCHER = new ResourceLocation("nemaria:textures/entity/villager/profession/butcher.png");
    private static final ResourceLocation PROF_LEATHERWORKER = new ResourceLocation("nemaria:textures/entity/villager/profession/leatherworker.png");
    private static final ResourceLocation PROF_MASON = new ResourceLocation("nemaria:textures/entity/villager/profession/mason.png");

    private static final ResourceLocation LEVEL_STONE = new ResourceLocation("nemaria:textures/entity/villager/profession_level/stone.png");

    @Override
    protected ResourceLocation getEntityTexture(EntityVillager villager) {
        return BASE_TEX;
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (!(entity instanceof EntityVillager)) {
            return -1;
        }
        EntityVillager villager = (EntityVillager) entity;

        if (pass == 0) {
            this.bindTexture(getBiomeTypeTexture(villager));
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            return 1;
        }

        if (!villager.isChild()) {
            if (pass == 1) {
                this.bindTexture(getProfessionTexture(villager));
                GL11.glEnable(GL11.GL_ALPHA_TEST);
                return 1;
            }
            if (pass == 2) {
                this.bindTexture(LEVEL_STONE);
                GL11.glEnable(GL11.GL_ALPHA_TEST);
                return 1;
            }
        }
        return -1;
    }

    private ResourceLocation getBiomeTypeTexture(EntityVillager villager) {
        if (villager.worldObj == null) {
            return TYPE_PLAINS;
        }
        BiomeGenBase biome = villager.worldObj.getBiomeGenForCoords(
            MathHelper.floor_double(villager.posX),
            MathHelper.floor_double(villager.posZ)
        );
        if (biome == null) return TYPE_PLAINS;
        if (BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)) return TYPE_SNOW;
        if (BiomeDictionary.isBiomeOfType(biome, Type.SANDY) && BiomeDictionary.isBiomeOfType(biome, Type.HOT)) return TYPE_DESERT;
        if (BiomeDictionary.isBiomeOfType(biome, Type.SAVANNA)) return TYPE_SAVANNA;
        if (BiomeDictionary.isBiomeOfType(biome, Type.CONIFEROUS)) return TYPE_TAIGA;
        if (BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE)) return TYPE_JUNGLE;
        if (BiomeDictionary.isBiomeOfType(biome, Type.SWAMP)) return TYPE_SWAMP;
        return TYPE_PLAINS;
    }

    private ResourceLocation getProfessionTexture(EntityVillager villager) {
        int id = Math.abs(villager.getEntityId());
        switch (villager.getProfession()) {
            case 0: // Farmer / Fisherman / Shepherd / Fletcher
                int v0 = id % 4;
                if (v0 == 1) return PROF_FISHERMAN;
                if (v0 == 2) return PROF_SHEPHERD;
                if (v0 == 3) return PROF_FLETCHER;
                return PROF_FARMER;
            case 1: // Librarian / Cartographer
                return (id % 3 == 0) ? PROF_CARTOGRAPHER : PROF_LIBRARIAN;
            case 2: // Cleric
                return PROF_CLERIC;
            case 3: // Armorer / Weaponsmith / Toolsmith / Mason
                int v3 = id % 4;
                if (v3 == 1) return PROF_WEAPONSMITH;
                if (v3 == 2) return PROF_TOOLSMITH;
                if (v3 == 3) return PROF_MASON;
                return PROF_ARMORER;
            case 4: // Butcher / Leatherworker
                return (id % 2 == 0) ? PROF_BUTCHER : PROF_LEATHERWORKER;
            default:
                return PROF_FARMER;
        }
    }
}
