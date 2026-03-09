package com.data.module.project.controller;

import com.data.common.core.controller.BaseController;
import com.data.common.core.domain.AjaxResult;
import com.data.common.core.page.TableDataInfo;
import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.service.ICustomerFanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 客户项目Controller
 *
 * @author ruoyi
 * @date 2023-10-13
 */
@Controller
@RequestMapping("/bolt/project")
public class CustomerProjectController extends BaseController {

    private String prefix = "bolt/project";
    @Autowired
    private ICustomerProjectService customerProjectService;
    @Autowired
    private ICustomerFanService customerFanService;

    /**
     * 查询客户项目列表
     */

    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CustomerProject customerProject) {
        startPage();
        List<CustomerProject> list = customerProjectService.selectCustomerProjectList(customerProject);
        return getDataTable(list);
    }


    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(@Valid CustomerProject customerProject) {
        customerProject.setUpdateTime(new java.util.Date());
        //查看名称和code是否重复
        String validResult = customerProjectService.validateProject(customerProject);
        if (!validResult.isEmpty()) {
            return AjaxResult.error(validResult);
        }
        return toAjax(customerProjectService.insertCustomerProject(customerProject));
    }


    /**
     * 修改保存客户项目
     */


    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(@Valid CustomerProject customerProject) {
        String validResult = customerProjectService.validateProject(customerProject);
        if (!validResult.isEmpty()) {
            return AjaxResult.error(validResult);
        }
        customerProject.setUpdateTime(new java.util.Date());
        return toAjax(customerProjectService.updateCustomerProject(customerProject));
    }

    /**
     * 删除客户项目
     */


    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids) {
        //查看是否可以删除，如果被风机引用，则无法删除
        String[] idGroup = ids.split(",");
        List<CustomerFan> fans = customerFanService.selectByProIds(idGroup);
        if(!fans.isEmpty()){
            StringBuilder builder = new StringBuilder();
            builder.append("以下风机引用：\n");
            for(CustomerFan fan:fans){

                builder.append(fan.getFanName()).append("\n");
            }
         return    AjaxResult.error(builder.toString());
        }

        return toAjax(customerProjectService.deleteCustomerProjectByIds(ids));
    }

    @PostMapping("/detail/{id}")
    public AjaxResult detail(@PathVariable long id) {
        return AjaxResult.success(customerProjectService.selectCustomerProjectById(id));
    }

    @PostMapping("/selectAll")
    public AjaxResult selectAll() {
        return AjaxResult.success(customerProjectService.selectAll());
    }

    @GetMapping("/add")
    public String add(ModelMap mmap) {

        return prefix + "/add";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap) {
        CustomerProject project = customerProjectService.selectCustomerProjectById(id);
        if (project == null) {

            mmap.put("project", project);
        } else {
            mmap.put("project", project);
        }

        return prefix + "/edit";
    }
}
