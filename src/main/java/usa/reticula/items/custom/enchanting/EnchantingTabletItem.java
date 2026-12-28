package usa.reticula.items.custom.enchanting;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.enchanting.InfuserOptions;
import usa.reticula.blocks.custom.enchanting.InfusingRecipe;

/**
 * An enchanting tablet, found in structures ({@link EnchantingTablets}). Each structure's tablet is its own item, its
 * enchantments fixed when it's registered. Right-click to learn them: every level of each, up to its max, goes into the
 * player's recipe book as {@link InfusingRecipe}s, which is what the spell book offers. The tablet crumbles once read, so copy
 * it first to share it. A tablet that teaches nothing new is kept.
 * <p>
 * The enchantments are kept as keys because the enchantment registry is data-driven and doesn't exist yet when items
 * register; they're looked up (at max level) when the tablet is read or its tooltip is drawn.
 */
public class EnchantingTabletItem extends Item {
	private final List<ResourceKey<Enchantment>> enchantments;

	public EnchantingTabletItem(final Item.Properties properties, final List<ResourceKey<Enchantment>> enchantments) {
		super(properties);
		this.enchantments = List.copyOf(enchantments);
	}

	public List<ResourceKey<Enchantment>> enchantments() {
		return this.enchantments;
	}

	/** This tablet's enchantments at their max levels; ones a datapack removed are skipped. */
	public ItemEnchantments carved(final HolderLookup.@Nullable Provider registries) {
		if (registries == null) {
			return ItemEnchantments.EMPTY;
		}
		final HolderLookup.RegistryLookup<Enchantment> lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
		final ItemEnchantments.Mutable carved = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
		for (final ResourceKey<Enchantment> key : this.enchantments) {
			lookup.get(key).ifPresent(holder -> carved.set(holder, holder.value().getMaxLevel()));
		}
		return carved.toImmutable();
	}

	@Override
	public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display, final Consumer<Component> builder,
			final TooltipFlag flag) {
		for (final var entry : this.carved(context.registries()).entrySet()) {
			builder.accept(Enchantment.getFullname(entry.getKey(), entry.getIntValue()).copy().withStyle(ChatFormatting.GRAY));
		}
		super.appendHoverText(stack, context, display, builder, flag);
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		final ItemStack stack = player.getItemInHand(hand);
		if (!(player instanceof final ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		final ItemEnchantments taught = this.carved(level.registryAccess());
		final List<RecipeHolder<?>> unknown = InfuserOptions.unknownRecipesIn(serverPlayer, taught);
		if (unknown.isEmpty()) {
			serverPlayer.sendOverlayMessage(Component.translatable("item.reticula.enchanting_tablet.nothing_new").withStyle(ChatFormatting.GRAY));
			level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.8F);
			return InteractionResult.FAIL;
		}

		serverPlayer.awardRecipes(unknown);
		serverPlayer.sendOverlayMessage(learnedMessage(taught, unknown));
		stack.consume(1, serverPlayer);
		level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.1F);
		level.playSound(null, player.blockPosition(), SoundEvents.DECORATED_POT_SHATTER, SoundSource.PLAYERS, 0.7F, 1.2F);
		if (level instanceof final ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.2, player.getZ(), 40, 0.4, 0.5, 0.4, 0.8);
		}
		return InteractionResult.SUCCESS;
	}

	/** "Learned: Respiration III, Depth Strider III", naming each enchantment that taught something, at the tablet's level. */
	private static Component learnedMessage(final ItemEnchantments taught, final List<RecipeHolder<?>> learned) {
		final MutableComponent list = Component.empty();
		boolean first = true;
		for (final var entry : taught.entrySet()) {
			final boolean any = learned.stream().anyMatch(holder -> holder.value() instanceof final InfusingRecipe recipe && recipe.enchantment().equals(entry.getKey()));
			if (!any) {
				continue;
			}
			if (!first) {
				list.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
			}
			list.append(Enchantment.getFullname(entry.getKey(), entry.getIntValue()).copy().withStyle(ChatFormatting.LIGHT_PURPLE));
			first = false;
		}
		return Component.translatable("item.reticula.enchanting_tablet.learned").withStyle(ChatFormatting.GRAY).append(CommonComponents.SPACE).append(list);
	}
}
