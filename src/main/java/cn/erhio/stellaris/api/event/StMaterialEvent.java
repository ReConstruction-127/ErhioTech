package cn.erhio.stellaris.api.event;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.register.builder.material.StMaterialBuilder;
import cn.erhio.stellaris.common.register.StCreativeTabs;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;
import top.matcha.material_core.common.material.IMiningLevel;
import top.matcha.material_core.common.material.MaterialDefinition;
import top.matcha.material_core.common.material.event.RegisterMaterialEvent;

/**
 * 包装本次材料注册事件, 不另外派发事件
 */
@RequiredArgsConstructor
public class StMaterialEvent {
	private final RegisterMaterialEvent event;

	/**
     * 使用材料默认的采掘等级
     */
	public StMaterialBuilder register(String name) {
		return register(name, null);
	}

	/**
     * 显式指定材料归属, 不改变后续监听器的默认值
     */
	public StMaterialBuilder register(String name, @Nullable IMiningLevel level) {
		String id = name.contains(":") ? name : StApis.loadResource(name).toString();
		MaterialDefinition material = event.register(id, level);
		material.setCreativeTab(StCreativeTabs.MAIN.getKey());
		return new StMaterialBuilder(material);
	}
}