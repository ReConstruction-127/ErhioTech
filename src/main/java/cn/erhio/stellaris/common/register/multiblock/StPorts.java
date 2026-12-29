package cn.erhio.stellaris.common.register.multiblock;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.multiblock.recipe.fuel.FuelCapability;
import cn.erhio.stellaris.api.register.builder.port.PortEntry;
import cn.erhio.stellaris.common.multiblock.port.CokeOvenKind;
import cn.erhio.stellaris.common.multiblock.port.EarthKilnKind;
import cn.erhio.stellaris.common.multiblock.port.FuelInputKind;
import cn.erhio.stellaris.common.multiblock.port.FuelInputPortBlockEntity;
import cn.erhio.stellaris.common.multiblock.port.StPortBlockEntity;
import cn.howxu.mmcr.api.capability.type.CapabilityDefinition;
import cn.howxu.mmcr.api.capability.type.CapabilityRegistry;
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

	public static final PortEntry FUEL_INPUT_PORT;

	static {
		FUEL_INPUT_PORT = StApis.REGISTRATE.port("fuel_input_port")
				.ioType(IOType.INPUT)
				.itemBus(ItemBusSize.TINY)
				.entityFactory(FuelInputPortBlockEntity::new)
				.kindFactory(FuelInputKind::new)
				.register();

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

	// 在 MMCR 启动注册窗口内登记燃料能力
	public static void registerFuelCapability() {
		CapabilityRegistry.register(new CapabilityDefinition(FuelCapability.TYPE, FuelCapability.FACETS, (context) -> {
			FuelInputPortBlockEntity port = context.service(FuelInputPortBlockEntity.class).orElseThrow();
			return new FuelCapability(port.itemHandler(), port::setChanged);
		}));
	}

	public static void init() {
	}
}