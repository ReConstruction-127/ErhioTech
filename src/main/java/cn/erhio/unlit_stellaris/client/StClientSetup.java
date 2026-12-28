package cn.erhio.unlit_stellaris.client;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.common.register.StFluids;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 客户端初始化类
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID, value = Dist.CLIENT)
public class StClientSetup {
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			onSetFluidRenderer();
		});
	}

	private static void onSetFluidRenderer() {
		ItemBlockRenderTypes.setRenderLayer(StFluids.CREOSOTE.getSource(), RenderType.translucent());
		ItemBlockRenderTypes.setRenderLayer(StFluids.CREOSOTE.get(), RenderType.translucent());
	}
}