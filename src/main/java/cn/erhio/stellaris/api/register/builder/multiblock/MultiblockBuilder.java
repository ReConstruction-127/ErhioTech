package cn.erhio.stellaris.api.register.builder.multiblock;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.api.register.builder.port.PortEntry;
import cn.howxu.mmcr.publicapi.machine.MachineDraft;
import cn.howxu.mmcr.publicapi.structure.PatternDraft;
import cn.howxu.mmcr.publicapi.structure.PortLimits;
import cn.howxu.mmcr.publicapi.structure.StructureDraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class MultiblockBuilder {
	private final ResourceLocation id;
	private final Set<ResourceLocation> pools = new LinkedHashSet<>();
	private final List<Consumer<MachineDraft>> options = new ArrayList<>();
	private final Map<String, Consumer<PortLimits.Builder>> limits = new LinkedHashMap<>();
	private Consumer<StructureDraft> structure;
	private Consumer<PatternDraft> pattern;
	private ResourceKey<CreativeModeTab> tab;

	/**
     * 机器自带同名配方池
     */
	public MultiblockBuilder(String name) {
		id = StApis.loadResource(name);
		pools.add(id);
	}

	/**
     * 追加共享配方池, 保留本机的配方
     */
	public MultiblockBuilder recipePool(ResourceLocation pool) {
		pools.add(pool);
		return this;
	}

	/**
     * 默认从机器同名目录读取控制器的开关贴图
     */
	public MultiblockBuilder controller(ResourceLocation base) {
		return controller(base, StApis.loadMachine(id.getPath() + "/off"), StApis.loadMachine(id.getPath() + "/on"));
	}

	/**
     * 空闲正面与控制器物品使用同一张贴图
     */
	public MultiblockBuilder controller(ResourceLocation base, ResourceLocation idle, ResourceLocation active) {
		return machine((draft) -> {
			draft.appearance((appearance) -> {
				appearance.controllerBaseTexture(base);
				appearance.controllerIdleOverlayTexture(idle);
				appearance.controllerActiveOverlayTexture(active);
			});
			draft.controller((controller) -> {
				controller.frontTexture(idle);
			});
		});
	}

	/**
     * 同一配方的机器并行上限, 不改变配方是否允许并行
     */
	public MultiblockBuilder parallel(long count) {
		if (count < 1) {
			throw new IllegalArgumentException("Invalid parallel limit for " + id);
		}
		return machine((draft) -> {
			draft.parallelizable(count > 1);
			draft.maxParallelism(count);
		});
	}

	/**
     * 设置独立加工线程上限, 具体调度交给 MMCR
     */
	public MultiblockBuilder threads(int count) {
		if (count < 1) {
			throw new IllegalArgumentException("Invalid thread limit for " + id);
		}
		return machine((draft) -> {
			draft.allowMultithreading(count > 1);
			draft.factory((factory) -> {
				factory.hasFactory(count > 1);
				factory.threadLimit(count);
			});
		});
	}

	/**
     * 保留原生机器扩展入口, 按声明顺序执行
     */
	public MultiblockBuilder machine(Consumer<MachineDraft> machine) {
		options.add(machine);
		return this;
	}

	/**
     * 使用注册项的端口名限制完整结构的仓口数量
     */
	public MultiblockBuilder port(PortEntry port, int min, int max) {
		String name = port.getId();
		if (min < 0 || max < min || limits.containsKey(name)) {
			throw new IllegalArgumentException("Invalid or duplicate port " + port.getId() + " for " + id);
		}
		limits.put(name, (builder) -> {
			builder.range(name, min, max);
		});
		return this;
	}

	/**
     * 延迟解析图案中的方块, 直到 MMCR 注册结构
     */
	public MultiblockBuilder pattern(Consumer<PatternDraft> pattern) {
		this.pattern = pattern;
		return this;
	}

	/**
     * 复杂分阶段结构直接使用 MMCR 原生定义
     */
	public MultiblockBuilder structure(Consumer<StructureDraft> structure) {
		this.structure = structure;
		return this;
	}

	/**
     * 设置控制器所在物品栏
     */
	public MultiblockBuilder tab(ResourceKey<CreativeModeTab> tab) {
		this.tab = tab;
		return this;
	}

	/**
     * 固定注册时的参数, 供后续两个事件分别调用
     */
	public MultiblockEntry register() {
		if ((pattern == null && !limits.isEmpty()) || (pattern != null && structure != null)) {
			throw new IllegalStateException("Use port with pattern, or supply a custom structure: " + id);
		}
		ResourceLocation[] recipePools = pools.toArray(ResourceLocation[]::new);
		List<Consumer<MachineDraft>> settings = List.copyOf(options);
		Consumer<MachineDraft> machine = (draft) -> {
			draft.displayNameKey(StTranKeys.machine(id));
			draft.recipePool(recipePools);
			for (Consumer<MachineDraft> setting : settings) {
				setting.accept(draft);
			}
		};
		MultiblockEntry entry = new MultiblockEntry(id, machine, buildStructure(), tab);
		MultiblockEntry.add(entry);
		return entry;
	}

	/**
     * 将仓口限制和图案合并为一个完整结构
     */
	private Consumer<StructureDraft> buildStructure() {
		if (pattern == null) {
			return structure;
		}
		Consumer<PatternDraft> layout = pattern;
		List<Consumer<PortLimits.Builder>> ranges = List.copyOf(limits.values());
		return (draft) -> {
			draft.fullStructure((stage) -> {
				if (!ranges.isEmpty()) {
					stage.ports((builder) -> {
						for (Consumer<PortLimits.Builder> range : ranges) {
							range.accept(builder);
						}
					});
				}
				stage.pattern(layout);
			});
		};
	}
}