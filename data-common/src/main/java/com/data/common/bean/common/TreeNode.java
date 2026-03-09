package com.data.common.bean.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liyudong
 * @version 1.0
 * @description 树节点
 * @date 2023/10/19 10:24:24
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TreeNode implements java.io.Serializable {
    private static final long serialVersionUID = -3286005987842786444L;
    private String name;
    private String iconOpen = "";
    private String iconClose = "";
    private boolean open;
   private String address;
    private String deviceCode;
    private List<TreeNode> children = null;
    private long id;
    private String icon = "";
    private Font font;

    public void setDisplayColorAndIcon(String color) {
        font = new Font();
        font.color = color;
        switch (type) {
            case "project":
                if (color.equals("grey")) {
                    this.setIconOpen("../css/bolt/ztree/img/diy/p-open1.png");
                    this.setIconClose("../css/bolt/ztree/img/diy/p-close1.png");
                }
                if (color.equals("red")) {
                    this.setIconOpen("../css/bolt/ztree/img/diy/p-open2.png");
                    this.setIconClose("../css/bolt/ztree/img/diy/p-close2.png");
                }
                if (color.equals("yellow")) {
                    this.setIconOpen("../css/bolt/ztree/img/diy/p-open3.png");
                    this.setIconClose("../css/bolt/ztree/img/diy/p-close3.png");
                }

                break;
            case "fan":
                if (color.equals("grey")) {
                    this.setIconOpen("../css/bolt/ztree/img/diy/fj-open1.png");
                    this.setIconClose("../css/bolt/ztree/img/diy/fj-close1.png");
                    this.setIcon("../css/bolt/ztree/img/diy/fj-close1.png");
                }
                if (color.equals("red")) {
                    this.setIconOpen("../css/bolt/ztree/img/diy/fj-open2.png");
                    this.setIconClose("../css/bolt/ztree/img/diy/fj-close2.png");
                }
                if (color.equals("yellow")) {
                    this.setIconOpen("../css/bolt/ztree/img/diy/fj-open3.png");
                    this.setIconClose("../css/bolt/ztree/img/diy/fj-close3.png");
                }

                break;
            case "device":
                if (color.equals("grey")) {
                    this.setIcon("../css/bolt/ztree/img/diy/s-open1.png");
                }
                if (color.equals("red")) {
                    this.setIcon("../css/bolt/ztree/img/diy/s-open2.png");
                }
                if (color.equals("yellow")) {
                    this.setIcon("../css/bolt/ztree/img/diy/s-open3.png");
                }

                break;
            default:
                break;
        }


    }


    public class Font {
        String color;

        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }
    }

    private String type = "";
}
