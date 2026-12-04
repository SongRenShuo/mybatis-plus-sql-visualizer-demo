package cn.song.codenaming.shellparent;

import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 * 库存数量的**空壳** `@Embeddable`：零字段，字段全在 {@link AbstractWmsInventoryQty} 父类上。
 *
 * <p>与 {@link WmsMoveToolShell} 同形态，覆盖「类型解析得出、但自身展平出 0 列」这一档断点
 * （另一档是字段类型整个解析不出）。
 */
@Embeddable
public class WmsInventoryQtyShell extends AbstractWmsInventoryQty implements Serializable {

    private static final long serialVersionUID = 1L;
}
