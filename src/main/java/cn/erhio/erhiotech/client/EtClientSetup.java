package cn.erhio.erhiotech.client;

import cn.erhio.erhiotech.ErhioTech;
import cn.erhio.erhiotech.common.register.EtFluids;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 客户端初始化类
 */
@EventBusSubscriber(modid = ErhioTech.MODID, value = Dist.CLIENT)
public class EtClientSetup {
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			onSetFluidRenderer();
		});
	}

	private static void onSetFluidRenderer() {
		ItemBlockRenderTypes.setRenderLayer(EtFluids.CREOSOTE.getSource(), RenderType.translucent());
		ItemBlockRenderTypes.setRenderLayer(EtFluids.CREOSOTE.get(), RenderType.translucent());
	}
}