package usa.reticula.commands;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.Util;
import net.minecraft.world.Container;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;

/**
 * The inventory, ender chest and worn slots of somebody who isn't on, read out of their save file and written back
 * after every click. Only those are touched; the rest of the file goes back as it was.
 * <p>
 * The game reads the file while a player is still connecting, before they're in the player list, so
 * {@code PlayerListOfflineInvseeMixin} shuts the screen right before that read, and none can be opened after it.
 */
public final class OfflineInventory {
	private static final String INVENTORY = "Inventory";
	private static final String ENDER = "EnderItems";
	private static final String EQUIPMENT = "equipment";
	private static final Codec<List<ItemStackWithSlot>> ITEMS = ItemStackWithSlot.CODEC.listOf();

	private final MinecraftServer server;
	private final NameAndId who;
	private final CompoundTag data;
	private final EntityEquipment equipment = new EntityEquipment();
	/** Vanilla's own slot layout; nothing used here needs the player it has none of. */
	final Inventory inventory = new Inventory(null, this.equipment);
	final PlayerEnderChestContainer ender = new PlayerEnderChestContainer();
	final SimpleContainer worn = new SimpleContainer(PlayerWornItems.SIZE);
	/** What the file holds, as these containers would write it, so that only looking changes nothing. */
	private CompoundTag written;
	private boolean backedUp;

	private OfflineInventory(final MinecraftServer server, final NameAndId who, final CompoundTag data) {
		this.server = server;
		this.who = who;
		this.data = data;
	}

	/** Null if there's no save for them. Throws rather than opening a save with items it can't read, and so would lose. */
	static OfflineInventory read(final MinecraftServer server, final NameAndId who) {
		final CompoundTag data = server.getPlayerList().loadPlayerData(who).orElse(null);
		if (data == null) {
			return null;
		}
		final OfflineInventory offline = new OfflineInventory(server, who, data);
		offline.load();
		offline.written = offline.encode();
		return offline;
	}

	private void load() {
		fill(this.inventory, this.data.get(INVENTORY), Inventory.INVENTORY_SIZE);
		fill(this.ender, this.data.get(ENDER), this.ender.getContainerSize());
		final Tag equipped = this.data.get(EQUIPMENT);
		if (equipped != null) {
			this.equipment.setAll(EntityEquipment.CODEC.parse(this.ops(), equipped).getOrThrow());
		}
		Tag wornTag = this.data.getCompoundOrEmpty(AttachmentTarget.NBT_ATTACHMENT_KEY).get(wornKey());
		if (wornTag == null) {
			wornTag = this.data.get(wornKey()); // Saved before the worn slots were an attachment.
		}
		if (wornTag != null) {
			final SimpleContainer saved = PlayerWornItems.ATTACHMENT.persistenceCodec().parse(this.ops(), wornTag).getOrThrow();
			for (int i = 0; i < PlayerWornItems.SIZE; i++) {
				this.worn.setItem(i, saved.getItem(i));
			}
		}
	}

	private void fill(final Container container, final Tag saved, final int size) {
		if (saved == null) {
			return;
		}
		for (final ItemStackWithSlot item : ITEMS.parse(this.ops(), saved).getOrThrow()) {
			if (item.isValidInContainer(size)) {
				container.setItem(item.slot(), item.stack());
			}
		}
	}

	private CompoundTag encode() {
		final CompoundTag tag = new CompoundTag();
		tag.put(INVENTORY, this.items(this.inventory, Inventory.INVENTORY_SIZE));
		tag.put(ENDER, this.items(this.ender, this.ender.getContainerSize()));
		tag.put(EQUIPMENT, EntityEquipment.CODEC.encodeStart(this.ops(), this.equipment).getOrThrow());
		tag.put(wornKey(), PlayerWornItems.ATTACHMENT.persistenceCodec().encodeStart(this.ops(), this.worn).getOrThrow());
		return tag;
	}

	private Tag items(final Container container, final int size) {
		final List<ItemStackWithSlot> items = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			final ItemStack stack = container.getItem(i);
			if (!stack.isEmpty()) {
				items.add(new ItemStackWithSlot(i, stack));
			}
		}
		return ITEMS.encodeStart(this.ops(), items).getOrThrow();
	}

	private DynamicOps<Tag> ops() {
		return this.server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
	}

	private static String wornKey() {
		return PlayerWornItems.ATTACHMENT.identifier().toString();
	}

	UUID id() {
		return this.who.id();
	}

	/** False once they're on their way in. */
	boolean away() {
		if (this.server.getPlayerList().getPlayer(this.who.id()) != null) {
			return false;
		}
		final List<Connection> connections = this.server.getConnection().getConnections();
		synchronized (connections) {
			return connections.stream().noneMatch(connection -> connection.isConnected()
					&& connection.getPacketListener() instanceof final ServerConfigurationPacketListenerImpl joining
					&& joining.getOwner().id().equals(this.who.id()));
		}
	}

	void save() {
		final CompoundTag now = this.encode();
		if (now.equals(this.written)) {
			return;
		}
		this.data.put(INVENTORY, now.get(INVENTORY));
		this.data.put(ENDER, now.get(ENDER));
		this.data.put(EQUIPMENT, now.get(EQUIPMENT));
		final CompoundTag attachments = this.data.getCompoundOrEmpty(AttachmentTarget.NBT_ATTACHMENT_KEY);
		attachments.put(wornKey(), now.get(wornKey()));
		this.data.put(AttachmentTarget.NBT_ATTACHMENT_KEY, attachments);
		this.data.remove(wornKey());
		NbtUtils.addCurrentDataVersion(this.data);
		try {
			final Path folder = this.server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
			final Path temp = Files.createTempFile(folder, this.who.id() + "-", ".dat");
			NbtIo.writeCompressed(this.data, temp);
			final Path real = folder.resolve(this.who.id() + ".dat");
			// .dat_old keeps them as they were before the screen was opened, not as of the click before this one.
			if (this.backedUp) {
				Files.move(temp, real, StandardCopyOption.REPLACE_EXISTING);
			} else {
				Util.safeReplaceFile(real, temp, folder.resolve(this.who.id() + ".dat_old"));
				this.backedUp = true;
			}
			this.written = now;
		} catch (final IOException e) {
			Reticula.LOGGER.error("Couldn't save the offline inventory of {}", this.who.name(), e);
		}
	}

	/** Shuts any screen on this player's file, which is about to be read. */
	public static void release(final MinecraftServer server, final UUID id) {
		for (final ServerPlayer viewer : List.copyOf(server.getPlayerList().getPlayers())) {
			if (viewer.containerMenu instanceof final InvseeMenu menu && id.equals(menu.offline())) {
				viewer.closeContainer();
			}
		}
	}
}
