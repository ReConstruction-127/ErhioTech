package cn.erhio.stellaris.common.register;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.register.builder.recipe.RecipeEntry;
import cn.erhio.stellaris.common.recipe.barrel.BarrelRecipe;
import cn.erhio.stellaris.common.recipe.barrel.BarrelSerializer;
import cn.erhio.stellaris.common.recipe.drying.DryingRecipe;
import cn.erhio.stellaris.common.recipe.drying.DryingSerializer;
import cn.erhio.stellaris.common.recipe.imprinting.ImprintingRecipe;
import cn.erhio.stellaris.common.recipe.imprinting.ImprintingSerializer;
import cn.erhio.stellaris.common.recipe.knapping.KnappingRecipe;
import cn.erhio.stellaris.common.recipe.knapping.KnappingSerializer;
import cn.erhio.stellaris.common.recipe.milling.MillingRecipe;
import cn.erhio.stellaris.common.recipe.milling.MillingSerializer;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitKilnSerializer;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitSmeltingRecipe;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitSmeltingSerializer;
import cn.erhio.stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.stellaris.common.recipe.processing.ProcessingSerializer;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 自定义配方类型及序列化器的注册入口
 */
public class StRecipeTypes {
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
	 * 坑窑单件配方和整窑方案共享的类型和序列化器
	 */
	public static final RecipeEntry<PitKilnRecipe> PIT_KILN;

	public static final RecipeEntry<PitSmeltingRecipe> PIT_SMELTING;

	/**
	 * 木桶配方
	 */
	public static final RecipeEntry<BarrelRecipe> BARREL;

	/**
     * 手推石磨配方
     */
	public static final RecipeEntry<MillingRecipe> MILLING;

	/**
     * 手工处理与木槽浸泡
     */
	public static final RecipeEntry<ProcessingRecipe> PROCESSING;

	static {
		PROCESSING = StApis.REGISTRATE.recipe("processing", ProcessingSerializer::new)
				.register();
		PIT_KILN = StApis.REGISTRATE.recipe("pit_kiln", PitKilnSerializer::new)
				.register();
		PIT_SMELTING = StApis.REGISTRATE.recipe("pit_smelting", PitSmeltingSerializer::new)
				.register();
		IMPRINTING = StApis.REGISTRATE
				.<RecipeSerializer<?>, RecipeSerializer<ImprintingRecipe>>generic("imprinting", Registries.RECIPE_SERIALIZER, ImprintingSerializer::new)
				.register();
		KNAPPING = StApis.REGISTRATE.recipe("knapping", KnappingSerializer::new)
				.register();
		DRYING = StApis.REGISTRATE.recipe("drying", DryingSerializer::new)
				.register();
		BARREL = StApis.REGISTRATE.recipe("barrel", BarrelSerializer::new).register();
		MILLING = StApis.REGISTRATE.recipe("milling", MillingSerializer::new)
				.register();
	}

	/**
	 * 触发石器打制, 压印, 晾晒与坑窑配方类型及序列化器的注册
	 */
	public static void init() {
	}
}