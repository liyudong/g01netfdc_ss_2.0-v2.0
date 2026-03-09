package com.data.common.handler.db.entity;

/**
 * 数据源实体
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/19 14:23
 **/
public class DataSourceEntity {
    
    private String url;
    private String user;
    private String pass;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }
    
}
