package cn.erhio.unlit_stellaris.common.register.block;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.common.block.drying_rack.DryingRackBlock;
import cn.erhio.unlit_stellaris.common.block.pit_kiln.PitKilnBlock;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import cn.erhio.unlit_stellaris.utils.block.MiningTypes;
import com.tterrag.registrate.util.entry.BlockEntry;

/**
 * 模组功能方块的注册入口
 */
public class FunctionalBlocks {
	/**
	 * 按层数设置模型和掉落物的晾晒架
	 */
	public static final BlockEntry<DryingRackBlock> DRYING_RACK;

	/**
	 * 由第一件干坯在坑底创建, 不注册方块物品
	 */
	public static final BlockEntry<PitKilnBlock> PIT_KILN;

	static {
		// 坑窑
		PIT_KILN = StApis.REGISTRATE.block("pit_kiln", PitKilnBlock::new)
				.blockstate(PitKilnBlock.genBlockState())
				.loot((tables, block) -> {
					// 拆窑只返还库存物品
				})
				.lang("Pit Kiln")
				.register();

		// 晾晒架
		DRYING_RACK = StApis.REGISTRATE.block("drying_rack", DryingRackBlock::new)
				.blockstate(DryingRackBlock.genBlockState())
				.loot(DryingRackBlock.genLoot())
				.item()
				.tab(StCreativeTabs.FUNCTIONAL.getKey())
				.model(ItemModelGen.withModel("block/drying_rack/simple"))
				.build()
				.tag(MiningTypes.AXE.tag())
				.lang("Drying Rack")
				.register();
	}

	/**
	 * 触发功能方块注册
	 */
	public static void init() {
	}
}