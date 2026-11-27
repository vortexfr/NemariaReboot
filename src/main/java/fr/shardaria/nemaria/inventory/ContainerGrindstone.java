package fr.shardaria.nemaria.inventory;

import fr.shardaria.nemaria.ModBlocks;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ContainerGrindstone extends Container {

    public final IInventory inputSlots = new InventoryBasic("Grindstone", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerGrindstone.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputSlot = new InventoryCraftResult();
    private final World world;
    private final int posX;
    private final int posY;
    private final int posZ;

    public ContainerGrindstone(InventoryPlayer playerInv, World world, int x, int y, int z) {
        this.world = world;
        this.posX = x;
        this.posY = y;
        this.posZ = z;

        this.addSlotToContainer(new Slot(this.inputSlots, 0, 49, 19));
        this.addSlotToContainer(new Slot(this.inputSlots, 1, 49, 40));
        this.addSlotToContainer(new Slot(this.outputSlot, 2, 129, 34) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
                if (!world.isRemote) {
                    int xp = computeXpRefund(inputSlots.getStackInSlot(0)) + computeXpRefund(inputSlots.getStackInSlot(1));
                    if (xp > 0) {
                        world.spawnEntityInWorld(new EntityXPOrb(world, x + 0.5D, y + 0.5D, z + 0.5D, xp));
                    }
                    world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mc_modern:block.grindstone.use", 1.0F, 1.0F);
                }
                inputSlots.setInventorySlotContents(0, null);
                inputSlots.setInventorySlotContents(1, null);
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
        this.outputSlot.setInventorySlotContents(0, computeResult());
    }

    private ItemStack computeResult() {
        ItemStack a = this.inputSlots.getStackInSlot(0);
        ItemStack b = this.inputSlots.getStackInSlot(1);
        if (a == null && b == null) {
            return null;
        }
        if (a != null && b != null) {
            if (a.getItem() != b.getItem() || !a.isItemStackDamageable()) {
                return null;
            }
            int max = a.getMaxDamage();
            int remA = max - a.getItemDamage();
            int remB = max - b.getItemDamage();
            int combined = Math.min(max, remA + remB + max * 5 / 100);
            ItemStack out = new ItemStack(a.getItem(), 1, max - combined);
            return out;
        }
        ItemStack single = (a != null) ? a : b;
        if (!single.isItemEnchanted()) {
            return null;
        }
        ItemStack out = single.copy();
        if (out.getTagCompound() != null) {
            out.getTagCompound().removeTag("ench");
            if (out.getTagCompound().hasNoTags()) {
                out.setTagCompound(null);
            }
        }
        return out;
    }

    private int computeXpRefund(ItemStack stack) {
        if (stack == null || !stack.isItemEnchanted() || stack.getEnchantmentTagList() == null) {
            return 0;
        }
        return stack.getEnchantmentTagList().tagCount() * 4;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.world.getBlock(this.posX, this.posY, this.posZ) == ModBlocks.GRINDSTONE.get()
            && player.getDistanceSq(this.posX + 0.5D, this.posY + 0.5D, this.posZ + 0.5D) <= 64.0D;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!this.world.isRemote) {
            for (int i = 0; i < 2; i++) {
                ItemStack stack = this.inputSlots.getStackInSlotOnClosing(i);
                if (stack != null) {
                    player.dropPlayerItemWithRandomChoice(stack, false);
                }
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
