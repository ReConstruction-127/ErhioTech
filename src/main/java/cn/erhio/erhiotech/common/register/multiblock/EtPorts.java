package cn.erhio.erhiotech.common.register.multiblock;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.register.builder.port.PortEntry;
import cn.erhio.erhiotech.common.multiblock.port.CokeOvenKind;
import cn.erhio.erhiotech.common.multiblock.port.EtPortBlockEntity;
import cn.howxu.mmcr.internal.port.ItemBusSize;
import cn.howxu.mmcr.util.IOType;

/**
 * 供多方块机器使用的物品端口注册入口
 */
public class EtPorts {
	/**
	 * 采用微型物品总线规格且声明为输入的焦炉端口
	 */
	public static final PortEntry COKE_OVEN_BUS;

	static {
		// 焦炉物品总线
		COKE_OVEN_BUS = EtApis.REGISTRATE.port("coke_oven_bus")
				.ioType(IOType.INPUT)
				.itemBus(ItemBusSize.TINY)
				.entityFactory(EtPortBlockEntity::new)
				.kindFactory(CokeOvenKind::new)
				.register();
	}

	/**
	 * 触发焦炉物品总线的注册
	 */
	public static void init() {
	}
}