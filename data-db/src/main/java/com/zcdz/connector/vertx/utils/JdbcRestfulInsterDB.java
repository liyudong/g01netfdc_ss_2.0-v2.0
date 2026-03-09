package com.zcdz.connector.vertx.utils;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Properties;

/**
 * Author:liuhaochen
 * name :刘浩臣
 * Email: liu_haochen@163.com
 * DateTime: 2021-09-15 08:58
 */
public class JdbcRestfulInsterDB {
    String host = "td1";
    String dbname = "zcdz_cloud";
    String tablename = "gnss_data";
    String user = "root";
    String password = "taosdata";

    private final static JdbcRestfulInsterDB jriDB = new JdbcRestfulInsterDB();

    public static JdbcRestfulInsterDB JdbcRestfulInsterDB() {
        return jriDB;
    }

    public void inster(JsonObject params) {
        try {
            // use port 6041 in url when use JDBC-restful
            String url = "jdbc:TAOS://" + host + ":6030/?user=" + user + "&password=" + password;

            Properties properties = new Properties();
            properties.setProperty("charset", "UTF-8");
            properties.setProperty("locale", "en_US.UTF-8");
            properties.setProperty("timezone", "UTC-8");
            //properties.setProperty("driver_class", "com.taosdata.jdbc.rs.RestfulDriver");
            Connection conn = DriverManager.getConnection(url, properties);

            Statement stmt = conn.createStatement();
//            stmt.execute("drop database if exists " + dbname);
//            stmt.execute("create database if not exists " + dbname);
            stmt.execute("use " + dbname);
            String sql = "insert into " + dbname + "." + tablename + " values(now,";
            //stmt.execute("create table " + dbname + "." + tablename + "(ts timestamp, temperature float) tags(location nchar(64))");
            sql += "'" + params.getString("project") + "',";
            sql += "'" + params.getString("packet_index") + "',";
            sql += "'" + params.getString("device_id") + "',";
            sql += "'" + params.getString("device_num") + "',";
            sql += "'" + params.getString("channel_size") + "',";
            sql += "'" + params.getString("data_long") + "',";
            sql += "'" + params.getString("frequence") + "',";
            sql += "'" + params.getString("timestamp") + "',";
            sql += "'" + params.getString("gps") + "',";
            sql += "'" + params.getString("channel") + "')";
            System.out.println("gnss_data表执行SQL脚本:" + sql);
            stmt.executeUpdate(sql);
            // 插入channel表的数据
            String chsSql = "insert into zcdz_cloud.channel values(now";
            JsonArray chArr = params.getJsonArray("channel");
            chsSql += ",'" + params.getString("project") + "'";
            for (int i = 0; i < chArr.size(); i++) {
                JsonObject ch = chArr.getJsonObject(i);
                chsSql += "," + ch.getString("data");
            }
            chsSql += ")";
            System.out.println("channel表执行SQL脚本:" + sql);
            stmt.executeUpdate(chsSql);

            //          //##################测试数据
            //            int index = 0;
//            Random rd = new Random(1);
            // 模拟插入数据
//            while (index < 10) {
//                float va = rd.nextFloat() * 100;
//                stmt.executeUpdate("insert into t1 using " + dbname + "." + tablename + " tags('北京') values(now, " + va + ")");
//                TimeUnit.SECONDS.sleep(1);
//
//                index++;
//            }
            stmt.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void insterTest(JsonObject params) {
        try {
            // use port 6041 in url when use JDBC-restful
            String url = "jdbc:TAOS://" + host + ":6030/?user=" + user + "&password=" + password;

            Properties properties = new Properties();
            properties.setProperty("charset", "UTF-8");
            properties.setProperty("locale", "en_US.UTF-8");
            properties.setProperty("timezone", "UTC-8");
            //properties.setProperty("driver_class", "com.taosdata.jdbc.rs.RestfulDriver");
            Connection conn = DriverManager.getConnection(url, properties);

            Statement stmt = conn.createStatement();
            //            stmt.execute("drop database if exists " + dbname);
            //            stmt.execute("create database if not exists " + dbname);
            stmt.execute("use " + dbname);
            String sql = "insert into " + dbname + "." + tablename + " values(now,";
            //stmt.execute("create table " + dbname + "." + tablename + "(ts timestamp, temperature float) tags(location nchar(64))");
            sql += "'" + params.getString("project") + "',";
            sql += "'" + params.getString("packet_index") + "',";
            sql += "'" + params.getString("device_id") + "',";
            sql += "'" + params.getString("device_num") + "',";
            sql += "'" + params.getString("channel_size") + "',";
            sql += "'" + params.getString("data_long") + "',";
            sql += "'" + params.getString("frequence") + "',";
            sql += "'" + params.getString("timestamp") + "',";
            sql += "'" + params.getString("gps") + "',";
            sql += "'" + params.getString("channel") + "')";
            System.out.println("gnss_data表执行SQL脚本:" + sql);
            stmt.executeUpdate(sql);
            // 插入channel表的数据
            String chsSql = "insert into zcdz_cloud.channel values(now";
            JsonArray chArr = params.getJsonArray("channel");
            chsSql += ",'" + params.getString("project") + "'";
            for (int i = 0; i < chArr.size(); i++) {
                JsonObject ch = chArr.getJsonObject(i);
                chsSql += "," + ch.getString("data");
            }
            chsSql += ")";
            System.out.println("channel表执行SQL脚本:" + sql);
            stmt.executeUpdate(chsSql);

            //          //##################测试数据
            //            int index = 0;
            //            Random rd = new Random(1);
            // 模拟插入数据
            //            while (index < 10) {
            //                float va = rd.nextFloat() * 100;
            //                stmt.executeUpdate("insert into t1 using " + dbname + "." + tablename + " tags('北京') values(now, " + va + ")");
            //                TimeUnit.SECONDS.sleep(1);
            //
            //                index++;
            //            }
            stmt.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        String str ="||61_8_瞬时流量_m^3\\h /0.0000/0/11:26:59/0.0000##";
        System.out.println(str.replaceAll("(\r\n|\n|\\||\\s*)", ""));
    }
}
