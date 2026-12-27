package cn.erhio.erhiotech.common.register;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.register.builder.recipe.RecipeEntry;
import cn.erhio.erhiotech.common.recipe.drying.DryingRecipe;
import cn.erhio.erhiotech.common.recipe.drying.DryingSerializer;
import cn.erhio.erhiotech.common.recipe.imprinting.ImprintingRecipe;
import cn.erhio.erhiotech.common.recipe.imprinting.ImprintingSerializer;
import cn.erhio.erhiotech.common.recipe.knapping.KnappingRecipe;
import cn.erhio.erhiotech.common.recipe.knapping.KnappingSerializer;

/**
 * 自定义配方类型及序列化器的注册入口
 */
public class EtRecipeTypes {
	/**
	 * 石器打制的配方类型和序列化器
	 */
	public static final RecipeEntry<KnappingRecipe> KNAPPING;

	/**
	 * 晾晒的配方类型和序列化器
	 */
	public static final RecipeEntry<DryingRecipe> DRYING;

	/**
	 * 压印沿用原版合成类型，只注册序列化器
	 */
	public static final RecipeEntry<ImprintingRecipe> IMPRINTING;

	static {
		IMPRINTING = EtApis.REGISTRATE.recipe("imprinting", ImprintingSerializer::new)
				.register();
		KNAPPING = EtApis.REGISTRATE.recipe("knapping", KnappingSerializer::new)
				.register();
		DRYING = EtApis.REGISTRATE.recipe("drying", DryingSerializer::new)
				.register();
	}

	public static void init() {
	}
}