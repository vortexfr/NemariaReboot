package fr.shardaria.nemaria.client.gui.inventory;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.inventory.ContainerGrindstone;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiGrindstone extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("nemaria:textures/gui/container/grindstone.png");

    public GuiGrindstone(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(new ContainerGrindstone(playerInv, world, x, y, z));
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("tile.nemaria.grindstone.name");
        this.fontRendererObj.drawString(title, 8, 6, 4210752);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);

        ContainerGrindstone container = (ContainerGrindstone) this.inventorySlots;
        if ((container.getSlot(0).getHasStack() || container.getSlot(1).getHasStack()) && !container.getSlot(2).getHasStack()) {
            this.drawTexturedModalRect(x + 92, y + 31, this.xSize, 0, 28, 21);
        }
    }
}
