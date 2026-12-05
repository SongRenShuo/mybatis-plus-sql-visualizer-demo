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
 * 正例 1（内联字面量）：CustomDaoHqlPreviewFixture.loadByInlineHql，第 30 行；
 * 正例 2（局部变量承载）：CustomDaoHqlPreviewFixture.loadByLocalHql，第 36 行；
 * 反例（非字符串实参，应 0 图标）：CustomDaoHqlPreviewFixture.runWithCallback，第 42 行。
 *
 * 两个正例的 HQL 均基于本模块已有的 KOrder 实体（status 字段确实存在）。
 */
@Suppress("UNUSED")
class CustomDaoHqlPreviewFixture {

    /** 最小自定义 DAO 接口：String 重载供两个正例，Any 重载供非字符串实参反例编译通过。 */
    interface CommonDao {
        fun findByQuery(hql: String, vararg params: Any): List<Any>
        fun findByQuery(hql: Any, vararg params: Any): List<Any>
    }

    /** 正例 1：首参为内联 HQL 字面量，锚点应落在下面 findByQuery 调用行。 */
    fun loadByInlineHql(commonDao: CommonDao): List<Any> {
        return commonDao.findByQuery("FROM KOrder o WHERE o.status = :status", "status", 1)
    }

    /** 正例 2：首参为局部变量承载的 HQL 字面量，锚点应落在下面 findByQuery 调用行。 */
    fun loadByLocalHql(commonDao: CommonDao): List<Any> {
        val hql = "FROM KOrder o WHERE o.status = :status"
        return commonDao.findByQuery(hql, "status", 1)
    }

    /** 反例：首参是 lambda 回调而非字符串，插件应零图标。 */
    fun runWithCallback(commonDao: CommonDao) {
        val callback: () -> Unit = { }
        commonDao.findByQuery(callback)
    }
}
