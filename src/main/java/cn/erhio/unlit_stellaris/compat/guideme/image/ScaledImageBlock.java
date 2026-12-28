package cn.erhio.unlit_stellaris.compat.guideme.image;

import guideme.document.LytRect;
import guideme.document.block.LytImage;
import guideme.layout.LayoutContext;
import lombok.AllArgsConstructor;

/**
 * 可按比例缩放的指南图片
 */
@AllArgsConstructor
public class ScaledImageBlock extends LytImage {
	private final float scale;

	/**
	 * 在指南默认显示尺寸的基础上按比例缩放, 超出可用宽度时再等比缩小
	 *
	 * @param context        指南布局上下文
	 * @param x              可用区域左边位置
	 * @param y              可用区域顶部位置
	 * @param availableWidth 可用宽度
	 * @return 图片的布局区域
	 */
	@Override
	protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
		LytRect normal = super.computeLayout(context, x, y, availableWidth);
		int width = Math.round(normal.width() * scale);
		int height = Math.round(normal.height() * scale);

		if (width > availableWidth) {
			float factor = (float) availableWidth / width;
			width = Math.round(width * factor);
			height = Math.round(height * factor);
		}

		return new LytRect(x, y, width, height);
	}
}