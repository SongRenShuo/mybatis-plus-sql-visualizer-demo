package cn.song.jpademo.service.impl;

import cn.song.jpademo.dao.CommonDao;
import cn.song.jpademo.entity.WmsDockBooking;

import java.util.List;

/**
 * 复现用例：HQL 在业务方法内多行拼接，经泛型 helper 透传给自定义 DAO —— 三处锚点全部零图标
 * （T-HqlParamPassthrough，2026-12-09 用户反馈的脱敏版）。
 *
 * <p>用户现场形态（字段/类名已脱敏替换，结构与调用链保持一一对应）：
 * <ol>
 *   <li>{@link #getBooking} 内用 {@code "..." + "..."} 链式拼接出一整条 HQL，存进局部变量 {@code hql}；</li>
 *   <li>不直接执行，而是交给泛型 helper {@link #oneOrThrow}（用户现场叫 getUniqueResult）；</li>
 *   <li>helper 内 {@code commonDao.findByQuery(hql, names, values)} 才是真正的 DAO 调用，
 *       此时首参是 <b>helper 的形参</b>，静态上不可求值。</li>
 * </ol>
 *
 * <p>现状读数（插件 v2026.12.10-beta.1）：三处都<b>没有</b> SQL 预览图标——
 * <ul>
 *   <li>{@code getBooking} 方法名行：无（StringSqlMethod 家族守卫让位给 CUSTOM_DAO，而本方法体内没有 DAO 调用）；</li>
 *   <li>{@code oneOrThrow(...)} 调用行：无（方法名不含 Query/Hql 关键字、qualifier 不是 DAO）；</li>
 *   <li>{@code commonDao.findByQuery(hql, ...)} 调用行：无（首参是形参引用，内容启发拿到的是变量名 "hql"）。</li>
 * </ul>
 * 期望（修复后）：至少 {@code getBooking} 方法名行与 {@code oneOrThrow(...)} 调用行各有一枚图标，
 * 点击预览同一条 HQL 转换出的 SQL。
 *
 * <p>命名刻意中性（{@code oneOrThrow} 不含 Query/Hql 关键字）——修复方案不得依赖 helper 的命名。
 *
 * @author SongRenShuo
 */
public class WmsBookingLookupSupport {

    /** 老式自定义 DAO（无 Spring Data 注解），实现见 CommonDaoHibernateImpl。 */
    private CommonDao commonDao;

    /**
     * 按状态 + 仓库查唯一预约单：HQL 在本方法内拼接，经泛型 helper 执行。
     *
     * <p>复现点①：方法名行应出预览图标（HQL 定义处）。
     *
     * @param status      预约单状态（HQL 命名参数 :status）
     * @param field       错误信息里的字段名（仅用于拼 label）
     * @param required    是否必填（仅做入参校验）
     * @param max         最大长度（仅做入参校验）
     * @param warehouseId 仓库 ID（可为 null，HQL 里做 null 短路）
     * @return 唯一预约单
     */
    public WmsDockBooking getBooking(String status, String field, boolean required, int max, Long warehouseId) {
        checkText(status, field, required, max);
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        String hql = "from WmsDockBooking booking where booking.updateInfo.createdTime is not null"
                + " and booking.status = :status"
                + " and (booking.warehouseId is null or booking.warehouseId = :warehouseId or booking.id in ("
                + " select loc.id from WmsLocation loc"
                + " where loc.zoneId = :zoneId"
                + " and loc.status = 'E'))"
                + " order by booking.id";
        return oneOrThrow(field + "[" + status + "]", hql,
                new String[]{"status", "warehouseId", "zoneId"},
                new Object[]{status.trim(), warehouseId, warehouseId});
    }

    /**
     * 正向对照（同一段 HQL，不经 helper，直接在本方法内调 DAO）——现状就<b>有</b>图标。
     *
     * <p>用来把「helper 边界」这一根因单独隔离出来：本方法与 {@link #getBooking} 的 HQL 文本、
     * 参数形态完全一致，唯一差别是 DAO 调用是否与 HQL 字面量同处一个方法体。真机验收时
     * 本方法名行/DAO 调用行各有图标，而 {@link #getBooking} 零图标，即复现成立。
     *
     * @param status      预约单状态
     * @param warehouseId 仓库 ID
     * @return 唯一预约单
     */
    public WmsDockBooking getBookingInline(String status, Long warehouseId) {
        String hql = "from WmsDockBooking booking where booking.updateInfo.createdTime is not null"
                + " and booking.status = :status"
                + " and (booking.warehouseId is null or booking.warehouseId = :warehouseId or booking.id in ("
                + " select loc.id from WmsLocation loc"
                + " where loc.zoneId = :zoneId"
                + " and loc.status = 'E'))"
                + " order by booking.id";
        List<WmsDockBooking> matches = commonDao.findByQuery(hql,
                new String[]{"status", "warehouseId", "zoneId"},
                new Object[]{status, warehouseId, warehouseId});
        return matches.isEmpty() ? null : matches.get(0);
    }

    /**
     * 泛型唯一结果 helper（用户现场形态：名字数组 + 值数组双数组传参）。
     *
     * <p>复现点②：本方法体内 {@code commonDao.findByQuery(hql, ...)} 的调用行零图标——首参是形参；
     * 同时本方法的调用行（{@link #getBooking} 内）也零图标——方法名不在查询关键字白名单里。
     *
     * @param label  错误信息前缀
     * @param hql    HQL 语句（由调用方拼好传入）
     * @param names  命名参数名数组
     * @param values 命名参数值数组（与 names 按索引对应）
     * @param <T>    行类型
     * @return 唯一结果
     */
    private <T> T oneOrThrow(String label, String hql, String[] names, Object[] values) {
        List<T> matches = commonDao.findByQuery(hql, names, values);
        if (matches.isEmpty()) {
            throw new IllegalStateException(label + "不存在或不符合查询条件");
        }
        if (matches.size() > 1) {
            throw new IllegalStateException(label + "匹配到多条记录");
        }
        return matches.get(0);
    }

    /**
     * 入参文本校验（脱敏保留形态：非空 + 长度上限）。
     */
    private void checkText(String value, String field, boolean required, int max) {
        if (required && (value == null || value.trim().isEmpty())) {
            throw new IllegalArgumentException(field + "不能为空");
        }
        if (value != null && max > 0 && value.length() > max) {
            throw new IllegalArgumentException(field + "长度超过" + max);
        }
    }
}
