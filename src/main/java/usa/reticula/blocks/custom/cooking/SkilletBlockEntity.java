package usa.reticula.blocks.custom.cooking;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/** One slot that cooks like a campfire, but only while a hot block sits under the skillet. */
public class SkilletBlockEntity extends BlockEntity {
	private ItemStack item = ItemStack.EMPTY;
	private int cookingProgress;
	private int cookingTime;
	private final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> quickCheck = RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);

	public SkilletBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.SKILLET, worldPosition, blockState);
	}

	public static void serverTick(final ServerLevel level, final BlockPos pos, final BlockState state, final SkilletBlockEntity skillet) {
		if (skillet.item.isEmpty()) {
			return;
		}
		if (!HeatSources.isHot(level, pos.below())) {
			skillet.cookingProgress = Math.max(skillet.cookingProgress - 2, 0);
			return;
		}
		skillet.cookingProgress++;
		if (skillet.cookingProgress >= skillet.cookingTime) {
			final SingleRecipeInput input = new SingleRecipeInput(skillet.item);
			final ItemStack result = skillet.quickCheck.getRecipeFor(input, level).map(recipe -> recipe.value().assemble(input)).orElse(skillet.item);
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, result);
			level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.6F);
			skillet.item = ItemStack.EMPTY;
			skillet.cookingProgress = 0;
			skillet.markUpdated();
		}
	}

	public boolean placeFood(final ServerLevel level, final @Nullable LivingEntity source, final ItemStack stack) {
		if (!this.item.isEmpty()) {
			return false;
		}
		final Optional<RecipeHolder<CampfireCookingRecipe>> recipe = level.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(stack), level);
		if (recipe.isEmpty()) {
			return false;
		}
		this.cookingTime = recipe.get().value().cookingTime() / 2;
		this.cookingProgress = 0;
		this.item = stack.consumeAndReturn(1, source);
		this.markUpdated();
		return true;
	}

	public ItemStack take() {
		final ItemStack taken = this.item;
		this.item = ItemStack.EMPTY;
		this.cookingProgress = 0;
		this.markUpdated();
		return taken;
	}

	public ItemStack item() {
		return this.item;
	}

	private void markUpdated() {
		this.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.item = input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.cookingProgress = input.getIntOr("CookTime", 0);
		this.cookingTime = input.getIntOr("CookTimeTotal", 0);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		if (!this.item.isEmpty()) {
			output.store("Item", ItemStack.CODEC, this.item);
		}
		output.putInt("CookTime", this.cookingProgress);
		output.putInt("CookTimeTotal", this.cookingTime);
	}

	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}

	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		if (this.level != null && !this.item.isEmpty()) {
			Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), this.item);
		}
	}
}
