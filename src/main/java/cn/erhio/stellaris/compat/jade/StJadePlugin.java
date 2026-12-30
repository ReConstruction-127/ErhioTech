package cn.erhio.stellaris.compat.jade;

import cn.erhio.stellaris.common.block.drying_rack.DryingRackBlock;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlock;
import cn.erhio.stellaris.common.block.pit_kiln.PitKilnBlock;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlock;
import cn.erhio.stellaris.compat.jade.provider.CampfireTimeProvider;
import cn.erhio.stellaris.compat.jade.provider.DryingRackProvider;
import cn.erhio.stellaris.compat.jade.provider.FermentationProvider;
import cn.erhio.stellaris.compat.jade.provider.PitKilnProvider;
import cn.erhio.stellaris.compat.jade.provider.TroughProvider;
import net.minecraft.world.level.block.CampfireBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade 兼容插件
 */
@WailaPlugin
public class StJadePlugin implements IWailaPlugin {
	/**
	 * 注册营火, 晾晒架和坑窑提示
	 *
	 * @param registration Jade 客户端注册器
	 */
	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(new CampfireTimeProvider(), CampfireBlock.class);
		registration.registerBlockComponent(new DryingRackProvider(), DryingRackBlock.class);
		registration.registerBlockComponent(new FermentationProvider(), FermentationBarrelBlock.class);
		registration.registerBlockComponent(new PitKilnProvider(), PitKilnBlock.class);
		registration.registerBlockComponent(new TroughProvider(), WoodenTroughBlock.class);
	}
}