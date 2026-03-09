package com.data.web.controller.longyangxia;

import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.common.core.page.TableDataInfo;
import com.data.common.utils.StringUtils;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 龙羊峡首页监控
 *
 * @author Liu Haochen
 * @date 2021/11/2 11:32
 */
@Controller
@RequestMapping("/longyangxia/monitor")
public class LyxMonitorController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(LyxMonitorController.class);

    // private String prefix = "/longyangxia/monitor";
    @Autowired
    private LyxMonitorService lyxMonitorService;
    @Autowired
    private LyxFileStaticConfig lyxFileStaticConfig;
    @Autowired
    private Environment env;

    /**
     * 左侧菜单读取文件
     *
     * @return
     */
    @ResponseBody
    @PostMapping("/leftprojectlist")
    public Map<String, List<String>> leftlistexcel() {
        Map<String, List<String>> map = new HashMap<>();
        List<String> txtLineList = new ArrayList<>();
        List<String> topticLineList = new ArrayList<>();
        String fileName = lyxFileStaticConfig.resource_path + lyxFileStaticConfig.web_resource_path;
        try {
            File file = new File(fileName);
            // if (file.exists()) {
            List<String> fileLineList = FileUtils.readLines(file, "GBK");
            fileLineList.forEach((value) -> {
                System.out.println(value);
                if (StringUtils.contains(value, "|")) {
                    // 截取“|”之前的值
                    String projectName = StringUtils.substringBefore(value, "|");
                    txtLineList.add(projectName);
                    // 截取双竖杠之间的值
                    String topicName = StringUtils.substringBetween(value, "|", "|");
                    topticLineList.add(topicName);
                    System.out.println(projectName + ":" + topicName);

                }
            });
            map.put("measuringpoint", txtLineList);
            map.put("topicname", topticLineList);
            log.info("项目名：" + txtLineList.get(0) + "共计【" + txtLineList.size() + "】个监测点！");

        } catch (Exception e) {
            log.error("左侧监测点配置读取失败！", e);
        }
        return map;
    }

    /**
     * 轮播图文件读取
     *
     * @return
     */
    @ResponseBody
    @PostMapping("/rotation")
    public List<String> rotation(HttpServletRequest request, ModelMap map) {
        List<String> resultList = lyxMonitorService.rotation();
        // this.getRequest().setAttribute("carousels",resultList);
        return resultList;
    }

    /**
     * 配置参数读取
     *
     * @return
     */
    @ResponseBody
    @PostMapping("/config")
    public AjaxResult config() {
        AjaxResult res = AjaxResult.success();
        res.put("mqtt_ip", env.getProperty("mqtt_ip"));
        res.put("mqtt_username", env.getProperty("mqtt_username"));
        res.put("mqtt_password", env.getProperty("mqtt_password"));
        res.put("mqtt_port", env.getProperty("mqtt_port"));
        res.put("mqtt_client_id", env.getProperty("mqtt_client_id"));
        // this.getRequest().setAttribute("carousels",resultList);
        return res;
    }

    /**
     * 读取sqlserver总强震数据表
     *
     * @return
     */
    @PostMapping("/qiangzhentable")
    @ResponseBody
    public TableDataInfo qiangzhentable() {
        // startPage();
        // rotation();
        List<Map<String, String>> resultList = lyxMonitorService.getQiangzhentable();
        return getDataTable(resultList);
        // return resultList;
    }
    @PostMapping("/qiangzhentable/banner")
    @ResponseBody
    public TableDataInfo qiangzhenList() {
        // startPage();
        // rotation();
        List<Map<String, String>> resultList = lyxMonitorService.getQiangzhenListBanner();
        return getDataTable(resultList);
        // return resultList;
    }
    /**
     * 读取mqtt数据表
     *
     * @return
     */
    @ResponseBody
    @RequestMapping("/mqttsocket")
    public List<Map<String, String>> mqttsocket() {
        List<Map<String, String>> resultList = new ArrayList<>();
        resultList.add(null);
        return resultList;
    }
}
