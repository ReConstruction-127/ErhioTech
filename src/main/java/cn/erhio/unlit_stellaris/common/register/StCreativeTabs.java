package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.api.client.lang.StTranKeys;
import cn.erhio.unlit_stellaris.common.register.block.ArchitectureBlocks;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.unlit_stellaris.common.register.item.StTools;
import cn.erhio.unlit_stellaris.common.register.multiblock.StMultiblocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 模组创造模式物品栏分页的注册入口
 */
public class StCreativeTabs {
	/**
	 * 在模组命名空间下注册创造模式分页
	 */
	private static final DeferredRegister<CreativeModeTab> TABS;

	/**
	 * 主分页, 食物, 工具, 建筑方块, 功能方块和机器的注册项
	 */
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab>
			MAIN,
			FOOD,
			TOOLS,
			ARCHITECTURES,
			FUNCTIONAL,
			MACHINES;

	static {
		TABS = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), UnlitStellaris.MODID);

		// 主分页
		MAIN = TABS.register("main", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(StTranKeys.MAIN_TAB))
					.icon(Items.FLINT::getDefaultInstance)
					.build();
		});

		// 食物与加工原料分页
		FOOD = TABS.register("food", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(StTranKeys.FOOD_TAB))
					.icon(StItems.WHEAT_FLOUR::asStack)
					.build();
		});

		// 工具分页
		TOOLS = TABS.register("tools", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(StTranKeys.TOOLS_TAB))
					.icon(StTools.FLINT_PICKAXE::asStack)
					.build();
		});

		// 建筑方块分页
		ARCHITECTURES = TABS.register("architectures", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(StTranKeys.ARCHITECTURE_TAB))
					.icon(ArchitectureBlocks.COKE_OVEN_BRICKS::asStack)
					.build();
		});

		// 功能方块分页
		FUNCTIONAL = TABS.register("functional", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(StTranKeys.FUNCTIONAL_TAB))
					.icon(FunctionalBlocks.DRYING_RACK::asStack)
					.build();
		});

		// 机器分页
		MACHINES = TABS.register("machine", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(StTranKeys.MACHINE_TAB))
					.icon(StMultiblocks.COKE_OVEN::getControllerStack)
					.build();
		});
	}

	/**
	 * 将创造模式分页注册器挂到模组事件总线
	 *
	 * @param bus 模组事件总线
	 */
	public static void init(IEventBus bus) {
		TABS.register(bus);
	}
}