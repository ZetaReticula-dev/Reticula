package usa.reticula.items.custom.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

import usa.reticula.items.custom.GliderStamina;

/**
 * The stamina wheel beside the crosshair: green, emptying clockwise, and pulsing red while exhausted. Only shown when
 * stamina isn't full. Plotted pixel by pixel so it stays on the GUI's pixel grid at any fill level.
 */
public final class GliderStaminaHud implements HudElement {
	private static final int CENTER_X_OFFSET = 20;
	private static final int RADIUS = 7;
	private static final float RING_OUTER = 6.5F;
	private static final float RING_INNER = 3.5F;
	private static final float OUTLINE = 1.0F;

	private static final int OUTLINE_COLOR = 0xC0101810;
	private static final int EMPTY_COLOR = 0x90303830;
	private static final int FULL_COLOR = 0xFF5BD84A;
	private static final int EXHAUSTED_COLOR = 0xFFE03A2E;
	private static final int EXHAUSTED_DARK_COLOR = 0xFF8E201A;
	private static final int PULSE_TICKS = 5;

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		final LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || player.isSpectator() || !player.hasAttached(GliderStamina.ATTACHMENT)) {
			return;
		}
		final GliderStamina stamina = GliderStamina.of(player);
		final float filled = (float) stamina.amount() / GliderStamina.MAX;
		final int filledColor;
		if (!stamina.exhausted()) {
			filledColor = FULL_COLOR;
		} else {
			filledColor = player.tickCount / PULSE_TICKS % 2 == 0 ? EXHAUSTED_COLOR : EXHAUSTED_DARK_COLOR;
		}

		final int centerX = graphics.guiWidth() / 2 + CENTER_X_OFFSET;
		final int centerY = graphics.guiHeight() / 2;
		for (int y = -RADIUS; y <= RADIUS; y++) {
			for (int x = -RADIUS; x <= RADIUS; x++) {
				final float distance = Mth.sqrt(x * x + y * y);
				if (distance > RING_OUTER + OUTLINE || distance < RING_INNER - OUTLINE) {
					continue;
				}
				final int color;
				if (distance > RING_OUTER || distance < RING_INNER) {
					color = OUTLINE_COLOR;
				} else {
					// 0 at the top, growing counterclockwise, so the wheel empties clockwise from the top.
					final double turn = Mth.positiveModulo(Math.atan2(-x, -y) / (Math.PI * 2.0), 1.0);
					color = turn < filled ? filledColor : EMPTY_COLOR;
				}
				graphics.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
			}
		}
	}
}
