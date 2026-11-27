package fr.shardaria.nemaria.client.gui.inventory;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.shardaria.nemaria.inventory.ContainerLoom;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiLoom extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("nemaria:textures/gui/container/loom.png");

    public GuiLoom(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(new ContainerLoom(playerInv, world, x, y, z));
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj.drawString(I18n.format("tile.nemaria.loom.name"), 8, 6, 4210752);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);

        ContainerLoom c = (ContainerLoom) this.inventorySlots;
        if (c.getSlot(0).getHasStack() && c.getSlot(1).getHasStack()) {
            for (int i = 0; i < ContainerLoom.PATTERNS.length; i++) {
                int col = i % 4;
                int row = i / 4;
                int bx = x + 60 + col * 14;
                int by = y + 13 + row * 14;
                int v = (i == c.selectedPattern) ? 166 + 14 : 166;
                this.drawTexturedModalRect(bx, by, 0, v, 14, 14);
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        for (int i = 0; i < ContainerLoom.PATTERNS.length; i++) {
            int col = i % 4;
            int row = i / 4;
            int bx = x + 60 + col * 14;
            int by = y + 13 + row * 14;
            if (mouseX >= bx && mouseX < bx + 14 && mouseY >= by && mouseY < by + 14) {
                this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, i);
                return;
            }
        }
    }
}
