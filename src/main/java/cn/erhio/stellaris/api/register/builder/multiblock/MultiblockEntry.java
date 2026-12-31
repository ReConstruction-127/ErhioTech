package cn.erhio.stellaris.api.register.builder.multiblock;

import cn.erhio.stellaris.api.data.recipe.builder.multiblock.MultiblockRecipeBuilder;
import cn.erhio.stellaris.api.multiblock.recipe.MultiblockRecipeState;
import cn.howxu.mmcr.internal.tile.MachineControllerBlockEntity;
import cn.howxu.mmcr.publicapi.machine.MachineDraft;
import cn.howxu.mmcr.publicapi.structure.StructureDraft;
import cn.howxu.mmcr.registry.ModBlocks;
import lombok.Getter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 多方块机器注册项
 */
@Getter
public class MultiblockEntry {
	/**
	 * 已登记机器列表
	 */
	private static final List<MultiblockEntry> ENTRIES = new ArrayList<>();

	/**
	 * 机器 id
	 */
	private final ResourceLocation id;

	/**
	 * 机器定义配置
	 */
	@Nullable
	private final Consumer<MachineDraft> machine;

	/**
	 * 结构配置
	 */
	@Nullable
	private final Consumer<StructureDraft> structure;

	/**
	 * 控制器所在物品栏
	 */
	@Nullable
	private final ResourceKey<CreativeModeTab> tab;

	/**
	 * 创建多方块机器注册项
	 *
	 * @param id        机器 id
	 * @param machine   机器定义配置
	 * @param structure 结构配置
	 * @param tab       控制器所在物品栏
	 */
	public MultiblockEntry(
			ResourceLocation id,
			@Nullable Consumer<MachineDraft> machine,
			@Nullable Consumer<StructureDraft> structure,
			@Nullable ResourceKey<CreativeModeTab> tab
	) {
		this.id = id;
		this.machine = machine;
		this.structure = structure;
		this.tab = tab;
	}

	/**
	 * 获取全部机器
	 *
	 * @return 机器列表
	 */
	public static List<MultiblockEntry> getAll() {
		return List.copyOf(ENTRIES);
	}

	/**
	 * 登记机器
	 *
	 * @param entry 机器注册项
	 */
	public static void add(MultiblockEntry entry) {
		for (MultiblockEntry registered : ENTRIES) {
			if (registered.id.equals(entry.id)) {
				throw new IllegalArgumentException("Duplicate multiblock: " + entry.id);
			}
		}
		ENTRIES.add(entry);
	}

	/**
	 * 获取控制器方块
	 *
	 * @return 控制器方块
	 */
	public Block getController() {
		return ModBlocks.controllerFor(id).get();
	}

	/**
	 * 读取本机控制器状态, 防止误用其他机器的实例
	 */
	public MultiblockRecipeState state(MachineControllerBlockEntity controller) {
		if (!id.equals(controller.machineId())) {
			throw new IllegalArgumentException("Expected " + id + ", got " + controller.machineId());
		}
		return new MultiblockRecipeState(controller);
	}

	/**
     * 为本机创建配方, 自动绑定目录和配方池
     */
	public MultiblockRecipeBuilder recipe(String path) {
		return MultiblockRecipeBuilder.create(id.withSuffix("/" + path)).recipePool(this);
	}

	/**
     * 获取控制器物品
     */
	public Item getControllerItem() {
		return getController().asItem();
	}

	/**
     * 获取控制器物品堆叠
     */
	public ItemStack getControllerStack() {
		return getControllerItem().getDefaultInstance();
	}

	/**
	 * 应用机器定义配置
	 *
	 * @param draft 机器定义草稿
	 */
	public void configureMachine(MachineDraft draft) {
		if (machine != null) {
			machine.accept(draft);
		}
	}

	/**
	 * 应用结构配置
	 *
	 * @param draft 结构草稿
	 */
	public void configureStructure(StructureDraft draft) {
		if (structure != null) {
			structure.accept(draft);
		}
	}
}