package cn.song.mybatisplusdemo.mapper;

import cn.song.mybatisplusdemo.entity.Role;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色表(Role)数据库访问层
 *
 * @author SongRenShuo
 */
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * XML 动态 SQL：sql 片段 + include 复用
     */
    List<Role> selectByIncludeFragment(@Param("keyword") String keyword);

    /**
     * XML 动态 SQL：foreach 批量插入
     */
    int insertBatch(@Param("roles") List<Role> roles);

    /**
     * 验收靶子 T-XmlEntityDecode：<sql id> 片段内部同时含 &gt; / &lt; 实体，
     * 预览在 {@code <include>} 处应把它们解回 &gt; / &lt; 本身，不得输出实体原文。
     *
     * <p>注：Role 实体只有 id / name / code / description 四列、无 age 等数值列，
     * 故片段里对 id 做区间比较。</p>
     */
    List<Role> selectByIdRangeFragment(@Param("minId") Integer minId, @Param("maxId") Integer maxId);
}
