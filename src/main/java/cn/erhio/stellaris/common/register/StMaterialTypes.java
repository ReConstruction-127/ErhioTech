package cn.erhio.stellaris.common.register;

import lombok.experimental.UtilityClass;
import top.matcha.material_core.common.material.IMaterialType;
import top.matcha.material_core.common.material.MaterialTypes;

/**
 * 仅声明扩展形态, 材料选用后才生成物品
 */
@UtilityClass
public class StMaterialTypes {
	public final IMaterialType CRUSHED_ORE = MaterialTypes.item("crushed_ore")
			.namePattern("crushed_%s")
			.layers("crushed_raw_1")
			.tags("c:crushed_ores", "c:crushed_ores/%s")
			.build();

	// 暂用核心库的着色图层, 可按材料覆盖贴图
	public final IMaterialType DOUBLE_PLATE = part("double_plate", "plate/plate");
	public final IMaterialType SCREW = part("screw", "wire/wire");
	public final IMaterialType BOLT = part("bolt", "rod/rod");

	/**
     * 零件共用主副色图层与按材料细分的标签
     */
	private IMaterialType part(String id, String layer) {
		String tag = "c:" + id + "s";
		return MaterialTypes.item(id)
				.layers(layer, layer + "_secondary")
				.overlay(layer + "_overlay")
				.tags(tag, tag + "/%s")
				.build();
	}
}