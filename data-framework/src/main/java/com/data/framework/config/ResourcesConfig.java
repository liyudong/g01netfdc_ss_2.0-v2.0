package com.data.framework.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
import com.data.common.config.Global;
import com.data.common.constant.Constants;
import com.data.framework.interceptor.RepeatSubmitInterceptor;

/**
 * 通用配置
 *
 * @author liuhaochen
 */
@Configuration
public class ResourcesConfig extends WebMvcConfigurerAdapter {
    /**
     * 首页地址
     */
    @Value("${shiro.user.indexUrl}")
    private String indexUrl;

    @Autowired
    private RepeatSubmitInterceptor repeatSubmitInterceptor;

    /**
     * 默认首页的设置，当输入域名是可以自动跳转到默认指定的网页
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:" + indexUrl);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        /** 本地文件上传路径 */
        registry.addResourceHandler(Constants.RESOURCE_PREFIX + "/**").addResourceLocations("file:" + Global.getProfile() + "/");

        /** swagger配置 */
        registry.addResourceHandler("swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        /**websocket配置拦截**/
        registry.addResourceHandler("/ws/**").addResourceLocations("**");

    }

    /**
     * 自定义拦截规则
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(repeatSubmitInterceptor).addPathPatterns("/**");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/demo/event/**")
                .allowedOrigins("*")    //允许跨域域名
                .allowedHeaders("*")    //允许的header属性
                .allowedMethods("GET", "POST", "DELETE", "PUT")    //允许方法
                .allowCredentials(true)     //是否允许证书
                .maxAge(3600);      //跨域允许时间
    }

}
