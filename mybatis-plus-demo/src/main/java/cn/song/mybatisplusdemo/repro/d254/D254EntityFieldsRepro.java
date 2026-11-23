package cn.song.mybatisplusdemo.repro.d254;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import java.util.List;

/**
 * D254（T-EntityFieldStaticHidden）复现语料的入口：五个预览触发点。
 *
 * <p>用法：在 IDE 里把光标放进下面任一个方法体，走插件的预览入口（gutter 图标 / {@code Alt+Enter} /
 * 右键菜单）看生成的 SQL。判据见同目录 {@code D254-REPRO.md}。
 *
 * <p>刻意做成普通类：不注册 Controller、不连库（与 {@code WrapperReuseRepro} 同惯例），
 * 只保留预览需要的调用形态。表 {@code d254_user} 并不存在——预览只做 PSI 解析，不会执行。
 *
 * @author SongRenShuo
 */
public class D254EntityFieldsRepro {

    private final D254UserMapper userMapper;

    public D254EntityFieldsRepro(D254UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 触发 1：SELECT 全列展开。
     *
     * <p>新版：列名依次 {@code id, created_at, version, deleted, username, nickname}
     * （{@code id} 是 {@code @TableId} 置顶；{@code version} / {@code deleted} 因为子类重写那份没有注解，
     * 只算普通业务列）；{@code created_at} 只出现一次、没有 {@code create_time}；
     * 没有 {@code serial_version_uid} / {@code table_name} / {@code log_tag} / {@code version_tag}。
     *
     * <p>旧版：四个静态列全在；{@code create_time} 与 {@code created_at} 各出现一次。
     */
    public List<D254UserEntity> selectAll() {
        return userMapper.selectList(null);
    }

    /** 触发 2：INSERT 列清单（批量面板同源）——旧版混入静态列并出现同名重复行。 */
    public int insertOne(D254UserEntity user) {
        return userMapper.insert(user);
    }

    /**
     * 触发 3：Wrapper 预览。
     *
     * <p>新版：WHERE 里没有 {@code deleted = 0}（子类重写字段不带 {@code @TableLogic}）；
     * 旧版因为父类字段排前，会追加 {@code AND deleted = 0}。
     */
    public D254UserEntity selectByUsername(String username) {
        LambdaQueryWrapper<D254UserEntity> wrapper = Wrappers.<D254UserEntity>lambdaQuery()
                .eq(D254UserEntity::getUsername, username)
                .orderByDesc(D254UserEntity::getId);
        return userMapper.selectOne(wrapper);
    }

    /**
     * 触发 4：XML 语句预览（{@code D254UserMapper.xml}）。
     *
     * <p>补全点：resultMap 的 {@code column} / {@code property} 与 {@code #{item.|}} 的属性候选里
     * 不应出现静态字段（旧版会出现）。
     */
    public List<D254UserEntity> selectByXml(List<D254UserEntity> users) {
        return userMapper.queryByXml(users);
    }

    /**
     * 触发 5：UPDATE 预览。
     *
     * <p>新版：不追加 {@code version = version + 1} / {@code AND version = ?}（子类重写 {@code version}
     * 后不带 {@code @Version}），也不追加 {@code deleted = 0}；旧版两条都会出现。
     */
    public int updateOne(D254UserEntity user) {
        return userMapper.updateById(user);
    }
}
