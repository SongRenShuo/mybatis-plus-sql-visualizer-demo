package probe;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 走查用 XML mapper 接口（一次性工程）：给 WalkInMapper.xml 的 foreach 提供集合参数。 */
public interface WalkInMapper {

    /** B1：`WHERE id IN <foreach collection="ids">`——集合值框填 1/2/3 后期望 `IN (1, 2, 3)`。 */
    List<User> selectByIds(@Param("ids") List<Integer> ids);
}
