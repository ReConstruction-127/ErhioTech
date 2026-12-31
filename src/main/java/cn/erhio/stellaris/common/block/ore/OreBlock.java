package cn.erhio.stellaris.common.block.ore;

import cn.erhio.stellaris.api.block.BasicBlock;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 按矿石基底设置硬度和音效的方块
 */
public class OreBlock extends BasicBlock {
	/**
	 * 矿石基底类型
	 */
	@Getter
	public final OreType type;

	/**
	 * 创建指定基底的矿石方块
	 *
	 * @param properties 方块属性
	 * @param type       矿石基底类型
	 */
	public OreBlock(Properties properties, OreType type) {
		super(properties);
		this.type = type;
	}

	/**
	 * 根据矿石基底选择方块音效
	 *
	 * @param state  方块状态
	 * @param level  世界访问器
	 * @param pos    方块坐标
	 * @param entity 触发音效的实体, 可为空
	 * @return 该基底对应的方块音效
	 */
	@Override
	public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
		return getSound(type);
	}

	/**
	 * 获取矿石方块的默认硬度
	 *
	 * @return 该矿石基底的硬度
	 */
	@Override
	public float defaultDestroyTime() {
		return getDestroyTime(type);
	}

	@Override
	public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
		return 3.0F;
	}

	/**
	 * 获取深板岩, 下界矿石或石头的音效
	 *
	 * @param type 矿石基底类型
	 * @return 该矿石基底的方块音效
	 */
	public static SoundType getSound(OreType type) {
		if (type.is(OreType.DEEPSLATE)) {
			return SoundType.DEEPSLATE;
		}

		if (type.is(OreType.NETHER)) {
			return SoundType.NETHER_ORE;
		}

		return SoundType.STONE;
	}

	/**
	 * 获取指定矿石基底的硬度
	 *
	 * @param type 矿石基底类型
	 * @return 深板岩矿石为 6.5, 其他类型为 5.0
	 */
	public static float getDestroyTime(OreType type) {
		if (type.is(OreType.DEEPSLATE)) {
			return 4.5F;
		}

		return 3.0F;
	}
}