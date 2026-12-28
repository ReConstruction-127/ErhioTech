package cn.erhio.unlit_stellaris.common.multiblock.port;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.register.builder.port.PortKind;
import cn.howxu.mmcr.internal.port.ItemBusSize;
import cn.howxu.mmcr.internal.port.PortFamilyDescriptor;
import cn.howxu.mmcr.util.IOType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 使用焦炉砖和总线贴图的焦炉端口类型
 */
public class CokeOvenKind extends PortKind {
	/**
	 * 创建焦炉端口类型
	 *
	 * @param id            端口 ID
	 * @param type          端口的输入或输出方向
	 * @param size          物品总线规格, 未指定时可为空
	 * @param families      端口所属的家族列表
	 * @param entityFactory 端口方块实体的实例工厂
	 */
	public CokeOvenKind(String id, IOType type, @Nullable ItemBusSize size, List<PortFamilyDescriptor> families, BlockEntityType.BlockEntitySupplier<? extends BlockEntity> entityFactory) {
		super(id, type, size, families, entityFactory);
	}

	/**
	 * 提供焦炉端口模型的贴图
	 *
	 * @return 按顺序返回焦炉砖贴图和总线贴图
	 */
	@Override
	public List<ResourceLocation> overlayTextures() {
		return List.of(
				StApis.loadMachine("coke_oven/bricks"),
				StApis.loadMachine("coke_oven/bus")
		);
	}
}