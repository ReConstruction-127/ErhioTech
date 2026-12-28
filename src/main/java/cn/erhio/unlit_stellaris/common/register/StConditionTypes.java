package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.api.data.recipe.conditions.HasFluidCondition;
import cn.erhio.unlit_stellaris.api.data.recipe.conditions.HasItemCondition;
import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 数据包加载条件的延迟注册入口
 */
public class StConditionTypes {
	/**
	 * NeoForge 条件编解码器注册器
	 */
	public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS;

	/**
	 * 检查物品 ID 是否已注册或物品标签是否非空的条件
	 */
	public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<HasItemCondition>> HAS_ITEM;

	/**
	 * 检查流体 ID 是否已注册或流体标签是否非空的条件
	 */
	public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<HasFluidCondition>> HAS_FLUID;

	static {
		// 注册条件编解码器
		CONDITION_CODECS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, UnlitStellaris.MODID);

		// 注册物品 ID 检查条件
		HAS_ITEM = CONDITION_CODECS.register("has_item", () -> {
			return HasItemCondition.CODEC;
		});

		// 注册流体 ID 检查条件
		HAS_FLUID = CONDITION_CODECS.register("has_fluid", () -> {
			return HasFluidCondition.CODEC;
		});
	}

	/**
	 * 将条件编解码器注册器挂到模组事件总线
	 *
	 * @param bus 模组事件总线
	 */
	public static void init(IEventBus bus) {
		CONDITION_CODECS.register(bus);
	}
}