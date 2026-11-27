package fr.shardaria.nemaria.core.ducks;

import net.minecraft.block.Block;

public interface IObserverWorldExtension {
	boolean efr$hasScheduledUpdate(int x, int y, int z, Block block);
}
