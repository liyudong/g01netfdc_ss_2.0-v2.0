package com.data.web.controller.qiangzhen;

import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.system.domain.QiangzhenDevice;
import com.data.system.domain.QiangzhenDeviceModel;
import com.data.system.domain.vo.QiangzhenDeviceModelVo;
import com.data.system.domain.vo.QiangzhenDeviceVo;
import com.data.system.service.QiangzhenDeviceModelService;
import com.data.system.service.QiangzhenDeviceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;

/**
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/11/8 11:53
 **/
@Api("水坝强震监测设备API")
@Controller
@RequestMapping("/api")
public class QiangzhenDeviceController extends BaseController {

    @Resource
    QiangzhenDeviceService qiangzhenDeviceService;

    @Resource
    QiangzhenDeviceModelService qiangzhenDeviceModelService;


    @ApiOperation("首页")
    @GetMapping(value = "dam/index")
    public String index() {
        return "dam/index";
    }

    @ResponseBody
    @ApiOperation("获取设备列表")
    @GetMapping("qiangzhen/queryList")
    public AjaxResult queryList(){
        return AjaxResult.success(qiangzhenDeviceService.queryList(new QiangzhenDevice()));
    }

    @ResponseBody
    @ApiOperation("新增设备")
    @PostMapping("qiangzhen/add")
    public AjaxResult add(QiangzhenDeviceVo deviceVo){
        return qiangzhenDeviceService.add(deviceVo);
    }

    @ResponseBody
    @ApiOperation("更新设备")
    @PostMapping("qiangzhen/update")
    public AjaxResult update(QiangzhenDeviceVo deviceVo){
        return qiangzhenDeviceService.update(deviceVo);
    }

    @ResponseBody
    @ApiOperation("删除设备")
    @PostMapping("qiangzhen/del")
    public AjaxResult del(Integer id){
        qiangzhenDeviceService.del(id);
        return AjaxResult.success();
    }



    @ResponseBody
    @ApiOperation("获取设备模型列表")
    @GetMapping("deviceModel/queryList")
    public AjaxResult queryModelList(){
        return AjaxResult.success(qiangzhenDeviceModelService.queryList(new QiangzhenDeviceModel()));
    }

    @ResponseBody
    @ApiOperation("新增设备模型")
    @PostMapping("deviceModel/add")
    public AjaxResult addModel(QiangzhenDeviceModelVo deviceModelVo){
        qiangzhenDeviceModelService.add(deviceModelVo);
        return AjaxResult.success();
    }

    @ResponseBody
    @ApiOperation("更新设备模型")
    @PostMapping("deviceModel/update")
    public AjaxResult updateModel(QiangzhenDeviceModel deviceModel){
        qiangzhenDeviceModelService.update(deviceModel);
        return AjaxResult.success();
    }

    @ResponseBody
    @ApiOperation("删除设备模型")
    @PostMapping("deviceModel/del")
    public AjaxResult delModel(Integer id){
        qiangzhenDeviceModelService.del(id);
        return AjaxResult.success();
    }



}
