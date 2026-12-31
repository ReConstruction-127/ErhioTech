package cn.erhio.stellaris.api.multiblock.recipe;

import cn.howxu.mmcr.internal.runtime.ControllerRuntimeSnapshot;
import cn.howxu.mmcr.internal.runtime.CraftingStateSnapshot;
import cn.howxu.mmcr.internal.tile.MachineControllerBlockEntity;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Getter
public class MultiblockRecipeState {
	private final boolean formed;
	private final boolean paused;
	private final boolean working;
	private final long maxParallelism;
	private final int threadLimit;
	private final int activeThreads;
	private final List<CraftingStateSnapshot> lanes;
	private final CraftingStateSnapshot current;

	/**
	 * 一次读取服务端快照, 工厂模式按线程顺序选取当前配方
	 */
	public MultiblockRecipeState(MachineControllerBlockEntity controller) {
		ControllerRuntimeSnapshot snapshot = controller.currentRuntimeSnapshot();
		formed = snapshot.structure().formed();
		maxParallelism = snapshot.maxParallelism();
		lanes = List.copyOf(snapshot.factory().lanes());
		threadLimit = Math.max(1, snapshot.factory().laneLimit());
		current = lanes.stream().filter((lane) -> {
			return lane.recipeId() != null;
		}).findFirst().orElse(snapshot.crafting());
		working = controller.isRuntimeActive();
		paused = controller.isRedstonePaused() || snapshot.factory().paused() || (!working && current.status().isPaused());
		if (lanes.isEmpty()) {
			activeThreads = current.recipeId() == null ? 0 : 1;
		} else {
			activeThreads = snapshot.factory().activeLaneCount();
		}
	}

	/**
	 * 空闲时没有配方
	 */
	@Nullable
	public ResourceLocation getRecipeId() {
		return current.recipeId();
	}

	/**
	 * 当前配方实际并行数, 空闲时为零
	 */
	public long getParallelism() {
		if (current.recipeId() == null) {
			return 0;
		}
		return current.parallelism();
	}

	/**
	 * 当前配方的完成比例, 范围为 0 到 1
	 */
	public double getProgress() {
		if (current.totalTick() <= 0) {
			return 0.0;
		}
		return Math.clamp((double) current.tick() / current.totalTick(), 0.0, 1.0);
	}
}