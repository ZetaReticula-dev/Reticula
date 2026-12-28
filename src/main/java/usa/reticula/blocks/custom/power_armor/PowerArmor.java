package usa.reticula.blocks.custom.power_armor;

import usa.reticula.Reticula;
import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.blocks.custom.power.Surroundings;
import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.serialization.Codec;
import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;


/**
 * Getting into power armor, wearing it, and getting out. Worn, it's an ordinary item in the chest slot, but the only way to put it
 * there is to walk into the block. What it does for you are attribute modifiers on the item, swapped for worse ones once it's empty;
 * {@link PowerSuit} has them.
 */
public final class PowerArmor {
	/** How long it takes to open or close. */
	public static final int MOVING_TICKS = 24;
	/** How far into opening the panels let go, all at once. Before that the wheel turns, and then nothing moves for a moment. */
	public static final float PANELS_START = 0.6F;

	/** When it closed around whoever wears it, so that everyone's game can show that happening. */
	public static final DataComponentType<Long> PUT_ON_AT = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Reticula.id("put_on_at"),
			DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());

	private static final double PER_SECOND_IDLE = 1.0;
	private static final double PER_SECOND_WALKING = 3.0;
	private static final double PER_SECOND_SPRINTING = 6.0;
	private static final double PER_DAMAGE = 10.0;
	private static final double PER_BLOCK_FALLEN = 10.0;
	private static final double FALL_THAT_COSTS_NOTHING = 3.0;
	private static final int TICKS_PER_SECOND = 20;
	/** The part of its power below which it warns you. */
	private static final int LOW = 10;
	/** How far along the armor's depth you may be from its middle and still count as in it. The front plate stops you about there. */
	private static final double NEARLY_CENTRED = 0.2;
	/** Close enough to the armor someone just got out of to tell whether they've really left it. */
	private static final double NEAR = 16.0;

	private static final Map<Player, Wearer> WEARERS = new WeakHashMap<>();

	private PowerArmor() {
	}

	/** What the server keeps in mind about a player. None of it matters enough to save. */
	private static final class Wearer {
		/** The armor they've just got out of. It's still open around them, and shouldn't close again right away. */
		private @Nullable GlobalPos left;
		/** Power used that hasn't been taken yet. */
		private double owed;
		private double fallen;
	}

	/** Sent by a player who wants to get out. */
	public record StepOut() implements CustomPacketPayload {
		public static final StepOut INSTANCE = new StepOut();
		public static final Type<StepOut> TYPE = new Type<>(Reticula.id("step_out"));
		public static final StreamCodec<RegistryFriendlyByteBuf, StepOut> CODEC = StreamCodec.unit(INSTANCE);

		@Override
		public Type<StepOut> type() {
			return TYPE;
		}
	}

	/** Deliberately without {@link DataComponents#EQUIPPABLE}, or it could be put on from the inventory. */
	public static Item.Properties itemProperties(final Item.Properties properties, final PowerSuit suit) {
		return properties.stacksTo(1).attributes(suit.powered());
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(StepOut.TYPE, StepOut.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(StepOut.TYPE, (payload, context) -> Surroundings.get().around(context.player(), () -> leave(context.player())));
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (shouldEnter(player, player.level(), player.position())) {
					enter(player, player.level(), player.blockPosition());
				}
				wear(player);
			}
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) -> {
			if (entity instanceof ServerPlayer player && !blocked && !source.is(DamageTypeTags.BYPASSES_ARMOR) && !worn(player).isEmpty()) {
				wearer(player).owed += damage * PER_DAMAGE;
			}
		});
	}

	private static Wearer wearer(final Player player) {
		return WEARERS.computeIfAbsent(player, ignored -> new Wearer());
	}

	/** The power armor someone has on, or an empty stack. */
	public static ItemStack worn(final LivingEntity entity) {
		final ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
		return suit(stack) != null ? stack : ItemStack.EMPTY;
	}

	/** Which kind of power armor it is, if it is any. */
	public static @Nullable PowerSuit suit(final ItemStack stack) {
		return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof PowerArmorBlock block ? block.suit() : null;
	}

	public static int power(final ItemStack armor) {
		return armor.getOrDefault(ReticulaDataComponents.STORED_POWER, 0);
	}

	static Component reading(final int power, final PowerSuit suit) {
		return Component.translatable("message.reticula.battery", power, suit.capacity());
	}

	/** How far worn armor still has to close. 0 is shut. */
	public static float openness(final ItemStack armor, final long gameTime, final float partialTicks) {
		final Long since = armor.get(PUT_ON_AT);
		return since == null ? 0.0F : Math.clamp(1.0F - (gameTime - since + partialTicks) / MOVING_TICKS, 0.0F, 1.0F);
	}

	/** Whether someone stands in open armor, about where they'd wear it. */
	static boolean isInside(final Player player, final BlockPos lower) {
		return isInside(player.position(), player.level().getBlockState(lower), lower);
	}

	private static boolean isInside(final Vec3 feet, final BlockState state, final BlockPos lower) {
		if (!PowerArmorBlock.isOpen(state) || state.getValue(PowerArmorBlock.HALF) != DoubleBlockHalf.LOWER) {
			return false;
		}
		final Vec3 off = feet.subtract(Vec3.atBottomCenterOf(lower));
		final Direction.Axis depth = state.getValue(PowerArmorBlock.FACING).getAxis();
		return off.y >= -0.01 && off.y < 0.5 && Math.abs(off.get(depth)) <= NEARLY_CENTRED && Math.abs(off.x) < 0.5 && Math.abs(off.z) < 0.5;
	}

	/**
	 * Whether someone has just walked into open armor.
	 *
	 * @param level where the armor would be, which for someone on a ship's copy isn't where they are
	 * @param feet where they stand in there
	 */
	public static boolean shouldEnter(final ServerPlayer player, final ServerLevel level, final Vec3 feet) {
		if (player.isSpectator() || !player.isAlive() || player.isPassenger()) {
			return false;
		}
		final BlockPos lower = BlockPos.containing(feet);
		final Wearer wearer = wearer(player);
		if (wearer.left != null && wearer.left.dimension() == level.dimension()) {
			if (wearer.left.pos().equals(lower)) {
				return false;
			}
			if (wearer.left.pos().closerThan(lower, NEAR)) {
				wearer.left = null;
			}
		}
		// They can already stand in it while it opens around them, but it only closes once it has finished opening.
		return level.isLoaded(lower) && isInside(feet, level.getBlockState(lower), lower)
				&& level.getBlockEntity(lower) instanceof PowerArmorBlockEntity armor && !armor.isOpening();
	}

	/** Takes the block away and puts it on. */
	public static void enter(final Player player, final ServerLevel level, final BlockPos lower) {
		final BlockState standing = level.getBlockState(lower);
		if (!(player instanceof ServerPlayer wearer) || !(level.getBlockEntity(lower) instanceof PowerArmorBlockEntity armor)
				|| !(standing.getBlock() instanceof PowerArmorBlock block) || !level.mayInteract(player, lower)) {
			return;
		}
		final ItemStack before = player.getItemBySlot(EquipmentSlot.CHEST);
		if (EnchantmentHelper.has(before, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
			player.sendOverlayMessage(Component.translatable("message.reticula.power_armor.cursed").withStyle(ChatFormatting.GOLD));
			return;
		}
		final ItemStack stack = new ItemStack(block);
		final int power = (int) armor.power();
		stack.set(PUT_ON_AT, level.getGameTime());
		setPower(stack, block.suit(), power);
		final Direction facing = standing.getValue(PowerArmorBlock.FACING);

		// The upper half goes quietly, or it would break with a crunch as soon as the lower one is gone.
		final BlockState air = Blocks.AIR.defaultBlockState();
		level.setBlock(lower.above(), air, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		level.setBlock(lower, air, Block.UPDATE_ALL);
		air.updateNeighbourShapes(level, lower.above(), Block.UPDATE_CLIENTS);
		level.updateNeighborsAt(lower.above(), block);

		player.setItemSlot(EquipmentSlot.CHEST, stack);
		player.getInventory().placeItemBackInInventory(before, Prediction.SERVER_ONLY);
		playPanels(level, lower, false);
		if (Surroundings.get().isReallyThere(player)) {
			wearer.connection.teleport(lower.getX() + 0.5, lower.getY(), lower.getZ() + 0.5, facing.toYRot(), player.getXRot());
		}
		player.sendOverlayMessage(power > 0 ? reading(power, block.suit())
				: Component.translatable("message.reticula.power_armor.empty").withStyle(ChatFormatting.RED));
	}

	/** Leaves the armor standing where they are, open behind them. Always succeeds or says why not. */
	public static boolean leave(final ServerPlayer player) {
		final ItemStack armor = worn(player);
		if (!(armor.getItem() instanceof BlockItem item) || !player.isAlive() || player.isSpectator()) {
			return false;
		}
		if (!player.onGround() || player.isPassenger()) {
			return refuse(player, "message.reticula.power_armor.stand_still");
		}
		final ServerLevel level = player.level();
		BlockPos lower = BlockPos.containing(player.position());
		if (!isFree(level, lower)) {
			// They're on a slab, a carpet or something else that isn't a whole block high.
			lower = lower.above();
		}
		if (!isFree(level, lower) || !isFree(level, lower.above())) {
			return refuse(player, "message.reticula.power_armor.no_room");
		}
		if (!player.mayBuild() || !level.mayInteract(player, lower)) {
			return refuse(player, "message.reticula.power_armor.not_here");
		}
		final int power = power(armor);
		player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		wearer(player).left = GlobalPos.of(level.dimension(), lower);
		final Direction facing = player.getDirection();
		PowerArmorBlock.placeAround(level, lower, item.getBlock().defaultBlockState().setValue(PowerArmorBlock.FACING, facing), power);
		if (Surroundings.get().isReallyThere(player)) {
			player.connection.teleport(lower.getX() + 0.5, lower.getY(), lower.getZ() + 0.5, facing.toYRot(), player.getXRot());
		}
		return true;
	}

	private static boolean isFree(final ServerLevel level, final BlockPos pos) {
		return level.isInsideBuildHeight(pos.getY()) && level.getBlockState(pos).canBeReplaced();
	}

	private static boolean refuse(final ServerPlayer player, final String why) {
		player.sendOverlayMessage(Component.translatable(why).withStyle(ChatFormatting.GOLD));
		return false;
	}

	/** What a hit to its electronics takes away at once. */
	public static void drain(final LivingEntity entity, final int power) {
		final ItemStack armor = worn(entity);
		final PowerSuit suit = suit(armor);
		if (suit != null && power(armor) > 0) {
			setPower(armor, suit, Math.max(power(armor) - power, 0));
			if (power(armor) == 0 && entity instanceof ServerPlayer player) {
				warn(player, "message.reticula.power_armor.empty", ChatFormatting.RED);
			}
			entity.level().playSound(null, entity.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 1.4F);
		}
	}

	private static void setPower(final ItemStack armor, final PowerSuit suit, final int power) {
		armor.set(ReticulaDataComponents.STORED_POWER, power);
		armor.set(DataComponents.ATTRIBUTE_MODIFIERS, power > 0 ? suit.powered() : suit.empty());
	}

	/** One tick of wearing it. */
	private static void wear(final ServerPlayer player) {
		final ItemStack armor = worn(player);
		final PowerSuit suit = suit(armor);
		final Wearer wearer = wearer(player);
		if (suit == null) {
			wearer.owed = 0.0;
			wearer.fallen = 0.0;
			return;
		}
		// It softens any fall, but that takes a lot of power at once.
		if (player.onGround() && wearer.fallen > FALL_THAT_COSTS_NOTHING && power(armor) > 0) {
			wearer.owed += (wearer.fallen - FALL_THAT_COSTS_NOTHING) * PER_BLOCK_FALLEN;
			player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.3F, 0.7F);
		}
		wearer.fallen = player.fallDistance;
		wearer.owed += perSecond(player) * suit.appetite() / TICKS_PER_SECOND;
		if (player.tickCount % TICKS_PER_SECOND != 0) {
			return;
		}
		final int used = (int) wearer.owed;
		wearer.owed -= used;
		final int before = power(armor);
		final int after = Math.clamp(before - used, 0, suit.capacity());
		if (after == before || player.hasInfiniteMaterials()) {
			return;
		}
		setPower(armor, suit, after);
		final int low = suit.capacity() / LOW;
		if (after == 0) {
			warn(player, "message.reticula.power_armor.empty", ChatFormatting.RED);
			player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 0.8F);
		} else if (after <= low && before > low) {
			warn(player, "message.reticula.power_armor.low", ChatFormatting.GOLD);
			player.level().playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.5F, 0.7F);
		}
	}

	private static double perSecond(final ServerPlayer player) {
		final Input input = player.getLastClientInput();
		if (player.isPassenger() || !(input.forward() || input.backward() || input.left() || input.right() || input.jump())) {
			return PER_SECOND_IDLE;
		}
		return player.isSprinting() ? PER_SECOND_SPRINTING : PER_SECOND_WALKING;
	}

	private static void warn(final ServerPlayer player, final String message, final ChatFormatting colour) {
		player.sendOverlayMessage(Component.translatable(message).withStyle(colour));
	}

	static void playWheel(final ServerLevel level, final BlockPos pos) {
		level.playSound((Entity) null, pos, SoundEvents.COPPER_GOLEM_SPIN, SoundSource.BLOCKS, 0.8F, 0.7F);
	}

	static void playPanels(final ServerLevel level, final BlockPos pos, final boolean opening) {
		level.playSound((Entity) null, pos, opening ? SoundEvents.COPPER_DOOR_OPEN : SoundEvents.COPPER_DOOR_CLOSE, SoundSource.BLOCKS, 0.9F, 0.7F);
		level.playSound((Entity) null, pos, opening ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.25F, 0.6F);
	}
}
