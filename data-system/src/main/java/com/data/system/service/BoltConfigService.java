package com.data.system.service;

import java.util.Map;

/**
 * 螺栓松动角度重置配置表
 * @author guoyuankun
 * @version 1.0
 * @date 2022/10/14 13:11
 **/
public interface BoltConfigService {


    //重置
    void reset(String name);

    //获取风机螺栓松动角度配置
    Map<String, Object> queryBoltConfigMap(String name);

}
