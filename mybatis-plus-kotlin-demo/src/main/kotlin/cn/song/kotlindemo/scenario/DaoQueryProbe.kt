package cn.song.kotlindemo.scenario

class DaoQueryUse {
    fun load(commonDao: ProbeDao): List<Any> {
        return commonDao.findByQuery("FROM WmsInventory w WHERE w.boxNo = :boxNo")
    }
}

/** 探针专用接口名，避开同包 CustomDaoHqlPreviewFixture 的 CommonDao；识别只看 qualifier 变量名 commonDao + 方法名 findByQuery。 */
interface ProbeDao { fun findByQuery(hql: String): List<Any> }
