package usa.reticula.blocks.custom.motion;

/** A block entity that players see turning. */
public interface ShownTurning {
	/** Called when the speed has changed enough to see. @param speed in turns a minute, below zero if it goes the other way round. @param angle in degrees, at the game time {@code time} */
	void show(double speed, double angle, long time);
}
