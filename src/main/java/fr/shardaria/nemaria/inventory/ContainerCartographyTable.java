package fr.shardaria.nemaria.inventory;

import fr.shardaria.nemaria.ModBlocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

public class ContainerCartographyTable extends Container {

    public final IInventory inputSlots = new InventoryBasic("Cartography", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerCartographyTable.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputSlot = new InventoryCraftResult();
    private final World world;
    private final int posX, posY, posZ;

    public ContainerCartographyTable(InventoryPlayer playerInv, World world, int x, int y, int z) {
        this.world = world;
        this.posX = x;
        this.posY = y;
        this.posZ = z;

        this.addSlotToContainer(new Slot(this.inputSlots, 0, 15, 15));
        this.addSlotToContainer(new Slot(this.inputSlots, 1, 15, 52));
        this.addSlotToContainer(new Slot(this.outputSlot, 2, 145, 39) {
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
    public void onCraftMatrixChanged(IInventory inv) {
        super.onCraftMatrixChanged(inv);
        ItemStack map = this.inputSlots.getStackInSlot(0);
        ItemStack mat = this.inputSlots.getStackInSlot(1);
        if (map == null || mat == null || map.getItem() != Items.filled_map) {
            this.outputSlot.setInventorySlotContents(0, null);
            return;
        }
        if (mat.getItem() == Items.map) {
            ItemStack cloned = map.copy();
            cloned.stackSize = 2;
            this.outputSlot.setInventorySlotContents(0, cloned);
        } else if (mat.getItem() == Items.paper) {
            ItemStack zoomed = map.copy();
            zoomed.stackSize = 1;
            if (!this.world.isRemote) {
                MapData data = Items.filled_map.getMapData(map, this.world);
                if (data != null && data.scale < 4) {
                    data.scale++;
                    data.markDirty();
                }
            }
            this.outputSlot.setInventorySlotContents(0, zoomed);
        } else if (mat.getItem() == Item.getItemFromBlock(Blocks.glass_pane)) {
            ItemStack locked = map.copy();
            locked.stackSize = 1;
            this.outputSlot.setInventorySlotContents(0, locked);
        } else {
            this.outputSlot.setInventorySlotContents(0, null);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.world.getBlock(this.posX, this.posY, this.posZ) == ModBlocks.CARTOGRAPHY_TABLE.get()
            && player.getDistanceSq(this.posX + 0.5D, this.posY + 0.5D, this.posZ + 0.5D) <= 64.0D;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!this.world.isRemote) {
            for (int i = 0; i < 2; i++) {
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
            if (index == 2) {
                if (!this.mergeItemStack(stack, 3, 39, true)) return null;
                slot.onSlotChange(stack, copy);
            } else if (index >= 3) {
                if (!this.mergeItemStack(stack, 0, 2, false)) return null;
            } else if (!this.mergeItemStack(stack, 3, 39, false)) {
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
