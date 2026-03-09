package com.data.web.controller.system;

import com.data.common.config.Global;
import com.data.common.core.controller.BaseController;
import com.data.framework.util.ShiroUtils;
import com.data.system.domain.SysMenu;
import com.data.system.domain.SysUser;
import com.data.system.service.ISysConfigService;
import com.data.system.service.ISysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 首页 业务处理
 *
 * @author liuhaochen
 */
@Controller
public class SysIndexController extends BaseController {
    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private Environment env;

    // 系统首页
    @GetMapping("/index")
    public String index(ModelMap mmap) {
        // System.out.println(mmap);
        // 取身份信息
        SysUser user = ShiroUtils.getSysUser();
        // 根据用户id取出菜单
        List<SysMenu> menus = menuService.selectMenusByUser(user);
        mmap.put("menus", menus);
        mmap.put("user", user);
        mmap.put("sideTheme", configService.selectConfigByKey("sys.index.sideTheme"));
        mmap.put("skinName", configService.selectConfigByKey("sys.index.skinName"));
        mmap.put("copyrightYear", Global.getCopyrightYear());
        mmap.put("demoEnabled", Global.isDemoEnabled());
        return "index";
    }

    // 切换主题
    @GetMapping("/system/switchSkin")
    public String switchSkin(ModelMap mmap) {
        return "skin";
    }

    // 系统介绍
    @GetMapping("/system/main")
    public String main(ModelMap mmap) {
        mmap.put("version", Global.getVersion());
        // System.out.println("===========" + this.getSession().getAttribute("monitortype"));
        String monitortype = env.getProperty("data.monitortype");
        if (this.getSession().getAttribute("monitortype") != null) {
            monitortype = this.getSession().getAttribute("monitortype").toString();
        }
        String address = "main";
        switch (monitortype) {
            case "0":
                address = "event_v2";
                break;
            case "1":
               // address = "g01netfdc_ss/fengjijuzhen";
                address  = "redirect:/bolt/fan/statistic";
                break;
            case "2":
                address = "main_monitor";
                break;
            default:
                break;
        }
        return address;
        // return "event";
        // return "event_v2";
    }
}
