package cn.song.mpjdemo.mapper;

import cn.song.mpjdemo.entity.UserDO;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户表(User)MPJ 数据库访问层
 *
 * @author SongRenShuo
 */
public interface UserMapper extends MPJBaseMapper<UserDO> {

    /**
     * 模拟慢查询（演示素材）：SLEEP(1.2) 让语句稳定耗时 1.2s 左右，超过默认慢查询阈值 1000ms。
     */
    @Select("SELECT SLEEP(1.2)")
    Integer simulateSlowQuery();

    /**
     * D273 真机验收语料（2026-11-29）：与 mpj_demo.user 实际列（id/name/age/sex/head_img）
     * 严格匹配的 SELECT。
     *
     * 为什么需要它：插件「查看计划树」按钮的成功态（EXPLAIN 拿到计划 → 渲染成树）此前
     * 在真机上验不到——`mybatis-plus-demo` 的 UserMapper 按 BaseResultMap 生成
     * username/password/email/status/create_time 等列，而 mpj_demo 库的 user 表只有
     * 五个列，EXPLAIN 直接报 `42S22 Unknown column`，走的是 fail-open 回退分支。
     * 补上这条与库表严格同列的语句，才能验证成功态渲染。
     *
     * 引号约定：本仓 MySQL 侧连接未开 ANSI_QUOTES，故表名不加双引号（user 在 MySQL 8
     * 不是保留字）；达梦侧若复用本语句需自行补上 "user"。
     */
    @Select("SELECT id, name, age, sex, head_img FROM user WHERE id = #{id}")
    UserDO selectForExplainTree(@Param("id") Integer id);
}

