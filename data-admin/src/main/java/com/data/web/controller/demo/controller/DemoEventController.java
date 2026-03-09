package com.data.web.controller.demo.controller;

import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.common.core.page.TableDataInfo;
import com.data.system.service.DemoEventService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 强震 演示控制器
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/8 16:58
 **/
@Api("用于演示 强震检测 ")
@RestController
@RequestMapping("/demo/event")
public class DemoEventController extends BaseController {

    @Resource
    DemoEventService demoEventService;

    @ApiOperation("获取传感器信息")
    @GetMapping(value = "/qzlist")
    public TableDataInfo qzlist() {
        return getDataTable(demoEventService.qiangzhenDetail());
    }

    @ApiOperation("获取传感器明细")
    @GetMapping(value = "/qzDetails")
    public AjaxResult qzDetails() {
        return AjaxResult.success(demoEventService.qzDetails());
    }

    @ApiOperation("获取传感器明细")
    @GetMapping(value = "/example")
    public AjaxResult example() {
        return AjaxResult.success(demoEventService.example());
    }


}
