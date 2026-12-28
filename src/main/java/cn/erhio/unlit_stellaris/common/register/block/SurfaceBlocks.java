package cn.erhio.unlit_stellaris.common.register.block;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.block.SurfaceBlock;
import cn.erhio.unlit_stellaris.common.register.item.StPieceItems;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.SoundType;

/**
 * 可直接拾取的地表资源方块注册入口
 */
public class SurfaceBlocks {
	/**
	 * 地表枯枝
	 */
	public static final BlockEntry<SurfaceBlock> TWIG;

	/**
	 * 地表燧石
	 */
	public static final BlockEntry<SurfaceBlock> ROCK_FLINT;

	/**
	 * 地表石块
	 */
	public static final BlockEntry<SurfaceBlock> LOOSE_STONE;

	static {
		// 地表枯枝
		TWIG = surfaceResource("twig", Items.STICK, SoundType.WOOD)
				.blockstate(SurfaceBlock.genBlockState("twig"))
				.loot(SurfaceBlock.genLoot())
				.lang("Dry Twig")
				.register();

		// 地表燧石
		ROCK_FLINT = surfaceResource("rock_flint", Items.FLINT, SoundType.STONE)
				.blockstate(SurfaceBlock.genBlockState("rock_flint"))
				.loot(SurfaceBlock.genLoot())
				.lang("Loose Flint")
				.register();

		// 地表石块
		LOOSE_STONE = surfaceResource("loose_stone", StPieceItems.COBBLESTONE_PIECE, SoundType.STONE)
				.blockstate(SurfaceBlock.genBlockState("loose_stone"))
				.loot(SurfaceBlock.genLoot())
				.lang("Loose Stone")
				.register();
	}

	/**
	 * 配置无碰撞且可瞬间破坏的地表资源方块
	 *
	 * @param path     方块注册路径
	 * @param resource 拾取或破坏时获得的物品
	 * @param sound    方块音效
	 * @return 供调用方指定模型和战利品表的方块构建器
	 */
	private static BlockBuilder<SurfaceBlock, ?> surfaceResource(String path, ItemLike resource, SoundType sound) {
		return StApis.REGISTRATE.block(path, (properties) -> {
					return new SurfaceBlock(properties, resource);
				})
				.properties((properties) -> {
					return properties.noCollission()
							.instabreak()
							.sound(sound);
				});
	}

	/**
	 * 触发枯枝, 地表燧石和地表石块的注册
	 */
	public static void init() {
	}
}