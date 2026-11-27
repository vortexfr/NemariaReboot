package fr.shardaria.nemaria.inventory;

import fr.shardaria.nemaria.ModBlocks;
import fr.shardaria.nemaria.tileentities.TileEntityBanner;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public class ContainerLoom extends Container {

    public static final TileEntityBanner.EnumBannerPattern[] PATTERNS = {
        TileEntityBanner.EnumBannerPattern.BORDER,
        TileEntityBanner.EnumBannerPattern.STRIPE_CENTER,
        TileEntityBanner.EnumBannerPattern.STRIPE_MIDDLE,
        TileEntityBanner.EnumBannerPattern.CROSS,
        TileEntityBanner.EnumBannerPattern.STRAIGHT_CROSS,
        TileEntityBanner.EnumBannerPattern.TRIANGLE_BOTTOM,
        TileEntityBanner.EnumBannerPattern.TRIANGLE_TOP,
        TileEntityBanner.EnumBannerPattern.GRADIENT,
        TileEntityBanner.EnumBannerPattern.CIRCLE_MIDDLE,
        TileEntityBanner.EnumBannerPattern.RHOMBUS_MIDDLE,
        TileEntityBanner.EnumBannerPattern.CREEPER,
        TileEntityBanner.EnumBannerPattern.SKULL
    };

    public final IInventory inputSlots = new InventoryBasic("Loom", true, 3) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerLoom.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputSlot = new InventoryCraftResult();
    private final World world;
    private final int posX, posY, posZ;
    public int selectedPattern = 0;

    public ContainerLoom(InventoryPlayer playerInv, World world, int x, int y, int z) {
        this.world = world;
        this.posX = x;
        this.posY = y;
        this.posZ = z;

        this.addSlotToContainer(new Slot(this.inputSlots, 0, 13, 26));
        this.addSlotToContainer(new Slot(this.inputSlots, 1, 33, 26));
        this.addSlotToContainer(new Slot(this.inputSlots, 2, 23, 45));
        this.addSlotToContainer(new Slot(this.outputSlot, 3, 143, 57) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
                inputSlots.decrStackSize(0, 1);
                inputSlots.decrStackSize(1, 1);
                super.onPickupFromSlot(player, stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean enchantItem(EntityPlayer player, int buttonId) {
        if (buttonId >= 0 && buttonId < PATTERNS.length) {
            this.selectedPattern = buttonId;
            onCraftMatrixChanged(this.inputSlots);
            return true;
        }
        return false;
    }

    @Override
    public void onCraftMatrixChanged(IInventory inv) {
        super.onCraftMatrixChanged(inv);
        ItemStack banner = this.inputSlots.getStackInSlot(0);
        ItemStack dye = this.inputSlots.getStackInSlot(1);
        if (banner == null || dye == null || banner.getItem() != Item.getItemFromBlock(ModBlocks.BANNER.get()) || dye.getItem() != Items.dye) {
            this.outputSlot.setInventorySlotContents(0, null);
            return;
        }
        ItemStack out = banner.copy();
        out.stackSize = 1;
        NBTTagCompound tag = out.hasTagCompound() ? (NBTTagCompound) out.getTagCompound().copy() : new NBTTagCompound();
        NBTTagCompound blockTag = tag.hasKey("BlockEntityTag", 10) ? tag.getCompoundTag("BlockEntityTag") : new NBTTagCompound();
        NBTTagList patterns = blockTag.hasKey("Patterns", 9) ? blockTag.getTagList("Patterns", 10) : new NBTTagList();

        NBTTagCompound pat = new NBTTagCompound();
        pat.setString("Pattern", PATTERNS[this.selectedPattern % PATTERNS.length].getPatternID());
        pat.setInteger("Color", dye.getItemDamage() & 15);
        patterns.appendTag(pat);

        blockTag.setTag("Patterns", patterns);
        tag.setTag("BlockEntityTag", blockTag);
        out.setTagCompound(tag);
        this.outputSlot.setInventorySlotContents(0, out);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.world.getBlock(this.posX, this.posY, this.posZ) == ModBlocks.LOOM.get()
            && player.getDistanceSq(this.posX + 0.5D, this.posY + 0.5D, this.posZ + 0.5D) <= 64.0D;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!this.world.isRemote) {
            for (int i = 0; i < 3; i++) {
                ItemStack s = this.inputSlots.getStackInSlotOnClosing(i);
                if (s != null) player.dropPlayerItemWithRandomChoice(s, false);
            }
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack copy = null;
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();
            if (index == 3) {
                if (!this.mergeItemStack(stack, 4, 40, true)) return null;
                slot.onSlotChange(stack, copy);
            } else if (index >= 4) {
                if (!this.mergeItemStack(stack, 0, 3, false)) return null;
            } else if (!this.mergeItemStack(stack, 4, 40, false)) {
                return null;
            }
            if (stack.stackSize == 0) slot.putStack(null);
            else slot.onSlotChanged();
            if (stack.stackSize == copy.stackSize) return null;
            slot.onPickupFromSlot(player, stack);
        }
        return copy;
    }
}
