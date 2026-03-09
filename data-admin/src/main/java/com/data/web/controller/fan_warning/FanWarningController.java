package com.data.web.controller.fan_warning;

import com.data.bolt.fan.service.FanServiceInf;
import com.data.common.core.controller.BaseController;
import com.data.common.utils.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 龙羊峡首页监控
 *
 * @author Liu Haochen
 * @date 2021/11/2 11:32
 */
@Controller
@RequestMapping("/fan/warning")
public class FanWarningController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(FanWarningController.class);

    private String prefix = "/fan/warningr";
    @Autowired
    private FanWarningService fanWarningService;
    @Autowired
    private FanServiceInf fanService;
    // @GetMapping("")
    // public String faninfo(ModelMap map) {
    //
    //     map.put("plantDataTotalnum", "90");
    //
    //     return  "g01netfdc_ss/fengjijuzhen";
    // }
    @GetMapping()
    public String warningr() {
        // return "event";
        // return "event_v2";
        return "g01netfdc_ss/fengjijuzhen";
    }

    /**
     * 获取叶片、机组、塔筒、法兰盘监测数据
     *
     * @return
     */
    @PostMapping("/listall")
    @ResponseBody
    public Map<String,Object> getFanWaningList() {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        // startPage();
        // rotation();
        Map<String, String[]> idANDstate = new LinkedHashMap();

        // 获取各个表的数据
        Map<String, List<Map<String, Object>>> listMap = fanWarningService.getFanWaningList(idANDstate);
        // 1先装入项目名称
        resultMap.put("project_name", fanWarningService.getProjectName());
        // 2再装入风机编号和状态数据并排序风机编号
        resultMap.put("fanidlist",idANDstate.entrySet());
        //3最后装入组件数据
        resultMap.putAll(listMap);

        return resultMap;




    }

    @PostMapping("/getFanMonitorData")
    @ResponseBody
    public List<List<String>> getFanMonitorData(@RequestParam Map<String, String> map) {
        // System.out.println("参数如下：" + map);
        List<List<String>> list;
        // System.out.println(map);
        int flag = Integer.valueOf(map.get("flag"));

        String tableName = StringUtils.trim(map.get("tableName"));
        String startDate = StringUtils.trim(map.get("startDate"));
        String endDate = StringUtils.trim(map.get("endDate"));
        list = fanWarningService.getFanMonitorData(flag, tableName, startDate, endDate);
        return list;
    }

}
