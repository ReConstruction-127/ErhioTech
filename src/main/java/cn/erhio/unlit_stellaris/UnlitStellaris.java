package cn.erhio.unlit_stellaris;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.item.GuideBookItem;
import cn.erhio.unlit_stellaris.common.register.*;
import cn.erhio.unlit_stellaris.common.register.multiblock.StMultiblocks;
import cn.erhio.unlit_stellaris.common.register.multiblock.StPorts;
import cn.erhio.unlit_stellaris.config.CommonConfigs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(UnlitStellaris.MODID)
public class UnlitStellaris {
	public static final String MODID = "unlit_stellaris";
	public static final String NAME = "To the Unlit Stellaris";
	public static final Logger LOGGER = LogManager.getLogger(NAME);

	public UnlitStellaris(IEventBus bus, ModContainer container) {
		register(bus);
		registerConfig(container);
		StApis.REGISTRATE.registerEventListeners(bus);
	}

	private static void register(IEventBus bus) {
		GuideBookItem.getBuilder();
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

	private static void registerConfig(ModContainer container) {
		FMLPaths.CONFIGDIR.get().resolve(MODID).toFile().mkdirs();

		container.registerConfig(
				ModConfig.Type.COMMON,
				CommonConfigs.SPEC,
				MODID + "/common.toml"
		);
	}
}