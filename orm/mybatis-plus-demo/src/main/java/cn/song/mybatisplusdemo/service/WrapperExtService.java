package cn.song.mybatisplusdemo.service;

import cn.song.mybatisplusdemo.common.PageQuery;
import cn.song.mybatisplusdemo.entity.User;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;
import java.util.Map;

/**
 * Wrapper 扩展写法服务层（补充各种写法和场景）
 *
 * @author SongRenShuo
 */
public interface WrapperExtService {

    /**
     * eqSql / neSql / gtSql / geSql / ltSql / leSql：SQL 片段直拼
     */
    List<User> listBySqlFragment(Integer minAge);

    /**
     * inSql / notInSql：IN 子查询 SQL
     */
    List<User> listByInSql();

    /**
     * apply + last + exists / notExists（带参数）
     */
    List<User> listByApplyAndExists(String emailDomain);

    /**
     * allEq：Map 等值条件（null2IsNull 参数）
     */
    List<User> listByAllEq(Map<String, Object> params);

    /**
     * not + nested 多层嵌套
     */
    List<User> listByNotAndNested(String username, Integer roleId);

    /**
     * select 排除字段 + selectObjs / selectMaps
     */
    List<Object> listObjsBySelectExclude();

    /**
     * 链式 lambdaQuery：count / list / one
     */
    Long countByChain(String username);

    /**
     * 链式 lambdaUpdate：set + eq + update
     */
    boolean updateByChain(Integer id, Integer status);

    /**
     * 链式 lambdaUpdate：eq + remove（替代 LambdaDeleteWrapper 的链式写法）
     */
    boolean removeByChain(Integer status);

    /**
     * 显式 LambdaDeleteWrapper
     */
    boolean removeByLambdaDelete(Integer maxAge, List<Integer> roleIds);

    /**
     * IService 更多方法：saveOrUpdate / saveOrUpdateBatch / listByIds / listByMap / removeByIds
     */
    Map<String, Object> iserviceMore(User user, List<Integer> ids, Map<String, Object> columnMap);

    /**
     * getOne 不抛异常（selectOne 多记录时）
     */
    User getOneSilent(String username);

    /**
     * XML 一对多：用户 + 部门 + 订单列表（resultMap association + collection）
     */
    List<User> selectUserWithOrdersXml(Integer status);

    /**
     * XML 自定义分页查询（IPage 参数自动分页）
     */
    IPage<User> pageByXml(PageQuery pageQuery, Integer status);

    /**
     * XML 多参数查询（@Param 多个 + if）
     */
    List<User> selectByMultiParamXml(String username, Integer status, Integer minAge);

    /**
     * XML Map 参数查询（Map 作为唯一参数）
     */
    List<User> selectByMapParamXml(Map<String, Object> params);

    /**
     * 验收靶子 D297：删除族 last("AND version = 1") 尾缀渲染进 DELETE 预览
     */
    boolean removeByIdWithVersionTail(User user);

    /**
     * 验收靶子 D297/D308：删除族 last("limit 10") 尾缀渲染（MySQL 支持，openGauss/GaussDB 需提示）
     */
    boolean removeByIdWithLimitTail(Integer id);

    /**
     * 验收靶子 D305：UPDATE 语句尾部 last("LIMIT n") 落到 SQL 末尾（MySQL 出 LIMIT 5，影响面至多 5 行）
     */
    boolean updateByIdWithLimitTail(Integer id, Integer status);

    /**
     * 验收靶子 D297：写语句多次 last 单槽覆盖，只有最后一次（limit 10）生效
     */
    boolean updateByIdWithOverwrittenTail(Integer id, Integer status);
}
