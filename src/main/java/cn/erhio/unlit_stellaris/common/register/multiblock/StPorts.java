package cn.erhio.unlit_stellaris.common.register.multiblock;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.register.builder.port.PortEntry;
import cn.erhio.unlit_stellaris.common.multiblock.port.CokeOvenKind;
import cn.erhio.unlit_stellaris.common.multiblock.port.StPortBlockEntity;
import cn.howxu.mmcr.internal.port.ItemBusSize;
import cn.howxu.mmcr.util.IOType;

/**
 * 供多方块机器使用的物品端口注册入口
 */
public class StPorts {
	/**
	 * 采用微型物品总线规格且声明为输入的焦炉端口
	 */
	public static final PortEntry COKE_OVEN_BUS;

	static {
		// 焦炉物品总线
		COKE_OVEN_BUS = StApis.REGISTRATE.port("coke_oven_bus")
				.ioType(IOType.INPUT)
				.itemBus(ItemBusSize.TINY)
				.entityFactory(StPortBlockEntity::new)
				.kindFactory(CokeOvenKind::new)
				.register();
	}

	/**
	 * 触发焦炉物品总线的注册
	 */
	public static void init() {
	}
}