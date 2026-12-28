package usa.reticula.sounds.client;

import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import usa.reticula.sounds.ReticulaSounds;

/**
 * Plays a honey squelch along with every sky lagoon block sound. sounds.json can only pick one file per event, never stack
 * two, and a premixed file would mean shipping vanilla's audio. Listening for our own events covers placing, breaking,
 * hitting, walking and landing at once without a mixin.
 */
public final class HoneySoundLayer implements SoundEventListener {
	private static final float VOLUME = 0.8F;
	private static final Map<Identifier, SoundEvent> HONEY = Map.ofEntries(
			Map.entry(ReticulaSounds.LAGOON_TURF_BREAK.location(), honey("break")),
			Map.entry(ReticulaSounds.LAGOON_TURF_STEP.location(), honey("step")),
			Map.entry(ReticulaSounds.LAGOON_TURF_PLACE.location(), honey("place")),
			Map.entry(ReticulaSounds.LAGOON_TURF_HIT.location(), honey("hit")),
			Map.entry(ReticulaSounds.LAGOON_TURF_FALL.location(), honey("fall")),
			Map.entry(ReticulaSounds.LAGOON_LOAM_BREAK.location(), honey("break")),
			Map.entry(ReticulaSounds.LAGOON_LOAM_STEP.location(), honey("step")),
			Map.entry(ReticulaSounds.LAGOON_LOAM_PLACE.location(), honey("place")),
			Map.entry(ReticulaSounds.LAGOON_LOAM_HIT.location(), honey("hit")),
			Map.entry(ReticulaSounds.LAGOON_LOAM_FALL.location(), honey("fall")),
			Map.entry(ReticulaSounds.JELLYPALM_BREAK.location(), honey("break")),
			Map.entry(ReticulaSounds.JELLYPALM_STEP.location(), honey("step")),
			Map.entry(ReticulaSounds.JELLYPALM_PLACE.location(), honey("place")),
			Map.entry(ReticulaSounds.JELLYPALM_HIT.location(), honey("hit")),
			Map.entry(ReticulaSounds.JELLYPALM_FALL.location(), honey("fall")));

	private HoneySoundLayer() {
	}

	/** Vanilla only names these in its block_sound_set data, so there are no constants to use. */
	private static SoundEvent honey(final String kind) {
		return SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block.honey_block." + kind));
	}

	public static void register(final Minecraft client) {
		client.getSoundManager().addListener(new HoneySoundLayer());
	}

	@Override
	public void onPlaySound(final SoundInstance sound, final WeighedSoundEvents events, final float range, final boolean flag) {
		final SoundEvent honey = HONEY.get(sound.getIdentifier());
		if (honey != null) {
			Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(honey, sound.getSource(), sound.getVolume() * VOLUME,
					sound.getPitch(), SoundInstance.createUnseededRandom(), sound.getX(), sound.getY(), sound.getZ()));
		}
	}
}
