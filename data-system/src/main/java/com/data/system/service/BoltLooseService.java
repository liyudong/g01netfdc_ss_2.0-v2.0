package com.data.system.service;

import io.vertx.core.json.JsonObject;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 这是一段描述
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/23 12:02
 **/
public interface BoltLooseService {

    // 获取螺栓松动状态监测数据
    List<Map<String, Object>> getBoltList(String name, JsonObject device);

    // 获取时间范围内螺栓松动监测数据趋势
    Map<String, List<Object>> getBoltListByTime(String name, String channel, String startTime, String endTime) throws SQLException;

    // 获取聚合后的历史数据
    List<LinkedHashMap<String, Object>> getHostoryCurveByFan(Map param);

    // 获取当前风机的全部数据
    List<LinkedHashMap<String, Object>> getHostoryCurveListAll(Map param);
}
