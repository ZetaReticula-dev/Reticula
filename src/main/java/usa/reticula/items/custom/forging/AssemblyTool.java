package usa.reticula.items.custom.forging;

import java.util.List;
import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.items.ReticulaItems;

/**
 * What the assembly anvil can put together, like the tool buttons of Tinkers' Construct's tinker station. Each tool
 * lists its parts in slot order, with where that slot sits on the anvil's screen (item position, screen-relative):
 * Tinkers'-style, the slots trace the tool's shape (head top-right, handle bottom-left). The result is always the
 * vanilla item of the parts' {@link ForgeMaterial} (our own {@code steel_*} item for steel, which vanilla lacks), so its stats come straight from vanilla; a {@link ToolHandleItem}'s
 * wood rides along on it as {@link ReticulaDataComponents#HANDLE_WOOD}. Enum order is the order of
 * the screen's buttons and {@code id} doubles as the menu button id.
 *
 * <p>{@link #HAMMER_HEAD} and {@link #DOLABRA_HEAD} make a part rather than a tool: two heads of one metal welded into the
 * bigger head (pickaxe + pickaxe, pickaxe + axe). It's the only way to get a first hammer or dolabra head, since those
 * have no sand cast (see {@link ForgePartShape#ironCastOnly}); once a player has one they pour an iron cast around it.
 * The metal adds up: two 3-ingot heads make the 6-ingot head the iron cast takes.
 */
public enum AssemblyTool {
	PICKAXE(0, "pickaxe", ForgePartShape.PICKAXE_HEAD),
	AXE(1, "axe", ForgePartShape.AXE_HEAD),
	SHOVEL(2, "shovel", ForgePartShape.SHOVEL_HEAD),
	HOE(3, "hoe", ForgePartShape.HOE_HEAD),
	SWORD(4, "sword", (ForgePartShape) null),
	SPEAR(5, "spear", ForgePartShape.SPEAR_HEAD),
	HELMET(6, "helmet", ForgePartShape.HELMET_PLATE),
	CHESTPLATE(7, "chestplate", ForgePartShape.CHESTPLATE_PLATE),
	LEGGINGS(8, "leggings", ForgePartShape.LEGGINGS_PLATE),
	BOOTS(9, "boots", ForgePartShape.BOOTS_PLATE),
	HAMMER(10, "hammer", ForgePartShape.HAMMER_HEAD),
	DOLABRA(11, "dolabra", ForgePartShape.DOLABRA_HEAD),
	HAMMER_HEAD(12, "hammer_head", List.of(new Part(ForgePartShape.PICKAXE_HEAD, AssemblyTool.WELD_LEFT_X, AssemblyTool.WELD_Y),
			new Part(ForgePartShape.PICKAXE_HEAD, AssemblyTool.WELD_RIGHT_X, AssemblyTool.WELD_Y))),
	DOLABRA_HEAD(13, "dolabra_head", List.of(new Part(ForgePartShape.PICKAXE_HEAD, AssemblyTool.WELD_LEFT_X, AssemblyTool.WELD_Y),
			new Part(ForgePartShape.AXE_HEAD, AssemblyTool.WELD_RIGHT_X, AssemblyTool.WELD_Y))),
	KNIFE(14, "knife", ForgePartShape.KNIFE_BLADE);

	private static final int HEAD_X = 95;
	private static final int HEAD_Y = 23;
	private static final int TOOL_HANDLE_X = 75;
	private static final int TOOL_HANDLE_Y = 43;
	private static final int BLADE_X = 99;
	private static final int BLADE_Y = 19;
	private static final int GUARD_X = 83;
	private static final int GUARD_Y = 35;
	private static final int SWORD_HANDLE_X = 67;
	private static final int SWORD_HANDLE_Y = 51;
	private static final int PLATE_X = 83;
	private static final int PLATE_Y = 35;
	private static final int ARMOR_CLOTH_X = 73;
	private static final int ARMOR_PLATE_X = 93;
	private static final int WELD_LEFT_X = 73;
	private static final int WELD_RIGHT_X = 93;
	private static final int WELD_Y = 35;

	private final int id;
	private final String name;
	private final List<Part> parts;

	/** {@code main} is the head or plate; the sword (blade + guard + handle) is the one tool with more than that and a handle. */
	AssemblyTool(final int id, final String name, final @Nullable ForgePartShape main) {
		this.id = id;
		this.name = name;
		if (main == null) {
			this.parts = List.of(new Part(ForgePartShape.SWORD_BLADE, BLADE_X, BLADE_Y), new Part(ForgePartShape.SWORD_GUARD, GUARD_X, GUARD_Y),
					new Part(null, SWORD_HANDLE_X, SWORD_HANDLE_Y));
		} else if (main.isArmorPlate()) {
			this.parts = List.of(new Part(main, ARMOR_PLATE_X, PLATE_Y), new Part(null, ARMOR_CLOTH_X, PLATE_Y, this.clothPiece(main)));
		} else {
			this.parts = List.of(new Part(main, HEAD_X, HEAD_Y), new Part(null, TOOL_HANDLE_X, TOOL_HANDLE_Y));
		}
	}

	private Item clothPiece(final ForgePartShape plate) {
		return switch (plate) {
			case HELMET_PLATE -> ReticulaItems.CLOTH_HELMET;
			case CHESTPLATE_PLATE -> ReticulaItems.CLOTH_CHESTPLATE;
			case LEGGINGS_PLATE -> ReticulaItems.CLOTH_LEGGINGS;
			default -> ReticulaItems.CLOTH_BOOTS;
		};
	}

	/** A tool whose slots don't follow the head + handle shape: the head welds, two heads side by side. */
	AssemblyTool(final int id, final String name, final List<Part> parts) {
		this.id = id;
		this.name = name;
		this.parts = parts;
	}

	public int id() {
		return this.id;
	}

	public List<Part> parts() {
		return this.parts;
	}

	public Component displayName() {
		return Component.translatable("assembly_tool.reticula." + this.name);
	}

	/** What the screen's button shows: the iron version. */
	public ItemStack icon() {
		return new ItemStack(this.result(ForgeMaterial.IRON));
	}

	/**
	 * The vanilla item these parts make in {@code material}; null where there is none (stone armor, a stone knife). The
	 * hammer and dolabra (and their heads) are ours and only come in the metals an iron cast pours; the
	 * knife is ours too, in every metal.
	 */
	public @Nullable Item result(final ForgeMaterial material) {
		return switch (this) {
			case PICKAXE -> switch (material) {
				case STONE -> Items.STONE_PICKAXE;
				case COPPER -> Items.COPPER_PICKAXE;
				case IRON -> Items.IRON_PICKAXE;
				case GOLD -> Items.GOLDEN_PICKAXE;
				case NETHERITE -> Items.NETHERITE_PICKAXE;
				case STEEL -> ReticulaItems.STEEL_PICKAXE;
			};
			case AXE -> switch (material) {
				case STONE -> Items.STONE_AXE;
				case COPPER -> Items.COPPER_AXE;
				case IRON -> Items.IRON_AXE;
				case GOLD -> Items.GOLDEN_AXE;
				case NETHERITE -> Items.NETHERITE_AXE;
				case STEEL -> ReticulaItems.STEEL_AXE;
			};
			case SHOVEL -> switch (material) {
				case STONE -> Items.STONE_SHOVEL;
				case COPPER -> Items.COPPER_SHOVEL;
				case IRON -> Items.IRON_SHOVEL;
				case GOLD -> Items.GOLDEN_SHOVEL;
				case NETHERITE -> Items.NETHERITE_SHOVEL;
				case STEEL -> ReticulaItems.STEEL_SHOVEL;
			};
			case HOE -> switch (material) {
				case STONE -> Items.STONE_HOE;
				case COPPER -> Items.COPPER_HOE;
				case IRON -> Items.IRON_HOE;
				case GOLD -> Items.GOLDEN_HOE;
				case NETHERITE -> Items.NETHERITE_HOE;
				case STEEL -> ReticulaItems.STEEL_HOE;
			};
			case SWORD -> switch (material) {
				case STONE -> Items.STONE_SWORD;
				case COPPER -> Items.COPPER_SWORD;
				case IRON -> Items.IRON_SWORD;
				case GOLD -> Items.GOLDEN_SWORD;
				case NETHERITE -> Items.NETHERITE_SWORD;
				case STEEL -> ReticulaItems.STEEL_SWORD;
			};
			case SPEAR -> switch (material) {
				case STONE -> Items.STONE_SPEAR;
				case COPPER -> Items.COPPER_SPEAR;
				case IRON -> Items.IRON_SPEAR;
				case GOLD -> Items.GOLDEN_SPEAR;
				case NETHERITE -> Items.NETHERITE_SPEAR;
				case STEEL -> ReticulaItems.STEEL_SPEAR;
			};
			case HELMET -> switch (material) {
				case STONE -> null;
				case COPPER -> Items.COPPER_HELMET;
				case IRON -> Items.IRON_HELMET;
				case GOLD -> Items.GOLDEN_HELMET;
				case NETHERITE -> Items.NETHERITE_HELMET;
				case STEEL -> ReticulaItems.STEEL_HELMET;
			};
			case CHESTPLATE -> switch (material) {
				case STONE -> null;
				case COPPER -> Items.COPPER_CHESTPLATE;
				case IRON -> Items.IRON_CHESTPLATE;
				case GOLD -> Items.GOLDEN_CHESTPLATE;
				case NETHERITE -> Items.NETHERITE_CHESTPLATE;
				case STEEL -> ReticulaItems.STEEL_CHESTPLATE;
			};
			case LEGGINGS -> switch (material) {
				case STONE -> null;
				case COPPER -> Items.COPPER_LEGGINGS;
				case IRON -> Items.IRON_LEGGINGS;
				case GOLD -> Items.GOLDEN_LEGGINGS;
				case NETHERITE -> Items.NETHERITE_LEGGINGS;
				case STEEL -> ReticulaItems.STEEL_LEGGINGS;
			};
			case BOOTS -> switch (material) {
				case STONE -> null;
				case COPPER -> Items.COPPER_BOOTS;
				case IRON -> Items.IRON_BOOTS;
				case GOLD -> Items.GOLDEN_BOOTS;
				case NETHERITE -> Items.NETHERITE_BOOTS;
				case STEEL -> ReticulaItems.STEEL_BOOTS;
			};
			case HAMMER -> switch (material) {
				case STONE, COPPER -> null;
				case IRON -> ReticulaItems.IRON_HAMMER;
				case GOLD -> ReticulaItems.GOLDEN_HAMMER;
				case NETHERITE -> ReticulaItems.NETHERITE_HAMMER;
				case STEEL -> ReticulaItems.STEEL_HAMMER;
			};
			case DOLABRA -> switch (material) {
				case STONE, COPPER -> null;
				case IRON -> ReticulaItems.IRON_DOLABRA;
				case GOLD -> ReticulaItems.GOLDEN_DOLABRA;
				case NETHERITE -> ReticulaItems.NETHERITE_DOLABRA;
				case STEEL -> ReticulaItems.STEEL_DOLABRA;
			};
			case HAMMER_HEAD -> switch (material) {
				case STONE, COPPER -> null;
				case IRON -> ReticulaItems.IRON_HAMMER_HEAD;
				case GOLD -> ReticulaItems.GOLDEN_HAMMER_HEAD;
				case NETHERITE -> ReticulaItems.NETHERITE_HAMMER_HEAD;
				case STEEL -> ReticulaItems.STEEL_HAMMER_HEAD;
			};
			case DOLABRA_HEAD -> switch (material) {
				case STONE, COPPER -> null;
				case IRON -> ReticulaItems.IRON_DOLABRA_HEAD;
				case GOLD -> ReticulaItems.GOLDEN_DOLABRA_HEAD;
				case NETHERITE -> ReticulaItems.NETHERITE_DOLABRA_HEAD;
				case STEEL -> ReticulaItems.STEEL_DOLABRA_HEAD;
			};
			case KNIFE -> switch (material) {
				case STONE -> null;
				case COPPER -> ReticulaItems.COPPER_KNIFE;
				case IRON -> ReticulaItems.IRON_KNIFE;
				case GOLD -> ReticulaItems.GOLDEN_KNIFE;
				case NETHERITE -> ReticulaItems.NETHERITE_KNIFE;
				case STEEL -> ReticulaItems.STEEL_KNIFE;
			};
		};
	}

	/**
	 * What {@code inputs} (one stack per part, in slot order) assemble into, or empty if a part is missing or wrong, the
	 * parts are of different materials, or vanilla has no such item in that material.
	 */
	public Optional<ItemStack> assemble(final List<ItemStack> inputs) {
		ForgeMaterial material = null;
		for (int i = 0; i < this.parts.size(); i++) {
			final Part part = this.parts.get(i);
			final ItemStack stack = i < inputs.size() ? inputs.get(i) : ItemStack.EMPTY;
			if (!part.accepts(stack)) {
				return Optional.empty();
			}
			if (part.shape() == null) {
				continue;
			}
			final Optional<ForgeMaterial> partMaterial = ForgeMaterial.ofPart(stack);
			if (partMaterial.isEmpty() || material != null && material != partMaterial.get()) {
				return Optional.empty();
			}
			material = partMaterial.get();
		}
		final Item result = material == null ? null : this.result(material);
		if (result == null) {
			return Optional.empty();
		}
		final ItemStack tool = new ItemStack(result);
		for (int i = 0; i < this.parts.size(); i++) {
			if (this.parts.get(i).shape() == null && this.parts.get(i).required() == null) {
				tool.set(ReticulaDataComponents.HANDLE_WOOD, inputs.get(i).get(ReticulaDataComponents.HANDLE_WOOD));
			}
		}
		return Optional.of(tool);
	}

	public static @Nullable AssemblyTool byId(final int id) {
		final AssemblyTool[] values = values();
		return id >= 0 && id < values.length ? values[id] : null;
	}

	/**
	 * One slot of a tool: a {@link ForgePartItem} of {@code shape}, or a handle (a stick or a {@link ToolHandleItem}) when
	 * {@code shape} is null. {@code x}
	 * and {@code y} are the slot's item position on the anvil's screen.
	 */
	public record Part(@Nullable ForgePartShape shape, int x, int y, @Nullable Item required) {
		public Part(final @Nullable ForgePartShape shape, final int x, final int y) {
			this(shape, x, y, null);
		}

		public boolean accepts(final ItemStack stack) {
			if (this.required != null) {
				return stack.is(this.required);
			}
			if (this.shape == null) {
				return stack.is(Items.STICK) || stack.is(ReticulaItems.TOOL_HANDLE);
			}
			return stack.getItem() instanceof final ForgePartItem part && part.shape() == this.shape;
		}

		/** The faded item drawn in the empty slot: the iron part (iron is the one metal with a head per shape), or a stick. */
		public ItemStack ghost() {
			if (this.required != null) {
				return new ItemStack(this.required);
			}
			if (this.shape == null) {
				return new ItemStack(Items.STICK);
			}
			return new ItemStack(switch (this.shape) {
				case PICKAXE_HEAD -> ReticulaItems.IRON_PICKAXE_HEAD;
				case AXE_HEAD -> ReticulaItems.IRON_AXE_HEAD;
				case SHOVEL_HEAD -> ReticulaItems.IRON_SHOVEL_HEAD;
				case HOE_HEAD -> ReticulaItems.IRON_HOE_HEAD;
				case SWORD_BLADE -> ReticulaItems.IRON_SWORD_BLADE;
				case SWORD_GUARD -> ReticulaItems.IRON_SWORD_GUARD;
				case SPEAR_HEAD -> ReticulaItems.IRON_SPEAR_HEAD;
				case KNIFE_BLADE -> ReticulaItems.IRON_KNIFE_BLADE;
				case HAMMER_HEAD -> ReticulaItems.IRON_HAMMER_HEAD;
				case DOLABRA_HEAD -> ReticulaItems.IRON_DOLABRA_HEAD;
				case HELMET_PLATE -> ReticulaItems.IRON_HELM;
				case CHESTPLATE_PLATE -> ReticulaItems.IRON_CHEST_PLATING;
				case LEGGINGS_PLATE -> ReticulaItems.IRON_GREAVES;
				case BOOTS_PLATE -> ReticulaItems.IRON_SABATONS;
				case INGOT -> Items.IRON_INGOT;
				case NUGGET -> Items.IRON_NUGGET;
				case BOTTLE -> Items.GLASS_BOTTLE;
			});
		}

		public Component displayName() {
			if (this.required != null) {
				return this.required.getDefaultInstance().getHoverName();
			}
			return this.shape == null ? Component.translatable("assembly_part.reticula.handle") : this.shape.displayName();
		}
	}
}
