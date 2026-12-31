package cn.erhio.stellaris.api.multiblock.recipe;

import cn.howxu.mmcr.api.machine.modifier.MachineModifier;
import cn.howxu.mmcr.api.machine.modifier.ModifierTarget;
import cn.howxu.mmcr.api.recipe.modifier.RecipeModifier;
import cn.howxu.mmcr.internal.tile.MachineControllerBlockEntity;
import cn.howxu.mmcr.publicapi.behavior.MachineContext;
import cn.howxu.mmcr.publicapi.machine.MachineDraft;
import lombok.Builder;
import lombok.Singular;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToDoubleFunction;
import java.util.function.ToLongFunction;

@Builder(builderClassName = "Builder")
public class MultiblockRecipeLogic {
	@Singular
	private final Set<ResourceLocation> pools;
	private final Long parallel;
	private final Integer threads;
	private final ToLongFunction<MachineContext> dynamicParallel;
	private final ToDoubleFunction<MachineContext> speed;
	private final ToDoubleFunction<MachineContext> energy;

	/**
	 * 将配方池和加工限制应用到机器, 调度仍由 MMCR 负责
	 */
	public void configure(ResourceLocation id, MachineDraft draft) {
		Set<ResourceLocation> sources = new LinkedHashSet<>();
		sources.add(id);
		sources.addAll(pools);
		draft.recipePool(sources.toArray(ResourceLocation[]::new));
		if (parallel != null) {
			if (parallel < 1) {
				throw new IllegalArgumentException("Invalid parallel limit for " + id);
			}
			draft.parallelizable(parallel > 1);
			draft.maxParallelism(parallel);
		} else if (dynamicParallel != null) {
			throw new IllegalArgumentException("Dynamic parallelism requires a parallel limit for " + id);
		}
		if (threads != null) {
			if (threads < 1) {
				throw new IllegalArgumentException("Invalid thread limit for " + id);
			}
			draft.allowMultithreading(threads > 1);
			draft.factory((factory) -> {
				factory.hasFactory(threads > 1);
				factory.threadLimit(threads);
			});
		}
		if (dynamicParallel != null || speed != null || energy != null) {
			draft.preServerTick(this::refresh);
		}
	}

	/**
	 * 在服务端采样当前控制器, 避免异步搜索访问世界
	 */
	private void refresh(MachineContext context) {
		if (context.level().getBlockEntity(context.controllerPos()) instanceof MachineControllerBlockEntity controller) {
			long count = 1;
			if (dynamicParallel != null) {
				count = Math.clamp(dynamicParallel.applyAsLong(context), 1L, parallel.longValue());
			}
			ModifierAccess access = (ModifierAccess) (Object) controller.componentRuntime();
			access.unlit_stellaris$update(count, factor(speed, context, "speed"), factor(energy, context, "energy"));
		}
	}

	/**
	 * 拒绝无效倍率, 未配置时保持原值
	 */
	private static double factor(ToDoubleFunction<MachineContext> rule, MachineContext context, String name) {
		if (rule == null) {
			return 1.0;
		}
		double value = rule.applyAsDouble(context);
		if (!Double.isFinite(value) || value <= 0.0) {
			throw new IllegalArgumentException("Invalid " + name + " for " + context.machineId() + ": " + value);
		}
		return value;
	}

	/**
	 * 叠加基础并行, 缩短耗时并调整输入 FE, 保留原生修正
	 */
	public static List<MachineModifier> modifiers(long count, double speed, double energy) {
		List<MachineModifier> result = new ArrayList<>(3);
		if (count > 1) {
			result.add(new MachineModifier.Numeric(ModifierTarget.PARALLELISM, count - 1, RecipeModifier.Operation.ADD, false));
		}
		if (speed != 1.0) {
			result.add(new MachineModifier.Numeric(ModifierTarget.DURATION, speed, RecipeModifier.Operation.DIVIDE, false));
		}
		if (energy != 1.0) {
			result.add(new MachineModifier.Numeric(ModifierTarget.ENERGY, energy, RecipeModifier.Operation.MULTIPLY, false));
		}
		return List.copyOf(result);
	}

	public interface ModifierAccess {
		/**
		 * 更新本控制器独有的加工参数
		 */
		void unlit_stellaris$update(long count, double speed, double energy);
	}
}