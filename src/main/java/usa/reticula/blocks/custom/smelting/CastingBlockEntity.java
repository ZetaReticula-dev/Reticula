package usa.reticula.blocks.custom.smelting;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.items.custom.CopperCanItem;
import usa.reticula.items.custom.forging.ForgePartShape;
import usa.reticula.recipes.ReticulaRecipes;

/**
 * Shared by the casting table and basin ({@link CastingBlock#isBasin()}). A faucet fills it through {@link #fill}; the
 * first drop poured locks in a {@link CastingTableRecipe} or {@link CastingBasinRecipe}, looked up by the metal and
 * whatever lies on the table. Once full it cools for the recipe's cooling time, then the result appears and the item on
 * the table goes through {@link Casts#afterPour}: a reusable cast stays under the result until both are taken. A blank
 * cast on a table takes a part pressed into it ({@link #pressHead}); taking the part back leaves the shaped cast.
 * Recipes live on the server only, so only the server ever starts a pour.
 */
public class CastingBlockEntity extends BlockEntity {
	private ItemStack onTable = ItemStack.EMPTY;
	private ItemStack output = ItemStack.EMPTY;
	private ItemStack pending = ItemStack.EMPTY;
	private ItemStack pressed = ItemStack.EMPTY;
	private @Nullable MoltenMetal metal;
	private int amount;
	private int required;
	private int cooling;
	private int coolingTime;
	private static final float SMOKE_CHANCE = 0.1F;

	public CastingBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.CASTING, pos, state);
	}

	public boolean isBasin() {
		return this.getBlockState().getBlock() instanceof final CastingBlock block && block.isBasin();
	}

	/** The cast, blank cast, bucket or part lying on a table. */
	public ItemStack onTable() {
		return this.onTable;
	}

	public ItemStack output() {
		return this.output;
	}

	/** The part lying in a blank cast, if one is being pressed. */
	public ItemStack pressed() {
		return this.pressed;
	}

	public @Nullable MoltenMetal metal() {
		return this.metal;
	}

	/** 0-1, how full the casting is with molten metal. */
	public float fillFraction() {
		return this.required <= 0 ? 0.0F : (float) this.amount / this.required;
	}

	/** What the pour will become, shown fading in while it cools. Empty once it has set (see {@link #output}). */
	public ItemStack pending() {
		return this.pending;
	}

	/** Whether the pour is full and setting. A one-tick "cooling" is a bucket or can being filled, which never cools. */
	private boolean isCooling() {
		return this.metal != null && this.amount >= this.required && this.cooling > 0 && this.coolingTime > 1;
	}

	/** 0 when the pour fills (or when not cooling at all) to 1 when about to set, smoothed between ticks for the renderer. */
	public float cooledFraction(final float partialTicks) {
		if (!this.isCooling()) {
			return 0.0F;
		}
		return Math.clamp(1.0F - (this.cooling - partialTicks) / this.coolingTime, 0.0F, 1.0F);
	}

	public boolean isBusy() {
		return this.metal != null;
	}

	/** How much of {@code incoming} this could still take right now. */
	public int space(final MoltenMetal incoming) {
		if (!this.output.isEmpty()) {
			return 0;
		}
		if (this.metal != null) {
			return this.metal == incoming ? this.required - this.amount : 0;
		}
		final Pour pour = this.findPour(incoming);
		return pour == null ? 0 : pour.amount();
	}

	private @Nullable Pour findPour(final MoltenMetal incoming) {
		if (!(this.level instanceof final ServerLevel serverLevel)) {
			return null;
		}
		// A can takes any metal that has a fluid, so it needs no recipe per metal. Like a bucket, it never cools.
		if (!this.isBasin() && Casts.isEmptyCan(this.onTable)) {
			final FluidVariant fluid = CopperCanItem.fluidOf(incoming);
			return fluid.isBlank() ? null : new Pour(CopperCanItem.with(this.onTable, fluid), CopperCanItem.MB, 1);
		}
		final CastingInput input = new CastingInput(this.isBasin() ? ItemStack.EMPTY : this.onTable, incoming);
		if (this.isBasin()) {
			return serverLevel.recipeAccess().getRecipeFor(ReticulaRecipes.CASTING_BASIN, input, serverLevel)
					.map(holder -> new Pour(holder.value().assemble(input), holder.value().amount(), holder.value().coolingTime()))
					.orElse(null);
		}
		return serverLevel.recipeAccess().getRecipeFor(ReticulaRecipes.CASTING_TABLE, input, serverLevel)
				.map(holder -> new Pour(holder.value().assemble(input), holder.value().amount(), holder.value().coolingTime()))
				.orElse(null);
	}

	private record Pour(ItemStack result, int amount, int coolingTime) {
	}

	/** Pours up to {@code max}; returns how much was accepted. */
	public int fill(final MoltenMetal incoming, final int max) {
		final int space = this.space(incoming);
		if (space <= 0) {
			return 0;
		}
		if (this.metal == null) {
			final Pour pour = this.findPour(incoming);
			if (pour == null) {
				return 0;
			}
			this.metal = incoming;
			this.required = pour.amount();
			this.pending = pour.result();
			this.coolingTime = pour.coolingTime();
			this.amount = 0;
		}
		final int accepted = Math.min(max, space);
		this.amount += accepted;
		if (this.amount >= this.required) {
			this.cooling = this.coolingTime;
		}
		this.markUpdated();
		return accepted;
	}

	/**
	 * The client only hears about a pour when it fills and when it sets, so it counts the cooling down itself (stopping
	 * short of zero: setting is the server's job) to drive the fade in {@code CastingRenderer}. Smoke rises the whole
	 * time, a puff on one tick in ten, as Tinkers' Construct's {@code CastingBlockEntity.clientTick} does (a ticker, because
	 * {@code animateTick} comes too rarely for a steady plume).
	 */
	public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final CastingBlockEntity be) {
		if (!be.isCooling()) {
			return;
		}
		if (be.cooling > 1) {
			be.cooling--;
		}
		final RandomSource random = level.getRandom();
		if (random.nextFloat() < SMOKE_CHANCE) {
			level.addParticle(ParticleTypes.SMOKE, pos.getX() + random.nextDouble(), pos.getY() + 1.1, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
		}
	}

	public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final CastingBlockEntity be) {
		if (be.metal == null || be.amount < be.required || be.cooling <= 0) {
			return;
		}
		if (--be.cooling == 0) {
			// A one-tick "cooling" is a bucket being filled: the metal stays molten, so no hiss.
			if (be.coolingTime > 1) {
				level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.3F, 1.5F);
			}
			be.output = be.pending;
			be.pending = ItemStack.EMPTY;
			final ItemStack left = Casts.afterPour(be.onTable);
			if (left.isEmpty() && !be.onTable.isEmpty() && be.onTable.isDamageableItem()) {
				level.playSound(null, pos, SoundEvents.ITEM_BREAK.value(), SoundSource.BLOCKS, 0.8F, 1.0F);
			}
			be.onTable = left;
			be.metal = null;
			be.amount = 0;
			be.required = 0;
			be.markUpdated();
		}
	}

	public boolean placeOnTable(final ItemStack stack) {
		if (this.isBasin() || !this.onTable.isEmpty() || !this.output.isEmpty() || !Casts.fitsTable(stack)) {
			return false;
		}
		this.onTable = stack.split(1);
		this.markUpdated();
		return true;
	}

	/** Presses one of {@code stack} into a blank cast lying on the table. */
	public boolean pressHead(final ItemStack stack) {
		if (!Casts.isBlankCast(this.onTable) || !this.pressed.isEmpty() || Casts.pressShape(stack) == null) {
			return false;
		}
		this.pressed = stack.split(1);
		this.markUpdated();
		if (this.level != null) {
			this.level.playSound(null, this.getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 0.9F);
		}
		return true;
	}

	/** Takes the output if there is one, then a pressed part (the blank cast keeps its shape), otherwise what's on the table; empty when busy or bare. */
	public ItemStack take() {
		if (!this.output.isEmpty()) {
			final ItemStack taken = this.output;
			this.output = ItemStack.EMPTY;
			this.markUpdated();
			return taken;
		}
		if (!this.pressed.isEmpty()) {
			final ItemStack head = this.pressed;
			final ForgePartShape shape = Casts.pressShape(head);
			this.pressed = ItemStack.EMPTY;
			if (shape != null) {
				this.onTable = Casts.imprint(this.onTable, shape);
			}
			this.markUpdated();
			return head;
		}
		if (!this.onTable.isEmpty() && !this.isBusy()) {
			final ItemStack taken = this.onTable;
			this.onTable = ItemStack.EMPTY;
			this.markUpdated();
			return taken;
		}
		return ItemStack.EMPTY;
	}

	private void markUpdated() {
		this.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
		}
	}

	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		if (this.level != null) {
			Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), this.onTable);
			Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), this.output);
			Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), this.pressed);
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.onTable = input.read("OnTable", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.output = input.read("Output", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.pending = input.read("Pending", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.pressed = input.read("Pressed", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.metal = MoltenMetal.load(input, "Metal");
		this.amount = input.getIntOr("Amount", 0);
		this.required = input.getIntOr("Required", 0);
		this.cooling = input.getIntOr("Cooling", 0);
		this.coolingTime = input.getIntOr("CoolingTime", CastingTableRecipe.DEFAULT_COOLING_TIME);
		// A pour saved part way through a nugget is rounded up to it; if that fills the cast, it starts cooling.
		this.amount = Math.min(MoltenMetal.wholeNuggets(this.amount), this.required);
		if (this.metal != null && this.amount >= this.required && this.cooling <= 0) {
			this.cooling = Math.max(1, this.coolingTime);
		}
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		if (!this.onTable.isEmpty()) {
			output.store("OnTable", ItemStack.CODEC, this.onTable);
		}
		if (!this.output.isEmpty()) {
			output.store("Output", ItemStack.CODEC, this.output);
		}
		if (!this.pending.isEmpty()) {
			output.store("Pending", ItemStack.CODEC, this.pending);
		}
		if (!this.pressed.isEmpty()) {
			output.store("Pressed", ItemStack.CODEC, this.pressed);
		}
		MoltenMetal.save(output, "Metal", this.metal);
		output.putInt("Amount", this.amount);
		output.putInt("Required", this.required);
		output.putInt("Cooling", this.cooling);
		output.putInt("CoolingTime", this.coolingTime);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}
}
