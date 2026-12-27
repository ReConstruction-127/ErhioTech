package cn.erhio.erhiotech.common.register.block;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.client.model.ItemModelGen;
import cn.erhio.erhiotech.common.block.drying_rack.DryingRackBlock;
import cn.erhio.erhiotech.common.register.EtCreativeTabs;
import cn.erhio.erhiotech.utils.block.MiningTypes;
import com.tterrag.registrate.util.entry.BlockEntry;

/**
 * 模组功能方块的注册入口
 */
public class FunctionalBlocks {
	/**
	 * 按层数设置模型和掉落物的晾晒架
	 */
	public static final BlockEntry<DryingRackBlock> DRYING_RACK;

	static {
		// 晾晒架
		DRYING_RACK = EtApis.REGISTRATE.block("drying_rack", DryingRackBlock::new)
				.blockstate(DryingRackBlock.genBlockState())
				.loot(DryingRackBlock.genLoot())
				.item()
				.tab(EtCreativeTabs.FUNCTIONAL.getKey())
				.model(ItemModelGen.withModel("block/drying_rack/simple"))
				.build()
				.tag(MiningTypes.AXE.tag())
				.lang("Drying Rack")
				.register();
	}

	/**
	 * 触发晾晒架方块和对应方块物品的注册
	 */
	public static void init() {
	}
}