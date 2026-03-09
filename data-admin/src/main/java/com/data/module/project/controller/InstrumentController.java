package com.data.module.project.controller;


import com.data.bolt.vibration.bean.StructuralConfigBean;
import com.data.bolt.vibration.service.IStructuralService;
import com.data.common.bean.common.OperationResult;
import com.data.common.bean.device.bolt.BoltDeviceInstance;
import com.data.common.bean.device.bolt.ChannelConfigBean;
import com.data.common.bean.device.bolt.DataConfigBean;
import com.data.common.bean.device.bolt.ProductTypeBean;
import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.common.core.page.TableDataInfo;
import com.data.common.enums.DeviceHandleClassTypeEnum;
import com.data.common.utils.StringUtils;

import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.device.domain.DeviceBaseBean;
import com.data.bolt.device.service.ProjectConfigInf;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.ICustomerFanService;

import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;

/**
 * 前端接口
 *
 * @author liyudong
 */
@Api("采集仪参数设置")
@Controller
@RequestMapping("/bolt/config")

@Slf4j
public class InstrumentController extends BaseController {
    private String prefix = "bolt/flangeplate";
    @Resource
    private ProjectConfigInf projectConfigService;

    @Autowired
    private ICustomerFanService customerFanService;
    @Autowired
    private ICustomerProjectService customerProjectService;
    @Autowired
    private IStructuralService structService;

    /**
     * 获取所有配置
     *
     * @return AjaxResult
     */
    @GetMapping("/getAll")
    public AjaxResult getAllConfig() {

        log.info("{}", "接收到用户请求所有配置文件");
        try {
            DataConfigBean dataBeanConfig = projectConfigService.getConfigBean();
            return AjaxResult.success(dataBeanConfig);
        } catch (Exception e) {
            log.error("发生错我{}", e.getMessage());
        }

        return AjaxResult.error("无法获取配置文件");
    }

    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(DeviceBaseBean configBean) {

        TableDataInfo tableDataInfo = new TableDataInfo();
        try {
            DataConfigBean dataBeanConfig = projectConfigService.getConfigBean();
            List<BoltDeviceInstance> deviceList = dataBeanConfig.getDeviceList();
            int total = deviceList.size();
            deviceList.sort((a, b) -> {
                return new Integer(a.getId()).compareTo(new Integer(b.getId()));
            });
            tableDataInfo.setTotal(total);

            int pageSize = Integer.parseInt(configBean.getPageSize() == null ? "10" :configBean.getPageSize().toString());

            int pageNum = Integer.parseInt(configBean.getPageNum() == null ? "1" : configBean.getPageNum().toString());

            int start = (pageNum - 1) * pageSize;
            int end = (pageNum - 1) * pageSize + pageSize;
            if (end > total - 1) {
                end = total;
            }
            if (start > total - 1) {
                start = Math.max(total - 1, 0);
            }
            List<BoltDeviceInstance> searchResultList = new ArrayList<>();
            if (StringUtils.isEmpty(configBean.getChannelName())) {
                searchResultList.addAll(deviceList);
            } else {
                for (BoltDeviceInstance config : deviceList) {
                    if (config.getChannelName().indexOf(configBean.getChannelName()) >= 0) {
                        searchResultList.add(config);
                    }
                }
            }
            CustomerFan fan = new CustomerFan();
            List<CustomerFan> fanList = customerFanService.selectCustomerFanList(fan);
            Map<Long, CustomerFan> fanMap = new HashMap<>();
            for (CustomerFan f : fanList) {
                fanMap.put(f.getId(), f);
            }
            List<CustomerProject> projectList = customerProjectService.selectAll();
            Map<String,CustomerProject> projectMap = new HashMap<>();
            projectList.forEach(a->{
                projectMap.put(a.getProCode(),a);
            });
            List<BoltDeviceInstance> subList = searchResultList.subList(start, end);
            List<DeviceBaseBean> instrumentBeanList = new ArrayList<>();
            for (BoltDeviceInstance bean : subList) {
                DeviceBaseBean instrumentBean = new DeviceBaseBean();
                instrumentBeanList.add(instrumentBean);

                instrumentBean.setId(bean.getId());
                instrumentBean.setChannelName(bean.getChannelName());
                instrumentBean.setProjectCode(bean.getProjectCode());
                instrumentBean.setDeviceCode(bean.getDeviceCode());
                instrumentBean.setProjectName(projectMap.get(bean.getProjectCode())==null?"":projectMap.get(bean.getProjectCode()).getProName());
                instrumentBean.setFanName(fanMap.get((long) bean.getFanId()) == null ? "" : fanMap.get((long) bean.getFanId()).getFanName());
                instrumentBean.setIp(bean.getIp());
                instrumentBean.setPort(bean.getPort());
                instrumentBean.setMode(bean.getMode());
                instrumentBean.setInterval(bean.getInterval());
            }
            tableDataInfo.setRows(instrumentBeanList);

        } catch (Exception e) {
            log.error("发生错误{}", e.getMessage());
            e.printStackTrace();
        }

        return tableDataInfo;
    }

    /**
     * 获取产品类型列表
     *
     * @return AjaxResult
     */
    @GetMapping("/product/type/list")

    @ResponseBody
    public AjaxResult getProductTypeList() {
        try {
            return AjaxResult.success(projectConfigService.getProductList());

        } catch (Exception e) {
            log.error("{}", e.getMessage());
        }
        return AjaxResult.error("无法获取产品类型列表");
    }

    @PostMapping("/projectCode")
    @ResponseBody
    public AjaxResult getConfigByProjectCode(@RequestBody DataConfigBean config) {
        try {
            List<BoltDeviceInstance> result = projectConfigService.getProjectConfig(config.getProjectCode());
            return AjaxResult.success(result);
        } catch (Exception e) {
            log.error("{}", e.getMessage());
        }

        return AjaxResult.error("无法获取项目配置文件列表");
    }

    @PostMapping("/save")
    @ResponseBody
    public AjaxResult saveDataConfig(@RequestBody DataConfigBean config) {
        try {

            //验证

            projectConfigService.saveProjectDeviceConfig(config.getProjectCode(), config.getDeviceList());


            return AjaxResult.success();
        } catch (Exception e) {
            log.error("{}", e.getMessage());
        }
        return AjaxResult.error("保存文件失败");
    }

    @PostMapping("/removeLimitProjectCode")
    @ResponseBody
    public AjaxResult removeDataConfigLimitProjectCode(@RequestBody DataConfigBean config) {
        try {
            if (StringUtils.isEmpty(config.getProjectCode())) {
                return AjaxResult.error("项目编号不能为空");
            }
            projectConfigService.removeProjectDeviceConfig(config.getProjectCode());


            return AjaxResult.success();
        } catch (Exception e) {
            log.error("{}", e.getMessage());
        }

        return AjaxResult.error("保存文件失败");
    }

    @GetMapping("/getProductList")
    @ResponseBody
    public AjaxResult getProductList() {
        try {
            return AjaxResult.success(projectConfigService.getProductList());
        } catch (Exception e) {
            log.error("{}", e.getMessage());
        }
        return AjaxResult.error("获取产品列表失败");
    }

    @GetMapping("/add")
    public String add(ModelMap mmap) {
        try {
            //项目列表
            List<CustomerProject> projectList = customerProjectService.selectAll();

            //产品列表
            List<ProductTypeBean> productList = projectConfigService.getProductList();
            mmap.put("projectList", projectList);

            mmap.put("productList", productList);
        } catch (Exception e) {
            e.printStackTrace();
        }


        return prefix + "/add";
    }

    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Valid DeviceBaseBean instrumentBean) {
        log.info("增加/修改一个测点{},id={}", instrumentBean.getChannelName(), instrumentBean.getId());
        if(!StringUtils.validateSpecialChar(instrumentBean.getChannelName())){
            return AjaxResult.error("只能为大小写字母,数字和汉字");
        }


        //地址数组
        Integer[] address = instrumentBean.getAddress();
        if(address==null||address.length==0){
            return AjaxResult.error("必须输入至少一个螺栓");
        }
        if (instrumentBean.getId() == null) {
            instrumentBean.setId((int)System.currentTimeMillis());
        }
        //名称数组
        Integer[] name = instrumentBean.getName();
        //类型数组
        String[] type = instrumentBean.getType();
        //初始化参数
        int[] initial = instrumentBean.getInitial();
        int[] complementFlag = instrumentBean.getComplementFlag();
        String[] unit = instrumentBean.getUnit();
        List<ChannelConfigBean> beanList = new ArrayList<>();
       // Map<Integer,Integer> addressMap = new HashMap<>();
        Set<Integer> addressSet = new HashSet<>();
        Set<Integer> nameSet = new HashSet<>();

        for (int i = 0; i < address.length; i++) {
            ChannelConfigBean bean = new ChannelConfigBean();
            bean.setIn(4);
            bean.setTo(5);
            if(address[i]==null){
                return AjaxResult.error("第"+(i+1)+"地址："+address[i]+"为空");
            }
            if(addressSet.contains(address[i])){
                return AjaxResult.error("地址："+address[i]+"重复");
            }
            if(name[i]==null){
                return AjaxResult.error("第"+(i+1)+"通道位置："+address[i]+"为空");
            }
            if(nameSet.contains(name[i])){
                return AjaxResult.error("通道位置："+address[i]+"重复");
            }
            addressSet.add(address[i]);
            nameSet.add(name[i]);
            bean.setAddress(address[i]);
            bean.setType(Integer.parseInt(type[i]));
            bean.setName(name[i]);
            bean.setInitial(initial[i]);
            bean.setComplementFlag(complementFlag[i]);
            bean.setUnit(unit[i]);
            beanList.add(bean);
        }
        instrumentBean.setChannelList(beanList);
        CustomerProject project = customerProjectService.selectCustomerProjectById(instrumentBean.getProjectId());
        CustomerFan fan = customerFanService.selectCustomerFanById((long) instrumentBean.getFanId());
        try {
            //获取当前配置文件中所有设备配置
            DataConfigBean dataBeanConfig = projectConfigService.getConfigBean();

            BoltDeviceInstance deviceConfigBean = new BoltDeviceInstance();
            deviceConfigBean.setFanId(instrumentBean.getFanId());
            deviceConfigBean.setId(instrumentBean.getId());
            deviceConfigBean.setFanName(fan.getFanName());
            deviceConfigBean.setMode(instrumentBean.getMode());
            deviceConfigBean.setChannelList(instrumentBean.getChannelList());
            deviceConfigBean.setIp(instrumentBean.getIp());
            deviceConfigBean.setPort(instrumentBean.getPort());
            deviceConfigBean.setInterval(instrumentBean.getInterval());
            deviceConfigBean.setChannelName(instrumentBean.getChannelName());
            deviceConfigBean.setDeviceCode(instrumentBean.getDeviceCode());
            deviceConfigBean.setProjectCode(project.getProCode());
            deviceConfigBean.setProjectName(project.getProName());
            //固定螺栓处理
            deviceConfigBean.setHandleClass(DeviceHandleClassTypeEnum.BOLT_HANDLE.name());


            Map<Integer, BoltDeviceInstance> deviceConfigBeanMap = new HashMap<>();
            Map<String, BoltDeviceInstance> deviceCodeMap = new HashMap<>();
            Map<String,BoltDeviceInstance> ipDeviceMap = new HashMap<>();
            for (BoltDeviceInstance bean : dataBeanConfig.getDeviceList()) {
                deviceConfigBeanMap.put(bean.getId(), bean);
                deviceCodeMap.put(bean.getDeviceCode(),bean);
                ipDeviceMap.put(bean.getIp()+bean.getPort(),bean);
            }

            //检查采集仪编码是否重复

            if(deviceCodeMap.get(instrumentBean.getDeviceCode())!=null&&instrumentBean.getId()==null){
                return AjaxResult.error("编码重复");
            }

            if(instrumentBean.getId()!=null){
                if(deviceCodeMap.get(instrumentBean.getDeviceCode())!=null){
                    if(deviceCodeMap.get(instrumentBean.getDeviceCode()).getId()!=instrumentBean.getId()){
                        return AjaxResult.error("编码重复");
                    }
                }
            }
            //检查IP是否重复
            if(instrumentBean.getId()==null){
                if(ipDeviceMap.get(instrumentBean.getIp()+instrumentBean.getPort())!=null){
                    return AjaxResult.error("IP+PORT重复");
                }
            }else{
                if(ipDeviceMap.get(instrumentBean.getIp()+instrumentBean.getPort())!=null&&instrumentBean.getId()!=ipDeviceMap.get(instrumentBean.getIp()+instrumentBean.getPort()).getId()){
                    return AjaxResult.error("IP+PORT重复");
                }
            }

            deviceConfigBeanMap.remove(instrumentBean.getId());
            deviceConfigBeanMap.put(instrumentBean.getId(), deviceConfigBean);

            dataBeanConfig.getDeviceList().clear();
            deviceConfigBeanMap.forEach((k,v)->{
                dataBeanConfig.getDeviceList().add(v);
            });
            dataBeanConfig.getDeviceList().sort((a,b)->{
                return a.getId()-b.getId();
            });
            projectConfigService.writeDataConfig(dataBeanConfig);
            return AjaxResult.success("操作成功");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return AjaxResult.error("操作失败");

    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap) {
        try {
            //项目列表
            List<CustomerProject> projectList = customerProjectService.selectAll();

            //风机列表
            List<CustomerFan> fanList = customerFanService.selectCustomerFanList(new CustomerFan());

            //产品列表
            List<ProductTypeBean> productList = projectConfigService.getProductList();

            //获取所有配置文件
            DataConfigBean dataBeanConfig = projectConfigService.getConfigBean();

            //定义一个放置对应ID的device对象
            BoltDeviceInstance deviceConfigBean  = null;
            Map<Long, BoltDeviceInstance> deviceConfigBeanMap = new HashMap<>();
            Map<String, BoltDeviceInstance> deviceCodeMap = new HashMap<>();
            for (BoltDeviceInstance bean : dataBeanConfig.getDeviceList()) {
                deviceConfigBeanMap.put((long)bean.getId(), bean);
                deviceCodeMap.put(bean.getDeviceCode(),bean);
            }
            if (deviceConfigBeanMap.get(id) == null) {
                deviceConfigBean = new BoltDeviceInstance();
            }else{
                deviceConfigBean = deviceConfigBeanMap.get(id);
            }

            List<ChannelConfigBean> channelList = deviceConfigBean.getChannelList();
            if (channelList != null && channelList.size() > 0) {
                for (int i = 0; i < channelList.size(); i++) {
                    channelList.get(i).setIndex(i);
                }
            } else {
                deviceConfigBean.setChannelList(new ArrayList<>());
            }
            mmap.put("bean", deviceConfigBean);
            mmap.put("projectList", projectList);
            mmap.put("fanList", fanList);
            mmap.put("productList", productList);


        } catch (Exception e) {
            e.printStackTrace();
        }

        return prefix + "/edit";
    }

    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Valid DeviceBaseBean instrumentBean) {

        return addSave(instrumentBean);
    }
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids) {
        log.info("用户删除测点信息{}",ids);
        try{
            DataConfigBean dataBeanConfig = projectConfigService.getConfigBean();
            Map<Integer, BoltDeviceInstance> deviceConfigBeanMap = new HashMap<>();
            for (BoltDeviceInstance bean : dataBeanConfig.getDeviceList()) {
                deviceConfigBeanMap.put(bean.getId(), bean);
            }
            String[] idGroup = ids.split(",");
            for(String id:idGroup){
                deviceConfigBeanMap.remove(Integer.parseInt(id));
            }
            dataBeanConfig.getDeviceList().clear();
            deviceConfigBeanMap.forEach((k,v)->{
                dataBeanConfig.getDeviceList().add(v);
            });
            projectConfigService.writeDataConfig(dataBeanConfig);
            return AjaxResult.success("操作成功");
        }catch (Exception e){
            e.printStackTrace();
        }
        return AjaxResult.error("操作失败");
    }
    @GetMapping("/syn")
    @ResponseBody
    public OperationResult<String> synLocalData(){

        StructuralConfigBean config = structService.readFromFile();
        if(config==null){
            return  OperationResult.error("没有数据需要同步");
        }
       return  structService.synchronizeProject(config);
    }
}
