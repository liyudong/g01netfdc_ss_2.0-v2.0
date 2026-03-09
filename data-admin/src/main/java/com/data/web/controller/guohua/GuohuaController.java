package com.data.web.controller.guohua;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.poi.excel.BigExcelWriter;
import cn.hutool.poi.excel.ExcelUtil;
import com.data.bolt.bean.BoltStatusStatisticBean;
import com.data.bolt.bean.FanExtraData;
import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.device.bean.ChannelStatusBean;
import com.data.bolt.device.service.DeviceService;
import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.FanServiceInf;
import com.data.bolt.fan.service.ICustomerFanService;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.common.enums.DeviceModeEnum;
import com.data.common.handler.db.DbService;
import com.data.common.utils.StringUtils;
import com.data.common.utils.spring.SpringUtils;
import com.data.connector.process.business.service.impl.BoltProcessImpl;
import com.data.system.service.BoltLooseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 螺栓松动监测
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/16 13:33
 **/
@Api("螺栓松动监测")
@Controller
@Slf4j
@RequestMapping("/guohua")
public class GuohuaController extends BaseController {

    @Resource
    BoltLooseService boltLooseService;

    @Resource
    private DeviceService deviceService;
    @Autowired
    private FanServiceInf fanService;
    @Value("${fan_project_name}")
    private String defaultProjectName;

    @ApiOperation("首页")
    @GetMapping(value = "/index")
    public String index() {
        return "bolt/index";
    }

    @GetMapping(value = "/editproject")
    public String editproject() {
        return "bolt/editproject";
    }

    @GetMapping(value = "/editAirblower")
    public String editAirblower() {
        return "bolt/editAirblower";
    }

    @GetMapping(value = "/editFlangeplate")
    public String editFlangeplate() {
        return "bolt/editFlangeplate";
    }


    @Autowired
    private ICustomerProjectService customerProjectService;

    @Autowired
    private ICustomerFanService customerFanService;
    @Autowired
    private ProjectConfigInf projectConfigService;
    @Autowired
    private DbService dbService;

    @Value("${spring.datasource.druid.master.url}")
    private String dataBaseUrl;

    @ResponseBody
    @ApiOperation("获取风机统计监测数据")
    @GetMapping("bolt/getFanStatus")
    public Map<String, Object> getFanStatus(Long fanId, String deviceCode) throws IOException {
        log.info("fanId={},deviceCode={}", fanId, deviceCode);
        Map<String, Object> resultMap = new HashMap<>();
        //获取项目列表
        List<CustomerProject> projectList = customerProjectService.selectAll();
        projectList.sort((a,b)->{
            return a.getId().compareTo(b.getId());
        });
        HashMap<Long, CustomerProject> projectMap = new HashMap<>();
        for (CustomerProject customerProject : projectList) {
            projectMap.put(customerProject.getId(), customerProject);
        }
        BoltStatusStatisticBean statusStatisticBean = new BoltStatusStatisticBean();
        //获取所有采集仪
        DataConfigBean configData = projectConfigService.getConfigBean();
        List<BoltDeviceInstance> deviceList = configData.getDeviceList();
        Map<String, BoltDeviceInstance> deviceInstanceMap = new HashMap<>();
        for (BoltDeviceInstance instance : deviceList) {
            deviceInstanceMap.put(instance.getDeviceCode(), instance);
        }


        List<CustomerFan> fanList = customerFanService.selectCustomerFanList(new CustomerFan());
        fanList.sort((a,b)->{
            return a.getId().compareTo(b.getId());
        });
        Map<Long, CustomerFan> fanMap = new LinkedHashMap<>();
        Map<Long,Map<Long,CustomerFan>> sortLinkedMap = new LinkedHashMap<>();
        fanList.forEach(a -> {
            fanMap.put(a.getId(), a);
            if(sortLinkedMap.get(a.getProId())==null){
                Map<Long,CustomerFan> innerMap = new LinkedHashMap<>();
                innerMap.put(a.getId(),a);
                sortLinkedMap.put(a.getProId(),innerMap);
            }else{
                Map<Long,CustomerFan> innerMap = sortLinkedMap.get(a.getProId());
                innerMap.put(a.getId(),a);
            }
        });
        if(fanId==null&&deviceCode==null){

            List<BoltDeviceInstance> configList = configData.getDeviceList();
            if(configList!=null&&configList.size()>0){
                fanId = configList.get(0).getFanId();
            }


        }
        long proId = fanMap.get(fanId) == null ? 0 : fanMap.get(fanId).getProId();

        String fanName;
        if (fanId != null) {
            //获取风机列表
            List<BoltDeviceInstance> deviceListBelongFan = new ArrayList<>();
            for (BoltDeviceInstance deviceInstance : deviceList) {
                if (deviceInstance.getFanId() == fanId) {
                    deviceListBelongFan.add(deviceInstance);
                }
            }

            Map<String, Map<String, FanExtraData>> conclusionMap = fanService.getFanExtraData();

            fanName = fanMap.get(fanId) == null ? "" : fanMap.get(fanId).getFanName();
            Map<String, FanExtraData> dataMap = conclusionMap.get(projectMap.get(proId).getProName());
            FanExtraData conclusion = dataMap.get(fanName);
            statusStatisticBean.setName(fanName);



            for (BoltDeviceInstance boltDeviceInstance : deviceListBelongFan) {
             String    tableName =   deviceService.getTableName(boltDeviceInstance);

                List<ChannelStatusBean> resultList =  fanService.getChannelStatus(tableName, boltDeviceInstance.getChannelList());
                BoltStatusStatisticBean statistic =  fanService.statisticData(resultList);

                statusStatisticBean.setTotalCount(statusStatisticBean.getTotalCount() + statistic.getTotalCount());

                statusStatisticBean.setOffCount(statusStatisticBean.getOffCount() + statistic.getOffCount());


                statusStatisticBean.setRedCount(statusStatisticBean.getRedCount() + statistic.getRedCount());


                statusStatisticBean.setYellowCount(statusStatisticBean.getYellowCount() + statistic.getYellowCount());


                statusStatisticBean.setGreenCount(statusStatisticBean.getGreenCount() + statistic.getGreenCount());


            }

            if (conclusion != null) {
                resultMap.put("conclusion", conclusion);
            }


        } else if (!StringUtils.isEmpty(deviceCode)) {

            BoltDeviceInstance instance = deviceInstanceMap.get(deviceCode);
            fanName = fanMap.get(instance.getFanId()).getFanName();
            String    tableName =   deviceService.getTableName(instance);
            statusStatisticBean.setName(instance.getChannelName());
            List<ChannelStatusBean> resultList =  fanService.getChannelStatus(tableName, instance.getChannelList());
            BoltStatusStatisticBean statistic =  fanService.statisticData(resultList);

            statusStatisticBean.setTotalCount(statusStatisticBean.getTotalCount() + statistic.getTotalCount());
            statusStatisticBean.setOffCount(statusStatisticBean.getOffCount() + statistic.getOffCount());
            statusStatisticBean.setGreenCount(statusStatisticBean.getGreenCount() + statistic.getGreenCount());
            statusStatisticBean.setRedCount(statusStatisticBean.getRedCount() + statistic.getRedCount());
            statusStatisticBean.setYellowCount(statusStatisticBean.getYellowCount() + statistic.getYellowCount());


            Map<String, Map<String, FanExtraData>> conclusionMap = fanService.getFanExtraData();


            Map<String, FanExtraData> dataMap = conclusionMap.get(projectMap.get( fanMap.get(instance.getFanId()).getProId()).getProName());
            FanExtraData conclusion = dataMap.get(fanName);
            if (conclusion != null) {
                resultMap.put("conclusion", conclusion);
            }
        }


        resultMap.put("statistic", statusStatisticBean);
        return resultMap;
    }

    @ResponseBody
    @ApiOperation("获取螺栓松动监测数据")
    @GetMapping("bolt/getList")
    public Map<String, Object> getBoltList(String deviceCode) {
        long now = System.currentTimeMillis();
        log.info("deviceCode={}", deviceCode);
        Map<String, BoltDeviceInstance> deviceMap = new LinkedHashMap<>();
        try {
            DataConfigBean configData = projectConfigService.getConfigBean();
            List<BoltDeviceInstance> deviceList = configData.getDeviceList();
            deviceList.sort((a,b)->{
                return a.getId()-b.getId();
            });
            for (BoltDeviceInstance device : deviceList) {
                deviceMap.put(device.getDeviceCode(), device);
            }

            if (StringUtils.isEmpty(deviceCode)) {
                if (deviceMap.size() > 0) {
                    deviceCode = deviceList.get(0).getDeviceCode();
                }


            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (deviceMap.size() == 0) {
            return AjaxResult.error("没有采集仪");
        }

     //   log.info("deviceCode={},deviceMap={}", deviceCode, deviceMap);
        BoltDeviceInstance bean = deviceMap.get(deviceCode);

        //获取数据库名
        String tableName = this.tableName(bean);


        List<ChannelConfigBean> channelList = bean.getChannelList();

        List<ChannelStatusBean> resultList =  fanService.getChannelStatus(tableName, channelList);
        resultList.sort((a,b)->{

            return Integer.parseInt(a.getName()) - Integer.parseInt(b.getName());
        });
        List<CustomerFan> fanList = customerFanService.selectCustomerFanList(new CustomerFan());
        Map<String, Object> returnMap = new HashMap<>();
        Map<Long, CustomerFan> fanMap = new HashMap<>();
        fanList.forEach(a -> {
            fanMap.put(a.getId(), a);
        });
        List<CustomerProject> projectList = customerProjectService.selectAll();
        HashMap<Long, CustomerProject> projectMap = new HashMap<>();
        for (CustomerProject customerProject : projectList) {
            projectMap.put(customerProject.getId(), customerProject);
        }
         String fanName = fanMap.get(bean.getFanId()).getFanName();
          Map<String, Map<String, FanExtraData>> conclusionMap = fanService.getFanExtraData();

        long fanProId = fanMap.get(bean.getFanId()).getProId();
        if(projectMap.get(fanProId)!=null){
            if( conclusionMap.get(projectMap.get(fanProId).getProName())!=null){
                returnMap.put("conclusion",conclusionMap.get(projectMap.get(fanProId).getProName()).get(fanName));
            }
        }



        BoltStatusStatisticBean statusStatisticBean = fanService.statisticData(resultList);
        statusStatisticBean.setName(bean.getChannelName());
        returnMap.put("statistic", statusStatisticBean);
        returnMap.put("code", 0);
        returnMap.put("data", resultList);
        returnMap.put("msg", "success");
        returnMap.put("deviceCode", deviceCode);
        returnMap.put("deviceName", bean.getProjectName()+"_"+bean.getFanName()+"_"+bean.getChannelName());

        log.info("总共消耗时间{}", (System.currentTimeMillis() - now) / 1000);
        return returnMap;

    }

    @ResponseBody
    @ApiOperation("获取时间范围内螺栓松动监测数据趋势")
    @PostMapping("bolt/getBoltListByTime")
    public AjaxResult getBoltListByTime(String deviceCode, String name, String channel, String startTime, String endTime) throws SQLException, IOException {
        Map<String, BoltDeviceInstance> deviceMap = new HashMap<>();
        DataConfigBean configData = projectConfigService.getConfigBean();
        List<BoltDeviceInstance> deviceList = configData.getDeviceList();

        for (BoltDeviceInstance device : deviceList) {
            deviceMap.put(device.getDeviceCode(), device);
        }
        BoltDeviceInstance deviceInstance = deviceMap.get(deviceCode);


        name = tableName(deviceInstance);

        Map<String,ChannelConfigBean> channelConfigBeanMap = new HashMap<>();
        List<ChannelConfigBean> channelList = deviceInstance.getChannelList();
        for(ChannelConfigBean channelConfigBean:channelList){
            channelConfigBeanMap.put(channelConfigBean.getAddress()+"",channelConfigBean);
        }
        ChannelConfigBean thisChannel = channelConfigBeanMap.get(channel);
        Map<String, List<Object>> boltTrendMap = boltLooseService.getBoltListByTime(name, thisChannel.getName()+"", startTime, endTime);
        return AjaxResult.success(boltTrendMap);
    }

    /**
     * 获取历史峰值曲线统计图数据(最近一年)
     *
     * @return
     */
    @PostMapping("bolt/hostoryCurve")
    @ResponseBody
    public AjaxResult getHostoryCurveList(@RequestParam Map paramMap) throws IOException {
        Map<String, BoltDeviceInstance> deviceMap = new HashMap<>();
        DataConfigBean configData = projectConfigService.getConfigBean();
        List<BoltDeviceInstance> deviceList = configData.getDeviceList();

        for (BoltDeviceInstance device : deviceList) {
            deviceMap.put(device.getDeviceCode(), device);
        }

        String name = tableName(deviceMap.get(paramMap.get("deviceCode").toString()));


        paramMap.put("table_name", name);
        List<LinkedHashMap<String, Object>> resultMap = boltLooseService.getHostoryCurveByFan(paramMap);
        return AjaxResult.success(resultMap);
    }

    /**
     * 获取历史峰值曲线统计图数据(最近一年)
     *
     * @return
     */
    @PostMapping("bolt/download")
    @ResponseBody
    public void downloadFile(@RequestParam Map paramMap) throws IOException {

        log.info("paramMap={}", paramMap);
        Map<String, BoltDeviceInstance> deviceMap = new HashMap<>();
        DataConfigBean configData = projectConfigService.getConfigBean();
        List<BoltDeviceInstance> deviceList = configData.getDeviceList();

        for (BoltDeviceInstance device : deviceList) {
            deviceMap.put(device.getDeviceCode(), device);
        }

        String name = tableName(deviceMap.get(paramMap.get("deviceCode").toString()));
        paramMap.put("table_name", name);
        List<LinkedHashMap<String, Object>> resultMap = boltLooseService.getHostoryCurveByFan(paramMap);
        String fileName = paramMap.get("table_name").toString();
        fileName += DateUtil.format(DateUtil.date(), "yyyyMMddHHmmss");
        fileName += ".xlsx";
        // 通过工具类创建writer，默认创建xls格式
        BigExcelWriter writer = null;
        ServletOutputStream out = null;
        try {
            writer = ExcelUtil.getBigWriter(fileName);
            // 一次性写出内容，使用默认样式，强制输出标题true
            writer.write(resultMap);
            // out为OutputStream，需要写出到的目标流

            // response为HttpServletResponse对象
            this.getResponse().setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
            // test.xls是弹出下载对话框的文件名，不能为中文，中文请自行编码
            this.getResponse().setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()));
            out = this.getResponse().getOutputStream();
            writer.flush(out, true);
            // 关闭writer，释放内存
            writer.close();
            // 此处记得关闭输出Servlet流
            IoUtil.close(out);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            if (writer != null)
                writer.close();
            if (out != null)
                IoUtil.close(out);
        }
        // return AjaxResult.success(resultMap);
    }

    /**
     * 获取历史峰值曲线统计图数据(最近一年)
     *
     * @return
     */
    @PostMapping("bolt/downloadAllList")
    @ResponseBody
    public void downloadFanAllFile(@RequestParam Map paramMap) throws IOException {


        // 所有风机的源表excel文件压缩成压缩包并下载
        ServletOutputStream out = null;
        // 通过工具类创建writer，默认创建xls格式
        BigExcelWriter writer = null;
        this.getResponse().setContentType("application/zip");
        // 全部风机数组
        String fileNames = paramMap.get("table_names").toString();
        String[] fileNamesArr = fileNames.split(",");
        String projectName = fileNamesArr[0].split("_")[0];
        String zipName = projectName + "_";
        zipName += DateUtil.format(DateUtil.date(), "yyyyMMddHHmmss");
        zipName += ".zip";
        try {
            this.getResponse().setHeader("Content-Disposition", "attachment;fileName=" + URLEncoder.encode(zipName, "UTF-8"));
            out = this.getResponse().getOutputStream();
        } catch (Exception e) {
            e.printStackTrace();
        }
        ZipOutputStream zipOutputStream = new ZipOutputStream(out);


        try {
            for (int i = 0; i < fileNamesArr.length; i++) {
                String fileName = fileNamesArr[i];
                HashMap<String, String> myMap = new HashMap<>();
                myMap.put("table_name", fileName);
                List<Map<String, Object>> resultMap = dbService.executeSql("select * from " + "["+fileName+"]" + " order by 时间 desc", null, true);

                fileName += "_All_";
                fileName += DateUtil.format(DateUtil.date(), "yyyyMMddHHmmss");
                fileName += ".xlsx";

                writer = ExcelUtil.getBigWriter(fileName);
                // 一次性写出内容，使用默认样式，强制输出标题true
                writer.write(resultMap);
                // 打压缩包
                ZipEntry zipEntry = new ZipEntry(fileName);
                zipOutputStream.putNextEntry(zipEntry);
                writer.flush(zipOutputStream, false);
                // 关闭writer，释放内存
                writer.close();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {

            if (zipOutputStream != null)
                IoUtil.close(zipOutputStream);
        }

    }



    @ResponseBody
    @ApiOperation("重置螺栓松动角度")
    @GetMapping("bolt/reset")
    public AjaxResult reset(String deviceCode, Long address) {
        log.info("bolt/reset address={}",address);
        try{

            SpringUtils.getBean(BoltProcessImpl.class).boltDataInit(deviceCode, address);
        }catch (Exception e){
            e.printStackTrace();
        }

        return AjaxResult.success();
    }

    private String tableName(BoltDeviceInstance bean) {



       return deviceService.getTableName(bean);
    }


}
