package fr.shardaria.nemaria.client.gui.inventory;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.inventory.ContainerStonecutter;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiStonecutter extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("nemaria:textures/gui/container/stonecutter.png");

    public GuiStonecutter(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(new ContainerStonecutter(playerInv, world, x, y, z));
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj.drawString(I18n.format("tile.nemaria.stonecutter.name"), 8, 4, 4210752);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);

        ContainerStonecutter c = (ContainerStonecutter) this.inventorySlots;
        for (int i = 0; i < c.availableResults.size() && i < 12; i++) {
            int bx = x + 52 + (i % 4) * 16;
            int by = y + 14 + (i / 4) * 18;
            int v = (i == c.selectedIndex) ? 184 : 166;
            this.mc.getTextureManager().bindTexture(TEXTURE);
            this.drawTexturedModalRect(bx, by, 0, v, 16, 18);

            ItemStack stack = c.availableResults.get(i);
            RenderHelper.enableGUIStandardItemLighting();
            itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, bx, by + 1);
            RenderHelper.disableStandardItemLighting();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        ContainerStonecutter c = (ContainerStonecutter) this.inventorySlots;
        for (int i = 0; i < c.availableResults.size() && i < 12; i++) {
            int bx = x + 52 + (i % 4) * 16;
            int by = y + 14 + (i / 4) * 18;
            if (mouseX >= bx && mouseX < bx + 16 && mouseY >= by && mouseY < by + 18) {
                this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, i);
                return;
            }
        }
    }
}
