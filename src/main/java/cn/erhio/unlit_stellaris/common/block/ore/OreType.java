package cn.erhio.unlit_stellaris.common.block.ore;

/**
 * 矿石的基底类型
 */
public enum OreType {
	STONE,
	DEEPSLATE,
	NETHER,
	END;

	/**
	 * 检查矿石是否属于指定类型
	 *
	 * @param type 要比较的矿石类型
	 * @return 类型相同时返回 {@code true}
	 */
	public boolean is(OreType type) {
		return equals(type);
	}
}