package cn.erhio.stellaris.common.register.block;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.block.BasicBlock;
import cn.erhio.stellaris.api.client.model.ItemModelGen;
import cn.erhio.stellaris.common.block.crucible.CeramicCrucibleBlock;
import cn.erhio.stellaris.common.block.drying_rack.DryingRackBlock;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlock;
import cn.erhio.stellaris.common.block.pit_kiln.PitKilnBlock;
import cn.erhio.stellaris.common.block.stone_mill.StoneMillBlock;
import cn.erhio.stellaris.common.block.wooden_trough.SoakPitBlock;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlock;
import cn.erhio.stellaris.common.register.StCreativeTabs;
import cn.erhio.stellaris.api.material.MiningTypes;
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

	/**
	 * 手推石磨
	 */
	public static final BlockEntry<StoneMillBlock> STONE_MILL;

	/**
     * 浸取和制革用木槽
     */
	public static final BlockEntry<WoodenTroughBlock> WOODEN_TROUGH;

	/**
     * 已接收废液的砂砾
     */
	public static final BlockEntry<SoakPitBlock> SOAK_PIT;

	/**
	 * 木桶
     */
	public static final BlockEntry<FermentationBarrelBlock> FERMENTATION_BARREL;

	/**
	 * 独立放置的陶坩埚, 物品由陶器注册入口提供
	 */
	public static final BlockEntry<CeramicCrucibleBlock> CERAMIC_CRUCIBLE;

	static {
		CERAMIC_CRUCIBLE = StApis.REGISTRATE.block("ceramic_crucible", CeramicCrucibleBlock::new)
				.blockstate(CeramicCrucibleBlock.genBlockState())
				.loot(BasicBlock.genSelfLoot())
				.tag(MiningTypes.PICKAXE.tag())
				.lang("Ceramic Crucible")
				.register();

		FERMENTATION_BARREL = StApis.REGISTRATE.block("fermentation_barrel", FermentationBarrelBlock::new)
				.blockstate(FermentationBarrelBlock.genBlockState())
				.loot(BasicBlock.genSelfLoot())
				.item()
				.tab(StCreativeTabs.FUNCTIONAL.getKey())
				.model(ItemModelGen.withModel("block/fermentation_barrel/closed"))
				.build()
				.tag(MiningTypes.AXE.tag())
				.lang("Wooden Barrel")
				.register();

		WOODEN_TROUGH = StApis.REGISTRATE.block("wooden_trough", WoodenTroughBlock::new)
				.blockstate(WoodenTroughBlock.genBlockState())
				.loot(BasicBlock.genSelfLoot())
				.item()
				.tab(StCreativeTabs.FUNCTIONAL.getKey())
				.model(ItemModelGen.withModel("block/wooden_trough/empty"))
				.build()
				.tag(MiningTypes.AXE.tag())
				.lang("Wooden Trough")
				.register();

		SOAK_PIT = StApis.REGISTRATE.block("soak_pit", SoakPitBlock::new)
				.blockstate(SoakPitBlock.genBlockState())
				.loot(BasicBlock.genEmptyLoot())
				.tag(MiningTypes.SHOVEL.tag())
				.lang("Gravel Soak Pit")
				.register();

		// 坑窑
		PIT_KILN = StApis.REGISTRATE.block("pit_kiln", PitKilnBlock::new)
				.blockstate(PitKilnBlock.genBlockState())
				.loot(BasicBlock.genEmptyLoot())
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

		// 手推石磨
		STONE_MILL = StApis.REGISTRATE.block("stone_mill", StoneMillBlock::new)
				.blockstate(StoneMillBlock.genBlockState())
				.item()
				.tab(StCreativeTabs.FUNCTIONAL.getKey())
				.model(StoneMillBlock.genModel())
				.build()
				.tag(MiningTypes.PICKAXE.tag())
				.lang("Stone Mill")
				.register();
	}

	/**
	 * 触发功能方块注册
	 */
	public static void init() {
	}
}