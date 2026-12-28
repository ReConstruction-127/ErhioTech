package cn.erhio.unlit_stellaris.api.block.architecture.wood;

/**
 * 全部树种常量
 */
public class WoodTypes {
	/**
	 * 橡木
	 */
	public static final WoodBlock OAK;

	/**
	 * 云杉木
	 */
	public static final WoodBlock SPRUCE;

	/**
	 * 白桦木
	 */
	public static final WoodBlock BIRCH;

	/**
	 * 丛林木
	 */
	public static final WoodBlock JUNGLE;

	/**
	 * 金合欢木
	 */
	public static final WoodBlock ACACIA;

	/**
	 * 深色橡木
	 */
	public static final WoodBlock DARK_OAK;

	/**
	 * 红树木
	 */
	public static final WoodBlock MANGROVE;

	/**
	 * 樱花木
	 */
	public static final WoodBlock CHERRY;

	/**
	 * 竹, 无树皮方块
	 */
	public static final WoodBlock BAMBOO;

	/**
	 * 绯红木, 无船
	 */
	public static final WoodBlock CRIMSON;

	/**
	 * 诡异木, 无船
	 */
	public static final WoodBlock WARPED;

	static {
		OAK = new WoodBlock("oak");
		SPRUCE = new WoodBlock("spruce");
		BIRCH = new WoodBlock("birch");
		JUNGLE = new WoodBlock("jungle");
		ACACIA = new WoodBlock("acacia");
		DARK_OAK = new WoodBlock("dark_oak");
		MANGROVE = new WoodBlock("mangrove");
		CHERRY = new WoodBlock("cherry");

		BAMBOO = new WoodBlock("bamboo", "bamboo_block", null, "bamboo_raft", "bamboo_chest_raft", "bamboo_blocks");

		CRIMSON = new WoodBlock("crimson", "crimson_stem", "crimson_hyphae", null, null, "crimson_stems");
		WARPED = new WoodBlock("warped", "warped_stem", "warped_hyphae", null, null, "warped_stems");
	}
}