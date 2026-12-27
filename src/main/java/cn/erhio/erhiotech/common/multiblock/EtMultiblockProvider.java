package cn.erhio.erhiotech.common.multiblock;

import cn.erhio.erhiotech.ErhioTech;
import cn.erhio.erhiotech.common.register.multiblock.EtMultiblocks;
import cn.howxu.mmcr.publicapi.event.RegisterMachineDefinitionsEvent;
import cn.howxu.mmcr.publicapi.event.RegisterMachineStructuresEvent;
import cn.howxu.mmcr.publicapi.registration.MachineDefinitionProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * 将本模组的多方块机器定义和结构接入 MMCR
 */
@EventBusSubscriber(modid = ErhioTech.MODID)
public class EtMultiblockProvider implements MachineDefinitionProvider {
	/**
	 * 按机器 ID 注册 EtMultiblocks 中的全部机器定义
	 *
	 * @param event MMCR 机器定义注册事件
	 */
	@Override
	public void register(RegisterMachineDefinitionsEvent event) {
		EtMultiblocks.getAll().forEach((entry) -> {
			event.registerMachine(entry.getId(), entry::configureMachine);
		});
	}

	/**
	 * 按机器 ID 注册已配置的多方块结构
	 *
	 * @param event MMCR 机器结构注册事件
	 */
	@SubscribeEvent
	public static void registerStructures(RegisterMachineStructuresEvent event) {
		EtMultiblocks.getAll().forEach((entry) -> {
			if (entry.getStructure() == null) {
				return;
			}
			event.registerStructure(entry.getId(), entry::configureStructure);
		});
	}
}