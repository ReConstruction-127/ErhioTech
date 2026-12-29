package cn.erhio.stellaris;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.common.item.GuideBookItem;
import cn.erhio.stellaris.common.register.*;
import cn.erhio.stellaris.common.register.multiblock.StMultiblocks;
import cn.erhio.stellaris.common.register.multiblock.StPorts;
import cn.erhio.stellaris.common.register.multiblock.StRequirements;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(UnlitStellaris.MODID)
public class UnlitStellaris {
	public static final String MODID = "unlit_stellaris";
	public static final String NAME = "To the Unlit Stellaris";
	public static final Logger LOGGER = LogManager.getLogger(NAME);

	public UnlitStellaris(IEventBus bus) {
		register(bus);
		StApis.REGISTRATE.registerEventListeners(bus);
	}

	private static void register(IEventBus bus) {
		GuideBookItem.getBuilder();
		StRequirements.init();
		StPorts.init();
		StMultiblocks.init();
		StBlocks.init();
		StBlockEntities.init();
		StItems.init();
		StFluids.init();
		StRecipeTypes.init();
		StConditionTypes.init(bus);

		StDataComponents.init(bus);
		StCreativeTabs.init(bus);
	}
}