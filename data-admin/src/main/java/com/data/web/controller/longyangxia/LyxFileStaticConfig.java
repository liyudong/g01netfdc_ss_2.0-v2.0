package com.data.web.controller.longyangxia;


import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author Liu Haochen
 * @date 2021/11/3 12:10
 */

@Configuration
public class LyxFileStaticConfig implements WebMvcConfigurer {
    // 监测客户端软件配置地址
    public String resource_path = "C:/结构强震动监测数据接收参数/";
    // 轮播图实际物理地址
    public String img_local_path = "监测点布置示意图/";
    // 轮播图地址映射服务器地址
    public String images_path = "/carouse/";
    // 项目设备监测点配置文件名
    public String web_resource_path = "web参数配置文件.txt";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        /**
         *  /carouse/xxx   指文件的访问方式  如：localhost:8080/source/abc.wav
         *  file:d/voice/  指静态文件存放在服务器上的位置
         */
        registry.addResourceHandler(images_path + "**").addResourceLocations("file:/" + resource_path + img_local_path);
    }
}