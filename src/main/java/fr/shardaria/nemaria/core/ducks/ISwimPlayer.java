package fr.shardaria.nemaria.core.ducks;

public interface ISwimPlayer {
    boolean nemaria$isSwimming();

    float nemaria$getSwimAmount(float partialTicks);
}
