package com.data.web.controller.demo.controller;

import com.data.common.core.controller.BaseController;
import com.data.common.core.page.TableDataInfo;
import com.data.system.service.DemoEventService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.annotation.Resource;

/**
 * 强震 演示控制器
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/8 16:58
 **/
@Api("用于演示 强震检测 ")
@Controller
@RequestMapping("/demo/event")
public class DemoEventIndexController extends BaseController {

    @Resource
    DemoEventService demoEventService;

    @ApiOperation("获取传感器信息")
    @GetMapping(value = "/index")
    public String qzlist() {
        return "dist/example";
    }



}
