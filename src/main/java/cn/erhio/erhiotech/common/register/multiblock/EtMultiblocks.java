package cn.erhio.erhiotech.common.register.multiblock;

import cn.erhio.erhiotech.ErhioTech;
import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.register.builder.multiblock.MultiblockEntry;
import cn.erhio.erhiotech.common.register.EtCreativeTabs;
import cn.erhio.erhiotech.common.register.block.ArchitectureBlocks;
import cn.howxu.mmcr.publicapi.structure.BlockConditions;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;

import java.util.List;

/**
 * 多方块机器定义和结构的注册入口
 */
public class EtMultiblocks {
	/**
	 * 焦炉
	 */
	public static final MultiblockEntry COKE_OVEN;

	static {
		// 焦炉
		COKE_OVEN = EtApis.REGISTRATE.multiblock("coke_oven")
				.machine((draft) -> {
					draft.displayNameKey(setName("coke_oven"));
					draft.recipePool(EtApis.loadResource("coke_oven"));
					draft.appearance((appearance) -> {
						appearance.controllerBaseTexture(EtApis.loadMachine("coke_oven/bricks"));
						appearance.controllerIdleOverlayTexture(EtApis.loadMachine("coke_oven/off"));
						appearance.controllerActiveOverlayTexture(EtApis.loadMachine("coke_oven/on"));
					});
					draft.controller((controller) -> {
						controller.frontTexture(EtApis.loadMachine("coke_oven/off"));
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
											BlockConditions.port(EtPorts.COKE_OVEN_BUS.getBlockId())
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
				.tab(EtCreativeTabs.MACHINES.getKey())
				.register();
	}

	/**
	 * 触发焦炉控制器, 机器定义和结构的注册
	 */
	public static void init() {
	}

	/**
	 * 提供 MMCR 注册事件所需的多方块机器条目
	 *
	 * @return 模组的多方块机器条目列表
	 */
	public static List<MultiblockEntry> getAll() {
		return MultiblockEntry.all();
	}

	/**
	 * 拼接多方块机器的显示名称翻译键
	 *
	 * @param name 机器注册名称
	 * @return 形如 {@code machine.erhiotech.coke_oven} 的翻译键
	 */
	private static String setName(String name) {
		return "machine.%s.%s".formatted(ErhioTech.MODID, name);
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
}