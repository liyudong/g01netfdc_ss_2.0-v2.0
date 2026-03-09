package com.data.module.fan.controller;

import com.data.AdminGlobal;
import com.data.bolt.bean.BoltStatusStatisticBean;
import com.data.bolt.bean.FanExtraData;
import com.data.bolt.bean.ProjectViewStatistic;
import com.data.bolt.device.bean.ChannelStatusBean;
import com.data.bolt.fan.bean.FanPartDesc;
import com.data.bolt.fan.bean.FanViewStatistic;
import com.data.bolt.fan.service.FanServiceInf;
import com.data.common.bean.common.OperationResult;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ConclusionBean;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.common.core.page.TableDataInfo;
import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.ICustomerFanService;


import com.data.task.AppTask;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;

/**
 * 风机Controller
 *
 * @author ruoyi
 * @date 2023-10-13
 */
@Controller
@RequestMapping("/bolt/fan")
@Slf4j
public class CustomerFanController extends BaseController {
    private String prefix = "bolt/fan";

    @Autowired
    private ICustomerFanService customerFanService;
    @Autowired
    private ICustomerProjectService customerProjectService;
    @Resource
    private ProjectConfigInf projectConfigService;
    @Resource
    private AppTask appTask;
    @Autowired
    private FanServiceInf fanService;
    @Value("${fan_project_name}")
    private String defaultProjectName;
    @Autowired
    private FanServiceInf deviceFanService;

    /**
     * 查询风机列表
     */

    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CustomerFan customerFan) {
        startPage();
        List<CustomerFan> list = customerFanService.selectCustomerFanList(customerFan);

        Map<Long, CustomerProject> projectMap = createProjectMap();
        for (CustomerFan fan : list) {
            fan.setProjectName(projectMap.get(fan.getProId()) == null ? "" : projectMap.get(fan.getProId()).getProName());
        }
        return getDataTable(list);
    }


    /**
     * 新增保存风机
     */

    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Valid CustomerFan customerFan) {
        try {
            String validResult = customerFanService.validateFan(customerFan);
            if (!validResult.isEmpty()) {
                return AjaxResult.error(validResult);
            }
            int flag = customerFanService.insertCustomerFan(customerFan);
            return toAjax(flag);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return AjaxResult.error();
    }


    /**
     * 修改保存风机
     */

    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Valid CustomerFan customerFan) {
        String validResult = customerFanService.validateFan(customerFan);
        if (!validResult.isEmpty()) {
            return AjaxResult.error(validResult);
        }
        return toAjax(customerFanService.updateCustomerFan(customerFan));
    }

    @GetMapping("/add")
    public String add(ModelMap mmap) {
        //项目列表
        List<CustomerProject> list = customerProjectService.selectAll();
        mmap.put("projectList", list);
        return prefix + "/add";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap) {
        CustomerFan fan = customerFanService.selectCustomerFanById(id);
        //项目列表
        List<CustomerProject> list = customerProjectService.selectAll();
        mmap.put("projectList", list);
        if (fan == null) {

            mmap.put("fan", fan);
        } else {
            mmap.put("fan", fan);
        }

        return prefix + "/edit";
    }

    /**
     * 删除风机
     */

    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids) {
        log.info("用户删除测点信息{}", ids);
        try {
            DataConfigBean deviceConfig = projectConfigService.getConfigBean();
            List<BoltDeviceInstance> deviceList = deviceConfig.getDeviceList();
            Map<Long, List<BoltDeviceInstance>> fanDeviceMap = new HashMap<>();
            for (BoltDeviceInstance instance : deviceList) {
                if (fanDeviceMap.get(instance.getFanId()) == null) {
                    List<BoltDeviceInstance> innerList = new ArrayList<>();
                    innerList.add(instance);
                    fanDeviceMap.put(instance.getFanId(), innerList);
                } else {
                    List<BoltDeviceInstance> innerList = fanDeviceMap.get(instance.getFanId());
                    innerList.add(instance);
                }
            }
            StringBuilder stringBuilder = new StringBuilder();
            String[] idGroup = ids.split(",");
            for (String id : idGroup) {

                if (fanDeviceMap.get(Long.parseLong(id)) != null) {
                    List<BoltDeviceInstance> innerList = fanDeviceMap.get(Long.parseLong(id));
                    for (BoltDeviceInstance instance : innerList) {
                        stringBuilder.append("采集仪:").append(instance.getChannelName()).append("引用").append("\n");
                    }
                }
            }
            if (!stringBuilder.toString().isEmpty()) {
                return AjaxResult.error(stringBuilder.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return toAjax(customerFanService.deleteCustomerFanByIds(ids));
    }

    @PostMapping("/detail/{id}")
    public AjaxResult detail(@PathVariable long id) {


        return AjaxResult.success(customerFanService.selectCustomerFanById(id));
    }

    private Map<Long, CustomerProject> createProjectMap() {
        List<CustomerProject> projectList = customerProjectService.selectAll();
        Map<Long, CustomerProject> projectMap = new HashMap<>();
        for (CustomerProject project : projectList) {
            projectMap.put(project.getId(), project);
        }
        return projectMap;
    }

    @PostMapping("/tree")
    @ResponseBody
    public AjaxResult tree() {

        appTask.fanTreeNodeTask();

        return AjaxResult.success(AdminGlobal.dataMap.get(AdminGlobal.fan_tree));
    }

    @GetMapping("/statistic")
    public String fanView(ModelMap mmap) {
        ProjectViewStatistic projectViewStatistic = new ProjectViewStatistic();


        //所有风机的描述信息
        Map<String, Map<String, FanExtraData>> extMap = fanService.getFanExtraData();
        //默认项目下的风机额外信息
        Map<String, FanExtraData> fanExtMap = extMap.get(defaultProjectName);
        //获取本系统中风机信息
        List<CustomerFan> fanList = customerFanService.selectCustomerFanList(new CustomerFan());

        Map<String, CustomerFan> fanKeyIsNameMap = new HashMap<>();
        Map<Long, CustomerFan> fanKeyIsIdMap = new HashMap<>();
        fanList.forEach(a -> {
            fanKeyIsNameMap.put(a.getFanName(), a);
            fanKeyIsIdMap.put(a.getId(), a);
        });
        //查询风机下的螺栓状态
        try {
            DataConfigBean config = projectConfigService.getConfigBean();
            List<BoltDeviceInstance> deviceList = config.getDeviceList();
            for (int i = 0; i < deviceList.size(); i++) {
                BoltDeviceInstance device = deviceList.get(i);
                CustomerFan f = fanKeyIsIdMap.get(device.getFanId());
                if(f==null){
                    continue;
                }
                List<ChannelStatusBean> resultList = deviceFanService.getChannelStatus(defaultProjectName + "_" + f.getFanName() + "_" + device.getChannelName(), device.getChannelList());
                BoltStatusStatisticBean statistic = deviceFanService.statisticData(resultList);
                f.setBoltCount(f.getBoltCount() + statistic.getTotalCount());
                f.setBoltWarnCount(f.getBoltWarnCount() + statistic.getYellowCount() + statistic.getRedCount());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        //统计项目下的螺栓信息
        fanKeyIsIdMap.forEach((a, b) -> {
            projectViewStatistic.setBoltTotalCount(projectViewStatistic.getBoltTotalCount() + b.getBoltCount());
            projectViewStatistic.setBoltWarnCount(projectViewStatistic.getBoltWarnCount() + b.getBoltWarnCount());
        });


       // Map<String, FanViewStatistic> fanViewExtStatisticMap = new LinkedHashMap<>();

        if(fanExtMap!=null){
            fanExtMap.forEach((k, v) -> {
                FanViewStatistic fanViewStatistic = new FanViewStatistic();
                projectViewStatistic.getFanStatisticList().add(fanViewStatistic);
               // fanViewExtStatisticMap.put(k, fanViewStatistic);
                fanViewStatistic.setName(k);
                fanViewStatistic.setIcon("/img/fan.gif");
                fanViewStatistic.setStatus("normal");

                //叶片信息
                ConclusionBean leaf = v.getLeafConclusion();
                if (leaf != null) {
                    FanPartDesc desc = new FanPartDesc();
                    projectViewStatistic.setLeafTotalCount(projectViewStatistic.getLeafTotalCount() + 1);
                    desc.setName("叶片");
                    desc.setDesc(leaf.getDesc().replaceAll("\n", "<br>"));
                    if (leaf.getStatus().equals("警告")) {
                        projectViewStatistic.setLeafWarnCount(projectViewStatistic.getLeafWarnCount() + 1);
                        desc.setDescColor("#f00");
                        fanViewStatistic.setStatus("warn");
                    } else {
                        desc.setDescColor("#1b7e01");
                    }
                    fanViewStatistic.setLeaf(desc);
                }
                //机组信息
                ConclusionBean unit = v.getUnitConclusion();
                if (unit != null) {
                    FanPartDesc desc = new FanPartDesc();
                    projectViewStatistic.setUnitTotalCount(projectViewStatistic.getUnitTotalCount() + 1);
                    desc.setName("机组");
                    desc.setDesc(unit.getDesc().replaceAll("\n", "<br>"));
                    if (unit.getStatus().equals("警告")) {
                        projectViewStatistic.setUnitWarnCount(projectViewStatistic.getUnitWarnCount() + 1);
                        desc.setDescColor("#f00");
                        fanViewStatistic.setStatus("warn");
                    } else {
                        desc.setDescColor("#1b7e01");
                    }
                    fanViewStatistic.setUnit(desc);
                }

                //法兰盘
                ConclusionBean deviceHandWare = v.getDeviceConclusion();
                if (deviceHandWare != null) {
                    FanPartDesc desc = new FanPartDesc();
                    projectViewStatistic.setDeviceHardwareTotalCount(projectViewStatistic.getDeviceHardwareTotalCount() + 1);
                    desc.setName("法兰盘");
                    desc.setDesc(deviceHandWare.getDesc().replaceAll("\n", "</br>"));
                    if (deviceHandWare.getStatus().equals("警告")) {
                        projectViewStatistic.setDeviceHardwareWarnCount(projectViewStatistic.getDeviceHardwareWarnCount() + 1);
                        desc.setDescColor("#f00");
                        fanViewStatistic.setStatus("warn");
                    } else {
                        desc.setDescColor("#1b7e01");
                    }
                    fanViewStatistic.setDeviceHardware(desc);
                }
                //基础构件
                ConclusionBean base = v.getBaseConclusion();
                if (base != null) {
                    FanPartDesc desc = new FanPartDesc();
                    projectViewStatistic.setBaseTotalCount(projectViewStatistic.getBaseTotalCount() + 1);
                    desc.setName("基础和塔筒");
                    desc.setDesc(deviceHandWare.getDesc().replaceAll("\n", "<br>"));
                    if (deviceHandWare.getStatus().equals("警告")) {
                        projectViewStatistic.setBaseWarnCount(projectViewStatistic.getBaseWarnCount() + 1);
                        desc.setDescColor("#f00");
                        fanViewStatistic.setStatus("warn");
                    } else {
                        desc.setDescColor("#1b7e01");
                    }
                    fanViewStatistic.setBase(desc);
                }
                //处理采集仪描述信息
                //此风机下的采集仪

                CustomerFan fan = fanKeyIsNameMap.get(k);

                if(fan!=null){
                    BoltStatusStatisticBean statisticBean = new BoltStatusStatisticBean();
                    statisticBean.setBoltCount(fan.getBoltCount());
                    statisticBean.setBoltWarnCount(fan.getBoltWarnCount());
                    fanViewStatistic.setStatisticBean(statisticBean);
                }else{
                    BoltStatusStatisticBean statisticBean = new BoltStatusStatisticBean();
                    statisticBean.setBoltCount(0);
                    statisticBean.setBoltWarnCount(0);
                    fanViewStatistic.setStatisticBean(statisticBean);
                }



            });
        }

        fanKeyIsIdMap.forEach((k,v)->{
            if(fanExtMap==null){
                FanViewStatistic fanViewStatistic = new FanViewStatistic();
                projectViewStatistic.getFanStatisticList().add(fanViewStatistic);
                fanViewStatistic.setName(v.getFanName());
                fanViewStatistic.setIcon("/img/fan.gif");
                fanViewStatistic.setStatus("normal");
                BoltStatusStatisticBean statisticBean = new BoltStatusStatisticBean();
                statisticBean.setBoltCount(v.getBoltCount());
                statisticBean.setBoltWarnCount(v.getBoltWarnCount());
                fanViewStatistic.setStatisticBean(statisticBean);

            }else{
                if(fanExtMap.get(v.getFanName())==null){
                    FanViewStatistic fanViewStatistic = new FanViewStatistic();
                    projectViewStatistic.getFanStatisticList().add(fanViewStatistic);
                    fanViewStatistic.setName(v.getFanName());
                    fanViewStatistic.setIcon("/img/fan.gif");
                    fanViewStatistic.setStatus("normal");
                    BoltStatusStatisticBean statisticBean = new BoltStatusStatisticBean();
                    statisticBean.setBoltCount(v.getBoltCount());
                    statisticBean.setBoltWarnCount(v.getBoltWarnCount());
                    fanViewStatistic.setStatisticBean(statisticBean);
                }
            }
        });


        mmap.put("data", projectViewStatistic);
        return "g01netfdc_ss/fengjijuzhen.html";
    }
    @ResponseBody
    @RequestMapping("/selectFanByProId")
    public OperationResult<List<CustomerFan>> selectFanByProjectId(Long proId){
        CustomerFan fan = new CustomerFan();
        fan.setProId(proId);
        return OperationResult.success( customerFanService.selectCustomerFanList(fan));

    }
}
