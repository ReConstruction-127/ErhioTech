package cn.erhio.stellaris.api.fluid;

public class FluidAmounts {
	/**
	 * 1 桶 = 1000 mB
	 */
	public static final int BUCKET = 1000;

	/**
	 * 1 瓶 = 250 mB
	 */
	public static final int BOTTLE = BUCKET / 4;

	/**
	 * 1 锭 = 90 mB
	 */
	public static final int INGOT = 90;

	/**
	 * 1 金属块 = 810 mB
	 */
	public static final int METAL_BLOCK = INGOT * 9;

	/**
	 * 1 粒 = 10 mB
	 */
	public static final int NUGGET = INGOT / 9;

	/**
	 * 1 板 = 90 mB
	 */
	public static final int PLATE = INGOT;

	/**
	 * 1 齿轮 = 360 mB
	 */
	public static final int GEAR = INGOT * 4;
}