package fr.shardaria.nemaria.entities;

public interface INoGravityEntity {
	void setMoveVertical(float moveVertical);

	void setNoGravity(boolean gravity);

	boolean hasNoGravity();
}
