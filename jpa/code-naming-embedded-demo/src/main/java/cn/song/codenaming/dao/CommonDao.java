package cn.song.codenaming.dao;

import java.util.List;

/**
 * 老式自定义 DAO 接口（无 Spring Data 注解）——与 `jpa-hibernate-demo` / `jpa-embedded-prefix-demo`
 * 的 `CommonDao` 同形态。
 *
 * <p>插件「自定义 DAO HQL 识别」认的是这个形态：qualifier 变量名以 Dao 结尾 + 方法名含 Query 关键字
 * + 首参是 HQL 字面量/拼接串。本模块只需要接口（不提供实现），语料目的是触发预览而不是跑起来。
 */
public interface CommonDao {

    /**
     * 双数组传参查询（名字数组 + 值数组）——**用户报障调用的同款形态**：
     * `commonDao.findByQuery(hql, new String[]{...}, new Object[]{...})`。
     */
    List<?> findByQuery(String hql, String[] paramNames, Object[] paramValues);
}
