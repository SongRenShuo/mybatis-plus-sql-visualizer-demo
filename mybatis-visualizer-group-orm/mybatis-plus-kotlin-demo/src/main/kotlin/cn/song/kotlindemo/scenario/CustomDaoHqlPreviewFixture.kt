package cn.song.kotlindemo.scenario

/**
 * 仅供真机验收使用的 Kotlin 自定义 DAO HQL 语料（不参与运行时业务，无需注册为 Spring Bean）。
 *
 * 对应插件版本：IntelliJ 插件 v2026.12.5-beta.1 新能力
 * 「Kotlin 工程里自定义 DAO 的 HQL 调用行也能直接预览」；
 * 对应插件测试夹具：CustomDaoHqlKotlinGutterLineMarkerProviderTest.kt。
 *
 * 识别形态：qualifier 变量名以 Dao 结尾 + 方法名含 Query + 首参是 HQL 字面量或局部变量承载的字符串，
 * 图标锚在方法名 findByQuery 的调用行。
 *
 * 语料形态逐字复刻测试夹具正例：CommonDao 为同文件顶层 interface，仅有一个
 * fun findByQuery(hql: String): List<Any>；两处调用只传 hql 一个实参，无 vararg、无重载。
 *
 * 正例 1（内联字面量）：CustomDaoHqlPreviewFixture.loadByInlineHql，第 29 行；
 * 正例 2（局部变量承载）：CustomDaoHqlPreviewFixture.loadByLocalHql，第 35 行。
 *
 * 两个正例的 HQL 均基于本模块已有的 KOrder 实体（status 字段确实存在）。
 */
interface CommonDao {
    fun findByQuery(hql: String): List<Any>
}

class CustomDaoHqlPreviewFixture {

    /** 正例 1：首参为内联 HQL 字面量，锚点应落在下面 findByQuery 调用行。 */
    fun loadByInlineHql(commonDao: CommonDao): List<Any> {
        return commonDao.findByQuery("FROM KOrder o WHERE o.status = :status")
    }

    /** 正例 2：首参为局部变量承载的 HQL 字面量，锚点应落在下面 findByQuery 调用行。 */
    fun loadByLocalHql(commonDao: CommonDao): List<Any> {
        val hql = "FROM KOrder o WHERE o.status = :status"
        return commonDao.findByQuery(hql)
    }
}
