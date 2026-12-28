package cn.erhio.unlit_stellaris.api;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.api.register.StRegistrate;
import cn.howxu.mmcr.MMCR;
import lombok.experimental.UtilityClass;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

@UtilityClass
public class StApis {
	public final StRegistrate REGISTRATE = StRegistrate.create(UnlitStellaris.MODID)
			.defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

	public ResourceLocation loadResource(String path) {
		return ResourceLocation.fromNamespaceAndPath(UnlitStellaris.MODID, path);
	}

	public ResourceLocation loadMachine(String path) {
		return StApis.loadResource("block/machine/" + path);
	}

	public ResourceLocation loadVanilla(String path) {
		return ResourceLocation.withDefaultNamespace(path);
	}

	public ResourceLocation loadMMCR(String path) {
		return MMCR.id(path);
	}

	public ResourceLocation loadNeoForge(String path) {
		return ResourceLocation.fromNamespaceAndPath("neoforge", path);
	}

	public ResourceLocation loadCommon(String path) {
		return ResourceLocation.fromNamespaceAndPath("c", path);
	}
}