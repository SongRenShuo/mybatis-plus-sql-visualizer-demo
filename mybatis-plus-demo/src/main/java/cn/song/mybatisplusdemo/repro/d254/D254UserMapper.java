package cn.song.mybatisplusdemo.repro.d254;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * D254 复现语料的 Mapper（纯 PSI 语料，不注册 Spring Bean）。
 *
 * <p>刻意放在 {@code repro.d254} 包而非 {@code cn.song.mybatisplusdemo.mapper}：
 * 主类 {@code @MapperScan} 只扫 mapper 包，这里不进运行期（不建 Bean、不连库），
 * 但插件预览按 PSI 解析 BaseMapper 内置方法与 XML 语句，完全够用。
 *
 * <p>{@code queryByXml} 对应 {@code src/main/resources/repro-d254/D254UserMapper.xml}：
 * XML 同样放在非 mapper-locations（{@code classpath*:mapper/*.xml}）目录，避免启动期绑定。
 *
 * @author SongRenShuo
 */
public interface D254UserMapper extends BaseMapper<D254UserEntity> {

    /** XML 语句：resultMap 的 column/property 补全与 foreach 的 item 属性补全触发点。 */
    List<D254UserEntity> queryByXml(@Param("list") List<D254UserEntity> users);
}
