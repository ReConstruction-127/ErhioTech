package cn.erhio.unlit_stellaris.api.data.recipe.builder.pit_kiln;

import cn.erhio.unlit_stellaris.api.data.recipe.builder.IRecipeBuilderSugar;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnBatchRecipe;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * 整窑方案生成器
 */
public class PitKilnBatchBuilder implements IRecipeBuilderSugar<PitKilnBatchBuilder> {
	private ICondition condition;
	private SizedIngredient bedding;
	private SizedIngredient fuel;
	private Ingredient igniter;
	private int time;
	private int peakTemperature;

	/**
	 * 新建整窑方案
	 */
	public static PitKilnBatchBuilder create() {
		return new PitKilnBatchBuilder();
	}

	/**
	 * 指定铺底材料和数量
	 */
	public PitKilnBatchBuilder bedding(SizedIngredient bedding) {
		this.bedding = bedding;
		return this;
	}

	/**
	 * 指定上层燃料和数量
	 */
	public PitKilnBatchBuilder fuel(SizedIngredient fuel) {
		this.fuel = fuel;
		return this;
	}

	/**
	 * 指定可用的点火工具
	 */
	public PitKilnBatchBuilder igniter(Ingredient igniter) {
		this.igniter = igniter;
		return this;
	}

	/**
	 * 设置整窑烧制刻数
	 */
	public PitKilnBatchBuilder time(int time) {
		this.time = time;
		return this;
	}

	/** 将秒换算为游戏刻 */
	public PitKilnBatchBuilder timeSeconds(int seconds) {
		return time(Math.multiplyExact(20, seconds));
	}

	/**
	 * 设置峰值温度, 单位为摄氏度
	 */
	public PitKilnBatchBuilder peakTemperature(int peakTemperature) {
		this.peakTemperature = peakTemperature;
		return this;
	}

	/**
	 * 设置数据包加载条件
	 */
	@Override
	public PitKilnBatchBuilder withCondition(ICondition condition) {
		this.condition = condition;
		return this;
	}

	/**
	 * 校验参数后输出配方
	 */
	@Override
	public void save(RecipeOutput output, ResourceLocation id) {
		requireNonNull(bedding, "bedding", id);
		requireNonNull(fuel, "fuel", id);
		requireNonNull(igniter, "igniter", id);
		if (time <= 0 || peakTemperature <= 0 || bedding.count() > PitKilnBatchRecipe.MAX_FUEL || fuel.count() > PitKilnBatchRecipe.MAX_FUEL) {
			throw new IllegalArgumentException("Invalid pit kiln batch " + id);
		}
		PitKilnBatchRecipe rules = new PitKilnBatchRecipe(bedding, fuel, igniter, time, peakTemperature);
		PitKilnRecipe recipe = new PitKilnRecipe(rules);
		if (condition == null) {
			output.accept(id, recipe, null);
		} else {
			output.accept(id, recipe, null, condition);
		}
	}
}