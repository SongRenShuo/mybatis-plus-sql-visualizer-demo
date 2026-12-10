package cn.song.mybatisplusdemo.accept;

import cn.song.mybatisplusdemo.entity.Order;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * FR-0050 / D323 / D325 真机验收夹具：注解 SQL 里带 ${ew.customSqlSegment}。
 *
 * <p>期望：在 {@link AnnoEwAcceptService} 里预览该 wrapper 时，产物应以本注解的 SQL 为骨架
 * （列清单 id, order_no, status + 表 t_order t1），wrapper 只负责填 WHERE 片段；
 * 而不是插件自己生成「实体全列 + FROM 实体表」。</p>
 *
 * <p>两种 @Param 写法各一条（D325 需求池补充）：</p>
 * <ul>
 *   <li>{@code selectByAnnotationEw}：字面量 {@code @Param("ew")}</li>
 *   <li>{@code selectByAnnotationEwConstParam}：常量引用 {@code @Param(Constants.WRAPPER)}（值同为 "ew"）</li>
 * </ul>
 * <p>两条都必须命中同一条注解模版，产物逐字相同。</p>
 */
@Mapper
public interface AnnoEwAcceptMapper {

    @Select("select id, order_no, status from t_order t1 ${ew.customSqlSegment}")
    List<Order> selectByAnnotationEw(@Param("ew") Wrapper<Order> ew);

    @Select("select id, order_no, status from t_order t1 ${ew.customSqlSegment}")
    List<Order> selectByAnnotationEwConstParam(@Param(Constants.WRAPPER) Wrapper<Order> ew);
}