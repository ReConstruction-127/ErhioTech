package cn.erhio.unlit_stellaris.common.register.multiblock.recipe;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.register.multiblock.StMultiblocks;
import cn.howxu.mmcr.publicapi.event.RegisterMachineRecipesEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;

@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class EarthKilnRecipes {
	@SubscribeEvent
	public static void registerRecipes(RegisterMachineRecipesEvent event) {
		// 测试
		event.registerRecipe(loadEarthKiln("test"), (recipe) -> {
			recipe.recipePool(StMultiblocks.EARTH_KILN.getId());
			recipe.inputItem(Tags.Items.RAW_MATERIALS_IRON, 1);
			recipe.outputItem(Items.IRON_INGOT, 1);
			recipe.duration(20 * 5);
		});
	}

	private static ResourceLocation loadEarthKiln(String path) {
		return StApis.loadResource("earth_kiln/" + path);
	}
}