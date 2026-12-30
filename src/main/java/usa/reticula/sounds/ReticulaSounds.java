package usa.reticula.sounds;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

import usa.reticula.Reticula;

/** Registry for every Reticula Standards custom sound event. */
public final class ReticulaSounds {
	/** Plays vanilla's own campfire-extinguish audio (see sounds.json) under our own subtitle - see StoveBlock. */
	public static final SoundEvent WORKSHOP_CRUSHER = register("workshop.crusher");
	public static final SoundEvent WORKSHOP_WASHER = register("workshop.washer");
	public static final SoundEvent WORKSHOP_PRESS = register("workshop.press");
	public static final SoundEvent WORKSHOP_LATHE = register("workshop.lathe");
	public static final SoundEvent WORKSHOP_WIRE_MILL = register("workshop.wire_mill");
	public static final SoundEvent ELECTRIC_WINDER = register("electric.winder");
	public static final SoundEvent ELECTRIC_ASSEMBLER = register("electric.assembler");

	public static final SoundEvent STOVE_PLACE_ITEM = register("block.stove.place_item");
	/** Plays vanilla's horse saddle audio, a buckle and leather (see sounds.json), under our own subtitle - see ToolBeltNetworking. */
	public static final SoundEvent TOOL_BELT_SWAP = register("item.tool_belt.swap");
	/** Plays vanilla's bundle insert audio (see sounds.json) under our own subtitle - see PackingTapeItem. */
	public static final SoundEvent PACKAGED_BLOCK_PACK = register("block.packaged_block.pack");
	/** Plays vanilla's bundle remove-one audio (see sounds.json) under our own subtitle - see PackagedBlock. */
	public static final SoundEvent PACKAGED_BLOCK_UNPACK = register("block.packaged_block.unpack");

	/** Cut from a real boiling-water recording by dev_sounds/cooking_pot/gen.py; the simmer is the same one slowed and muffled. */
	public static final SoundEvent COOKING_POT_BOIL = register("block.cooking_pot.boil");
	public static final SoundEvent COOKING_POT_SIMMER = register("block.cooking_pot.simmer");

	/** Crab and butterfly sounds are our own, cut from CC0 recordings by dev_sounds/critters/gen.py. */
	public static final SoundEvent CRAB_AMBIENT = register("entity.crab.ambient");
	public static final SoundEvent CRAB_BUBBLE = register("entity.crab.bubble");
	public static final SoundEvent CRAB_WAVE = register("entity.crab.wave");
	public static final SoundEvent CRAB_ANGRY = register("entity.crab.angry");
	public static final SoundEvent CRAB_SCUTTLE = register("entity.crab.scuttle");
	public static final SoundEvent CRAB_PINCH = register("entity.crab.pinch");
	public static final SoundEvent CRAB_HURT = register("entity.crab.hurt");
	public static final SoundEvent CRAB_DEATH = register("entity.crab.death");
	public static final SoundEvent BUTTERFLY_AMBIENT = register("entity.butterfly.ambient");
	public static final SoundEvent BUTTERFLY_HURT = register("entity.butterfly.hurt");
	public static final SoundEvent BUTTERFLY_DEATH = register("entity.butterfly.death");

	/** Vanilla grass, gravel and wood audio (see sounds.json); HoneySoundLayer adds a honey squelch on top. */
	public static final SoundEvent LAGOON_TURF_BREAK = register("block.lagoon_turf.break");
	public static final SoundEvent LAGOON_TURF_STEP = register("block.lagoon_turf.step");
	public static final SoundEvent LAGOON_TURF_PLACE = register("block.lagoon_turf.place");
	public static final SoundEvent LAGOON_TURF_HIT = register("block.lagoon_turf.hit");
	public static final SoundEvent LAGOON_TURF_FALL = register("block.lagoon_turf.fall");
	public static final SoundEvent LAGOON_LOAM_BREAK = register("block.lagoon_loam.break");
	public static final SoundEvent LAGOON_LOAM_STEP = register("block.lagoon_loam.step");
	public static final SoundEvent LAGOON_LOAM_PLACE = register("block.lagoon_loam.place");
	public static final SoundEvent LAGOON_LOAM_HIT = register("block.lagoon_loam.hit");
	public static final SoundEvent LAGOON_LOAM_FALL = register("block.lagoon_loam.fall");
	public static final SoundEvent JELLYPALM_BREAK = register("block.jellypalm.break");
	public static final SoundEvent JELLYPALM_STEP = register("block.jellypalm.step");
	public static final SoundEvent JELLYPALM_PLACE = register("block.jellypalm.place");
	public static final SoundEvent JELLYPALM_HIT = register("block.jellypalm.hit");
	public static final SoundEvent JELLYPALM_FALL = register("block.jellypalm.fall");
	public static final ResourceKey<BlockSoundSet> LAGOON_TURF_SOUNDS = ResourceKey.create(Registries.BLOCK_SOUND_SET, Reticula.id("lagoon_turf"));
	public static final ResourceKey<BlockSoundSet> LAGOON_LOAM_SOUNDS = ResourceKey.create(Registries.BLOCK_SOUND_SET, Reticula.id("lagoon_loam"));
	public static final ResourceKey<BlockSoundSet> JELLYPALM_SOUNDS = ResourceKey.create(Registries.BLOCK_SOUND_SET, Reticula.id("jellypalm"));

	public static final Holder<SoundEvent> MUSIC_DISC_SUNDAY_CLOTHES = registerForHolder("music_disc.sunday_clothes");
	public static final Holder<SoundEvent> MUSIC_DISC_SET_THE_WORLD_ON_FIRE = registerForHolder("music_disc.set_the_world_on_fire");
	public static final Holder<SoundEvent> MUSIC_DISC_MEET_AGAIN = registerForHolder("music_disc.meet_again");
	public static final Holder<SoundEvent> MUSIC_DISC_TIME_GO_FISHING = registerForHolder("music_disc.time_go_fishing");
	public static final Holder<SoundEvent> MUSIC_DISC_NO_TIME_FOR_CAUTION = registerForHolder("music_disc.no_time_for_caution");
	public static final Holder<SoundEvent> MUSIC_DISC_LIBETS_DELAY = registerForHolder("music_disc.libets_delay");
	public static final Holder<SoundEvent> MUSIC_DISC_AT_DOOMS_GATE = registerForHolder("music_disc.at_dooms_gate");
	public static final Holder<SoundEvent> MUSIC_DISC_COMPLEX = registerForHolder("music_disc.complex");
	public static final Holder<SoundEvent> MUSIC_DISC_LAVENDER_TOWN = registerForHolder("music_disc.lavender_town");
	public static final Holder<SoundEvent> MUSIC_DISC_BURNING_MEMORY = registerForHolder("music_disc.burning_memory");
	public static final Holder<SoundEvent> MUSIC_DISC_LOBOTOMY = registerForHolder("music_disc.lobotomy");
	public static final Holder<SoundEvent> MUSIC_DISC_HALO = registerForHolder("music_disc.halo");

	private static SoundEvent register(final String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, Reticula.id(name), SoundEvent.createVariableRangeEvent(Reticula.id(name)));
	}

	/** Music discs hand a Holder to their jukebox_song JSON, like vanilla's SoundEvents.MUSIC_DISC_*. */
	private static Holder<SoundEvent> registerForHolder(final String name) {
		return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, Reticula.id(name), SoundEvent.createVariableRangeEvent(Reticula.id(name)));
	}

	public static void bootstrap() {
		// Triggers class init / registration.
	}

	private ReticulaSounds() {
	}
}
