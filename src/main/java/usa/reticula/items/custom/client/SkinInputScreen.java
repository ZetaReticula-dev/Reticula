package usa.reticula.items.custom.client;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

import usa.reticula.items.custom.PlayerMaskNetworking;
import usa.reticula.items.custom.PlayerMaskSkins;
import usa.reticula.items.custom.SkinTalismanNetworking;

/**
 * The "player name or skin link" screen shared by the player mask and the skin talisman. Laid out like vanilla's
 * command block screen (one wide {@link EditBox}, Done/Cancel underneath). It returns to whatever screen it was opened
 * from rather than closing it: for the mask that keeps the server-side menu open, so the slot the payload points at
 * is still the one clicked.
 */
public class SkinInputScreen extends Screen {
	private static final Component INPUT_LABEL = Component.translatable("item.reticula.player_mask.edit.input");
	private static final Component INPUT_HINT = Component.translatable("item.reticula.player_mask.edit.hint");
	private static final Component CLEAR_NOTE = Component.translatable("item.reticula.player_mask.edit.clear");

	private final @Nullable Screen parent;
	private final String initialValue;
	private final Consumer<String> submit;
	private EditBox input;
	private Button doneButton;
	private @Nullable Component error;

	public SkinInputScreen(final @Nullable Screen parent, final Component title, final String initialValue, final Consumer<String> submit) {
		super(title);
		this.parent = parent;
		this.initialValue = initialValue;
		this.submit = submit;
	}

	public static SkinInputScreen forPlayerMask(final @Nullable Screen parent, final Slot slot) {
		return new SkinInputScreen(parent, Component.translatable("item.reticula.player_mask.edit"), currentName(slot.getItem()), input -> {
			final Minecraft minecraft = Minecraft.getInstance();
			final boolean playerInventory = slot.container instanceof Inventory;
			final int containerId = minecraft.player != null ? minecraft.player.containerMenu.containerId : 0;
			final int index = playerInventory ? slot.getContainerSlot() : slot.index;
			ClientPlayNetworking.send(new PlayerMaskNetworking.SetSkinPayload(playerInventory, containerId, index, input));
		});
	}

	public static SkinInputScreen forSkinTalisman(final ItemStack stack, final InteractionHand hand) {
		return new SkinInputScreen(null, Component.translatable("item.reticula.skin_talisman.edit"), currentName(stack),
				input -> ClientPlayNetworking.send(new SkinTalismanNetworking.SetSkinPayload(hand, input)));
	}

	private static String currentName(final ItemStack stack) {
		final ResolvableProfile profile = stack.get(DataComponents.PROFILE);
		return profile != null ? profile.name().orElse("") : "";
	}

	@Override
	protected void init() {
		final String previous = this.input != null ? this.input.getValue() : this.initialValue;
		this.input = new EditBox(this.font, this.width / 2 - 150, 60, 300, 20, INPUT_LABEL);
		this.input.setMaxLength(PlayerMaskSkins.MAX_INPUT_LENGTH);
		this.input.setHint(INPUT_HINT);
		this.input.setValue(previous);
		this.input.setResponder(this::validate);
		this.addRenderableWidget(this.input);

		this.doneButton = this.addRenderableWidget(
				Button.builder(CommonComponents.GUI_DONE, button -> this.onDone()).bounds(this.width / 2 - 4 - 150, 120, 150, 20).build());
		this.addRenderableWidget(
				Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).bounds(this.width / 2 + 4, 120, 150, 20).build());
		this.validate(this.input.getValue());
	}

	@Override
	protected void setInitialFocus() {
		this.setInitialFocus(this.input);
	}

	private void validate(final String value) {
		this.error = PlayerMaskSkins.parse(value).error().map(e -> (Component) Component.literal(e.message())).orElse(null);
		this.doneButton.active = this.error == null;
	}

	private void onDone() {
		if (this.error != null) {
			return;
		}
		this.submit.accept(this.input.getValue());
		this.onClose();
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public boolean keyPressed(final KeyEvent event) {
		if (super.keyPressed(event)) {
			return true;
		}
		if (event.isConfirmation()) {
			this.onDone();
			return true;
		}
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(this.font, this.title, this.width / 2, 20, -1);
		graphics.text(this.font, INPUT_LABEL, this.width / 2 - 150 + 1, 50, -6250336);
		graphics.text(this.font, this.error != null ? this.error : CLEAR_NOTE, this.width / 2 - 150 + 1, 86,
				this.error != null ? 0xFFFF5555 : -6250336);
	}
}
