package com.nhyz.xsg.common.api;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果: 所有 Controller 接口的响应包装。
 * code = 200 表示成功, 其余为失败码（默认 500）; msg 为提示信息, data 为业务数据。
 */
@Data
public class R<T> implements Serializable {

    /** 状态码（200 成功 / 500 失败等） */
    private Integer code;
    /** 提示信息 */
    private String msg;
    /** 业务数据 */
    private T data;

    /** 成功（无数据） */
    public static <T> R<T> ok() {
        return ok(null);
    }

    /** 成功并携带数据 */
    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.setCode(200);
        r.setMsg("success");
        r.setData(data);
        return r;
    }

    /** 失败, 默认状态码 500 */
    public static <T> R<T> fail(String msg) {
        return fail(500, msg);
    }

    /** 失败, 指定状态码 */
    public static <T> R<T> fail(Integer code, String msg) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }
}
