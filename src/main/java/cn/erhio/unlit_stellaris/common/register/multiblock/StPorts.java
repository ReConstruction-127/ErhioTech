package cn.erhio.unlit_stellaris.common.register.multiblock;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.register.builder.port.PortEntry;
import cn.erhio.unlit_stellaris.common.multiblock.port.CokeOvenKind;
import cn.erhio.unlit_stellaris.common.multiblock.port.EarthKilnKind;
import cn.erhio.unlit_stellaris.common.multiblock.port.StPortBlockEntity;
import cn.howxu.mmcr.internal.port.ItemBusSize;
import cn.howxu.mmcr.util.IOType;

public class StPorts {
	/**
	 * 焦炉仓
	 */
	public static final PortEntry COKE_OVEN_BUS;

	/**
	 * 土窑仓
	 */
	public static final PortEntry EARTH_KILN_BUS;

	static {
		// 焦炉
		COKE_OVEN_BUS = StApis.REGISTRATE.port("coke_oven_bus")
				.ioType(IOType.INPUT)
				.itemBus(ItemBusSize.TINY)
				.entityFactory(StPortBlockEntity::new)
				.kindFactory(CokeOvenKind::new)
				.register();

		// 土窑
		EARTH_KILN_BUS = StApis.REGISTRATE.port("earth_kiln_bus")
				.ioType(IOType.INPUT)
				.itemBus(ItemBusSize.SMALL)
				.entityFactory(StPortBlockEntity::new)
				.kindFactory(EarthKilnKind::new)
				.register();
	}

	public static void init() {
	}
}