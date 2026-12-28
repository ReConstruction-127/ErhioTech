package cn.erhio.unlit_stellaris.event;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.common.register.item.StPieceItems;
import cn.erhio.unlit_stellaris.common.register.item.StTools;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import java.util.List;
import java.util.Map;

/**
 * 石器时代掉落事件
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class StoneDropsEvent {
	/**
	 * 每个整块对应的碎块数量
	 */
	private static final int PIECES_PER_BLOCK = 2;

	/**
	 * 使用石锤或石制工具时的碎块数量
	 */
	private static final int TOOL_PIECES_PER_BLOCK = 4;

	/**
	 * 可拆分的普通掉落物及其对应碎块
	 */
	private static final Map<Block, ItemEntry<BasicItem>> PIECES = Map.of(
			Blocks.COBBLESTONE, StPieceItems.COBBLESTONE_PIECE,
			Blocks.ANDESITE, StPieceItems.ANDESITE_PIECE,
			Blocks.BASALT, StPieceItems.BASALT_PIECE,
			Blocks.DIORITE, StPieceItems.DIORITE_PIECE,
			Blocks.GRANITE, StPieceItems.GRANITE_PIECE,
			Blocks.COBBLED_DEEPSLATE, StPieceItems.DEEPSLATE_PIECE
	);

	/**
	 * 将石器采集的普通岩石掉落替换为同种碎块
	 *
	 * @param event 方块掉落事件
	 */
	@SubscribeEvent
	public static void onBlockDrops(BlockDropsEvent event) {
		if (!(event.getBreaker() instanceof Player player)
				|| player.isCreative() || player.isSpectator()) {
			return;
		}
		ItemStack tool = event.getTool();
		if (!StTools.FLINT_PICKAXE.isIn(tool) && !isStoneTool(tool)) {
			return;
		}

		ServerLevel level = event.getLevel();
		if (!level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS) || level.restoringBlockSnapshots) {
			return;
		}

		// 只替换普通掉落, 保留精准采集得到的石头和深板岩
		Block material = event.getState().getBlock();
		if (material == Blocks.STONE) {
			material = Blocks.COBBLESTONE;
		} else if (material == Blocks.DEEPSLATE) {
			material = Blocks.COBBLED_DEEPSLATE;
		}

		ItemEntry<BasicItem> piece = PIECES.get(material);
		if (piece == null) {
			return;
		}

		List<ItemEntity> drops = event.getDrops();
		for (ItemEntity drop : drops) {
			ItemStack stack = drop.getItem();
			if (stack.is(material.asItem())) {
				int pieces = isStoneTool(tool) ? TOOL_PIECES_PER_BLOCK : PIECES_PER_BLOCK;
				drop.setItem(piece.asStack(stack.getCount() * pieces));
			}
		}
	}

	/**
	 * 判断是否为需要增加碎块掉落的石制工具
	 *
	 * @param stack 手持工具
	 * @return 石锤或石制工具返回 {@code true}
	 */
	private static boolean isStoneTool(ItemStack stack) {
		return StTools.STONE_HAMMER.isIn(stack)
				|| StTools.STONE_AXE.isIn(stack)
				|| StTools.STONE_PICKAXE.isIn(stack)
				|| StTools.STONE_SHOVEL.isIn(stack)
				|| StTools.STONE_HOE.isIn(stack)
				|| StTools.STONE_SWORD.isIn(stack);
	}
}
