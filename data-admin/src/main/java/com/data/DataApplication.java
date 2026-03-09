package com.data;

import com.data.common.utils.StringUtils;


import com.data.common.utils.spring.SpringUtils;

import com.data.bolt.device.service.ProjectConfigInf;
import com.data.connector.Entrance;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;

/**
 * 启动程序
 *
 * @author liuhaochen
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableScheduling
public class DataApplication {

    private static final Logger log = LoggerFactory.getLogger(DataApplication.class);

    public static void main(String[] args) throws Exception {



        ConfigurableApplicationContext application = SpringApplication.run(DataApplication.class);
        Environment env = application.getEnvironment();
        log.info("\n             (♥◠‿◠)ﾉﾞ  Base Data启动成功   ლ(´ڡ`ლ)ﾞ            \n" +
                "                       项目名称：" + env.getProperty("fan_project_name") +
                "                        \n" +
                "                                                --by [liu hao chen] \n" +
                "                                                                    \n");
        // 输出登陆相关ip信息
        System.out.println(InetAddress.getLocalHost());
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = env.getProperty("server.port");
        String path = env.getProperty("server.servlet.context-path");
        if (StringUtils.isEmpty(path)) {
            path = "";
        }

        String localPath = "http://localhost:" + port + path + "\n\t";
        String external = "http://" + ip + ":" + port + path + "\n\t";
        Runtime.getRuntime().exec("cmd /c start " + external);  // 可以指定自己的路径
        String jvmName = ManagementFactory.getRuntimeMXBean().getName();
        log.info("\n----------------------------------------------------------\n\t" +
                "Application  is running! Access URLs:\n\t" +
                "Local访问网址:    " + localPath +
                "External访问网址: " + external +
                "当前项目进程号：   【" + jvmName.split("@")[0] + "】\n\t" +
                "----------------------------------------------------------");
        // *******启动vertx_vertconnector相关模块*********************
        System.out.println("---------------------------------" + Boolean.valueOf(env.getProperty("data.vertx_tcp_run").toLowerCase()));
        if (Boolean.valueOf(env.getProperty("data.vertx_tcp_run").toLowerCase())) {
            Entrance entrance = (Entrance) SpringUtils.getBean("receive-entrance");
            ProjectConfigInf projectService = (ProjectConfigInf) SpringUtils.getBean("ProjectConfigService");



            //告诉采集端客户端列表
            entrance.init(projectService.getConfigBean(),projectService.getProductList());



        }

    }
}
