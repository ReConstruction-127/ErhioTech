package cn.erhio.unlit_stellaris.common.item.tool.flint;

import cn.erhio.unlit_stellaris.common.recipe.processing.ProcessingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * 用于割草, 给原木去皮和切肉的燧石小刀
 */
public class FlintKnifeItem extends FlintAxeItem {
	/**
	 * 创建可割草, 剥皮和切肉的小刀
	 *
	 * @param tier       工具等级
	 * @param properties 物品属性
	 */
	public FlintKnifeItem(Tier tier, Properties properties) {
		super(tier, properties);
	}

	/**
	 * 小刀的工具动作只允许给原木去皮
	 *
	 * @param stack   小刀
	 * @param ability 工具动作
	 * @return 是否允许执行
	 */
	@Override
	public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
		return ability == ItemAbilities.AXE_STRIP;
	}

	/**
	 * 对带有原木标签的方块调用斧的去皮交互
	 *
	 * @param context 使用上下文
	 * @return 斧的交互结果, 目标不符合时交给后续交互处理
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState before = level.getBlockState(pos);
		if (!before.is(BlockTags.LOGS)) {
			return InteractionResult.PASS;
		}
		ProcessingRecipe recipe = ProcessingRecipe.find(level, "strip", new ItemStack(before.getBlock()));
		boolean collect = recipe != null && context.getItemInHand().is(recipe.getTool().getItem());
		InteractionResult result = super.useOn(context);
		if (collect && !level.isClientSide() && result.consumesAction() && !level.getBlockState(pos).is(before.getBlock())) {
			Block.popResource(level, pos, recipe.getResult().copy());
		}
		return result;
	}

	/**
	 * 破坏矮草或高草时在服务端扣除 1 点耐久
	 *
	 * @param stack  小刀
	 * @param level  世界
	 * @param state  方块状态
	 * @param pos    方块坐标
	 * @param entity 使用者
	 * @return 割草时返回 {@code true}, 其余情况沿用斧的结果
	 */
	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		if (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)) {
			if (!level.isClientSide()) {
				stack.hurtAndBreak(1, entity, EquipmentSlot.MAINHAND);
			}
			return true;
		}
		return super.mineBlock(stack, level, state, pos, entity);
	}
}