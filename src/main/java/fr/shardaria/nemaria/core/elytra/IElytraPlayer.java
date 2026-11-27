package fr.shardaria.nemaria.core.elytra;

public interface IElytraPlayer extends fr.shardaria.nemaria.api.elytra.IElytraPlayer {
	void etfu$setElytraFlying(boolean flag);

	float etfu$getTicksElytraFlying();

	boolean etfu$lastElytraFlying();

	void etfu$setLastElytraFlying(boolean flag);

	void tickElytra();
}
