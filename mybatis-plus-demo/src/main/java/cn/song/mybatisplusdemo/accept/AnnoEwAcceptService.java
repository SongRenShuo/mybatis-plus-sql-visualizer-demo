package cn.song.mybatisplusdemo.accept;

import cn.song.mybatisplusdemo.entity.Order;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;

/**
 * FR-0049 / FR-0050 真机验收夹具（同一份代码覆盖两条）。
 *
 * <p>FR-0050：在 {@code mapper.selectByAnnotationEw(qw)} 这条链上预览，产物应是注解骨架
 * {@code select id, order_no, status from t_order t1 WHERE (...)}。</p>
 *
 * <p>FR-0049：条件行里 {@code order_no} 带布尔标志（动态）、{@code status = 1} 没有标志（固定）。
 * 点「全不选」后 {@code status = 1} 必须仍在；勾上「含固定」再点「全不选」，两条都消失。</p>
 */
@Service
public class AnnoEwAcceptService {

    private final AnnoEwAcceptMapper mapper;

    public AnnoEwAcceptService(AnnoEwAcceptMapper mapper) {
        this.mapper = mapper;
    }

    public void preview(String orderNo) {
        QueryWrapper<Order> qw = new QueryWrapper<>();
        qw.eq(orderNo != null && !orderNo.isEmpty(), "order_no", orderNo);
        qw.eq("status", 1);
        mapper.selectByAnnotationEw(qw);
    }

    /**
     * D325 补充：Mapper 侧 `@Param(Constants.WRAPPER)`（常量引用）形态。
     *
     * <p>预览锚点仍是这里的 {@code qw}；产物应与 {@link #preview} 逐字相同——
     * 若判定层把 @Param 当文本取，会退回形参名 qw 而与占位 ew 对不上，产物退化成实体全列。</p>
     */
    public void previewWithConstantParam(String orderNo) {
        QueryWrapper<Order> qw = new QueryWrapper<>();
        qw.eq(orderNo != null && !orderNo.isEmpty(), "order_no", orderNo);
        qw.eq("status", 1);
        mapper.selectByAnnotationEwConstParam(qw);
    }
}