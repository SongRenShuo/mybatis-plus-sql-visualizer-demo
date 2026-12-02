package cn.song.jarmodeldemo.service;

import cn.song.jarmodeldemo.dao.WmsJarCommonDao;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 继承形态语料——**实体是空壳子类，注解与字段全在 jar 里的父类**。
 *
 * <p>客户原文形态（2026-12-02）：
 * <pre>
 * public class WmsInventory extends AbstractWmsInventory {}   // 子类一行注解都没有
 * </pre>
 * `@Entity` / `@Table(name="WMS_INVENTORY")` / `@Id` / 字段全部声明在父类
 * `WmsInventoryBaseEntity`，两个类同在一个依赖 jar 里。
 *
 * <p>插件预览期望：表名取父类 `@Table` 的 **WMS_INVENTORY**（不是按子类名推断的
 * `wms_inventory`），列含父类的 `id`（主键）、`box_no`，以及父类 `@Embedded qty`
 * 展平出的 `base_qty`。修复前表名会退化成 `wms_inventory`，观感就是「extends 没识别」。
 *
 * @author SongRenShuo
 */
@Service
public class WmsInventoryInheritedQueryService {

    private final WmsJarCommonDao wmsJarCommonDao;

    public WmsInventoryInheritedQueryService(WmsJarCommonDao wmsJarCommonDao) {
        this.wmsJarCommonDao = wmsJarCommonDao;
    }

    /**
     * 按箱号查有数量的库存——HQL 里 `boxNo` 与 `qty.baseQty` 都是**父类**上的字段。
     */
    public List<?> findByBoxNo(String boxNo) {
        String hql = "from WmsInventory inv "
                + "where inv.boxNo = :boxNo "
                + "and inv.qty.baseQty > 0 "
                + "order by inv.id";
        return wmsJarCommonDao.findByQueryMaxNum(
                hql,
                new String[]{"boxNo"},
                new Object[]{boxNo},
                0,
                10);
    }
}
