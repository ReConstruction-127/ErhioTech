package cn.erhio.erhiotech.common.register;

import cn.erhio.erhiotech.ErhioTech;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import top.matcha.material_core.common.material.MaterialDefinition;
import top.matcha.material_core.common.material.MiningLevels;
import top.matcha.material_core.common.material.event.RegisterMaterialEvent;

/**
 * 通过 Material-Core 注册模组材料
 */
@EventBusSubscriber(modid = ErhioTech.MODID)
public class EtMaterials {
	/**
	 * 锡的材料定义, 由 Material-Core 注册事件赋值
	 */
	public static MaterialDefinition TIN;

	/**
	 * 注册石级锡材料, 并启用锡锭, 锡板, 锡粒, 锡块和熔融锡
	 *
	 * @param event Material-Core 材料注册事件
	 */
	@SubscribeEvent
	public static void onRegisterMaterials(RegisterMaterialEvent event) {
		event.setNamespace(ErhioTech.MODID);
		event.setCreativeTab(EtCreativeTabs.MAIN.getId());

		TIN = event.register("tin", MiningLevels.STONE)
				.color(0xD8D8D8)
				.isMetal()
				.ingot()
				.plate()
				.nugget()
				.block()
				.molten();
	}
}