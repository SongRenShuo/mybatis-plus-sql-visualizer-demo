package com.demo.callsite;

import java.util.Map;

/**
 * 模型查询实体（`R2954` 是现场单据编号，类名照现场保留，**不做命名推断**）。
 *
 * 本类是「定义处」：`qryOpGuideModelByName` 方法体里那一行
 * `baseDao.queryForObject("...", in)` 就是语句 id 的出处，插件的「定义处」预览图标落在这行左侧。
 *
 * 方法体内的语句 id 与 `src/main/resources/sqlmap/OpGuideModel.xml` 的
 * `<sqlMap namespace="...">` + `<select id="qOpGuideModelByName">` 逐字符一致（含命名空间里带 @ 的那一段）。
 *
 * 这是测试输入，不是推荐写法：类上无注解、`baseDao` 静态类型是 `Object`、方法名与语句 id 之间
 * **没有任何词面关系**（`qryOpGuideModelByName` vs `qOpGuideModelByName`，中间还隔着命名空间），
 * 所以任何「按名字猜语句」的实现都会在这里失效——这正是本语料的判别力所在。
 */
public class R2954Entity extends LocalEntity {

    /**
     * 按模型名查操作指引模型。
     *
     * 现场写法：基类只声明 `Object baseDao`，子类里就地转型到 DAO 形状后调用。
     * 下面这行局部变量与基类字段同名是**故意的**——它让紧随其后的调用行与现场一字不差：
     * `baseDao.queryForObject("cQOpGuideModelByName@basemng.qOpGuideModelByName", in)`。
     *
     * @param in 入参 Map（`MODEL_NAME` 键）
     * @return 结果 Map（`MODEL_NAME` / `MODEL_DESC` / `MODEL_CODE`）
     */
    public Map<String, Object> qryOpGuideModelByName(Map<String, Object> in) {
        LocalDao baseDao = (LocalDao) this.baseDao;
        return baseDao.queryForObject("cQOpGuideModelByName@basemng.qOpGuideModelByName", in);
    }

    /**
     * 多候选验收语料（FR-0061 / T3）：一个方法体内两条**不同 id** 的 iBatis 语句调用，
     * 让插件「调用处预览」在 scanStatements 收到 2 条 → 点击 gutter 弹 SqlSelectionDialog
     * （而非单候选直预览）。调用方入口见 {@code R2954AoImp#sOpGuideQryMulti(Map)}。
     *
     * 两条语句 id 与 OpGuideModel.xml 里 qOpGuideModelByName / qOpGuideModelByStatus 逐字符对应。
     */
    public Map<String, Object> qryOpGuideModels(Map<String, Object> in) {
        LocalDao baseDao = (LocalDao) this.baseDao;
        Map<String, Object> byName = baseDao.queryForObject("cQOpGuideModelByName@basemng.qOpGuideModelByName", in);
        Map<String, Object> byStatus = baseDao.queryForObject("cQOpGuideModelByName@basemng.qOpGuideModelByStatus", in);
        byName.putAll(byStatus);
        return byName;
    }
}
