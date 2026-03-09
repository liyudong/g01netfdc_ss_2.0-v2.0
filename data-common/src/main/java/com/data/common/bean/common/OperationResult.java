package com.data.common.bean.common;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 操作结果
 * @date 2023/10/27 11:38:09
 */
@Data
public class OperationResult<T> {
    private T data;
    private String msg;
    private int code = 0;

    public static <T> OperationResult<T> error(String msg) {
        OperationResult<T> result = new OperationResult<>();
        result.setCode(-1);
        result.setMsg(msg);
        return result;
    }

    public static <T> OperationResult<T> success( T data) {
        OperationResult<T> result = new OperationResult<>();
        result.setData(data);
        result.setCode(0);
        return result;
    }

}
