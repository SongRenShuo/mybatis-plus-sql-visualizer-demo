package cn.song.jpademo.service;

import cn.song.jpademo.entity.WmsDockBooking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * HibernateTemplate 老式 DAO 调用形态演示 Service。
 *
 * 每个方法对应一种「自定义 DAO HQL 调用」形态，供插件 SQL Visualizer 验证：
 * 字面量直传 / 变量直字面量 / 拼接初始化式 / 链式 `+` / name-value 交替 /
 * 名字数组+值数组 / Map / UPDATE / DELETE / IN 集合 / 位置参数 / 纯 FROM / 原生 SQL。
 *
 * @author SongRenShuo
 */
public interface HibernateTemplateDemoService {

    /**
     * 形态 1（用户反馈同款）：拼接初始化式 + 名字数组+值数组 双数组传参。
     * 统计各状态预约数（LEFT JOIN WmsAsn），插件应显示 gutter 图标且预览展开完整 HQL。
     */
    Object[] getHeadData(String warehouseId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 形态 2：字面量直传 + name-value 交替（HQL 单行）。
     */
    List<WmsDockBooking> listByStatus(String status);

    /**
     * 形态 3：变量直字面量（String hql = "..."; 非拼接）。
     */
    List<WmsDockBooking> listByWarehouse(String warehouseId);

    /**
     * 形态 4：链式 `+` 单表达式（PsiPolyadicExpression 多操作数）。
     */
    List<WmsDockBooking> listByStatusAndType(String status, String type);

    /**
     * 形态 5：Map 单参数传参（hql + Map）。
     */
    List<WmsDockBooking> listActiveByWarehouse(String warehouseId, Integer status);

    /**
     * 形态 6：UPDATE HQL（execute 方法，name-value 交替）。
     */
    int updateStatusById(Long id, String newStatus);

    /**
     * 形态 7：DELETE HQL（execute 方法，name-value 交替）。
     */
    int deleteAsnById(Long id);

    /**
     * 形态 8：IN 集合（:idList + name-value 传 List）。
     */
    List<WmsDockBooking> findByIdList(List<Long> idList);

    /**
     * 形态 9：位置参数（?1 形态，直接传值）。
     */
    List<WmsDockBooking> findByStatusPositional(String status);

    /**
     * 形态 10：纯 FROM 无 SELECT（from Entity where ...）。
     */
    List<WmsDockBooking> findByWarehouseFromOnly(String warehouseId);

    /**
     * 形态 11：原生 SQL（createSQLQuery 形态，DAO 实现内）。
     */
    List<?> nativeDockCount(String warehouseId);

    /**
     * 形态 12：findByValueBean（实体属性作为参数条件）。
     */
    List<?> findByValueBeanDemo(WmsDockBooking sample);

    /**
     * 形态 13：HibernateTemplate 直接 API 基础 CRUD（save/load/update/delete/merge）。
     */
    WmsDockBooking crudDemo(Long id, WmsDockBooking booking);

    /**
     * 形态 14：bulkUpdate（HQL 批量 UPDATE，位置参数）。
     */
    int bulkUpdateStatus(String oldStatus, String newStatus);

    /**
     * 形态 15：findByNamedQuery（hbm &lt;query&gt; 命名查询，位置参数）。
     */
    List<?> findByNamedQueryLegacy();

    /**
     * 形态 16：无别名 HQL + 嵌入段限定符位（O-71 用户报障同形）。
     *
     * `from WmsDockBooking where warehouseId = ... and updateInfo.createdTime >= ...`
     * 无别名写法：裸属性 warehouseId 与嵌入段开头的 updateInfo.createdTime
     * 两条路径——插件 O-71 修复（T-01 裸属性映射 / T-02 嵌入段剥离）前的预览产物
     * 分别残留属性名与 updateInfo. 前缀，可作回归复现场景。
     */
    List<WmsDockBooking> findByNoAliasEmbedded(String warehouseId, LocalDateTime minTime);

    /**
     * 形态 17：HQL UPDATE SET 子句嵌入段限定符位。
     *
     * `update WmsDockBooking booking set booking.updateInfo.createdTime = ?2 where booking.id = ?1`
     * SET 位与 WHERE 位的嵌入段路径此前均无用例（形态 6 的 SET 只落普通属性）。
     */
    int updateEmbeddedCreatedTime(Long id, LocalDateTime createdTime);

    /**
     * 形态 18：带 FROM 的 HQL DELETE + 嵌入段路径。
     *
     * `delete from WmsDockBooking booking where booking.updateInfo.createdTime &lt; ?1`
     * JPQL 标准 DELETE 形态（带 FROM）：WHERE 位为嵌入段路径
     * booking.updateInfo.createdTime，DELETE 位嵌入段列名映射的重点语料
     * （与形态 7 的普通属性 DELETE 对照）。
     */
    int deleteByEmbeddedCreatedTimeBefore(LocalDateTime maxTime);

    /**
     * 形态 19：带 FROM 的 SELECT + 嵌入段路径与普通属性混合（回归保护语料）。
     *
     * `select booking from WmsDockBooking booking where booking.updateInfo.createdTime &gt;= ?1 and booking.warehouseId = ?2`
     * 带完整 FROM 的常规形态：WHERE 位嵌入段（updateInfo.createdTime）与
     * 普通属性（warehouseId）混合，验证嵌入段映射修复不影响既有普通属性映射。
     */
    List<WmsDockBooking> findByEmbeddedCreatedTimeAndWarehouse(String warehouseId, LocalDateTime minTime);

    /**
     * 形态 20（T-JpaCommaFromJoin 复现）：逗号式内连接（隐式 JOIN）——两个实体都写在 FROM 列表里。
     *
     * `from WmsDockBooking booking, WmsAsn asn where booking.warehouseId = ...
     * and asn.warehouseId = ... and asn.asnCode = ...`
     *
     * 复现用户报障：FROM 逗号列表里的**第二个实体/别名**（`WmsAsn asn`）在预览转换中被漏掉——
     * 别名 `asn` 未并入别名作用域 → 表名 `WmsAsn` 未替换为 `wms_asn`，`asn.*` 属性
     * （warehouseId / asnCode）也未映射为列名（warehouse_id / asn_code），与首表 `booking.*`
     * 映射正确形成鲜明对照。修复后本用例应产出两张表名与全部列名均正确的 SQL。
     */
    List<WmsDockBooking> findByCommaInnerJoin(String warehouseId, String asnCode);
}