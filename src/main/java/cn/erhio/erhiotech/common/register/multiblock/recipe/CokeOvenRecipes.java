package cn.erhio.erhiotech.common.register.multiblock.recipe;

import cn.erhio.erhiotech.ErhioTech;
import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.common.register.EtFluids;
import cn.erhio.erhiotech.common.register.EtItems;
import cn.erhio.erhiotech.common.register.multiblock.EtMultiblocks;
import cn.howxu.mmcr.publicapi.event.RegisterMachineRecipesEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = ErhioTech.MODID)
public class CokeOvenRecipes {
	@SubscribeEvent
	public static void registerRecipes(RegisterMachineRecipesEvent event) {
		// 原木 => (木炭 & 杂酚油)
		event.registerRecipe(loadCokeOven("creosote_from_log"), (recipe) -> {
			recipe.recipePool(EtMultiblocks.COKE_OVEN.getId());
			recipe.inputItem(ItemTags.LOGS, 1);
			recipe.outputItem(Items.CHARCOAL, 1);
			recipe.outputFluid(EtFluids.CREOSOTE.getSource(), 125);
			recipe.duration(20 * 45);
		});

		// 煤炭 => (焦煤 & 杂酚油)
		event.registerRecipe(loadCokeOven("creosote_from_coal"), (recipe) -> {
			recipe.recipePool(EtMultiblocks.COKE_OVEN.getId());
			recipe.inputItem(Items.COAL, 1);
			recipe.outputItem(EtItems.COKE_COAL.asItem(), 1);
			recipe.outputFluid(EtFluids.CREOSOTE.getSource(), 250);
			recipe.duration(20 * 30);
		});
	}

	private static ResourceLocation loadCokeOven(String path) {
		return EtApis.loadResource("coke_oven/" + path);
	}
}