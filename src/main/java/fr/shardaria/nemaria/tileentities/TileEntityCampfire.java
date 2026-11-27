package fr.shardaria.nemaria.tileentities;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public class TileEntityCampfire extends TileEntity {

    public static final int COOK_TIME = 600; // 30 seconds
    public final ItemStack[] items = new ItemStack[4];
    public final int[] cookProgress = new int[4];

    public boolean addFood(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemFood)) {
            return false;
        }
        if (FurnaceRecipes.smelting().getSmeltingResult(stack) == null) {
            return false;
        }
        for (int i = 0; i < 4; i++) {
            if (this.items[i] == null) {
                ItemStack one = stack.copy();
                one.stackSize = 1;
                this.items[i] = one;
                this.cookProgress[i] = 0;
                sync();
                return true;
            }
        }
        return false;
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }
        boolean changed = false;
        for (int i = 0; i < 4; i++) {
            if (this.items[i] != null) {
                this.cookProgress[i]++;
                if (this.cookProgress[i] >= COOK_TIME) {
                    ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(this.items[i]);
                    if (result != null) {
                        ItemStack cooked = result.copy();
                        cooked.stackSize = 1;
                        this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.xCoord + 0.5D, this.yCoord + 0.6D, this.zCoord + 0.5D, cooked));
                        this.worldObj.playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, "random.fizz", 0.5F, 1.5F);
                    }
                    this.items[i] = null;
                    this.cookProgress[i] = 0;
                    changed = true;
                }
            }
        }
        if (changed) {
            sync();
        }
    }

    public void dropAllItems() {
        if (this.worldObj == null || this.worldObj.isRemote) return;
        for (int i = 0; i < 4; i++) {
            if (this.items[i] != null) {
                this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, this.items[i]));
                this.items[i] = null;
            }
        }
    }

    private void sync() {
        this.markDirty();
        if (this.worldObj != null) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < 4; i++) {
            if (this.items[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                tag.setInteger("Cook", this.cookProgress[i]);
                this.items[i].writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        nbt.setTag("Items", list);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        for (int i = 0; i < 4; i++) {
            this.items[i] = null;
            this.cookProgress[i] = 0;
        }
        NBTTagList list = nbt.getTagList("Items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int slot = tag.getByte("Slot") & 255;
            if (slot < 4) {
                this.items[slot] = ItemStack.loadItemStackFromNBT(tag);
                this.cookProgress[slot] = tag.getInteger("Cook");
            }
        }
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        writeToNBT(nbt);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readFromNBT(pkt.func_148857_g());
    }
}
