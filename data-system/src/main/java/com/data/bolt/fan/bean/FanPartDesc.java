package com.data.bolt.fan.bean;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * @author liyudong
 * @version 1.0
 * @description 风机部件描述
 * @date 2023/10/28 15:20:50
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FanPartDesc implements  java.io.Serializable{
    private static final long serialVersionUID = 7556569778992690331L;
    private String name;
    private String descColor;
    private String desc = "";

}
