package cn.erhio.unlit_stellaris.compat.jei;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.recipe.drying.DryingRecipe;
import cn.erhio.unlit_stellaris.common.recipe.knapping.KnappingRecipe;
import cn.erhio.unlit_stellaris.common.recipe.milling.MillingRecipe;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnBatchRecipe;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.unlit_stellaris.common.register.StRecipeTypes;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.unlit_stellaris.compat.jei.api.JeiRecipeType;
import cn.erhio.unlit_stellaris.compat.jei.category.DryingCategory;
import cn.erhio.unlit_stellaris.compat.jei.category.MillingCategory;
import cn.erhio.unlit_stellaris.compat.jei.category.PitKilnCategory;
import cn.erhio.unlit_stellaris.compat.jei.category.ProcessingCategory;
import cn.erhio.unlit_stellaris.compat.jei.category.knapping.KnappingCategory;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * JEI 兼容插件
 */
@JeiPlugin
public class StJeiPlugin implements IModPlugin {
	/**
	 * 提供 UnlitStellaris 的 JEI 插件标识
	 *
	 * @return 插件 ID
	 */
	@Override
	public ResourceLocation getPluginUid() {
		return StApis.loadResource("jei_plugin");
	}

	/**
	 * 注册石器打制, 晾晒和坑窑的配方分类
	 *
	 * @param registration JEI 配方分类注册器
	 */
	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		IJeiHelpers helpers = registration.getJeiHelpers();
		IGuiHelper helper = helpers.getGuiHelper();

		registration.addRecipeCategories(new KnappingCategory(helper));
		registration.addRecipeCategories(new DryingCategory(helper));
		registration.addRecipeCategories(new PitKilnCategory(helper));
		registration.addRecipeCategories(new MillingCategory(helper));
		registration.addRecipeCategories(new ProcessingCategory(helper));
	}

	/**
	 * 从客户端当前世界读取打制, 晾晒和坑窑配方
	 *
	 * @param registration JEI 配方注册器
	 */
	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		Level level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		registration.addRecipes(JeiRecipeType.KNAPPING, KnappingRecipe.all(level));
		registration.addRecipes(JeiRecipeType.DRYING, DryingRecipe.all(level));
		List<RecipeHolder<PitKilnRecipe>> recipes = new ArrayList<>();
		for (RecipeHolder<PitKilnRecipe> recipe : level.getRecipeManager().getAllRecipesFor(StRecipeTypes.PIT_KILN.getRecipeType())) {
			if (!recipe.value().isBatch() && PitKilnBatchRecipe.find(level, recipe.value().getBatchId()) != null) {
				recipes.add(recipe);
			}
		}
		registration.addRecipes(JeiRecipeType.PIT_KILN, recipes);
		registration.addRecipes(JeiRecipeType.MILLING, level.getRecipeManager().getAllRecipesFor(StRecipeTypes.MILLING.getRecipeType()));
		registration.addRecipes(JeiRecipeType.PROCESSING, level.getRecipeManager().getAllRecipesFor(StRecipeTypes.PROCESSING.getRecipeType()));
	}

	/**
	 * 登记晾晒架, 石磨和各方案的坑窑点火工具
	 *
	 * @param registration JEI 配方催化剂注册器
	 */
	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addRecipeCatalyst(FunctionalBlocks.DRYING_RACK.asStack(), JeiRecipeType.DRYING);
		pitKilnCatalysts(registration);
		registration.addRecipeCatalyst(FunctionalBlocks.STONE_MILL.asStack(), JeiRecipeType.MILLING);
	}

	private void pitKilnCatalysts(IRecipeCatalystRegistration registration) {
		Level level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		RecipeManager manager = level.getRecipeManager();
		Set<Item> registeredIgniters = new HashSet<>();
		for (RecipeHolder<PitKilnRecipe> holder : manager.getAllRecipesFor(StRecipeTypes.PIT_KILN.getRecipeType())) {
			PitKilnBatchRecipe rules = holder.value().getRules();
			if (rules == null) {
				continue;
			}
			for (ItemStack igniter : rules.getIgniter().getItems()) {
				if (registeredIgniters.add(igniter.getItem())) {
					registration.addRecipeCatalyst(igniter, JeiRecipeType.PIT_KILN);
				}
			}
		}
	}
}