package cn.erhio.stellaris.api.register.builder.material;

import cn.erhio.stellaris.common.register.StMaterialTypes;
import lombok.RequiredArgsConstructor;
import net.minecraft.resources.ResourceLocation;
import top.matcha.material_core.api.client.texture.FluidTexture;
import top.matcha.material_core.api.register.fluid.MoltenFluidBuilder;
import top.matcha.material_core.common.material.IMaterialType;
import top.matcha.material_core.common.material.MaterialDefinition;

import java.util.function.Consumer;

/**
 * 所有配置都写入原事件持有的同一份材料定义
 */
@RequiredArgsConstructor
public class StMaterialBuilder {
	private final MaterialDefinition material;

	/**
	 * 配置核心库的其他材料属性
	 */
	public StMaterialBuilder configure(Consumer<MaterialDefinition> action) {
		action.accept(material);
		return this;
	}

	/**
	 * 设置材料颜色
	 */
	public StMaterialBuilder color(int color) {
		material.color(color);
		return this;
	}

	/**
	 * 分别设置主色和副色
	 */
	public StMaterialBuilder color(int primary, int secondary) {
		material.color(primary, secondary);
		return this;
	}

	/**
	 * 添加任意核心库或自定义形态
	 */
	public StMaterialBuilder type(IMaterialType type) {
		material.type(type);
		return this;
	}

	/**
	 * 覆盖指定形态的贴图层, 保留其他形态的默认贴图
	 */
	public StMaterialBuilder textures(IMaterialType type, ResourceLocation... layers) {
		material.textures(type, layers);
		return this;
	}

	/**
	 * 标记为金属
	 */
	public StMaterialBuilder isMetal() {
		material.isMetal();
		return this;
	}

	/**
	 * 生成锭
	 */
	public StMaterialBuilder ingot() {
		material.ingot();
		return this;
	}

	/**
	 * 生成板
	 */
	public StMaterialBuilder plate() {
		material.plate();
		return this;
	}

	/**
	 * 生成粒
	 */
	public StMaterialBuilder nugget() {
		material.nugget();
		return this;
	}

	/**
	 * 生成粗矿
	 */
	public StMaterialBuilder rawOre() {
		material.rawOre();
		return this;
	}

	/**
	 * 生成粗矿块
	 */
	public StMaterialBuilder rawBlock() {
		material.rawBlock();
		return this;
	}

	/**
	 * 生成材料块
	 */
	public StMaterialBuilder block() {
		material.block();
		return this;
	}

	/**
	 * 生成熔融流体
	 */
	public StMaterialBuilder molten() {
		material.molten();
		return this;
	}

	public StMaterialBuilder molten(Consumer<MoltenFluidBuilder> configure) {
		material.molten(configure);
		return this;
	}

	public StMaterialBuilder molten(FluidTexture texture) {
		material.molten(texture);
		return this;
	}

	public StMaterialBuilder molten(FluidTexture texture, Consumer<MoltenFluidBuilder> configure) {
		material.molten(texture, configure);
		return this;
	}

	/**
	 * 生成碎矿
	 */
	public StMaterialBuilder crushedOre() {
		return type(StMaterialTypes.CRUSHED_ORE);
	}

	/**
	 * 生成双层板
	 */
	public StMaterialBuilder doublePlate() {
		return type(StMaterialTypes.DOUBLE_PLATE);
	}

	/**
	 * 生成螺丝
	 */
	public StMaterialBuilder screw() {
		return type(StMaterialTypes.SCREW);
	}

	/**
	 * 生成螺栓
	 */
	public StMaterialBuilder bolt() {
		return type(StMaterialTypes.BOLT);
	}

	/**
	 * 返回已加入原事件的材料, 不重复注册
	 */
	public MaterialDefinition register() {
		return material;
	}
}