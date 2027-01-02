package cn.erhio.stellaris.common.register;

import cn.erhio.stellaris.UnlitStellaris;
import cn.erhio.stellaris.api.event.StMaterialEvent;
import cn.erhio.stellaris.client.texture.StMoltenTextures;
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

	public static MaterialDefinition
			IRON;

	/**
	 * 在核心库统一生成注册项前声明材料形态
	 */
	@SubscribeEvent
	public static void onRegisterMaterials(RegisterMaterialEvent event) {
		StMaterialEvent materials = new StMaterialEvent(event);

		COPPER = materials.register("copper", MiningLevels.STONE)
				.color(0xE77C56, 0xE4673E)
				.isMetal()
				.plate()
				.crushedOre()
				.molten((builder) -> {
					builder.temperatureCelsius(1085);
				})
				.register();

		TIN = materials.register("tin", MiningLevels.STONE)
				.color(0xD8D8D8)
				.isMetal()
				.ingot()
				.plate()
				.nugget()
				.rawOre()
				.crushedOre()
				.rawBlock()
				.block()
				.molten()
				.register();

		BRONZE = materials.register("bronze", MiningLevels.STONE)
				.color(0xFFC370, 0x806752)
				.isMetal()
				.ingot()
				.plate()
				.nugget()
				.block()
				.molten()
				.register();

		IRON = materials.register("iron", MiningLevels.STONE)
				.color(0xFFFFFF)
				.isMetal()
				.plate()
				.molten(StMoltenTextures.IRON, (builder) -> {
					builder.temperatureCelsius(1507);
				})
				.register();
	}
}