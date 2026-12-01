package com.demo.mpb.common.constant;

/**
 * 跨模块共享常量。
 *
 * <p>逻辑删除、租户字段、审计字段这几个常量名在真实企业项目里几乎一定存在，
 * 语料统一引用它们而不是各自硬编码字符串。</p>
 */
public final class CommonConstants {

    /** 逻辑删除字段名（物理列）。 */
    public static final String COL_DEL_FLAG = "del_flag";

    /** 租户字段名（物理列）。 */
    public static final String COL_TENANT_ID = "tenant_id";

    /** 业务编号字段名（物理列）。 */
    public static final String COL_BIZ_CODE = "biz_code";

    /** 业务名称字段名（物理列）。 */
    public static final String COL_BIZ_NAME = "biz_name";

    /** 状态字段名（物理列）。 */
    public static final String COL_STATUS = "status";

    /** 未删除标记。 */
    public static final String NOT_DELETED = "0";

    /** 已删除标记。 */
    public static final String DELETED = "1";

    /** 启用状态。 */
    public static final String STATUS_ENABLED = "1";

    /** 停用状态。 */
    public static final String STATUS_DISABLED = "0";

    /** 默认页码。 */
    public static final long DEFAULT_PAGE_NO = 1L;

    /** 默认每页条数。 */
    public static final long DEFAULT_PAGE_SIZE = 20L;

    private CommonConstants() {
    }
}
