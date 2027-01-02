package cn.erhio.stellaris.datagen.tags;

import cn.erhio.stellaris.common.register.StItems;
import cn.erhio.stellaris.common.register.item.StPieceItems;
import cn.erhio.stellaris.common.register.item.StTools;
import cn.erhio.stellaris.tags.StItemTags;
import cn.erhio.stellaris.tags.StMaterialTags;
import cn.erhio.stellaris.tags.StToolTags;
import com.tterrag.registrate.providers.RegistrateItemTagsProvider;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

/**
 * 物品标签生成器
 */
public class ItemTagsGen {
	/**
	 * 添加物品标签
	 *
	 * @param provider 物品标签提供器
	 */
	public static void addItemTags(RegistrateItemTagsProvider provider) {
		// 燧石斧和石斧可用于木板合成
		provider.addTag(StToolTags.PLANK_AXES)
				.add(StTools.FLINT_AXE.get())
				.add(StTools.STONE_AXE.get());

		// 用于打制石制工具头的岩石碎块
		provider.addTag(StItemTags.STONE_PIECES)
				.add(StPieceItems.COBBLESTONE_PIECE.get())
				.add(StPieceItems.ANDESITE_PIECE.get())
				.add(StPieceItems.BASALT_PIECE.get())
				.add(StPieceItems.DIORITE_PIECE.get())
				.add(StPieceItems.GRANITE_PIECE.get())
				.add(StPieceItems.DEEPSLATE_PIECE.get());

		provider.addTag(StItemTags.PIT_SMELTING_FUELS)
				.add(Items.CHARCOAL);

		// 在配方查看器中隐藏原版木质和石质工具
		StTools.HIDDEN_VANILLA_TOOLS.forEach(provider.addTag(StItemTags.HIDDEN_FROM_RECIPE_VIEWERS)::add);

		// 草绳可用于接受线标签的配方
		provider.addTag(Tags.Items.STRINGS)
				.add(StItems.GRASS_ROPE.get());

		// 将原版燧石加入通用燧石标签
		provider.addTag(StMaterialTags.FLINTS)
				.add(Items.FLINT);
	}
}