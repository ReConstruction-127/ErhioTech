package cn.erhio.erhiotech.compat.jade;

import cn.erhio.erhiotech.common.block.drying_rack.DryingRackBlock;
import cn.erhio.erhiotech.common.block.pit_kiln.PitKilnBlock;
import cn.erhio.erhiotech.compat.jade.provider.CampfireTimeProvider;
import cn.erhio.erhiotech.compat.jade.provider.DryingRackProvider;
import cn.erhio.erhiotech.compat.jade.provider.PitKilnProvider;
import net.minecraft.world.level.block.CampfireBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade 兼容插件
 */
@WailaPlugin
public class EtJadePlugin implements IWailaPlugin {
	/**
	 * 注册营火, 晾晒架和坑窑提示
	 *
	 * @param registration Jade 客户端注册器
	 */
	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(new CampfireTimeProvider(), CampfireBlock.class);
		registration.registerBlockComponent(new DryingRackProvider(), DryingRackBlock.class);
		registration.registerBlockComponent(new PitKilnProvider(), PitKilnBlock.class);
	}
}