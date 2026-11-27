package fr.shardaria.nemaria.inventory;

import fr.shardaria.nemaria.ModBlocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.ShapedOreRecipe;

import java.util.ArrayList;
import java.util.List;

public class ContainerStonecutter extends Container {

    public final IInventory inputSlot = new InventoryBasic("Stonecutter", true, 1) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerStonecutter.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputSlot = new InventoryCraftResult();
    private final World world;
    private final int posX, posY, posZ;
    public final List<ItemStack> availableResults = new ArrayList<>();
    public int selectedIndex = 0;

    public ContainerStonecutter(InventoryPlayer playerInv, World world, int x, int y, int z) {
        this.world = world;
        this.posX = x;
        this.posY = y;
        this.posZ = z;

        this.addSlotToContainer(new Slot(this.inputSlot, 0, 20, 33));
        this.addSlotToContainer(new Slot(this.outputSlot, 1, 143, 33) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
                inputSlot.decrStackSize(0, 1);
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
        if (buttonId >= 0 && buttonId < this.availableResults.size()) {
            this.selectedIndex = buttonId;
            updateOutput();
            return true;
        }
        return false;
    }

    @Override
    public void onCraftMatrixChanged(IInventory inv) {
        super.onCraftMatrixChanged(inv);
        this.availableResults.clear();
        this.selectedIndex = 0;
        ItemStack in = this.inputSlot.getStackInSlot(0);
        if (in != null) {
            for (Object obj : CraftingManager.getInstance().getRecipeList()) {
                IRecipe recipe = (IRecipe) obj;
                ItemStack out = recipe.getRecipeOutput();
                if (out == null || out.getItem() == null) continue;
                if (matchesSingleInput(recipe, in)) {
                    ItemStack copy = out.copy();
                    // Stonecutter gives 2 slabs per block or 1 stair/wall/block per block
                    if (copy.stackSize >= 6) copy.stackSize = 2;
                    else copy.stackSize = 1;
                    boolean dup = false;
                    for (ItemStack e : this.availableResults) {
                        if (e.isItemEqual(copy)) {
                            dup = true;
                            break;
                        }
                    }
                    if (!dup) {
                        this.availableResults.add(copy);
                        if (this.availableResults.size() >= 12) break;
                    }
                }
            }
        }
        updateOutput();
    }

    private void updateOutput() {
        if (this.availableResults.isEmpty() || this.selectedIndex >= this.availableResults.size()) {
            this.outputSlot.setInventorySlotContents(0, null);
        } else {
            this.outputSlot.setInventorySlotContents(0, this.availableResults.get(this.selectedIndex).copy());
        }
    }

    private boolean matchesSingleInput(IRecipe recipe, ItemStack in) {
        if (recipe instanceof ShapedRecipes) {
            ShapedRecipes sr = (ShapedRecipes) recipe;
            int count = 0;
            for (ItemStack req : sr.recipeItems) {
                if (req != null) {
                    if (!sameItem(req, in)) return false;
                    count++;
                }
            }
            return count > 0;
        }
        if (recipe instanceof ShapelessRecipes) {
            ShapelessRecipes sl = (ShapelessRecipes) recipe;
            if (sl.recipeItems.size() != 1) return false;
            return sameItem((ItemStack) sl.recipeItems.get(0), in);
        }
        if (recipe instanceof ShapedOreRecipe) {
            ShapedOreRecipe sor = (ShapedOreRecipe) recipe;
            int count = 0;
            for (Object req : sor.getInput()) {
                if (req instanceof ItemStack) {
                    if (!sameItem((ItemStack) req, in)) return false;
                    count++;
                } else if (req != null) {
                    return false;
                }
            }
            return count > 0;
        }
        return false;
    }

    private boolean sameItem(ItemStack req, ItemStack in) {
        return req.getItem() == in.getItem() && (req.getItemDamage() == 32767 || req.getItemDamage() == in.getItemDamage());
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.world.getBlock(this.posX, this.posY, this.posZ) == ModBlocks.STONECUTTER.get()
            && player.getDistanceSq(this.posX + 0.5D, this.posY + 0.5D, this.posZ + 0.5D) <= 64.0D;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!this.world.isRemote) {
            ItemStack s = this.inputSlot.getStackInSlotOnClosing(0);
            if (s != null) player.dropPlayerItemWithRandomChoice(s, false);
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack copy = null;
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();
            if (index == 1) {
                if (!this.mergeItemStack(stack, 2, 38, true)) return null;
                slot.onSlotChange(stack, copy);
            } else if (index >= 2) {
                if (!this.mergeItemStack(stack, 0, 1, false)) return null;
            } else if (!this.mergeItemStack(stack, 2, 38, false)) {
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
