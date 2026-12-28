package cn.erhio.unlit_stellaris.compat.guideme.image;

import guideme.compiler.IdUtils;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.FlowTagCompiler;
import guideme.compiler.tags.MdxAttrs;
import guideme.document.flow.LytFlowInlineBlock;
import guideme.document.flow.LytFlowParent;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/**
 * GuideME 的图片标签, 可以按比例缩放图片
 */
public class ImageTagCompiler extends FlowTagCompiler {
	public static final String TAG_NAME = "Image";

	/**
	 * 声明该编译器处理的标签名
	 *
	 * @return 标签名集合
	 */
	@Override
	public Set<String> getTagNames() {
		return Set.of(TAG_NAME);
	}

	/**
	 * 读取 src, title 和 scale 三个属性并生成图片
	 *
	 * @param compiler 页面编译器
	 * @param parent   当前流内容父节点
	 * @param el        标签本身
	 */
	@Override
	protected void compile(PageCompiler compiler, LytFlowParent parent, MdxJsxElementFields el) {
		String src = MdxAttrs.getString(compiler, parent, el, "src", null);
		if (src == null) {
			parent.append(compiler.createErrorFlowContent("Missing src attribute.", el));
			return;
		}

		float scale = MdxAttrs.getFloat(compiler, parent, el, "scale", 1.0F);
		if (scale <= 0) {
			parent.append(compiler.createErrorFlowContent("Malformed scale attribute: " + scale, el));
			return;
		}

		ResourceLocation imageId;
		try {
			imageId = IdUtils.resolveLink(src, compiler.getPageId());
		} catch (ResourceLocationException e) {
			parent.append(compiler.createErrorFlowContent("Invalid image URL: " + src, el));
			return;
		}

		byte[] imageContent = compiler.loadAsset(imageId);
		if (imageContent == null) {
			parent.append(compiler.createErrorFlowContent("Missing image: " + src, el));
			return;
		}

		ScaledImageBlock image = new ScaledImageBlock(scale);
		image.setImage(imageId, imageContent);

		String title = MdxAttrs.getString(compiler, parent, el, "title", null);
		if (title != null) {
			image.setTitle(title);
		}

		LytFlowInlineBlock inlineBlock = new LytFlowInlineBlock();
		inlineBlock.setBlock(image);
		parent.append(inlineBlock);
	}
}