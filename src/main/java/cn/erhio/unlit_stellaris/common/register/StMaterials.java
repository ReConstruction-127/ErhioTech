package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import top.matcha.material_core.common.material.MaterialDefinition;
import top.matcha.material_core.common.material.MiningLevels;
import top.matcha.material_core.common.material.event.RegisterMaterialEvent;

@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class StMaterials {
	public static MaterialDefinition
			COPPER,
			TIN,
			BRONZE;

	@SubscribeEvent
	public static void onRegisterMaterials(RegisterMaterialEvent event) {
		event.setNamespace(UnlitStellaris.MODID);
		event.setCreativeTab(StCreativeTabs.MAIN.getKey());

		COPPER = event.register("copper", MiningLevels.STONE)
				.color(0xE77C56, 0xE4673E)
				.isMetal()
				.plate()
				.molten();

		TIN = event.register("tin", MiningLevels.STONE)
				.color(0xD8D8D8)
				.isMetal()
				.ingot()
				.plate()
				.nugget()
				.rawOre()
				.rawBlock()
				.block()
				.molten();

		BRONZE = event.register("bronze", MiningLevels.STONE)
				.color(0xFFC370, 0x806752)
				.isMetal()
				.ingot()
				.plate()
				.nugget()
				.block()
				.molten();
	}
}