package cn.erhio.unlit_stellaris.common.register.multiblock;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.register.builder.multiblock.MultiblockEntry;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import cn.erhio.unlit_stellaris.common.register.block.ArchitectureBlocks;
import cn.howxu.mmcr.publicapi.structure.BlockConditions;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * 多方块机器定义和结构的注册入口
 */
public class StMultiblocks {
	/**
	 * 焦炉
	 */
	public static final MultiblockEntry COKE_OVEN;

	/**
	 * 土窑
	 */
	public static final MultiblockEntry EARTH_KILN;

	static {
		// 焦炉
		COKE_OVEN = StApis.REGISTRATE.multiblock("coke_oven")
				.machine((draft) -> {
					draft.displayNameKey(setName("coke_oven"));
					draft.recipePool(StApis.loadResource("coke_oven"));
					draft.appearance((appearance) -> {
						appearance.controllerBaseTexture(StApis.loadMachine("coke_oven/bricks"));
						appearance.controllerIdleOverlayTexture(StApis.loadMachine("coke_oven/off"));
						appearance.controllerActiveOverlayTexture(StApis.loadMachine("coke_oven/on"));
					});
					draft.controller((controller) -> {
						controller.frontTexture(StApis.loadMachine("coke_oven/off"));
					});
				})
				.structure((draft) -> {
					draft.fullStructure((structure) -> {
						structure.ports((builder) -> {
							builder.range("coke_oven_bus", 2, 7);
						});
						structure.pattern((pattern) -> {
							pattern.layer("XXX", "AAA", "BXD", "BED", "FGH")
									.layer("XXX", "A A", "XXX", "I I", "J J")
									.layer("XXX", "ACA", "KXL", "KEL", "MGN")
									.where('X', BlockConditions.block(ArchitectureBlocks.COKE_OVEN_BRICKS.get()))
									.where('A', BlockConditions.any(
											BlockConditions.block(ArchitectureBlocks.COKE_OVEN_BRICKS.get()),
											BlockConditions.port(StPorts.COKE_OVEN_BUS.getBlockId())
									))
									.where('B', BlockConditions.blockState(cokeOvenWallState(WallSide.TALL, WallSide.NONE, WallSide.TALL, WallSide.NONE, true)))
									.where('D', BlockConditions.blockState(cokeOvenWallState(WallSide.NONE, WallSide.NONE, WallSide.TALL, WallSide.TALL, true)))
									.where('E', BlockConditions.blockState(cokeOvenWallState(WallSide.TALL, WallSide.NONE, WallSide.NONE, WallSide.TALL, false)))
									.where('F', BlockConditions.blockState(cokeOvenWallState(WallSide.LOW, WallSide.NONE, WallSide.LOW, WallSide.NONE, true)))
									.where('G', BlockConditions.blockState(cokeOvenWallState(WallSide.LOW, WallSide.NONE, WallSide.NONE, WallSide.LOW, false)))
									.where('H', BlockConditions.blockState(cokeOvenWallState(WallSide.NONE, WallSide.NONE, WallSide.LOW, WallSide.LOW, true)))
									.where('I', BlockConditions.blockState(cokeOvenWallState(WallSide.NONE, WallSide.TALL, WallSide.TALL, WallSide.NONE, false)))
									.where('J', BlockConditions.blockState(cokeOvenWallState(WallSide.NONE, WallSide.LOW, WallSide.LOW, WallSide.NONE, false)))
									.where('K', BlockConditions.blockState(cokeOvenWallState(WallSide.TALL, WallSide.TALL, WallSide.NONE, WallSide.NONE, true)))
									.where('L', BlockConditions.blockState(cokeOvenWallState(WallSide.NONE, WallSide.TALL, WallSide.NONE, WallSide.TALL, true)))
									.where('M', BlockConditions.blockState(cokeOvenWallState(WallSide.LOW, WallSide.LOW, WallSide.NONE, WallSide.NONE, true)))
									.where('N', BlockConditions.blockState(cokeOvenWallState(WallSide.NONE, WallSide.LOW, WallSide.NONE, WallSide.LOW, true)))
									.controller('C');
						});
					});
				})
				.tab(StCreativeTabs.MACHINES.getKey())
				.register();

		EARTH_KILN = StApis.REGISTRATE.multiblock("earth_kiln")
				.machine((draft) -> {
					draft.displayNameKey(setName("earth_kiln"));
					draft.recipePool(StApis.loadResource("earth_kiln"));
					draft.appearance((appearance) -> {
						appearance.controllerBaseTexture(StApis.loadVanilla("block/mud_bricks"));
						appearance.controllerIdleOverlayTexture(StApis.loadMachine("earth_kiln/off"));
						appearance.controllerActiveOverlayTexture(StApis.loadMachine("earth_kiln/on"));
					});
					draft.controller((controller) -> {
						controller.frontTexture(StApis.loadMachine("earth_kiln/off"));
					});
				})
				.structure((draft) -> {
					draft.fullStructure((structure) -> {
						structure.ports((builder) -> {
							builder.range("earth_kiln_bus", 2, 4);
						});
						structure.pattern((pattern) -> {
							pattern.layer("XAX", "BDE", "FGH", "   ")
									.layer("XAX", "I I", "JAK", " L ")
									.layer("XAX", "MCN", "JAK", " L ")
									.where('X', BlockConditions.any(
											BlockConditions.block(Blocks.MUD_BRICKS),
											BlockConditions.port(StPorts.EARTH_KILN_BUS.getBlockId())
									))
									.where('A', BlockConditions.block(Blocks.MUD_BRICKS))
									.where('B', BlockConditions.blockState(earthKilnWallState(WallSide.TALL, WallSide.NONE, WallSide.TALL, WallSide.NONE, true)))
									.where('D', BlockConditions.blockState(earthKilnWallState(WallSide.TALL, WallSide.NONE, WallSide.NONE, WallSide.TALL, false)))
									.where('E', BlockConditions.blockState(earthKilnWallState(WallSide.NONE, WallSide.NONE, WallSide.TALL, WallSide.TALL, true)))
									.where('F', BlockConditions.blockState(earthKilnStairState(Direction.SOUTH, StairsShape.OUTER_LEFT)))
									.where('G', BlockConditions.blockState(earthKilnStairState(Direction.SOUTH, StairsShape.STRAIGHT)))
									.where('H', BlockConditions.blockState(earthKilnStairState(Direction.SOUTH, StairsShape.OUTER_RIGHT)))
									.where('I', BlockConditions.blockState(earthKilnWallState(WallSide.NONE, WallSide.TALL, WallSide.TALL, WallSide.NONE, false)))
									.where('J', BlockConditions.blockState(earthKilnStairState(Direction.EAST, StairsShape.STRAIGHT)))
									.where('K', BlockConditions.blockState(earthKilnStairState(Direction.WEST, StairsShape.STRAIGHT)))
									.where('L', BlockConditions.blockState(Blocks.MUD_BRICK_SLAB.defaultBlockState()))
									.where('M', BlockConditions.blockState(earthKilnWallState(WallSide.TALL, WallSide.TALL, WallSide.NONE, WallSide.NONE, true)))
									.where('N', BlockConditions.blockState(earthKilnWallState(WallSide.NONE, WallSide.TALL, WallSide.NONE, WallSide.TALL, true)))
									.controller('C');
						});
					});
				})
				.tab(StCreativeTabs.MACHINES.getKey())
				.register();
	}

	public static void init() {
	}

	/**
	 * 拼接多方块机器的显示名称翻译键
	 *
	 * @param name 机器注册名称
	 * @return 形如 {@code machine.unlit_stellaris.coke_oven} 的翻译键
	 */
	private static String setName(String name) {
		return "machine.%s.%s".formatted(UnlitStellaris.MODID, name);
	}

	/**
	 * 设置焦炉砖墙的四向连接和墙柱状态
	 *
	 * @param east  东侧连接
	 * @param north 北侧连接
	 * @param south 南侧连接
	 * @param west  西侧连接
	 * @param up    是否显示墙柱
	 * @return 用于匹配焦炉结构的砖墙方块状态
	 */
	private static BlockState cokeOvenWallState(WallSide east, WallSide north, WallSide south, WallSide west, boolean up) {
		return ArchitectureBlocks.COKE_OVEN_BRICKS.getWall().get().defaultBlockState()
				.setValue(WallBlock.EAST_WALL, east)
				.setValue(WallBlock.NORTH_WALL, north)
				.setValue(WallBlock.SOUTH_WALL, south)
				.setValue(WallBlock.WEST_WALL, west)
				.setValue(WallBlock.UP, up);
	}

	/**
	 * 拼接土窑泥砖墙的四向连接与墙柱状态
	 *
	 * @param east  东侧连接
	 * @param north 北侧连接
	 * @param south 南侧连接
	 * @param west  西侧连接
	 * @param up    是否显示墙柱
	 * @return 用于匹配土窑结构的泥砖墙方块状态
	 */
	private static BlockState earthKilnWallState(WallSide east, WallSide north, WallSide south, WallSide west, boolean up) {
		return Blocks.MUD_BRICK_WALL.defaultBlockState()
				.setValue(WallBlock.EAST_WALL, east)
				.setValue(WallBlock.NORTH_WALL, north)
				.setValue(WallBlock.SOUTH_WALL, south)
				.setValue(WallBlock.WEST_WALL, west)
				.setValue(WallBlock.UP, up);
	}

	/**
	 * 拼接土窑泥砖楼梯的朝向与拐角形状
	 *
	 * @param facing 楼梯朝向
	 * @param shape  拐角形状
	 * @return 用于匹配土窑结构的泥砖楼梯方块状态
	 */
	private static BlockState earthKilnStairState(Direction facing, StairsShape shape) {
		return Blocks.MUD_BRICK_STAIRS.defaultBlockState()
				.setValue(StairBlock.FACING, facing)
				.setValue(StairBlock.HALF, Half.BOTTOM)
				.setValue(StairBlock.SHAPE, shape);
	}
}