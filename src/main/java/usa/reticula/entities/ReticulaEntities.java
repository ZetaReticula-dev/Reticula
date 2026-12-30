package usa.reticula.entities;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.cubemob.Slime;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.entities.custom.BlueIceSnowman;
import usa.reticula.entities.custom.BrownBear;
import usa.reticula.entities.custom.Butterfly;
import usa.reticula.entities.custom.Crab;
import usa.reticula.entities.custom.FlyingCritter;
import usa.reticula.entities.custom.CoreBurner;
import usa.reticula.entities.custom.FrozenSnowman;
import usa.reticula.entities.custom.IceChunk;
import usa.reticula.entities.custom.Iceologer;
import usa.reticula.entities.custom.GrapplingHook;
import usa.reticula.entities.custom.LashingPotatoHook;
import usa.reticula.entities.custom.Moobloom;
import usa.reticula.entities.custom.Moolip;
import usa.reticula.entities.custom.SeatEntity;
import usa.reticula.entities.custom.Snowman;
import usa.reticula.entities.custom.ThrownRottenTomato;
import usa.reticula.entities.custom.ThrownSnareBall;
import usa.reticula.entities.custom.WildFish;
import usa.reticula.items.ReticulaItems;

public final class ReticulaEntities {
	public static final EntityType<Slime> TROPICAL_SLIME;
	public static final EntityType<Moobloom> MOOBLOOM;
	public static final EntityType<Moolip> MOOLIP;
	public static final EntityType<Iceologer> ICEOLOGER;
	public static final EntityType<IceChunk> ICE_CHUNK;
	public static final EntityType<SeatEntity> SEAT;
	public static final EntityType<Snowman> SNOWMAN;
	public static final EntityType<FrozenSnowman> FROZEN_SNOWMAN;
	public static final EntityType<BlueIceSnowman> BLUE_ICE_SNOWMAN;
	public static final EntityType<LashingPotatoHook> LASHING_POTATO_HOOK;
	public static final EntityType<GrapplingHook> GRAPPLING_HOOK;
	public static final EntityType<ThrownSnareBall> SNARE_BALL;
	public static final EntityType<ThrownRottenTomato> ROTTEN_TOMATO;
	public static final EntityType<CoreBurner> CORE_BURNER;
	public static final EntityType<Butterfly> BUTTERFLY;
	public static final EntityType<Crab> CRAB;
	public static final EntityType<BrownBear> BROWN_BEAR;
	public static final EntityType<WildFish> LARGEMOUTH_BASS;
	public static final EntityType<WildFish> BLUEGILL;
	public static final EntityType<WildFish> RAINBOW_TROUT;
	public static final EntityType<WildFish> YELLOW_PERCH;
	public static final EntityType<WildFish> NORTHERN_PIKE;
	public static final EntityType<WildFish> CATFISH;
	public static final EntityType<WildFish> CARP;
	public static final EntityType<WildFish> STURGEON;
	public static final EntityType<WildFish> MACKEREL;
	public static final EntityType<WildFish> TUNA;
	public static final EntityType<WildFish> HERRING;
	public static final EntityType<WildFish> RED_SNAPPER;
	public static final EntityType<WildFish> FLOUNDER;
	public static final EntityType<WildFish> SWORDFISH;
	public static final EntityType<WildFish> PIRANHA;
	public static final EntityType<WildFish> ALLIGATOR_GAR;
	public static final EntityType<WildFish> KOI;
	public static final EntityType<WildFish> LIONFISH;
	public static final EntityType<WildFish> ANGLERFISH;
	public static final EntityType<WildFish> ARCTIC_CHAR;
	public static final EntityType<WildFish> EEL;
	public static final EntityType<WildFish> CAVEFISH;

	static {
		ResourceKey<EntityType<?>> tropicalSlimeId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("tropical_slime"));
		TROPICAL_SLIME = Registry.register(BuiltInRegistries.ENTITY_TYPE, tropicalSlimeId,
				EntityType.Builder.of(Slime::new, MobCategory.MONSTER)
						.sized(0.52F, 0.52F)
						.eyeHeight(0.325F)
						.spawnDimensionsScale(4.0F)
						.clientTrackingRange(10)
						.notInPeaceful()
						.build(tropicalSlimeId));

		ResourceKey<EntityType<?>> moobloomId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("moobloom"));
		MOOBLOOM = Registry.register(BuiltInRegistries.ENTITY_TYPE, moobloomId,
				EntityType.Builder.of(Moobloom::new, MobCategory.CREATURE)
						.sized(0.9F, 1.4F)
						.eyeHeight(1.3F)
						.passengerAttachments(1.36875F)
						.clientTrackingRange(10)
						.build(moobloomId));

		ResourceKey<EntityType<?>> moolipId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("moolip"));
		MOOLIP = Registry.register(BuiltInRegistries.ENTITY_TYPE, moolipId,
				EntityType.Builder.of(Moolip::new, MobCategory.CREATURE)
						.sized(0.9F, 1.4F)
						.eyeHeight(1.3F)
						.passengerAttachments(1.36875F)
						.clientTrackingRange(10)
						.build(moolipId));

		ResourceKey<EntityType<?>> butterflyId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("butterfly"));
		BUTTERFLY = Registry.register(BuiltInRegistries.ENTITY_TYPE, butterflyId,
				EntityType.Builder.of(Butterfly::new, MobCategory.MISC)
						.sized(0.4F, 0.3F)
						.eyeHeight(0.15F)
						.clientTrackingRange(5)
						.build(butterflyId));

		ResourceKey<EntityType<?>> crabId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("crab"));
		CRAB = Registry.register(BuiltInRegistries.ENTITY_TYPE, crabId,
				EntityType.Builder.of(Crab::new, MobCategory.CREATURE)
						.sized(0.75F, 0.45F)
						.eyeHeight(0.4F)
						.clientTrackingRange(8)
						.build(crabId));

		ResourceKey<EntityType<?>> brownBearId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("brown_bear"));
		BROWN_BEAR = Registry.register(BuiltInRegistries.ENTITY_TYPE, brownBearId,
				EntityType.Builder.of(BrownBear::new, MobCategory.CREATURE)
						.sized(1.4F, 1.5F)
						.clientTrackingRange(10)
						.build(brownBearId));

		ResourceKey<EntityType<?>> iceologerId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("iceologer"));
		ICEOLOGER = Registry.register(BuiltInRegistries.ENTITY_TYPE, iceologerId,
				EntityType.Builder.of(Iceologer::new, MobCategory.MONSTER)
						.sized(0.6F, 1.95F)
						.passengerAttachments(2.0F)
						.ridingOffset(-0.6F)
						.clientTrackingRange(8)
						.notInPeaceful()
						.build(iceologerId));

		ResourceKey<EntityType<?>> iceChunkId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("ice_chunk"));
		ICE_CHUNK = Registry.register(BuiltInRegistries.ENTITY_TYPE, iceChunkId,
				EntityType.Builder.<IceChunk>of(IceChunk::new, MobCategory.MISC)
						.noLootTable()
						.sized(2.0F, 2.0F)
						.clientTrackingRange(8)
						.updateInterval(1)
						.build(iceChunkId));

		ResourceKey<EntityType<?>> seatId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("seat"));
		SEAT = Registry.register(BuiltInRegistries.ENTITY_TYPE, seatId,
				EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
						.noLootTable()
						.noSummon()
						.sized(0.0F, 0.0F)
						.clientTrackingRange(10)
						.build(seatId));

		ResourceKey<EntityType<?>> snowmanId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("snowman"));
		SNOWMAN = Registry.register(BuiltInRegistries.ENTITY_TYPE, snowmanId,
				EntityType.Builder.of(Snowman::new, MobCategory.MISC)
						.immuneTo(BlockTags.SNOW_GOLEM_IMMUNE_TO)
						.sized(0.7F, 1.9F)
						.eyeHeight(1.7F)
						.clientTrackingRange(8)
						.build(snowmanId));

		ResourceKey<EntityType<?>> frozenSnowmanId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("frozen_snowman"));
		FROZEN_SNOWMAN = Registry.register(BuiltInRegistries.ENTITY_TYPE, frozenSnowmanId,
				EntityType.Builder.of(FrozenSnowman::new, MobCategory.MISC)
						.immuneTo(BlockTags.SNOW_GOLEM_IMMUNE_TO)
						.sized(0.7F, 1.9F)
						.eyeHeight(1.7F)
						.clientTrackingRange(8)
						.build(frozenSnowmanId));

		ResourceKey<EntityType<?>> blueIceSnowmanId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("blue_ice_snowman"));
		BLUE_ICE_SNOWMAN = Registry.register(BuiltInRegistries.ENTITY_TYPE, blueIceSnowmanId,
				EntityType.Builder.of(BlueIceSnowman::new, MobCategory.MISC)
						.immuneTo(BlockTags.SNOW_GOLEM_IMMUNE_TO)
						.sized(0.7F, 1.9F)
						.eyeHeight(1.7F)
						.clientTrackingRange(8)
						.build(blueIceSnowmanId));

		ResourceKey<EntityType<?>> lashingPotatoHookId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("lashing_potato_hook"));
		LASHING_POTATO_HOOK = Registry.register(BuiltInRegistries.ENTITY_TYPE, lashingPotatoHookId,
				EntityType.Builder.<LashingPotatoHook>of(LashingPotatoHook::new, MobCategory.MISC)
						.noLootTable()
						.noSave()
						.noSummon()
						.sized(0.25F, 0.25F)
						.clientTrackingRange(4)
						.updateInterval(5)
						.build(lashingPotatoHookId));

		ResourceKey<EntityType<?>> grapplingHookId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("grappling_hook"));
		GRAPPLING_HOOK = Registry.register(BuiltInRegistries.ENTITY_TYPE, grapplingHookId,
				EntityType.Builder.<GrapplingHook>of(GrapplingHook::new, MobCategory.MISC)
						.noLootTable()
						.noSave()
						.noSummon()
						.sized(0.25F, 0.25F)
						.clientTrackingRange(4)
						.updateInterval(5)
						.build(grapplingHookId));

		ResourceKey<EntityType<?>> snareBallId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("snare_ball"));
		SNARE_BALL = Registry.register(BuiltInRegistries.ENTITY_TYPE, snareBallId,
				EntityType.Builder.<ThrownSnareBall>of(ThrownSnareBall::new, MobCategory.MISC)
						.noLootTable()
						.sized(0.5F, 0.5F)
						.clientTrackingRange(4)
						.updateInterval(10)
						.build(snareBallId));

		ResourceKey<EntityType<?>> rottenTomatoId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("rotten_tomato"));
		ROTTEN_TOMATO = Registry.register(BuiltInRegistries.ENTITY_TYPE, rottenTomatoId,
				EntityType.Builder.<ThrownRottenTomato>of(ThrownRottenTomato::new, MobCategory.MISC)
						.noLootTable()
						.sized(0.25F, 0.25F)
						.clientTrackingRange(4)
						.updateInterval(10)
						.build(rottenTomatoId));

		ResourceKey<EntityType<?>> coreBurnerId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("core_burner"));
		CORE_BURNER = Registry.register(BuiltInRegistries.ENTITY_TYPE, coreBurnerId,
				EntityType.Builder.<CoreBurner>of(CoreBurner::new, MobCategory.MISC)
						.noLootTable()
						.fireImmune()
						.sized(0.98F, 0.98F)
						.eyeHeight(0.15F)
						.clientTrackingRange(16)
						.updateInterval(1)
						.build(coreBurnerId));

		ResourceKey<EntityType<?>> largemouthBassId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("largemouth_bass"));
		LARGEMOUTH_BASS = Registry.register(BuiltInRegistries.ENTITY_TYPE, largemouthBassId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.LARGEMOUTH_BASS_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.6F, 0.5F)
						.eyeHeight(0.325F)
						.clientTrackingRange(4)
						.build(largemouthBassId));

		ResourceKey<EntityType<?>> bluegillId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("bluegill"));
		BLUEGILL = Registry.register(BuiltInRegistries.ENTITY_TYPE, bluegillId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 6, () -> ReticulaItems.BLUEGILL_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.45F, 0.5F)
						.eyeHeight(0.325F)
						.clientTrackingRange(4)
						.build(bluegillId));

		ResourceKey<EntityType<?>> rainbowTroutId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("rainbow_trout"));
		RAINBOW_TROUT = Registry.register(BuiltInRegistries.ENTITY_TYPE, rainbowTroutId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 4, () -> ReticulaItems.RAINBOW_TROUT_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.55F, 0.4F)
						.eyeHeight(0.26F)
						.clientTrackingRange(4)
						.build(rainbowTroutId));

		ResourceKey<EntityType<?>> yellowPerchId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("yellow_perch"));
		YELLOW_PERCH = Registry.register(BuiltInRegistries.ENTITY_TYPE, yellowPerchId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 6, () -> ReticulaItems.YELLOW_PERCH_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.5F, 0.4F)
						.eyeHeight(0.26F)
						.clientTrackingRange(4)
						.build(yellowPerchId));

		ResourceKey<EntityType<?>> northernPikeId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("northern_pike"));
		NORTHERN_PIKE = Registry.register(BuiltInRegistries.ENTITY_TYPE, northernPikeId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.NORTHERN_PIKE_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.7F, 0.4F)
						.eyeHeight(0.26F)
						.clientTrackingRange(4)
						.build(northernPikeId));

		ResourceKey<EntityType<?>> catfishId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("catfish"));
		CATFISH = Registry.register(BuiltInRegistries.ENTITY_TYPE, catfishId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.CATFISH_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.65F, 0.4F)
						.eyeHeight(0.26F)
						.clientTrackingRange(4)
						.build(catfishId));

		ResourceKey<EntityType<?>> carpId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("carp"));
		CARP = Registry.register(BuiltInRegistries.ENTITY_TYPE, carpId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 3, () -> ReticulaItems.CARP_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.6F, 0.5F)
						.eyeHeight(0.325F)
						.clientTrackingRange(4)
						.build(carpId));

		ResourceKey<EntityType<?>> sturgeonId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("sturgeon"));
		STURGEON = Registry.register(BuiltInRegistries.ENTITY_TYPE, sturgeonId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.STURGEON_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.9F, 0.45F)
						.eyeHeight(0.293F)
						.clientTrackingRange(6)
						.build(sturgeonId));

		ResourceKey<EntityType<?>> mackerelId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("mackerel"));
		MACKEREL = Registry.register(BuiltInRegistries.ENTITY_TYPE, mackerelId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 8, () -> ReticulaItems.MACKEREL_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.5F, 0.35F)
						.eyeHeight(0.227F)
						.clientTrackingRange(4)
						.build(mackerelId));

		ResourceKey<EntityType<?>> tunaId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("tuna"));
		TUNA = Registry.register(BuiltInRegistries.ENTITY_TYPE, tunaId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 4, () -> ReticulaItems.TUNA_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.8F, 0.6F)
						.eyeHeight(0.39F)
						.clientTrackingRange(6)
						.build(tunaId));

		ResourceKey<EntityType<?>> herringId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("herring"));
		HERRING = Registry.register(BuiltInRegistries.ENTITY_TYPE, herringId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 8, () -> ReticulaItems.HERRING_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.45F, 0.35F)
						.eyeHeight(0.227F)
						.clientTrackingRange(4)
						.build(herringId));

		ResourceKey<EntityType<?>> redSnapperId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("red_snapper"));
		RED_SNAPPER = Registry.register(BuiltInRegistries.ENTITY_TYPE, redSnapperId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 4, () -> ReticulaItems.RED_SNAPPER_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.55F, 0.5F)
						.eyeHeight(0.325F)
						.clientTrackingRange(4)
						.build(redSnapperId));

		ResourceKey<EntityType<?>> flounderId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("flounder"));
		FLOUNDER = Registry.register(BuiltInRegistries.ENTITY_TYPE, flounderId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.FLOUNDER_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.6F, 0.25F)
						.eyeHeight(0.163F)
						.clientTrackingRange(4)
						.build(flounderId));

		ResourceKey<EntityType<?>> swordfishId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("swordfish"));
		SWORDFISH = Registry.register(BuiltInRegistries.ENTITY_TYPE, swordfishId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.SWORDFISH_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.9F, 0.6F)
						.eyeHeight(0.39F)
						.clientTrackingRange(6)
						.build(swordfishId));

		ResourceKey<EntityType<?>> piranhaId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("piranha"));
		PIRANHA = Registry.register(BuiltInRegistries.ENTITY_TYPE, piranhaId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 8, () -> ReticulaItems.PIRANHA_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.45F, 0.45F)
						.eyeHeight(0.293F)
						.clientTrackingRange(4)
						.build(piranhaId));

		ResourceKey<EntityType<?>> alligatorGarId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("alligator_gar"));
		ALLIGATOR_GAR = Registry.register(BuiltInRegistries.ENTITY_TYPE, alligatorGarId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.ALLIGATOR_GAR_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.9F, 0.45F)
						.eyeHeight(0.293F)
						.clientTrackingRange(6)
						.build(alligatorGarId));

		ResourceKey<EntityType<?>> koiId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("koi"));
		KOI = Registry.register(BuiltInRegistries.ENTITY_TYPE, koiId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 4, () -> ReticulaItems.KOI_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.6F, 0.45F)
						.eyeHeight(0.293F)
						.clientTrackingRange(4)
						.build(koiId));

		ResourceKey<EntityType<?>> lionfishId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("lionfish"));
		LIONFISH = Registry.register(BuiltInRegistries.ENTITY_TYPE, lionfishId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.LIONFISH_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.6F, 0.6F)
						.eyeHeight(0.39F)
						.clientTrackingRange(4)
						.build(lionfishId));

		ResourceKey<EntityType<?>> anglerfishId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("anglerfish"));
		ANGLERFISH = Registry.register(BuiltInRegistries.ENTITY_TYPE, anglerfishId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.ANGLERFISH_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.7F, 0.7F)
						.eyeHeight(0.455F)
						.clientTrackingRange(4)
						.build(anglerfishId));

		ResourceKey<EntityType<?>> arcticCharId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("arctic_char"));
		ARCTIC_CHAR = Registry.register(BuiltInRegistries.ENTITY_TYPE, arcticCharId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 4, () -> ReticulaItems.ARCTIC_CHAR_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.55F, 0.4F)
						.eyeHeight(0.26F)
						.clientTrackingRange(4)
						.build(arcticCharId));

		ResourceKey<EntityType<?>> eelId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("eel"));
		EEL = Registry.register(BuiltInRegistries.ENTITY_TYPE, eelId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 1, () -> ReticulaItems.EEL_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.7F, 0.3F)
						.eyeHeight(0.195F)
						.clientTrackingRange(4)
						.build(eelId));

		ResourceKey<EntityType<?>> cavefishId = ResourceKey.create(Registries.ENTITY_TYPE, Reticula.id("cavefish"));
		CAVEFISH = Registry.register(BuiltInRegistries.ENTITY_TYPE, cavefishId,
				EntityType.Builder.<WildFish>of((type, level) -> new WildFish(type, level, 4, () -> ReticulaItems.CAVEFISH_BUCKET), MobCategory.WATER_AMBIENT)
						.sized(0.45F, 0.35F)
						.eyeHeight(0.227F)
						.clientTrackingRange(4)
						.build(cavefishId));
	}

	public static void bootstrap() {
		FabricDefaultAttributeRegistry.register(TROPICAL_SLIME, Monster.createMonsterAttributes());
		// The spawn list is the sky_lagoon structure's spawn_overrides. Slimes ignore light like vanilla's swamp and slime
		// chunk ones do, and thinning the rolls stops an always-valid island from filling the monster cap at noon.
		SpawnPlacements.register(TROPICAL_SLIME, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL
						&& (EntitySpawnReason.isSpawner(reason) || level.getBlockState(pos.below()).is(ReticulaBlocks.LAGOON_TURF) && random.nextInt(4) == 0)
						&& Mob.checkMobSpawnRules(type, level, reason, pos, random));
		FabricDefaultAttributeRegistry.register(MOOBLOOM, AbstractCow.createAttributes());
		SpawnPlacements.register(MOOBLOOM, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FLOWER_FOREST), MobCategory.CREATURE, MOOBLOOM, 8, 4, 4);
		FabricDefaultAttributeRegistry.register(MOOLIP, AbstractCow.createAttributes());
		SpawnPlacements.register(MOOLIP, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FLOWER_FOREST), MobCategory.CREATURE, MOOLIP, 8, 4, 4);
		FabricDefaultAttributeRegistry.register(ICEOLOGER, Evoker.createAttributes());
		SpawnPlacements.register(ICEOLOGER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS, Biomes.SNOWY_SLOPES), MobCategory.MONSTER,
				ICEOLOGER, 5, 1, 1);
		FabricDefaultAttributeRegistry.register(BUTTERFLY, FlyingCritter.createAttributes());
		SpawnPlacements.register(BUTTERFLY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Butterfly::checkButterflySpawnRules);
		FabricDefaultAttributeRegistry.register(CRAB, Crab.createAttributes());
		SpawnPlacements.register(CRAB, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Crab::checkCrabSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.BEACH, Biomes.MANGROVE_SWAMP), MobCategory.CREATURE, CRAB, 6, 2, 4);
		FabricDefaultAttributeRegistry.register(BROWN_BEAR, PolarBear.createAttributes());
		SpawnPlacements.register(BROWN_BEAR, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST),
				MobCategory.CREATURE, BROWN_BEAR, 4, 1, 2);
		FabricDefaultAttributeRegistry.register(LARGEMOUTH_BASS, WildFish.createAttributes(4.0));
		SpawnPlacements.register(LARGEMOUTH_BASS, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER),
				MobCategory.WATER_AMBIENT, LARGEMOUTH_BASS, 2, 1, 1);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SWAMP),
				MobCategory.WATER_AMBIENT, LARGEMOUTH_BASS, 3, 1, 1);
		FabricDefaultAttributeRegistry.register(BLUEGILL, WildFish.createAttributes(3.0));
		SpawnPlacements.register(BLUEGILL, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER, Biomes.SWAMP),
				MobCategory.WATER_AMBIENT, BLUEGILL, 2, 3, 5);
		FabricDefaultAttributeRegistry.register(RAINBOW_TROUT, WildFish.createAttributes(3.0));
		SpawnPlacements.register(RAINBOW_TROUT, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER),
				MobCategory.WATER_AMBIENT, RAINBOW_TROUT, 2, 2, 4);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FROZEN_RIVER),
				MobCategory.WATER_AMBIENT, RAINBOW_TROUT, 1, 1, 3);
		FabricDefaultAttributeRegistry.register(YELLOW_PERCH, WildFish.createAttributes(3.0));
		SpawnPlacements.register(YELLOW_PERCH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER),
				MobCategory.WATER_AMBIENT, YELLOW_PERCH, 2, 3, 5);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FROZEN_RIVER),
				MobCategory.WATER_AMBIENT, YELLOW_PERCH, 1, 2, 4);
		FabricDefaultAttributeRegistry.register(NORTHERN_PIKE, WildFish.createAttributes(6.0));
		SpawnPlacements.register(NORTHERN_PIKE, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER, Biomes.FROZEN_RIVER),
				MobCategory.WATER_AMBIENT, NORTHERN_PIKE, 1, 1, 1);
		FabricDefaultAttributeRegistry.register(CATFISH, WildFish.createAttributes(5.0));
		SpawnPlacements.register(CATFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER),
				MobCategory.WATER_AMBIENT, CATFISH, 1, 1, 1);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SWAMP),
				MobCategory.WATER_AMBIENT, CATFISH, 3, 1, 1);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.MANGROVE_SWAMP),
				MobCategory.WATER_AMBIENT, CATFISH, 2, 1, 1);
		FabricDefaultAttributeRegistry.register(CARP, WildFish.createAttributes(4.0));
		SpawnPlacements.register(CARP, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER),
				MobCategory.WATER_AMBIENT, CARP, 1, 1, 3);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SWAMP),
				MobCategory.WATER_AMBIENT, CARP, 2, 1, 3);
		FabricDefaultAttributeRegistry.register(STURGEON, WildFish.createAttributes(10.0));
		SpawnPlacements.register(STURGEON, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER),
				MobCategory.WATER_AMBIENT, STURGEON, 1, 1, 1);
		FabricDefaultAttributeRegistry.register(MACKEREL, WildFish.createAttributes(3.0));
		SpawnPlacements.register(MACKEREL, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN),
				MobCategory.WATER_AMBIENT, MACKEREL, 4, 4, 8);
		FabricDefaultAttributeRegistry.register(TUNA, WildFish.createAttributes(8.0));
		SpawnPlacements.register(TUNA, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DEEP_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN),
				MobCategory.WATER_AMBIENT, TUNA, 2, 2, 4);
		FabricDefaultAttributeRegistry.register(HERRING, WildFish.createAttributes(3.0));
		SpawnPlacements.register(HERRING, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.OCEAN, Biomes.DEEP_OCEAN),
				MobCategory.WATER_AMBIENT, HERRING, 4, 5, 8);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN),
				MobCategory.WATER_AMBIENT, HERRING, 5, 5, 8);
		FabricDefaultAttributeRegistry.register(RED_SNAPPER, WildFish.createAttributes(4.0));
		SpawnPlacements.register(RED_SNAPPER, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN),
				MobCategory.WATER_AMBIENT, RED_SNAPPER, 5, 2, 4);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.WARM_OCEAN),
				MobCategory.WATER_AMBIENT, RED_SNAPPER, 4, 2, 4);
		FabricDefaultAttributeRegistry.register(FLOUNDER, WildFish.createAttributes(3.0));
		SpawnPlacements.register(FLOUNDER, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN),
				MobCategory.WATER_AMBIENT, FLOUNDER, 2, 1, 1);
		FabricDefaultAttributeRegistry.register(SWORDFISH, WildFish.createAttributes(12.0));
		SpawnPlacements.register(SWORDFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DEEP_OCEAN, Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN),
				MobCategory.WATER_AMBIENT, SWORDFISH, 1, 1, 1);
		FabricDefaultAttributeRegistry.register(PIRANHA, WildFish.createAttributes(3.0));
		SpawnPlacements.register(PIRANHA, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE),
				MobCategory.WATER_AMBIENT, PIRANHA, 5, 4, 8);
		FabricDefaultAttributeRegistry.register(ALLIGATOR_GAR, WildFish.createAttributes(12.0));
		SpawnPlacements.register(ALLIGATOR_GAR, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SWAMP),
				MobCategory.WATER_AMBIENT, ALLIGATOR_GAR, 1, 1, 1);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.MANGROVE_SWAMP),
				MobCategory.WATER_AMBIENT, ALLIGATOR_GAR, 2, 1, 1);
		FabricDefaultAttributeRegistry.register(KOI, WildFish.createAttributes(4.0));
		SpawnPlacements.register(KOI, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.CHERRY_GROVE),
				MobCategory.WATER_AMBIENT, KOI, 5, 2, 4);
		FabricDefaultAttributeRegistry.register(LIONFISH, WildFish.createAttributes(4.0));
		SpawnPlacements.register(LIONFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.WARM_OCEAN),
				MobCategory.WATER_AMBIENT, LIONFISH, 4, 1, 1);
		FabricDefaultAttributeRegistry.register(ANGLERFISH, WildFish.createAttributes(8.0));
		SpawnPlacements.register(ANGLERFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkDeepSeaSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DEEP_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_FROZEN_OCEAN),
				MobCategory.WATER_AMBIENT, ANGLERFISH, 3, 1, 1);
		FabricDefaultAttributeRegistry.register(ARCTIC_CHAR, WildFish.createAttributes(3.0));
		SpawnPlacements.register(ARCTIC_CHAR, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FROZEN_RIVER),
				MobCategory.WATER_AMBIENT, ARCTIC_CHAR, 3, 2, 4);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN),
				MobCategory.WATER_AMBIENT, ARCTIC_CHAR, 5, 2, 4);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN),
				MobCategory.WATER_AMBIENT, ARCTIC_CHAR, 2, 2, 4);
		FabricDefaultAttributeRegistry.register(EEL, WildFish.createAttributes(4.0));
		SpawnPlacements.register(EEL, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkFreshwaterSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER, Biomes.MANGROVE_SWAMP),
				MobCategory.WATER_AMBIENT, EEL, 1, 1, 1);
		FabricDefaultAttributeRegistry.register(CAVEFISH, WildFish.createAttributes(3.0));
		SpawnPlacements.register(CAVEFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WildFish::checkCaveSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DRIPSTONE_CAVES),
				MobCategory.WATER_AMBIENT, CAVEFISH, 10, 2, 4);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.LUSH_CAVES),
				MobCategory.WATER_AMBIENT, CAVEFISH, 10, 2, 4);
		FabricDefaultAttributeRegistry.register(SNOWMAN, Snowman.createAttributes());
		FabricDefaultAttributeRegistry.register(FROZEN_SNOWMAN, FrozenSnowman.createAttributes());
		FabricDefaultAttributeRegistry.register(BLUE_ICE_SNOWMAN, BlueIceSnowman.createAttributes());
	}

	private ReticulaEntities() {
	}
}
