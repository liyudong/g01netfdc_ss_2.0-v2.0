package com.data.system.service;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 这是一段描述
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/8 16:33
 **/
public interface DemoEventService {


    /**
     * 强震传感器信息
     * @author guoyuankun
     * @date 2022/9/8 16:52
     * @return java.util.List<java.util.LinkedHashMap<java.lang.String,java.lang.Object>>
     **/
    List<LinkedHashMap<String, Object>> qiangzhenDetail();

    /**
     * 强震传感器明细数据()
     * @author guoyuankun
     * @date 2022/9/8 16:52
     * @return java.util.List<java.util.LinkedHashMap<java.lang.String,java.lang.Object>>
     **/
    JSONObject qzDetails();

    /**
     * 强震传感器数据（演示用，数据随机）
     * @author guoyuankun
     * @date 2022/9/9 13:33
     * @return com.alibaba.fastjson.JSON
     **/
    JSONArray example();




}
