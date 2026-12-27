package cn.erhio.erhiotech.common.register.item;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.client.model.ItemModelGen;
import cn.erhio.erhiotech.api.item.BasicItem;
import cn.erhio.erhiotech.common.register.EtCreativeTabs;
import com.tterrag.registrate.util.entry.ItemEntry;

public class EtPieceItems {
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
		COBBLESTONE_PIECE = EtApis.REGISTRATE.item("cobblestone_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(EtApis.loadVanilla("block/cobblestone")))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Cobblestone Piece")
				.register();

		// 安山岩碎块
		ANDESITE_PIECE = EtApis.REGISTRATE.item("andesite_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(EtApis.loadVanilla("block/andesite")))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Andesite Piece")
				.register();

		// 玄武岩碎块
		BASALT_PIECE = EtApis.REGISTRATE.item("basalt_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(EtApis.loadVanilla("block/basalt_side")))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Basalt Piece")
				.register();

		// 闪长岩碎块
		DIORITE_PIECE = EtApis.REGISTRATE.item("diorite_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(EtApis.loadVanilla("block/diorite")))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Diorite Piece")
				.register();

		// 花岗岩碎块
		GRANITE_PIECE = EtApis.REGISTRATE.item("granite_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(EtApis.loadVanilla("block/granite")))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Granite Piece")
				.register();

		// 深板岩碎块
		DEEPSLATE_PIECE = EtApis.REGISTRATE.item("deepslate_piece", BasicItem::new)
				.model(ItemModelGen.pieceModel(EtApis.loadVanilla("block/cobbled_deepslate")))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Deepslate Piece")
				.register();
	}

	/**
	 * 触发六种石材碎块的注册
	 */
	public static void init() {
	}
}