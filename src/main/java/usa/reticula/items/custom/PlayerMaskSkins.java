package usa.reticula.items.custom;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import net.minecraft.util.StringUtil;
import net.minecraft.world.item.component.ResolvableProfile;

/**
 * Turns what's typed into the player mask's skin screen into the {@code minecraft:profile} component a player head
 * would carry. Run on both sides: the client to reject bad input before sending, the server because it never
 * trusts the client's copy.
 * <p>
 * Skin links must be Mojang texture URLs ({@code textures.minecraft.net/texture/<hash>}, or just the hash): authlib's
 * {@code unpackTextures} accepts an unsigned {@code textures} property (which is how custom-textured heads work in
 * vanilla) but drops any texture whose URL isn't on Mojang's allowed texture domains, so any other host would
 * silently render as Steve.
 */
public final class PlayerMaskSkins {
	public static final int MAX_INPUT_LENGTH = 256;

	private static final Pattern TEXTURE_URL = Pattern.compile("^(?:https?://)?textures\\.minecraft\\.net/texture/([0-9a-f]{32,64})/?$");
	private static final Pattern TEXTURE_HASH = Pattern.compile("^[0-9a-f]{32,64}$");

	private PlayerMaskSkins() {}

	/** An empty success means "clear the skin"; an error carries the message to show the player. */
	public static DataResult<Optional<ResolvableProfile>> parse(final String rawInput) {
		final String input = rawInput.strip();
		if (input.isEmpty()) {
			return DataResult.success(Optional.empty());
		}

		final String lower = input.toLowerCase(Locale.ROOT);
		final Matcher url = TEXTURE_URL.matcher(lower);
		if (url.matches()) {
			return fromTextureHash(url.group(1));
		}
		if (TEXTURE_HASH.matcher(lower).matches()) {
			return fromTextureHash(lower);
		}
		if (lower.contains("://") || lower.contains("/")) {
			return DataResult.error(() -> "Only textures.minecraft.net skin links are supported");
		}
		if (StringUtil.isValidPlayerName(input)) {
			return DataResult.success(Optional.of(ResolvableProfile.createUnresolved(input)));
		}
		return DataResult.error(() -> "Not a valid player name or skin link");
	}

	/** Same {@code {properties:[{name:"textures",value:...}]}} shape as a custom head given via {@code /give}. */
	private static DataResult<Optional<ResolvableProfile>> fromTextureHash(final String hash) {
		final JsonObject skin = new JsonObject();
		skin.addProperty("url", "http://textures.minecraft.net/texture/" + hash);
		final JsonObject textures = new JsonObject();
		textures.add("SKIN", skin);
		final JsonObject payload = new JsonObject();
		payload.add("textures", textures);

		final JsonObject property = new JsonObject();
		property.addProperty("name", "textures");
		property.addProperty("value", Base64.getEncoder().encodeToString(payload.toString().getBytes(StandardCharsets.UTF_8)));
		final JsonArray properties = new JsonArray();
		properties.add(property);
		final JsonObject profile = new JsonObject();
		profile.add("properties", properties);

		return ResolvableProfile.CODEC.parse(JsonOps.INSTANCE, profile).map(Optional::of);
	}
}
