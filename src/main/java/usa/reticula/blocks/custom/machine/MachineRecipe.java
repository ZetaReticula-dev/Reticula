package usa.reticula.blocks.custom.machine;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import java.util.Comparator;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

import usa.reticula.Reticula;

/**
 * What a machine can make, from {@code data/<any namespace>/reticula/machine_recipe/*.json}.
 *
 * @param machines everything that can make it, so that a large machine doesn't need a copy of a small one's recipe
 * @param energy what it takes, in kJ. A machine that gets 10 kW does 10 of them a second
 * @param minSize how large a large machine has to be, in whatever its {@link MachineKind} counts. Single blocks don't look at it
 */
public record MachineRecipe(List<MachineKind> machines, List<Input> inputs, List<Output> outputs, List<FluidOutput> fluids, double energy, int minSize) {
	public static final ResourceKey<Registry<MachineRecipe>> REGISTRY = ResourceKey.createRegistryKey(Reticula.id("machine_recipe"));
	private static final long DROPLETS = FluidConstants.BUCKET / 1000L;
	private static final Codec<Integer> COUNT = Codec.intRange(1, 64);

	/** @param items one of them, or a tag */
	public record Input(HolderSet<Item> items, int count) {
		private static final Codec<Input> CODEC = RecordCodecBuilder.create(fields -> fields.group(
				RegistryCodecs.holderSet(Registries.ITEM).fieldOf("items").forGetter(Input::items),
				COUNT.optionalFieldOf("count", 1).forGetter(Input::count)).apply(fields, Input::new));
	}

	/**
	 * Not an item stack, because those can't be made yet when data packs load.
	 *
	 * @param chance how often it comes out, where 1 is always
	 */
	public record Output(Item item, int count, double chance) {
		private static final Codec<Output> CODEC = RecordCodecBuilder.create(fields -> fields.group(
				BuiltInRegistries.ITEM.byNameCodec().fieldOf("id").forGetter(Output::item),
				COUNT.optionalFieldOf("count", 1).forGetter(Output::count),
				Codec.doubleRange(0.0, 1.0).optionalFieldOf("chance", 1.0).forGetter(Output::chance)).apply(fields, Output::new));

		public ItemStack stack() {
			return new ItemStack(this.item, this.count);
		}

		/** Decides whether it comes out this time. */
		public boolean comes(final RandomSource random) {
			return this.chance >= 1.0 || random.nextDouble() < this.chance;
		}
	}

	/**
	 * @param thousandths of a bucket
	 * @param floor of a distillation tower where it collects. A tower that isn't that high loses it. 0 is anywhere
	 */
	public record FluidOutput(Fluid fluid, int thousandths, int floor) {
		private static final Codec<FluidOutput> CODEC = RecordCodecBuilder.create(fields -> fields.group(
				BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(FluidOutput::fluid),
				Codec.intRange(1, 4000).fieldOf("amount").forGetter(FluidOutput::thousandths),
				Codec.intRange(0, 4).optionalFieldOf("floor", 0).forGetter(FluidOutput::floor)).apply(fields, FluidOutput::new));

		long droplets() {
			return this.thousandths * DROPLETS;
		}
	}

	public static final Codec<MachineRecipe> CODEC = RecordCodecBuilder.create(fields -> fields.group(
			ExtraCodecs.nonEmptyList(ExtraCodecs.compactListCodec(MachineKind.CODEC)).fieldOf("machine").forGetter(MachineRecipe::machines),
			Input.CODEC.listOf().optionalFieldOf("inputs", List.of()).forGetter(MachineRecipe::inputs),
			Output.CODEC.listOf().optionalFieldOf("outputs", List.of()).forGetter(MachineRecipe::outputs),
			FluidOutput.CODEC.listOf().optionalFieldOf("fluids", List.of()).forGetter(MachineRecipe::fluids),
			Codec.doubleRange(1.0, 1.0E6).fieldOf("energy").forGetter(MachineRecipe::energy),
			Codec.intRange(0, 100).optionalFieldOf("min_size", 0).forGetter(MachineRecipe::minSize)).apply(fields, MachineRecipe::new));

	public static void register() {
		DynamicRegistries.registerSynced(REGISTRY, CODEC);
	}

	/** Those that need the most come first. Otherwise a winder with iron and wire would never get to a magnet. */
	public static List<MachineRecipe> all(final Level level, final MachineKind machine) {
		return level.registryAccess().lookupOrThrow(REGISTRY).listElements()
				.filter(recipe -> recipe.value().isFor(machine))
				.sorted(Comparator.comparingInt((final Holder.Reference<MachineRecipe> recipe) -> -recipe.value().inputs.size())
						.thenComparingInt(recipe -> -recipe.value().inputs.stream().mapToInt(Input::count).sum())
						.thenComparing(recipe -> recipe.key().identifier()))
				.map(Holder.Reference::value)
				.toList();
	}

	/** What a machine that has to be told what to make can be told, the quickest first. Both sides of the game have them in the same order. */
	public static List<Holder.Reference<MachineRecipe>> choices(final Level level, final MachineKind machine) {
		return level.registryAccess().lookupOrThrow(REGISTRY).listElements()
				.filter(recipe -> recipe.value().isFor(machine))
				.sorted(Comparator.comparingDouble((final Holder.Reference<MachineRecipe> recipe) -> recipe.value().energy)
						.thenComparing(recipe -> recipe.key().identifier()))
				.toList();
	}

	public boolean isFor(final MachineKind machine) {
		return this.machines.contains(machine);
	}

	public Component product() {
		return this.outputs.isEmpty() ? this.fluids.isEmpty() ? Component.empty() : FluidVariantAttributes.getName(FluidVariant.of(this.fluids.getLast().fluid))
				: this.outputs.getFirst().stack().getHoverName();
	}
}
