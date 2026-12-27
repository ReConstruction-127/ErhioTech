package cn.erhio.erhiotech.common.register;

import cn.erhio.erhiotech.ErhioTech;
import cn.erhio.erhiotech.api.EtTranKeys;
import cn.erhio.erhiotech.common.register.block.ArchitectureBlocks;
import cn.erhio.erhiotech.common.register.block.FunctionalBlocks;
import cn.erhio.erhiotech.common.register.item.EtTools;
import cn.erhio.erhiotech.common.register.multiblock.EtMultiblocks;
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
public class EtCreativeTabs {
	/**
	 * 在模组命名空间下注册创造模式分页
	 */
	private static final DeferredRegister<CreativeModeTab> TABS;

	/**
	 * 主分页, 工具, 建筑方块, 功能方块和机器的注册项
	 */
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab>
			MAIN,
			TOOLS,
			ARCHITECTURES,
			FUNCTIONAL,
			MACHINES;

	static {
		TABS = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), ErhioTech.MODID);

		// 主分页
		MAIN = TABS.register("main", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(EtTranKeys.MAIN_TAB))
					.icon(Items.FLINT::getDefaultInstance)
					.build();
		});

		// 工具分页
		TOOLS = TABS.register("tools", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(EtTranKeys.TOOLS_TAB))
					.icon(EtTools.FLINT_PICKAXE::asStack)
					.build();
		});

		// 建筑方块分页
		ARCHITECTURES = TABS.register("architectures", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(EtTranKeys.ARCHITECTURE_TAB))
					.icon(ArchitectureBlocks.COKE_OVEN_BRICKS::asStack)
					.build();
		});

		// 功能方块分页
		FUNCTIONAL = TABS.register("functional", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(EtTranKeys.FUNCTIONAL_TAB))
					.icon(FunctionalBlocks.DRYING_RACK::asStack)
					.build();
		});

		// 机器分页
		MACHINES = TABS.register("machine", () -> {
			return CreativeModeTab.builder()
					.title(Component.translatable(EtTranKeys.MACHINE_TAB))
					.icon(EtMultiblocks.COKE_OVEN::getControllerStack)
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