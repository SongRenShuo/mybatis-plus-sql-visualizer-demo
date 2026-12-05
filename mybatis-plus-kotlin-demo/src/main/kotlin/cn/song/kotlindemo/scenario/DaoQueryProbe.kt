class DaoQueryUse {
    fun load(commonDao: CommonDao): List<Any> {
        return commonDao.findByQuery("FROM WmsInventory w WHERE w.boxNo = :boxNo")
    }
}

interface CommonDao { fun findByQuery(hql: String): List<Any> }
