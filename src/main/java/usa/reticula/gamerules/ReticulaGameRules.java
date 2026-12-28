package usa.reticula.gamerules;

import com.mojang.serialization.Codec;

import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;

import usa.reticula.Reticula;

public final class ReticulaGameRules {
	public static final GameRule<Integer> COPPER_WIRE_NETWORK_CAP;
	public static final GameRule<Integer> ELYTRA_ROCKET_REFERENCE_SPEED;
	public static final GameRule<Boolean> FISHING_MINIGAME;
	public static final GameRule<Boolean> RECIPE_LOCKS;
	public static final GameRule<Boolean> SHARED_RECIPE_UNLOCKS;
	public static final GameRule<Boolean> TERMITES_EAT_BUILDS;

	static {
		final MinMaxBounds.Bounds<Integer> copperWireNetworkCapBounds = MinMaxBounds.Bounds.atLeast(1);
		COPPER_WIRE_NETWORK_CAP = Registry.register(BuiltInRegistries.GAME_RULE, Reticula.id("copper_wire_network_cap"),
				new GameRule<>(GameRuleCategory.UPDATES, GameRuleType.INT, new IntegerArgument(copperWireNetworkCapBounds),
						GameRuleTypeVisitor::visitInteger, ExtraCodecs.inRange(Codec.INT, copperWireNetworkCapBounds.asRange()), i -> i, 1024,
						FeatureFlagSet.of()));

		final MinMaxBounds.Bounds<Integer> elytraRocketReferenceSpeedBounds = MinMaxBounds.Bounds.atLeast(1);
		ELYTRA_ROCKET_REFERENCE_SPEED = Registry.register(BuiltInRegistries.GAME_RULE, Reticula.id("elytra_rocket_reference_speed"),
				new GameRule<>(GameRuleCategory.PLAYER, GameRuleType.INT, new IntegerArgument(elytraRocketReferenceSpeedBounds),
						GameRuleTypeVisitor::visitInteger, ExtraCodecs.inRange(Codec.INT, elytraRocketReferenceSpeedBounds.asRange()), i -> i, 10,
						FeatureFlagSet.of()));

		FISHING_MINIGAME = Registry.register(BuiltInRegistries.GAME_RULE, Reticula.id("fishing_minigame"),
				new GameRule<>(GameRuleCategory.PLAYER, GameRuleType.BOOL, BooleanArgument.INSTANCE, GameRuleTypeVisitor::visitBoolean, Codec.BOOL,
						b -> b ? 1 : 0, true, FeatureFlagSet.of()));

		RECIPE_LOCKS = Registry.register(BuiltInRegistries.GAME_RULE, Reticula.id("recipe_locks"),
				new GameRule<>(GameRuleCategory.PLAYER, GameRuleType.BOOL, BooleanArgument.INSTANCE, GameRuleTypeVisitor::visitBoolean, Codec.BOOL,
						b -> b ? 1 : 0, true, FeatureFlagSet.of()));

		SHARED_RECIPE_UNLOCKS = Registry.register(BuiltInRegistries.GAME_RULE, Reticula.id("shared_recipe_unlocks"),
				new GameRule<>(GameRuleCategory.PLAYER, GameRuleType.BOOL, BooleanArgument.INSTANCE, GameRuleTypeVisitor::visitBoolean, Codec.BOOL,
						b -> b ? 1 : 0, false, FeatureFlagSet.of()));

		TERMITES_EAT_BUILDS = Registry.register(BuiltInRegistries.GAME_RULE, Reticula.id("termites_eat_builds"),
				new GameRule<>(GameRuleCategory.UPDATES, GameRuleType.BOOL, BooleanArgument.INSTANCE, GameRuleTypeVisitor::visitBoolean, Codec.BOOL,
						b -> b ? 1 : 0, true, FeatureFlagSet.of()));
	}

	private ReticulaGameRules() {
	}

	public static void bootstrap() {
	}
}
