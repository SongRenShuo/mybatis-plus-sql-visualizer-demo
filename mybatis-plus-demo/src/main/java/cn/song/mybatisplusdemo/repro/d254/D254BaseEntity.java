package cn.song.mybatisplusdemo.repro.d254;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * D254（T-EntityFieldStaticHidden）复现语料：父类，静态字段与「将被子类同名隐藏」的四个字段都在这一层。
 *
 * <p>两个复现点：
 * <ul>
 *   <li>静态字段：{@code serialVersionUID}（旧版已被 T-M42 特判）、{@code TABLE_NAME}、
 *       {@code LOG_TAG}——旧版会分别当成 {@code serial_version_uid} / {@code table_name} /
 *       {@code log_tag} 列进入 SELECT 全列与 INSERT 模板；</li>
 *   <li>同名隐藏：{@code createTime} / {@code version} / {@code deleted} 会被子类
 *       {@link D254UserEntity} 用同名字段隐藏，用于验证「注解语义随子类字段」——
 *       旧版因为父类字段排在前，{@code @TableField(fill)} / {@code @Version} /
 *       {@code @TableLogic} 全部取父类那份。</li>
 * </ul>
 *
 * <p>刻意保留普通字段形态（不注册表、不连库）：本类只作为 PSI 语料，供插件预览解析。
 *
 * @author SongRenShuo
 */
@Data
public class D254BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 静态常量：旧版按命名策略转成 {@code table_name} 列。 */
    public static final String TABLE_NAME = "d254_user";

    /** 普通静态常量：旧版转成 {@code log_tag} 列。 */
    private static final String LOG_TAG = "D254UserEntity";

    @TableId
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Version
    private Integer version;

    @TableLogic
    private Integer deleted;
}
