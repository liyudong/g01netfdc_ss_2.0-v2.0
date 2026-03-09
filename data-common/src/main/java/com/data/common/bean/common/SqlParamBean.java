package com.data.common.bean.common;

import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description sql参数对象
 * @date 2023/10/17 09:07:05
 */
@Data
public class SqlParamBean implements java.io.Serializable{
    private static final long serialVersionUID = 205773326092441105L;
    /**
     * 参数类型
     */
    private String type;
    /**
     * 参数值
     */
    private Object value;
}
