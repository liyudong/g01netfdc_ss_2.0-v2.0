package com.data.bolt.customer.service;

import java.util.List;

import com.data.bolt.customer.domain.CustomerProject;

/**
 * 客户项目Service接口
 * 
 * @author ruoyi
 * @date 2023-10-13
 */
public interface ICustomerProjectService 
{
    /**
     * 查询客户项目
     * 
     * @param id 客户项目ID
     * @return 客户项目
     */
    public CustomerProject selectCustomerProjectById(Long id);

    /**
     * 查询客户项目列表
     * 
     * @param customerProject 客户项目
     * @return 客户项目集合
     */
    public List<CustomerProject> selectCustomerProjectList(CustomerProject customerProject);

    /**
     * 新增客户项目
     * 
     * @param customerProject 客户项目
     * @return 结果
     */
    public int insertCustomerProject(CustomerProject customerProject);

    /**
     * 修改客户项目
     * 
     * @param customerProject 客户项目
     * @return 结果
     */
    public int updateCustomerProject(CustomerProject customerProject);

    /**
     * 批量删除客户项目
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteCustomerProjectByIds(String ids);

    /**
     * 删除客户项目信息
     * 
     * @param id 客户项目ID
     * @return 结果
     */
    public int deleteCustomerProjectById(Long id);

    /**
     * 查询所有项目
     * @return
     */
    public List<CustomerProject> selectAll();
    public List<CustomerProject> selectByCode(String proCode);

    /**
     * 校验项目输入是否完整
     * @param customerProject
     * @return
     */
    public  String validateProject(CustomerProject customerProject);

    /**
     * 查看是否可以删除
     * @param ids
     * @return
     */
    public String validateIsRemove(String ids);
}
