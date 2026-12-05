package cn.song.kotlindemo.scenario

// HQL 里用完整类名是为消歧：本 IDEA 项目内有两个同名 WmsInventory（cn.song.codenaming.entity / cn.song.jarlib.entity）。

class DaoQueryUse {
    fun load(commonDao: ProbeDao): List<Any> {
        return commonDao.findByQuery("FROM cn.song.jarlib.entity.WmsInventory w WHERE w.boxNo = :boxNo")
    }
}

/** 探针专用接口名，避开同包 CustomDaoHqlPreviewFixture 的 CommonDao；识别只看 qualifier 变量名 commonDao + 方法名 findByQuery。 */
interface ProbeDao { fun findByQuery(hql: String): List<Any> }
