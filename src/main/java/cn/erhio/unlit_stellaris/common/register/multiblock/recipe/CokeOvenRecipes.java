package cn.erhio.unlit_stellaris.common.register.multiblock.recipe;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.register.StFluids;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.common.register.multiblock.StMultiblocks;
import cn.howxu.mmcr.publicapi.event.RegisterMachineRecipesEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class CokeOvenRecipes {
	@SubscribeEvent
	public static void registerRecipes(RegisterMachineRecipesEvent event) {
		// 原木 => (木炭 & 杂酚油)
		event.registerRecipe(loadCokeOven("creosote_from_log"), (recipe) -> {
			recipe.recipePool(StMultiblocks.COKE_OVEN.getId());
			recipe.inputItem(ItemTags.LOGS, 1);
			recipe.outputItem(Items.CHARCOAL, 1);
			recipe.outputFluid(StFluids.CREOSOTE.getSource(), 125);
			recipe.duration(20 * 45);
		});

		// 煤炭 => (焦煤 & 杂酚油)
		event.registerRecipe(loadCokeOven("creosote_from_coal"), (recipe) -> {
			recipe.recipePool(StMultiblocks.COKE_OVEN.getId());
			recipe.inputItem(Items.COAL, 1);
			recipe.outputItem(StItems.COKE_COAL.asItem(), 1);
			recipe.outputFluid(StFluids.CREOSOTE.getSource(), 250);
			recipe.duration(20 * 30);
		});
	}

	private static ResourceLocation loadCokeOven(String path) {
		return StApis.loadResource("coke_oven/" + path);
	}
}