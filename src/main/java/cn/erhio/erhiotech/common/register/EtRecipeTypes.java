package cn.erhio.erhiotech.common.register;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.register.builder.recipe.RecipeEntry;
import cn.erhio.erhiotech.common.recipe.drying.DryingRecipe;
import cn.erhio.erhiotech.common.recipe.drying.DryingSerializer;
import cn.erhio.erhiotech.common.recipe.imprinting.ImprintingRecipe;
import cn.erhio.erhiotech.common.recipe.imprinting.ImprintingSerializer;
import cn.erhio.erhiotech.common.recipe.knapping.KnappingRecipe;
import cn.erhio.erhiotech.common.recipe.knapping.KnappingSerializer;
import cn.erhio.erhiotech.common.recipe.pit_kiln.PitKilnBatchRecipe;
import cn.erhio.erhiotech.common.recipe.pit_kiln.PitKilnBatchSerializer;
import cn.erhio.erhiotech.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.erhiotech.common.recipe.pit_kiln.PitKilnSerializer;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;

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
	 * 压印沿用原版合成类型, 只注册序列化器
	 */
	public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<ImprintingRecipe>> IMPRINTING;

	/**
	 * 坑窑的单件烧制配方
	 */
	public static final RecipeEntry<PitKilnRecipe> PIT_KILN;

	/**
	 * 整窑方案由单件配方按 ID 引用
	 */
	public static final RecipeEntry<PitKilnBatchRecipe> PIT_KILN_BATCH;

	static {
		PIT_KILN_BATCH = EtApis.REGISTRATE.recipe("pit_kiln_batch", PitKilnBatchSerializer::new).register();
		PIT_KILN = EtApis.REGISTRATE.recipe("pit_kiln", PitKilnSerializer::new).register();
		IMPRINTING = EtApis.REGISTRATE
				.<RecipeSerializer<?>, RecipeSerializer<ImprintingRecipe>>generic("imprinting", Registries.RECIPE_SERIALIZER, ImprintingSerializer::new)
				.register();
		KNAPPING = EtApis.REGISTRATE.recipe("knapping", KnappingSerializer::new)
				.register();
		DRYING = EtApis.REGISTRATE.recipe("drying", DryingSerializer::new)
				.register();
	}

	/**
	 * 触发石器打制, 压印, 晾晒与坑窑配方类型及序列化器的注册
	 */
	public static void init() {
	}
}