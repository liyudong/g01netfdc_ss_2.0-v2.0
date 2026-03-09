package com.data.bolt.customer.service.impl;

import com.data.bolt.customer.domain.CustomerProject;
import com.data.bolt.customer.mapper.CustomerProjectMapper;
import com.data.bolt.customer.service.ICustomerProjectService;
import com.data.common.core.text.Convert;
import com.data.common.utils.DateUtils;
import com.data.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 客户项目Service业务层处理
 * 
 * @author ruoyi
 * @date 2023-10-13
 */
@Service
public class CustomerProjectServiceImpl implements ICustomerProjectService
{
    @Autowired
    private CustomerProjectMapper customerProjectMapper;

    /**
     * 查询客户项目
     * 
     * @param id 客户项目ID
     * @return 客户项目
     */
    @Override
    public CustomerProject selectCustomerProjectById(Long id)
    {
        return customerProjectMapper.selectCustomerProjectById(id);
    }

    /**
     * 查询客户项目列表
     * 
     * @param customerProject 客户项目
     * @return 客户项目
     */
    @Override
    public List<CustomerProject> selectCustomerProjectList(CustomerProject customerProject)
    {
        return customerProjectMapper.selectCustomerProjectList(customerProject);
    }

    /**
     * 新增客户项目
     * 
     * @param customerProject 客户项目
     * @return 结果
     */
    @Override
    public int insertCustomerProject(CustomerProject customerProject)
    {
        return customerProjectMapper.insertCustomerProject(customerProject);
    }

    /**
     * 修改客户项目
     * 
     * @param customerProject 客户项目
     * @return 结果
     */
    @Override
    public int updateCustomerProject(CustomerProject customerProject)
    {
        customerProject.setUpdateTime(DateUtils.getNowDate());
        return customerProjectMapper.updateCustomerProject(customerProject);
    }

    /**
     * 删除客户项目对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteCustomerProjectByIds(String ids)
    {
        return customerProjectMapper.deleteCustomerProjectByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除客户项目信息
     * 
     * @param id 客户项目ID
     * @return 结果
     */
    @Override
    public int deleteCustomerProjectById(Long id)
    {
        return customerProjectMapper.deleteCustomerProjectById(id);
    }

    @Override
    public List<CustomerProject> selectAll() {
        return  customerProjectMapper.selectAll();
    }

    @Override
    public List<CustomerProject> selectByCode(String proCode) {
        return  customerProjectMapper.selectByCode(proCode);
    }

    @Override
    public String validateProject(CustomerProject customerProject) {
        List<CustomerProject> allProjects = this.selectAll();
        Map<String,CustomerProject> nameMap = new HashMap<>();
        Map<String,CustomerProject> codeMap = new HashMap<>();
        for(CustomerProject project:allProjects){
            nameMap.put(project.getProName(),project);
            codeMap.put(project.getProCode(),project);
        }
        StringBuilder build = new StringBuilder();
        if(nameMap.get(customerProject.getProName())!=null){
            if(nameMap.get(customerProject.getProName()).getId().compareTo(customerProject.getId()==null?0:customerProject.getId())!=0){
                build.append("名称不能重复(").append(customerProject.getProName()).append(");");
            }

        }
        if(codeMap.get(customerProject.getProCode())!=null){
            if(codeMap.get(customerProject.getProCode()).getId().compareTo(customerProject.getId()==null?0:customerProject.getId())!=0){
                build.append("编码不能重复(").append(customerProject.getProCode()).append(");");
            }

        }
        if(!StringUtils.validateSpecialChar(customerProject.getProName())){
            build.append("只能为大小写字母,数字和汉字");
        }
        return build.toString();
    }

    @Override
    public String validateIsRemove(String ids) {

        return null;
    }
}
