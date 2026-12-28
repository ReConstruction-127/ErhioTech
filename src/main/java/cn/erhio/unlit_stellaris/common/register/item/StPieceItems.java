package cn.erhio.unlit_stellaris.common.register.item;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import com.tterrag.registrate.util.entry.ItemEntry;

public class StPieceItems {
	/**
	 * 圆石碎块
	 */
	public static final ItemEntry<BasicItem> COBBLESTONE_PIECE;

	/**
	 * 安山岩碎块
	 */
	public static final ItemEntry<BasicItem> ANDESITE_PIECE;

	/**
	 * 玄武岩碎块
	 */
	public static final ItemEntry<BasicItem> BASALT_PIECE;

	/**
	 * 闪长岩碎块
	 */
	public static final ItemEntry<BasicItem> DIORITE_PIECE;

	/**
	 * 花岗岩碎块
	 */
	public static final ItemEntry<BasicItem> GRANITE_PIECE;

	/**
	 * 深板岩碎块
	 */
	public static final ItemEntry<BasicItem> DEEPSLATE_PIECE;

	static {
		// 圆石碎块
		COBBLESTONE_PIECE = StApis.REGISTRATE.item("cobblestone_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(StApis.loadVanilla("block/cobblestone")))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Cobblestone Piece")
				.register();

		// 安山岩碎块
		ANDESITE_PIECE = StApis.REGISTRATE.item("andesite_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(StApis.loadVanilla("block/andesite")))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Andesite Piece")
				.register();

		// 玄武岩碎块
		BASALT_PIECE = StApis.REGISTRATE.item("basalt_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(StApis.loadVanilla("block/basalt_side")))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Basalt Piece")
				.register();

		// 闪长岩碎块
		DIORITE_PIECE = StApis.REGISTRATE.item("diorite_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(StApis.loadVanilla("block/diorite")))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Diorite Piece")
				.register();

		// 花岗岩碎块
		GRANITE_PIECE = StApis.REGISTRATE.item("granite_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(StApis.loadVanilla("block/granite")))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Granite Piece")
				.register();

		// 深板岩碎块
		DEEPSLATE_PIECE = StApis.REGISTRATE.item("deepslate_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(StApis.loadVanilla("block/cobbled_deepslate")))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Deepslate Piece")
				.register();
	}

	/**
	 * 触发六种石材碎块的注册
	 */
	public static void init() {
	}
}