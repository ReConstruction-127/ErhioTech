package cn.erhio.unlit_stellaris.api.data.recipe.builder.pit_kiln;

import cn.erhio.unlit_stellaris.api.data.recipe.builder.IRecipeBuilderSugar;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * 坑窑单件配方生成器
 */
public class PitKilnBuilder implements IRecipeBuilderSugar<PitKilnBuilder> {
	private ICondition condition;
	private Ingredient ingredient;
	private ResourceLocation batchId = PitKilnRecipe.DEFAULT_BATCH;

	private final ItemStack result;

	/**
	 * 保存成品模板
	 */
	private PitKilnBuilder(ItemStack result) {
		this.result = result;
	}

	/**
	 * 创建单件烧制配方, 默认使用陶器方案
	 */
	public static PitKilnBuilder create(ItemStack result) {
		return new PitKilnBuilder(result);
	}

	/** 根据成品物品创建单件配方 */
	public static PitKilnBuilder create(Item result) {
		return create(result.getDefaultInstance());
	}

	/** 从注册条目读取成品 */
	public static PitKilnBuilder create(NonNullSupplier<? extends Item> result) {
		return create(result.get());
	}

	/**
	 * 指定可入窑的物品或标签
	 */
	public PitKilnBuilder ingredient(Ingredient ingredient) {
		this.ingredient = ingredient;
		return this;
	}

	/** 使用指定物品作为原料 */
	public PitKilnBuilder ingredient(ItemLike item) {
		return ingredient(Ingredient.of(item));
	}

	/** 接受标签内的任意原料 */
	public PitKilnBuilder ingredient(TagKey<Item> tag) {
		return ingredient(Ingredient.of(tag));
	}

	/**
	 * 指定允许混烧的整窑方案
	 */
	public PitKilnBuilder batchId(ResourceLocation batchId) {
		this.batchId = batchId;
		return this;
	}

	/**
	 * 设置数据包加载条件
	 */
	@Override
	public PitKilnBuilder withCondition(ICondition condition) {
		this.condition = condition;
		return this;
	}

	/**
	 * 校验参数后输出配方
	 */
	@Override
	public void save(RecipeOutput output, ResourceLocation id) {
		requireNonNull(ingredient, "ingredient", id);
		requireNonNull(batchId, "batch_id", id);
		if (result.isEmpty()) {
			throw new IllegalArgumentException("Missing pit kiln result " + id);
		}
		PitKilnRecipe recipe = new PitKilnRecipe(ingredient, result, batchId);
		if (condition == null) {
			output.accept(id, recipe, null);
		} else {
			output.accept(id, recipe, null, condition);
		}
	}
}