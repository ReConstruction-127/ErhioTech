package cn.erhio.unlit_stellaris.datagen;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.lang.ChineseLangProvider;
import cn.erhio.unlit_stellaris.api.client.lang.EnglishLangProvider;
import cn.erhio.unlit_stellaris.datagen.language.Chinese;
import cn.erhio.unlit_stellaris.datagen.language.English;
import cn.erhio.unlit_stellaris.datagen.recipe.StRecipeProvider;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StEarthKilnRecipeGen;
import cn.erhio.unlit_stellaris.datagen.tags.BlockTagsGen;
import cn.erhio.unlit_stellaris.datagen.tags.FluidTagsGen;
import cn.erhio.unlit_stellaris.datagen.tags.ItemTagsGen;
import cn.erhio.unlit_stellaris.datagen.worldgen.StWorldGenProvider;
import com.tterrag.registrate.providers.ProviderType;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import top.matcha.material_core.compat.ICheckModLoaded;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * 模组数据生成入口
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class DataGenerators {
	/**
	 * 注册服务端的配方和世界生成数据提供器
	 *
	 * @param event NeoForge 数据收集事件
	 */
	@SubscribeEvent
	public static void onDatagen(GatherDataEvent event) {
		stopKubeJSBackgroundThread();

		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		ExistingFileHelper helper = event.getExistingFileHelper();
		CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider();
		boolean server = event.includeServer();

		if (server) {
			generator.addProvider(server, new StRecipeProvider(output, provider));
			generator.addProvider(server, new StEarthKilnRecipeGen(output, provider));
			generator.addProvider(server, new StWorldGenProvider(output, provider));
		}
	}

	/**
	 * 注册 Registrate 的语言和标签生成器
	 *
	 * @param event NeoForge 数据收集事件
	 */
	public static void addRegistrateProviders(GatherDataEvent event) {
		Objects.requireNonNull(ChineseLangProvider.TYPE);
		Objects.requireNonNull(EnglishLangProvider.TYPE);

		// 客户端资源包含简体中文和英文翻译
		if (event.includeClient()) {
			StApis.REGISTRATE.addDataGenerator(ProviderType.LANG, (EnglishLangProvider provider) -> {
				English.addTranslations(provider);
			});
			StApis.REGISTRATE.addDataGenerator(ChineseLangProvider.TYPE, (ChineseLangProvider provider) -> {
				Chinese.addTranslations(provider);
			});
		}

		// 服务端数据包含物品, 方块和流体标签
		if (event.includeServer()) {
			StApis.REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, ItemTagsGen::addItemTags);
			StApis.REGISTRATE.addDataGenerator(ProviderType.BLOCK_TAGS, BlockTagsGen::addBlockTags);
			StApis.REGISTRATE.addDataGenerator(ProviderType.FLUID_TAGS, FluidTagsGen::addFluidTags);
		}
	}

	/**
	 * 数据生成时尝试通过反射停止 KubeJS 后台线程
	 */
	private static void stopKubeJSBackgroundThread() {
		if (!ICheckModLoaded.hasMod("kubejs")) {
			return;
		}
		try {
			Class.forName("dev.latvian.mods.kubejs.script.KubeJSBackgroundThread")
					.getField("running")
					.setBoolean(null, false);
		} catch (Throwable ignored) {
		}
	}
}