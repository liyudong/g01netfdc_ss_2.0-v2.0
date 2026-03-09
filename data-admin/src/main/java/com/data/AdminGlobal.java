package com.data;

import com.data.common.bean.common.TreeNode;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author liyudong
 * @version 1.0
 * @description 全局类
 * @date 2023/10/19 10:35:27
 */
public class AdminGlobal {
    public static final  String  fan_tree = "fan_tree";

    /**
     * 缓存
     */
    public static ConcurrentHashMap<String, List<TreeNode>> dataMap = new ConcurrentHashMap<String, List<TreeNode>>();

    /**
     * 采集仪最近五分钟数据
     */
    public static  ConcurrentHashMap<String, List<Map<String,Object>>> lastFiveMinutesDataMap = new ConcurrentHashMap<>();
}
