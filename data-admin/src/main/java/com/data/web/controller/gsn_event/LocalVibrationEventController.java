package com.data.web.controller.gsn_event;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSONObject;
import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.common.core.page.TableDataInfo;
import com.data.system.service.impl.GsnLocalVibrationEventService;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.*;

@Controller
@RequestMapping("/system/gsn")
public class LocalVibrationEventController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(LocalVibrationEventController.class);
    // private final IGsnVibrationEvent gsnVibrationEvent;

    @Autowired
    private GsnLocalVibrationEventService sysLocalService;

    public LocalVibrationEventController(GsnLocalVibrationEventService stService) {
        this.sysLocalService = stService;
    }

    // @RequiresPermissions("system:event:view")
    @GetMapping("/custom")
    public String event() {
        // return "event";
        return "custom_gsn";
        // return "g01netfdc_ss/fengjijuzhen";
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
        // gvee.setEventTime(entity.getDate("eventTime"));
        // JSONArray eventLevelRange = entity.getJSONArray("eventLevelRange");
        // // System.out.println("传入参数Time：" + entity.getDate("eventTime"));
        // // System.out.println("传入参数eventLevelRange：" + entity);
        // for (int i = 0; eventLevelRange != null && i < eventLevelRange.size(); i++) {
        //     gvee.setEventLevelRange(eventLevelRange.getDouble(i), i);
        // }
        TableDataInfo tableDataInfo = getDataTable(sysLocalService.getSysCustomLocalGSNData(map));
        // tableDataInfo.setTotal(125);
        return tableDataInfo;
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
        Map<String, List<LinkedHashMap<String, String>>> resultList = sysLocalService.getQiangzhentable(map);
        // System.out.println(resultList);
        // return getDataTable(resultList);
        List res = new ArrayList();
        resultList.forEach((k, v) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("time", k);
            // 找到烈度值级别
            int[] level = {0, 0, 0};
            v.stream().forEach(item -> {
                double intensity = Double.parseDouble(item.get("intensity"));
                if (intensity < 4)
                    level[0] += 1;
                else if (intensity <= 8)
                    level[1] += 1;
                else
                    level[2] += 1;
            });

            row.put("level", ArrayUtil.indexOf(level, ArrayUtil.max(level)) + 1);
            row.put("value", v);
            res.add(row);
        });
        TableDataInfo tableDataInfo = getDataTable(res);
        return tableDataInfo;
    }

    /**
     * 单个测点强震数据表
     *
     * @return
     */
    @PostMapping("/qiangzhentableByOne")
    @ResponseBody
    public TableDataInfo qiangzhentableByOne(@RequestParam Map map) {
        // startPage();
        // rotation();
        List<LinkedHashMap<String, String>> resultList = sysLocalService.getQiangzhentableByOne(map);
        // System.out.println(resultList);
        return getDataTable(resultList);
        // return resultList;
    }

    /**
     * 读取微震信息表数据表
     *
     * @return
     */
    @PostMapping(value = "/microseismiclist")
    @ResponseBody
    public TableDataInfo microseismicList(@RequestParam Map map) {
        // System.out.println(map);
        // JSONObject entity = new JSONObject(map);
        TableDataInfo tableDataInfo = getDataTable(sysLocalService.getMicroseismicListData(map));
        // tableDataInfo.setTotal(125);
        return tableDataInfo;
    }

    /**
     * 读取地震局台网抓取数据的发震时间
     *
     * @return
     */
    @PostMapping(value = "/microshockbytimelist")
    @ResponseBody
    public AjaxResult getMicroShockByGsnVibrationTime(@RequestParam Map map) {
        return AjaxResult.success(sysLocalService.getMicroShockByGsnVibrationTime(map));
    }

    /**
     * 获取历史峰值曲线统计图数据(最近一年)
     *
     * @return
     */
    @PostMapping("/hostoryCurve")
    @ResponseBody
    public AjaxResult getHostoryCurveList(@RequestParam Map paramMap) {
        List<LinkedHashMap<String, Object>> resultMap = sysLocalService.getHostoryCurveListService(paramMap);
        // System.out.println(rstables);
        // List<Object> timeAxisList = new ArrayList<>();
        // List<Object> totalList = new ArrayList<>();
        // List<Object> maxLList = new ArrayList<>();
        // resultMap.forEach((map) -> {
        //     timeAxisList.add(map.get("timeAxis"));
        //     totalList.add(map.get("total"));
        //     maxLList.add(map.get("maxL"));
        // });
        // resultMap.put("timeAxis", timeAxisList);
        // resultMap.put("total", totalList);
        // resultMap.put("maxL", maxLList);
        return AjaxResult.success(resultMap);
    }

    /**
     * 读取强震数据的单条测点文件信息
     *
     * @return
     */
    @PostMapping(value = "/qiangzhenDetail")
    @ResponseBody
    public List<Map<String, Object>> qiangzhenDetail(@RequestParam Map map) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        // System.out.println(map);
        // JSONObject entity = new JSONObject(map);
        String fileName = map.get("file_path").toString();
        File file = new File(fileName);
        if (!file.exists()) {
            log.warn("强震数据文件不存在:" + fileName);
            return resultList;
        }
        // todo 如果地址是文件先取第一个文件；
        // if (file.isDirectory()) {
        // System.out.println(FileUtil.loopFiles(file).size());
        FileUtil.loopFiles(file).forEach(f -> {
            TableDataInfo tableDataInfo = getDataTable(sysLocalService.qiangzhenDetail(map, f));
            // resultList.put("data",tableDataInfo);
            resultList.add(BeanUtil.beanToMap(tableDataInfo));
        });
        // }


        // tableDataInfo.setTotal(125);
        return resultList;
    }

    /**
     * 获取mqtt相关配置
     *
     * @return
     */
    @PostMapping("/mqttsocketconfig")
    @ResponseBody
    public AjaxResult mqttsocketconfig(@RequestParam Map paramMap) {
        Map<String, String> resultList = new HashMap<>();
        resultList.put("mqtt_ip", sysLocalService.getEnv().getProperty("mqtt_ip"));
        resultList.put("mqtt_username", sysLocalService.getEnv().getProperty("mqtt_username"));
        resultList.put("mqtt_password", sysLocalService.getEnv().getProperty("mqtt_password"));
        resultList.put("mqtt_port", sysLocalService.getEnv().getProperty("mqtt_port"));
        resultList.put("qiangzhen_path", sysLocalService.getEnv().getProperty("mqtt_port"));
        AjaxResult.success();
        // resultList.putAll(getResultList(paramMap));
        return AjaxResult.success(resultList);
    }

    /**
     * 获取数据保存路径
     *
     * @return
     */
    @PostMapping("/public_config")
    @ResponseBody
    public AjaxResult getDataSavePath(@RequestParam Map paramMap) {
        Map<String, String> resultList = getResultList(paramMap);

        return AjaxResult.success(resultList);
    }

    /**
     * 读取地震软件参数配置
     *
     * @param paramMap
     * @return
     */
    private Map<String, String> getResultList(Map paramMap) {
        Map<String, String> resultList = new HashMap<>();
        try {
            String DZJC_S1_PARAM_PATH = "C:/结构强震动监测数据接收参数/";
            resultList.put("DZJC_S1_PARAM_PATH", DZJC_S1_PARAM_PATH);

            File file = new File(DZJC_S1_PARAM_PATH + "数据保存路径.txt");
            List<String> txtLineList = FileUtils.readLines(file, "GBK");
            if (file.exists()) {
                String data_save_path = txtLineList.get(0).replaceAll("\\\\", "/");
                resultList.put("data_save_path", data_save_path);
                resultList.put("qiangzhen_table_path", data_save_path + "/qiangzhen.txt");
            }
        } catch (Exception e) {
            log.error("数据保存路径-获取失败！", e);
        }
        return resultList;
    }
}
