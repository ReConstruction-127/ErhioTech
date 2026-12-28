package cn.erhio.unlit_stellaris.api.block.architecture.wood;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * 一个树种的全部变体, 路径按树种名推导
 */
@Getter
@AllArgsConstructor
public class WoodBlock {
	private final String namespace;
	private final String name;
	private final String logPath;
	@Nullable
	private final String woodPath;
	@Nullable
	private final String boatPath;
	@Nullable
	private final String chestBoatPath;
	private final String tagPath;

	/**
	 * 按 minecraft 命名空间的默认约定创建
	 */
	public WoodBlock(String name) {
		this("minecraft", name);
	}

	/**
	 * 按默认约定创建
	 */
	public WoodBlock(String namespace, String name) {
		this(namespace, name, name + "_log", name + "_wood", name + "_boat", name + "_chest_boat", name + "_logs");
	}

	/**
	 * 按 minecraft 命名空间与自定义路径创建
	 */
	public WoodBlock(String name, String logPath, @Nullable String woodPath, @Nullable String boatPath, @Nullable String chestBoatPath, String tagPath) {
		this("minecraft", name, logPath, woodPath, boatPath, chestBoatPath, tagPath);
	}

	/**
	 * 原木
	 */
	@Nullable
	public Block getLog() {
		return block(logPath);
	}

	/**
	 * 树皮
	 */
	@Nullable
	public Block getWood() {
		return block(woodPath);
	}

	/**
	 * 去皮原木
	 */
	@Nullable
	public Block getStrippedLog() {
		return block("stripped_" + logPath);
	}

	/**
	 * 去皮树皮
	 */
	@Nullable
	public Block getStrippedWood() {
		if (woodPath == null) {
			return null;
		}
		return block("stripped_" + woodPath);
	}

	/**
	 * 木板
	 */
	@Nullable
	public Block getPlank() {
		return block(name + "_planks");
	}

	/**
	 * 楼梯
	 */
	@Nullable
	public Block getStairs() {
		return block(name + "_stairs");
	}

	/**
	 * 台阶
	 */
	@Nullable
	public Block getSlab() {
		return block(name + "_slab");
	}

	/**
	 * 栅栏
	 */
	@Nullable
	public Block getFence() {
		return block(name + "_fence");
	}

	/**
	 * 栅栏门
	 */
	@Nullable
	public Block getFenceGate() {
		return block(name + "_fence_gate");
	}

	/**
	 * 门
	 */
	@Nullable
	public Block getDoor() {
		return block(name + "_door");
	}

	/**
	 * 活板门
	 */
	@Nullable
	public Block getTrapdoor() {
		return block(name + "_trapdoor");
	}

	/**
	 * 压力板
	 */
	@Nullable
	public Block getPressurePlate() {
		return block(name + "_pressure_plate");
	}

	/**
	 * 按钮
	 */
	@Nullable
	public Block getButton() {
		return block(name + "_button");
	}

	/**
	 * 告示牌
	 */
	@Nullable
	public Block getSign() {
		return block(name + "_sign");
	}

	/**
	 * 墙上的告示牌
	 */
	@Nullable
	public Block getWallSign() {
		return block(name + "_wall_sign");
	}

	/**
	 * 悬挂告示牌
	 */
	@Nullable
	public Block getHangingSign() {
		return block(name + "_hanging_sign");
	}

	/**
	 * 墙上的悬挂告示牌
	 */
	@Nullable
	public Block getWallHangingSign() {
		return block(name + "_wall_hanging_sign");
	}

	/**
	 * 船
	 */
	@Nullable
	public Item getBoat() {
		return item(boatPath);
	}

	/**
	 * 运输船
	 */
	@Nullable
	public Item getChestBoat() {
		return item(chestBoatPath);
	}

	/**
	 * 原木物品标签
	 */
	public TagKey<Item> getLogTag() {
		return ItemTags.create(id(tagPath));
	}

	/**
	 * 原木方块标签
	 */
	public TagKey<Block> getLogBlockTag() {
		return BlockTags.create(id(tagPath));
	}

	/**
	 * 按路径查方块, 路径为空或查不到返回 null
	 */
	@Nullable
	private Block block(@Nullable String path) {
		if (path == null) {
			return null;
		}
		return BuiltInRegistries.BLOCK.getOptional(id(path)).orElse(null);
	}

	/**
	 * 按路径查物品, 路径为空或查不到返回 null
	 */
	@Nullable
	private Item item(@Nullable String path) {
		if (path == null) {
			return null;
		}
		return BuiltInRegistries.ITEM.getOptional(id(path)).orElse(null);
	}

	/**
	 * 拼出本树种命名空间下的资源位置
	 */
	private ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}
}