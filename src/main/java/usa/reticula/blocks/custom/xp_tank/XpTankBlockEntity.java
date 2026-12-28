package usa.reticula.blocks.custom.xp_tank;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.components.ReticulaDataComponents;

/** Holds the tank's experience points. Only the server knows the number; clients see it through the {@code fill} blockstate. */
public class XpTankBlockEntity extends BlockEntity {
	private static final String POINTS_KEY = "points";

	private int points;

	public XpTankBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.XP_TANK, worldPosition, blockState);
	}

	public int points() {
		return this.points;
	}

	/** Returns how many points actually went in; only a tank near the int limit takes fewer than offered. */
	public int insert(final long offered) {
		final int moved = (int) Math.min(offered, Integer.MAX_VALUE - this.points);
		this.setPoints(this.points + moved);
		return moved;
	}

	public int extract(final long wanted) {
		final int moved = (int) Math.min(wanted, this.points);
		this.setPoints(this.points - moved);
		return moved;
	}

	private void setPoints(final int points) {
		if (points == this.points || this.level == null) {
			return;
		}
		this.points = points;
		this.setChanged();
		final BlockState state = this.getBlockState();
		final BlockState filled = state.setValue(XpTankBlock.FILL, XpTankBlock.fillFor(points));
		if (filled != state) {
			this.level.setBlock(this.worldPosition, filled, Block.UPDATE_ALL);
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.points = Math.max(0, input.getIntOr(POINTS_KEY, 0));
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.putInt(POINTS_KEY, this.points);
	}

	@Override
	protected void applyImplicitComponents(final DataComponentGetter components) {
		super.applyImplicitComponents(components);
		final StoredExperience stored = components.get(ReticulaDataComponents.STORED_EXPERIENCE);
		this.points = stored == null ? 0 : stored.points();
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (this.points > 0) {
			components.set(ReticulaDataComponents.STORED_EXPERIENCE, new StoredExperience(this.points));
		}
	}

	@Override
	@Deprecated
	public void removeComponentsFromTag(final ValueOutput output) {
		output.discard(POINTS_KEY);
	}
}
