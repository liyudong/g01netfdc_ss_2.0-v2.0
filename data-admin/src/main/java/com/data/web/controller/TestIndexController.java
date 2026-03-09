package com.data.web.controller;

import com.data.common.core.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 这是一段描述
 *
 * @author guoyuankun
 * @version 1.0
 * @date 2022/9/16 11:09
 **/
@Api("用于演示 强震检测 ")
@Controller
@RequestMapping("/demo/test")
public class TestIndexController extends BaseController {


    @ApiOperation("测试")
    @GetMapping(value = "/index")
    public String index() {
        return "test/index";
    }

}
