package cn.song.mybatisplusdemo.mapper;

import cn.song.mybatisplusdemo.entity.Department;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 部门表(Department)数据库访问层
 *
 * @author SongRenShuo
 */
public interface DepartmentMapper extends BaseMapper<Department> {

    /**
     * D273 真机验收语料（JSON 档，2026-11-29）：验证插件「查看计划树」在
     * JSON 档方言（PostgreSQL / GaussDB / openGauss / 金仓）下的树形渲染。
     *
     * 选 department 而不选 user 的原因：`user` 在 PostgreSQL 里是保留字/系统视图，
     * 不加引号会被解析成 current_user，EXPLAIN 报 `42703 column "id" does not exist`；
     * 而 department 表在 MySQL 与 PG 两侧列完全一致（id/name/code/parent_id/sort），
     * 同一条 SQL 两边都能跑，不需要为两个库各写一份。
     */
    @Select("SELECT id, name, code, parent_id, sort FROM department WHERE id = #{id}")
    Department selectForExplainTree(@Param("id") Integer id);

    /**
     * XML 动态 SQL：choose/when/otherwise 分支查询
     */
    List<Department> selectByChoose(@Param("code") String code,
                                    @Param("name") String name,
                                    @Param("parentId") Integer parentId);

    /**
     * XML 动态 SQL：set + if 动态更新
     */
    int updateByDynamicSet(@Param("id") Integer id,
                           @Param("name") String name,
                           @Param("sort") Integer sort);

    /**
     * XML 动态 SQL：子查询 + 嵌套 foreach
     */
    List<Map<String, Object>> statDeptUserCount(@Param("deptIds") List<Integer> deptIds);
}
