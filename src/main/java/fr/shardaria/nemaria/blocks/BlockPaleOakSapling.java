package fr.shardaria.nemaria.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.Nemaria;
import fr.shardaria.nemaria.core.utils.Utils;
import fr.shardaria.nemaria.world.generate.decorate.WorldGenPaleOakTrees;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSapling;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.TerrainGen;

import java.util.List;
import java.util.Random;

public class BlockPaleOakSapling extends BlockSapling {

    private IIcon icon;
    private static final WorldGenPaleOakTrees TREE_GEN = new WorldGenPaleOakTrees(true);

    public BlockPaleOakSapling() {
        setBlockName(Utils.getUnlocalisedName("pale_oak_sapling"));
        setStepSound(soundTypeGrass);
        setCreativeTab(Nemaria.creativeTabBlocks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.icon = reg.registerIcon("nemaria:pale_oak_sapling");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icon;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
    }

    @Override
    public void func_149878_d(World world, int x, int y, int z, Random rand) {
        if (!TerrainGen.saplingGrowTree(world, rand, x, y, z)) {
            return;
        }
        int meta = world.getBlockMetadata(x, y, z);
        world.setBlock(x, y, z, Blocks.air);
        if (!TREE_GEN.generate(world, rand, x, y, z)) {
            world.setBlock(x, y, z, this, meta, 2);
        }
    }
}
