package cn.song.codenaming.shellparent;

import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 * 移动器具的**空壳** `@Embeddable`：零字段，字段全在 {@link AbstractWmsMoveTool} 父类上。
 *
 * <p>这就是 T-EmbeddedShellParentUnresolved 的报障原文形态——插件若解析不出父类，这一整组展开列
 * 会静默退化成一列同名占位 {@code move_tool}（SQL 拿去执行即「列不存在」）。
 *
 * <p>类名带 `Shell` 后缀是必须的：`FROM WmsInventory` 按**简单名**解析，同模块里再出现一个
 * {@code WmsInventory} 会让插件解析歧义。
 */
@Embeddable
public class WmsMoveToolShell extends AbstractWmsMoveTool implements Serializable {

    private static final long serialVersionUID = 1L;
}
