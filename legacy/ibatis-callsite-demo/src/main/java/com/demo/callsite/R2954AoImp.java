package com.demo.callsite;

import java.util.HashMap;
import java.util.Map;

/**
 * 调用方（现场的事务处理类，类名照抄现场的随机编号 `R2954AoImp`）。
 *
 * **验收锚点**是 {@link #sOpGuideQry(Map)} 里的这一行：
 *
 * <pre>
 * Map&lt;String, Object&gt; uOutQModel = r2954Entity.qryOpGuideModelByName(uInQModel);
 * </pre>
 *
 * 为什么它是锚点：这一行自己**不含任何语句 id**，方法名与语句 id 也没有词面关系，
 * 唯一能得出「它会执行 `cQOpGuideModelByName@basemng.qOpGuideModelByName`」的途径，
 * 是解析被调方法 `R2954Entity#qryOpGuideModelByName` 的方法体、看里面那个首参字面量——
 * 也就是插件「调用处（上一层）预览」要做的反查。
 *
 * 这是测试输入，不是推荐写法。别删这个方法体、别把字段改成 `final` / 加构造注入——
 * 语料要的就是现场那种「new 出来就用」的样子。
 */
public class R2954AoImp {

    /** 模型查询实体（现场按需 new，不走容器）。 */
    private R2954Entity r2954Entity = new R2954Entity();

    /**
     * 操作指引查询入口。
     *
     * @param uInQModel 入参 Map（`MODEL_NAME` 键）
     * @return 输出 Map（`MODEL_NAME` / `MODEL_DESC` / `MODEL_CODE`）
     */
    public Map<String, Object> sOpGuideQry(Map<String, Object> uInQModel) {
        Map<String, Object> uOutQModel = new HashMap<String, Object>();
        uOutQModel = r2954Entity.qryOpGuideModelByName(uInQModel);
        return uOutQModel;
    }

    /**
     * 多候选验收锚点（FR-0061 / T3）：这一行调用 {@code qryOpGuideModels}，其方法体内有两条
     * 不同 id 的 iBatis 语句 → 本行左侧 gutter 图标点击后应弹「选择要预览的 SQL」对话框，
     * 列出 qOpGuideModelByName / qOpGuideModelByStatus 两条，选中任一预览逐字正确。
     * 与上面的单候选锚点 {@link #sOpGuideQry(Map)} 并列，互不干扰。
     */
    public Map<String, Object> sOpGuideQryMulti(Map<String, Object> uInQModel) {
        Map<String, Object> uOutQModel = new HashMap<String, Object>();
        uOutQModel = r2954Entity.qryOpGuideModels(uInQModel);
        return uOutQModel;
    }
}
