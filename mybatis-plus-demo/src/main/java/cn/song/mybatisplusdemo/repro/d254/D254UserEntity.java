package cn.song.mybatisplusdemo.repro.d254;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * D254（T-EntityFieldStaticHidden）复现语料：子类，三处「与父类同名字段」是核心复现点。
 *
 * <p>Java 的字段隐藏（field hiding）不是重写：子类声明同名字段后，父子两份都存在。
 * MyBatis-Plus 真机用 {@code ReflectionKit.getFieldList} 收集——子类先占位、父类同名被排除，
 * 所以下面三处都该按子类这份判定：
 * <ul>
 *   <li>{@code createTime}：父类带 {@code @TableField(fill = INSERT)}，子类换成
 *       {@code @TableField("created_at")} —— 真机列名 {@code created_at}、且不再是自动填充列；</li>
 *   <li>{@code version}：父类带 {@code @Version}，子类这份没有 —— 真机不再是乐观锁列
 *       （UPDATE 不追加 {@code version = version + 1} 与 {@code AND version = ?}）；</li>
 *   <li>{@code deleted}：父类带 {@code @TableLogic}，子类这份没有 —— 真机不再是逻辑删除列
 *       （SELECT/UPDATE 不追加 {@code deleted = 0}）。</li>
 * </ul>
 *
 * <p>旧版（D254 之前）现象：SELECT 全列里 {@code create_time} 与 {@code created_at} 各出现一次；
 * 逻辑删除 / 乐观锁按父类识别（上面两条「真机已不是」的语义反而生效）；
 * {@code version_tag} 也被当成列。
 *
 * @author SongRenShuo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("d254_user")
public class D254UserEntity extends D254BaseEntity {

    /** 子类静态常量：旧版会产出 {@code version_tag} 列。 */
    public static final String VERSION_TAG = "v1";

    @TableField("created_at")
    private LocalDateTime createTime;

    private Integer version;

    private Integer deleted;

    private String username;

    private String nickname;
}
