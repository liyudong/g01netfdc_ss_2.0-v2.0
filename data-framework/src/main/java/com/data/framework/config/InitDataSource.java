package com.data.framework.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;

import java.io.File;
import java.net.InetAddress;
import java.sql.*;

/**
 * @author Liu Haochen
 * @date 2022/2/26 12:59
 */
@Order(2)
@Configuration
public class InitDataSource {
    private static final Logger log = LoggerFactory.getLogger(InitDataSource.class);
    @Autowired
    private Environment env;

    // static {
    //     log.info("\r\n--------------InitDataSource--------------------------");
    // }

    public boolean existsDBtable() {
        boolean flag = false;
        // 当spring容器初始化完成后就会执行该方法。
        // 初始化执行建表操作
        Connection conn = null;
        Statement stat = null;
        ResultSet resultSet = null;
        try {
            String url = env.getProperty("spring.datasource.druid.master.url");

            String dbname = url.substring(url.lastIndexOf("=") + 1);
            if (url.contains("integratedSecurity=true")) {
                conn = DriverManager.getConnection(url);
                log.info("\r\n======================采用Windows身份验证======================\r\n" +
                        "数据库连接信息URL:    " + url + "\r\n" +
                        "数据库连接信息Db_Name:   " + dbname + "\r\n" +
                        "=========================================================\r\n");
            } else {
                String ip = InetAddress.getLocalHost().getHostAddress();
                String user = env.getProperty("spring.datasource.druid.master.username");
                String pass = env.getProperty("spring.datasource.druid.master.password");
                conn = DriverManager.getConnection(url, user, pass);
                log.info("\r\n====================SQL Server账户身份验证====================\r\n" +
                        "数据库连接信息URL:    " + url + "\r\n" +
                        "数据库连接信息IP:    " + ip + "\r\n" +
                        "数据库连接信息Db_Name:   " + dbname + "\r\n" +
                        "数据库连接信息USER:   " + user + "\r\n" +
                        "数据库连接信息PASS:   " + pass + "\r\n" +
                        "============================================================\r\n");
            }
            stat = conn.createStatement();
            String existsSql = "select top 1 * from sysObjects where Id=OBJECT_ID(N'dbo.sys_user') and xtype='U'";
            resultSet = stat.executeQuery(existsSql);
            if (!resultSet.next()) {
                log.info("数据库基础表不存在，需要初始化基础信息表!");
                flag = true;
            }
            close(resultSet, stat, conn);
        } catch (Exception e) {
            log.error("数据库表验证查询失败!", e);
        } finally {
            close(resultSet, stat, conn);
        }
        return flag;
    }

    synchronized public void init() {
        // 当spring容器初始化完成后就会执行该方法。
        // 初始化执行建表操作
        try {
            String url = env.getProperty("spring.datasource.druid.master.url");
            // String user = env.getProperty("spring.datasource.druid.master.username");
            // String pass = env.getProperty("spring.datasource.druid.master.password");
            String ip = InetAddress.getLocalHost().getHostName();
            String dbname = url.substring(url.lastIndexOf("=") + 1).replaceAll(";", "");
            // 执行sql脚本bat文件。
            // System.out.println(new File("").getAbsolutePath());
            String batPath = "config\\initSqlserver.bat";
            String sqlFile = "config/sql/SqlServer_20220220.sql";
            log.info(sqlFile);
            // -U sa -P 123456 -S 127.0.0.1 -d 数据库名称 -r -e -i "sql/SqlServer_20220220.sql"  -f 65001
            String param = ip + " " + dbname + " " + sqlFile;
            log.info("执行参数如下：" + param);
            String command = "cmd /c start " + batPath + " " + param;
            log.info("执行命令如下：" + command);
            Process ps = Runtime.getRuntime().exec(command);
            int i = ps.waitFor();
            // ps.waitFor(5, TimeUnit.SECONDS);
            log.info("初始化bat文件执行返回码：" + i);
            // System.out.println(ps.getInputStream().toString());
        } catch (Exception e) {
            log.error("数据库初始化失败!", e);
        }

    }

    // 连接归还连接池
    public void close(ResultSet resultSet, Statement statement, Connection connection) {
        try {
            if (resultSet != null) {
                resultSet.close();
            }
            if (statement != null) {
                statement.close();
            }
            if (connection != null) {
                connection.close();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        File file = new File("");
        System.out.println("1" + file.getPath());
        String path = file.getAbsolutePath();
        System.out.println("2" + path);
    }
}
