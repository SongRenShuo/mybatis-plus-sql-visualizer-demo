package cn.song.codenaming.dao;

import cn.song.codenaming.entity.WmsInventory;

import java.util.List;

/**
 * 预览入口（验收语料）：与用户报障的调用形态一致——{@code commonDao.findByQuery(hql, names, values)}。
 *
 * <p>期望预览产物：{@code move_tool_pallet_no} / {@code qty_base_qty}（component-path），
 * 而不是 {@code pallet_no} / {@code base_qty}。
 */
public class WmsQueryService {

    private CommonDao commonDao;

    @SuppressWarnings("unchecked")
    public List<WmsInventory> findAvailableInventory(String palletNo, String warehouseId, String locationId) {
        return (List<WmsInventory>) commonDao.findByQuery(
                "FROM WmsInventory inv WHERE inv.moveTool.palletNo = :palletNo " +
                        "AND inv.qty.baseQty > 0 AND inv.warehouseId = :warehouseId " +
                        "and inv.locationId != :locationId",
                new String[]{"palletNo", "warehouseId", "locationId"},
                new Object[]{palletNo, warehouseId, locationId});
    }
}
