package cn.erhio.stellaris.mixin.vanilla.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.server.level.BlockDestructionProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
	// 读取原版破坏进度表
	@Accessor("destroyingBlocks")
	Int2ObjectMap<BlockDestructionProgress> stellaris$destroyingBlocks();
}