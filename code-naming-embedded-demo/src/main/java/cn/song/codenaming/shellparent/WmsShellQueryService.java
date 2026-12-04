package cn.song.codenaming.shellparent;

import cn.song.codenaming.dao.CommonDao;

import java.util.List;

/**
 * 空壳父链夹具的预览入口：与 {@link cn.song.codenaming.dao.WmsQueryService} 同形态
 * （{@code commonDao.findByQuery(hql, names, values)}）。
 *
 * <p>期望产物（父类在场）：6 列 {@code id, warehouse_id, move_tool_box_no, move_tool_pallet_no,
 * qty_base_qty, qty_pack_qty}，无横幅；把两个 {@code Abstract*} 父类改名成 {@code .bak} 后：
 * 4 列 {@code id, warehouse_id, move_tool, qty} + ⚠ 横幅点名两个父类。
 */
public class WmsShellQueryService {

    private CommonDao commonDao;

    @SuppressWarnings("unchecked")
    public List<WmsInventoryShell> findInvByBoxNo(String boxNo, Long warehouseId) {
        return (List<WmsInventoryShell>) commonDao.findByQuery(
                "FROM WmsInventoryShell inv WHERE inv.moveTool.boxNo = :boxNo " +
                        "AND inv.qty.baseQty > 0 AND inv.warehouseId = :warehouseId",
                new String[]{"boxNo", "warehouseId"},
                new Object[]{boxNo, warehouseId});
    }
}
