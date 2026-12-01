package com.demo.mpb.common.api;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页响应体。
 *
 * <p>刻意保留一个「从 MyBatis-Plus {@link IPage} 转换」的静态工厂：这是真实项目里
 * 最常见的跨层转换形态，也是插件要能顺着 {@code IPage} 泛型推回实体类型的调用点。</p>
 *
 * @param <T> 行数据类型
 */
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<T> rows;
    private long total;
    private long pageNo;
    private long pageSize;

    public PageResult() {
        this.rows = new ArrayList<T>();
    }

    /**
     * 由 MyBatis-Plus 的分页对象转成对外响应。
     *
     * @param page MP 分页结果
     * @param <T>  行类型
     * @return 分页响应
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<T>();
        if (page == null) {
            return result;
        }
        result.setRows(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNo(page.getCurrent());
        result.setPageSize(page.getSize());
        return result;
    }

    public List<T> getRows() {
        return rows;
    }

    public void setRows(List<T> rows) {
        this.rows = rows == null ? new ArrayList<T>() : rows;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getPageNo() {
        return pageNo;
    }

    public void setPageNo(long pageNo) {
        this.pageNo = pageNo;
    }

    public long getPageSize() {
        return pageSize;
    }

    public void setPageSize(long pageSize) {
        this.pageSize = pageSize;
    }
}
