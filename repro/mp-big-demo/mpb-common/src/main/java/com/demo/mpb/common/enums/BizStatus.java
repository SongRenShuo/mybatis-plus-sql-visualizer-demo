package com.demo.mpb.common.enums;

/**
 * 业务状态枚举。
 *
 * <p>真实项目里状态几乎都以枚举承载，然后 {@code .name()} 或 {@code .getCode()}
 * 被塞进 Wrapper。语料保留这个形态，因为「枚举 → 列值」的推断是插件要处理的常见分支。</p>
 */
public enum BizStatus {

    /** 草稿。 */
    DRAFT("0", "草稿"),

    /** 已提交。 */
    SUBMITTED("1", "已提交"),

    /** 已审核。 */
    APPROVED("2", "已审核"),

    /** 已驳回。 */
    REJECTED("3", "已驳回"),

    /** 已关闭。 */
    CLOSED("4", "已关闭");

    private final String code;
    private final String label;

    BizStatus(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 按 code 反查枚举，找不到返回 {@code null}。
     *
     * @param code 状态码
     * @return 对应枚举或 null
     */
    public static BizStatus of(String code) {
        if (code == null) {
            return null;
        }
        for (BizStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
