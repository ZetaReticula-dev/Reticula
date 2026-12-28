package usa.reticula.blocks.custom;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * A table cloth's shop: four offers of five slots each. {@code SELL} and {@code PRICE} are templates (what a customer
 * gets and what it costs, set by the owner and never handed out), {@code STOCK_A}/{@code STOCK_B} hold the goods and
 * {@code EARNINGS} collects the payments. Deliberately not a {@code Container} itself, so hoppers can't reach in; only
 * {@link TableClothMenu} touches the slots, and only lets the owner at the stock and earnings.
 */
public class TableClothBlockEntity extends BlockEntity {
	public static final int OFFERS = 4;
	public static final int SLOTS_PER_OFFER = 5;
	public static final int SIZE = OFFERS * SLOTS_PER_OFFER;
	public static final int SELL = 0;
	public static final int PRICE = 1;
	public static final int STOCK_A = 2;
	public static final int STOCK_B = 3;
	public static final int EARNINGS = 4;

	private final SimpleContainer container = new SimpleContainer(SIZE) {
		@Override
		public void setChanged() {
			super.setChanged();
			TableClothBlockEntity.this.setChanged();
		}
	};
	private @Nullable UUID owner;
	private String ownerName = "";

	public TableClothBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.TABLE_CLOTH, worldPosition, blockState);
	}

	public SimpleContainer container() {
		return this.container;
	}

	public String ownerName() {
		return this.ownerName;
	}

	public boolean hasOwner() {
		return this.owner != null;
	}

	/** An unclaimed cloth (placed by a dispenser or command) belongs to whoever opens it first. */
	public boolean isOwner(final Player player) {
		return this.owner == null || this.owner.equals(player.getUUID());
	}

	public void claim(final Player player) {
		this.owner = player.getUUID();
		this.ownerName = player.getGameProfile().name();
		this.setChanged();
	}

	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		if (this.level == null) {
			return;
		}
		for (int offer = 0; offer < OFFERS; offer++) {
			final int base = offer * SLOTS_PER_OFFER;
			for (final int slot : new int[] {STOCK_A, STOCK_B, EARNINGS}) {
				Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), this.container.getItem(base + slot));
			}
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.container.items.replaceAll(stack -> ItemStack.EMPTY);
		net.minecraft.world.ContainerHelper.loadAllItems(input, this.container.items);
		this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
		this.ownerName = input.getStringOr("OwnerName", "");
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		net.minecraft.world.ContainerHelper.saveAllItems(output, this.container.items);
		if (this.owner != null) {
			output.store("Owner", UUIDUtil.CODEC, this.owner);
		}
		output.putString("OwnerName", this.ownerName);
	}
}
