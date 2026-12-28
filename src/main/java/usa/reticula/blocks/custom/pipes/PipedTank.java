package usa.reticula.blocks.custom.pipes;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

/** A block entity that pipes can fill and drain. */
public interface PipedTank {
	/** The one that holds the fluid, where a tank is made of several blocks. */
	default PipedTank piped() {
		return this;
	}

	FluidVariant fluid();

	/** In droplets. */
	long amount();

	/** @return how much fitted in */
	long add(FluidVariant fluid, long amount);

	/** @return how much there was */
	long take(long amount);
}
