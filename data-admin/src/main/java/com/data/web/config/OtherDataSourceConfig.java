package com.data.web.config;

import com.data.common.handler.db.entity.SqlServerEntity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.annotation.Resource;

/**
 * 这是一段描述
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/19 14:31
 **/
@Configuration
public class OtherDataSourceConfig {

    @Resource
    private Environment env;


    @Bean
    public SqlServerEntity sqlServerEntity(){
        SqlServerEntity sqlServerEntity = new SqlServerEntity();
//        sqlServerEntity.setUrl(env.getProperty("datasource.other.sqlserver1.url"));
//        sqlServerEntity.setUser(env.getProperty("datasource.other.sqlserver1.user"));
//        sqlServerEntity.setPass(env.getProperty("datasource.other.sqlserver1.pass"));

        return sqlServerEntity;
    }




}
