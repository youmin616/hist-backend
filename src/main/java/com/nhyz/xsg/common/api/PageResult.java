package com.nhyz.xsg.common.api;

import com.baomidou.mybatisplus.core.metadata.IPage;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/** 分页结果: 列表接口的统一分页响应包装（总条数 + 当前页数据）。 */
@Data
public class PageResult<T> implements Serializable {

    /** 总条数 */
    private Long total;
    /** 当前页数据列表 */
    private List<T> records;

    public PageResult() {}

    public PageResult(Long total, List<T> records) {
        this.total = total;
        this.records = records;
    }

    /** 由 MyBatis-Plus 分页对象直接构建（记录类型不变） */
    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    /** 由 MyBatis-Plus 分页对象构建, 同时用 converter 将记录逐条转换（如 PO 转 VO） */
    public static <S, T> PageResult<T> of(IPage<S> page, Function<S, T> converter) {
        List<T> records =
                page.getRecords() == null
                        ? Collections.emptyList()
                        : page.getRecords().stream().map(converter).toList();
        return new PageResult<>(page.getTotal(), records);
    }
}
