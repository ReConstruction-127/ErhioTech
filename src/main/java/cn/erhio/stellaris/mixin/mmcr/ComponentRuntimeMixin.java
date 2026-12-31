package cn.erhio.stellaris.mixin.mmcr;

import cn.erhio.stellaris.api.multiblock.recipe.MultiblockRecipeLogic;
import cn.howxu.mmcr.api.machine.modifier.MachineModifier;
import cn.howxu.mmcr.internal.runtime.ComponentRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = ComponentRuntime.class, remap = false)
public abstract class ComponentRuntimeMixin implements MultiblockRecipeLogic.ModifierAccess {
	@Shadow
	private List<MachineModifier> flattenedModifiers;
	@Shadow
	private long modifierVersion;
	@Shadow
	private long stateVersion;
	@Unique
	private long unlit_stellaris$count = 1;
	@Unique
	private double unlit_stellaris$speed = 1.0;
	@Unique
	private double unlit_stellaris$energy = 1.0;
	@Unique
	private List<MachineModifier> unlit_stellaris$modifiers = List.of();

	/**
	 * 使用 MMCR 自身的合并顺序重建修正列表
	 */
	@Shadow
	private void rebuildModifierList() {
		throw new AssertionError();
	}

	/**
	 * 仅参数变化时刷新搜索缓存, 不影响其他控制器
	 */
	@Override
	public void unlit_stellaris$update(long count, double speed, double energy) {
		if (count == unlit_stellaris$count && speed == unlit_stellaris$speed && energy == unlit_stellaris$energy) {
			return;
		}
		unlit_stellaris$modifiers = MultiblockRecipeLogic.modifiers(count, speed, energy);
		unlit_stellaris$count = count;
		unlit_stellaris$speed = speed;
		unlit_stellaris$energy = energy;
		rebuildModifierList();
		modifierVersion++;
		stateVersion++;
	}

	/**
	 * 结构或升级变化后也要保留机器自身的修正
	 */
	@Inject(method = "rebuildModifierList", at = @At("RETURN"))
	private void unlit_stellaris$appendModifiers(CallbackInfo callback) {
		if (unlit_stellaris$modifiers.isEmpty()) {
			return;
		}
		List<MachineModifier> merged = new ArrayList<>(flattenedModifiers);
		merged.addAll(unlit_stellaris$modifiers);
		flattenedModifiers = List.copyOf(merged);
	}
}