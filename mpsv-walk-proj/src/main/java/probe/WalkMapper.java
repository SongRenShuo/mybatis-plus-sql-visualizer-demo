package probe;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/** 走查用 mapper（一次性工程）：只为让 `mapper.selectList(qw)` 的调用点有类型可推断。 */
public interface WalkMapper extends BaseMapper<User> {
}
