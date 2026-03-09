package com.data.web.controller.gsn_event;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.common.core.page.TableDataInfo;
import com.data.system.domain.GsnVibrationEvent;
import com.data.system.service.IGsnVibrationEvent;
import com.data.system.service.impl.GsnVibrationEventImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/system/event")
public class GsnVibrationEventController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(GsnVibrationEventController.class);
    private final IGsnVibrationEvent gsnVibrationEvent;

    public GsnVibrationEventController(GsnVibrationEventImpl gsnVibrationEvent) {
        this.gsnVibrationEvent = gsnVibrationEvent;
    }

    // @RequiresPermissions("system:event:view")
    @GetMapping()
    public String event() {
        // return "event";
        return "event_v2";
        // return "g01netfdc_ss/fengjijuzhen";
    }

    // @RequiresPermissions("system:event:view")
    @PostMapping("/gsn")
    @ResponseBody
    public AjaxResult getGsnEventList(@RequestBody JSONObject entity) {
        GsnVibrationEvent gvee = getGsnVibrationEventEntity(entity);
        return AjaxResult.success(gsnVibrationEvent.selectGsnVibrationEvent(gvee));
    }


    /**
     * 读取台网抓取数据sqlserver的gsn_vibration_event数据表
     *
     * @return
     */
    @PostMapping(value = "/gsnlist")
    @ResponseBody
    public TableDataInfo gsnlist(@RequestParam Map map) {
        // System.out.println(map);
        JSONObject entity = new JSONObject(map);
        // System.out.println(entity);
        GsnVibrationEvent gvee = getGsnVibrationEventEntity(entity);
        TableDataInfo tableDataInfo = getDataTable(gsnVibrationEvent.selectGsnVibrationEvent(gvee));
        // tableDataInfo.setTotal(125);
        return tableDataInfo;
    }

    /**
     * 把参数转换成台网数据实例对象
     *
     * @param entity
     * @return
     */
    private GsnVibrationEvent getGsnVibrationEventEntity(JSONObject entity) {
        GsnVibrationEvent gvee = new GsnVibrationEvent();
        gvee.setEventTime(entity.getDate("eventTime"));
        JSONArray eventLevelRange = entity.getJSONArray("eventLevelRange");
        for (int i = 0; eventLevelRange != null && i < eventLevelRange.size(); i++) {
            gvee.setEventLevelRange(eventLevelRange.getDouble(i), i);
        }
        return gvee;
    }

    /**
     * 获取地震事件强度统计图数据(最近一年)
     *
     * @return
     */
    @PostMapping("/statistics")
    @ResponseBody
    public Map<String, Object> getFanWaningList(@RequestParam Map paramMap) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        List<LinkedHashMap<String, Object>> rstables = gsnVibrationEvent.selectQiangzhenItemStatisticsList();
        // System.out.println(rstables);
        List<Object> timeAxisList = new ArrayList<>();
        List<Object> totalList = new ArrayList<>();
        List<Object> maxLList = new ArrayList<>();
        rstables.forEach((map) -> {
            timeAxisList.add(map.get("timeAxis"));
            totalList.add(map.get("total"));
            maxLList.add(map.get("maxL"));
        });
        log.info("微震事件月数：【" + timeAxisList.size() + "】条记录");
        resultMap.put("timeAxis", timeAxisList);
        resultMap.put("total", totalList);
        resultMap.put("maxL", maxLList);
        return resultMap;
    }

    /**
     * 读取sqlserver总强震数据表
     *
     * @return
     */
    @PostMapping("/qiangzhentable")
    @ResponseBody
    public TableDataInfo qiangzhentable(@RequestParam Map map) {
        // startPage();
        // rotation();
        List<LinkedHashMap<String, String>> resultList = gsnVibrationEvent.getQiangzhentable();
        // System.out.println(resultList);
        return getDataTable(resultList);
        // return resultList;
    }
    // public static void main(String[] args) {
    // }
}