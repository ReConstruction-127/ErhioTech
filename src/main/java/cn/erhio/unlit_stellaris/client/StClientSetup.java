package cn.erhio.unlit_stellaris.client;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.common.block.stone_mill.StoneMillItemRenderer;
import cn.erhio.unlit_stellaris.common.register.StFluids;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * 客户端初始化类
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID, value = Dist.CLIENT)
public class StClientSetup {
	/**
	 * 为背包, 手持和掉落的石磨注册同一物品渲染器
	 */
	@SubscribeEvent
	public static void registerItemRenderers(RegisterClientExtensionsEvent event) {
		event.registerItem(new IClientItemExtensions() {
			private StoneMillItemRenderer renderer;

			/**
             * 延迟到客户端渲染环境就绪后再创建
             */
			@Override
			public BlockEntityWithoutLevelRenderer getCustomRenderer() {
				if (renderer == null) {
					renderer = new StoneMillItemRenderer(Minecraft.getInstance());
				}
				return renderer;
			}
		}, FunctionalBlocks.STONE_MILL.get().asItem());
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