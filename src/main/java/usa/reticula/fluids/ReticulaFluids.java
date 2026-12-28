package usa.reticula.fluids;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.blocks.custom.smelting.MoltenMetalFluid;

public final class ReticulaFluids {
	public static final FlowingFluid MOLTEN_COPPER = registerFluid("molten_copper", new MoltenMetalFluid(MoltenMetal.COPPER,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_copper_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_GOLD = registerFluid("molten_gold", new MoltenMetalFluid(MoltenMetal.GOLD,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_gold_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_IRON = registerFluid("molten_iron", new MoltenMetalFluid(MoltenMetal.IRON,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_iron_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_DEBRIS = registerFluid("molten_debris", new MoltenMetalFluid(MoltenMetal.DEBRIS,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_debris_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_NETHERITE = registerFluid("molten_netherite", new MoltenMetalFluid(MoltenMetal.NETHERITE,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_netherite_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));

	public static final FlowingFluid MOLTEN_STEEL = registerFluid("molten_steel", new MoltenMetalFluid(MoltenMetal.STEEL,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_steel_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_GLASS = registerFluid("molten_glass", new MoltenMetalFluid(MoltenMetal.GLASS,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_glass_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));

	public static final FlowingFluid MOLTEN_TIN = registerFluid("molten_tin", new MoltenMetalFluid(MoltenMetal.TIN,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_tin_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_ZINC = registerFluid("molten_zinc", new MoltenMetalFluid(MoltenMetal.ZINC,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_zinc_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_NICKEL = registerFluid("molten_nickel", new MoltenMetalFluid(MoltenMetal.NICKEL,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_nickel_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_BRONZE = registerFluid("molten_bronze", new MoltenMetalFluid(MoltenMetal.BRONZE,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_bronze_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_BRASS = registerFluid("molten_brass", new MoltenMetalFluid(MoltenMetal.BRASS,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_brass_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid MOLTEN_CUPRONICKEL = registerFluid("molten_cupronickel", new MoltenMetalFluid(MoltenMetal.CUPRONICKEL,
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("molten_cupronickel_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL_LAVA)
					.dripParticle(ParticleTypes.DRIPPING_LAVA)
					.explosionResistance(100.0F)
					.randomTicking()
					.drag(0.5F)
					.fogType(FogType.LAVA)
					.fallDistanceMultiplier(0.5F)));
	public static final FlowingFluid VOID_BRINE = registerFluid("void_brine", new VoidBrineFluid(
			Fluid.Properties.of()
					.bucketItem(ResourceKey.create(Registries.ITEM, Reticula.id("void_brine_bucket")))
					.soundEvent(SoundEvents.BUCKET_FILL)
					.explosionResistance(100.0F)
					.drag(0.8F)
					.fogType(FogType.WATER)
					.useCameraPositionForFogDetection()
					.fallDistanceMultiplier(0.0F)
					.pathfindable()));

	private static FlowingFluid registerFluid(final String name, final FlowingFluid fluid) {
		return Registry.register(BuiltInRegistries.FLUID, Reticula.id(name), fluid);
	}

	public static void bootstrap() {
	}

	private ReticulaFluids() {
	}
}
