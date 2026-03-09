package com.data.system.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.data.common.utils.CacheUtils;
import com.data.common.utils.ExcelRead;
import com.data.system.service.DemoEventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 这是一段描述
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/8 16:39
 **/
@Service
public class DemoEventServiceImpl implements DemoEventService {
    private static final Logger log = LoggerFactory.getLogger(DemoEventService.class);

    private static final String MQTT_KEY_CTL = "MQTT_KEY_CTL";

    @Override
    public List<LinkedHashMap<String, Object>> qiangzhenDetail() {
        List<LinkedHashMap<String, Object>> demoEventDataList = new ArrayList<>();
        // 加载[局部地震台信息配置.xlsx]到localGsnDataList
        String excel_path = "config/局部地震台信息配置.xlsx";
        List<List<Map<String, Object>>> excelSheetList = ExcelRead.ReadExcelByRC(excel_path, 2, -1, true, "1");
        if (excelSheetList != null) {
            //1、处理返回的局部台站信息列表；
            excelSheetList.get(0).forEach((map) -> {
                // 检查空值
                if (map.containsValue(null)) {
                    return;
                }
                LinkedHashMap<String, Object> rowMap = new LinkedHashMap<>(map);
                // 默认在线状态为1:在线
                rowMap.put("state", 0);
                demoEventDataList.add(rowMap);
            });
        }
        log.info("[演示]局部地震台网信息测点有：【" + demoEventDataList.size() + "】条。");
        return demoEventDataList;
    }

    @Override
    public JSONObject qzDetails() {
        String ctlJson = (String)CacheUtils.get(MQTT_KEY_CTL);
        return JSONObject.parseObject(ctlJson);
    }


    @Override
    public JSONArray example() {
        //经纬坐标
        List<double[]> cooList = new ArrayList<>();
        cooList.add(new double[]{109.645544, 38.273784});
        cooList.add(new double[]{109.624416, 38.253612});
        cooList.add(new double[]{109.671271, 38.266759});
        cooList.add(new double[]{109.652012, 38.237743});

        String[] colors = {"red", "blue"};

        Random random = new Random();

        JSONArray array = new JSONArray();
        for (int i = 0; i < 4; i++) {
            int f = random.nextInt(2);

            JSONObject qzObj = new JSONObject();
            qzObj.put("geometry", geometryMap(cooList.get(i)));
            qzObj.put("color", colors[f]);
            qzObj.put("size", 10);

            array.add(qzObj);
        }
        return array;
    }

    private Map<String, Object> geometryMap(double[] coordinates){
        Map<String, Object> geometry = new HashMap<>();
        geometry.put("type", "Point");
        geometry.put("coordinates", coordinates);
        return geometry;
    }


}
