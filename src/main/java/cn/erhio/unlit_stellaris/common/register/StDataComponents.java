package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 数据组件的延迟注册入口
 */
public class StDataComponents {
	/**
	 * 数据组件注册器
	 */
	public static final DeferredRegister.DataComponents DATA_COMPONENTS;

	/**
	 * 容器物品内的流体
	 */
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID;

	static {
		// 注册数据组件
		DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, UnlitStellaris.MODID);

		// 注册容器流体组件
		FLUID = DATA_COMPONENTS.registerComponentType("fluid", (builder) -> {
			return builder.persistent(SimpleFluidContent.CODEC)
					.networkSynchronized(SimpleFluidContent.STREAM_CODEC);
		});
	}

	/**
	 * 将数据组件注册器挂到模组事件总线
	 *
	 * @param bus 模组事件总线
	 */
	public static void init(IEventBus bus) {
		DATA_COMPONENTS.register(bus);
	}
}