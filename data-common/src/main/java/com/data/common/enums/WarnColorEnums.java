package com.data.common.enums;

import org.apache.batik.ext.awt.image.codec.png.PNGEncodeParam;

/**
 * 警告色分级枚举
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/19 10:04
 **/
public enum WarnColorEnums {


    GREEN("boltg", "green", "rgba(0,255,13,0.637)"),
    YELLOW("bolty", "yellow", "rgba(255,251,0,0.616)"),
    RED( "boltr", "red", "rgba(255,0,0,0.705)"),
    GREY( "bolt", "grey", "rgba(245,245,245,1.000)"),

    ;

    private String bolt;
    private String color;
    private String rgba;

    WarnColorEnums(String bolt, String color, String rgba) {
        this.bolt = bolt;
        this.color = color;
        this.rgba = rgba;
    }

    public String getBolt() {
        return bolt;
    }

    public String getColor() {
        return color;
    }

    public String getRgba() {
        return rgba;
    }

    public static WarnColorEnums getEnum(Double value){
        if(value==null){
            return GREY;
        }

        if(value < 0){
            return GREEN;
        }
        if( value >= 0 && value <= 5.00f){
            return GREEN;
        }
        if(value <= 40.00f){
            return YELLOW;
        }else {
            return RED;
        }
    }

    /**
     * 标记颜色
     * @return
     */
    public static  WarnColorEnums markColor(Double angle){
                if(angle!=null){
                    angle = Math.abs(angle);
                }
      return    getEnum(angle);
    }
}
