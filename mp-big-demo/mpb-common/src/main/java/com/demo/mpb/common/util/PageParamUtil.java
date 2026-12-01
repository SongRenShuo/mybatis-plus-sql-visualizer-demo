package com.demo.mpb.common.util;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.demo.mpb.common.constant.CommonConstants;

/**
 * 分页参数工具。
 *
 * <p>只做参数归一化（页码/页大小下限、上限钳制），不碰数据库。
 * 语料里每个 service 的分页入口都可能调它一次，形成稳定的跨模块引用点。</p>
 */
public final class PageParamUtil {

    /** 页大小上限，防止一次拉爆。 */
    private static final long MAX_PAGE_SIZE = 500L;

    private PageParamUtil() {
    }

    /**
     * 归一化页码与页大小。
     *
     * @param pageNo   请求页码，可能为 null 或 0
     * @param pageSize 请求页大小，可能为 null 或负数
     * @return 非负且在范围内的数组，下标 0 是页码，下标 1 是页大小
     */
    public static long[] normalize(Long pageNo, Long pageSize) {
        long no = pageNo == null || pageNo.longValue() <= 0L
                ? CommonConstants.DEFAULT_PAGE_NO : pageNo.longValue();
        long size = pageSize == null || pageSize.longValue() <= 0L
                ? CommonConstants.DEFAULT_PAGE_SIZE : pageSize.longValue();
        if (size > MAX_PAGE_SIZE) {
            size = MAX_PAGE_SIZE;
        }
        return new long[]{no, size};
    }

    /**
     * 直接构造一个 MyBatis-Plus 的 {@link Page}。
     *
     * @param pageNo   页码
     * @param pageSize 页大小
     * @param <T>      行类型
     * @return 分页对象
     */
    public static <T> Page<T> buildPage(Long pageNo, Long pageSize) {
        long[] normalized = normalize(pageNo, pageSize);
        return new Page<T>(normalized[0], normalized[1]);
    }

    /**
     * 判断一个分页结果是否为空（包括 records 全空的情形）。
     *
     * @param page 分页结果
     * @return 是否为空
     */
    public static boolean isEmpty(IPage<?> page) {
        return page == null || page.getRecords() == null || page.getRecords().isEmpty();
    }
}
