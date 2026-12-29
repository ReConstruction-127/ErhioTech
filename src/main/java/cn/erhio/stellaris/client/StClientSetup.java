package cn.erhio.stellaris.client;

import cn.erhio.stellaris.UnlitStellaris;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.api.multiblock.recipe.fuel.FuelRequirement;
import cn.erhio.stellaris.common.block.stone_mill.StoneMillExtensions;
import cn.erhio.stellaris.common.register.StFluids;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import cn.howxu.mmcr.api.recipe.MachineRecipe;
import cn.howxu.mmcr.api.recipe.RecipeRegistry;
import cn.howxu.mmcr.publicapi.event.RegisterJeiRecipeInformationEvent;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * 客户端初始化类
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID, value = Dist.CLIENT)
public class StClientSetup {
	// 只在需要燃料的 MMCR 配方下方显示提示
	@SubscribeEvent
	public static void registerFuelInformation(RegisterJeiRecipeInformationEvent event) {
		for (MachineRecipe recipe : RecipeRegistry.recipes()) {
			if (recipe.requirements().stream().anyMatch(FuelRequirement.class::isInstance)) {
				event.registerRecipe(recipe.id(), StTranKeys.JEI_REQUIRES_FUEL);
			}
		}
	}

	/**
	 * 为背包, 手持和掉落的石磨注册同一物品渲染器
	 */
	@SubscribeEvent
	public static void registerItemRenderers(RegisterClientExtensionsEvent event) {
		event.registerItem(new StoneMillExtensions(), FunctionalBlocks.STONE_MILL.asItem());
	}

	/**
	 * 设置流体渲染层
	 */
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			onSetFluidRenderer();
		});
	}

	/**
	 * 设置流体渲染层
	 */
	private static void onSetFluidRenderer() {
		ItemBlockRenderTypes.setRenderLayer(StFluids.CREOSOTE.getSource(), RenderType.translucent());
		ItemBlockRenderTypes.setRenderLayer(StFluids.CREOSOTE.get(), RenderType.translucent());
	}
}