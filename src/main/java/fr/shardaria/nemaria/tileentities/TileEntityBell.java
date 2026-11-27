package fr.shardaria.nemaria.tileentities;

import net.minecraft.tileentity.TileEntity;

public class TileEntityBell extends TileEntity {

    public boolean isRinging;
    public int ringingTicks;
    public int ringDirection;

    public void ring(int direction) {
        this.ringDirection = direction;
        this.isRinging = true;
        this.ringingTicks = 0;
    }

    @Override
    public void updateEntity() {
        if (this.isRinging) {
            this.ringingTicks++;
            if (this.ringingTicks >= 50) {
                this.isRinging = false;
                this.ringingTicks = 0;
            }
        }
    }
}
