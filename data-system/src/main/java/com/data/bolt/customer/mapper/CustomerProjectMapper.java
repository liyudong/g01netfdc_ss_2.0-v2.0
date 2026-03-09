package com.data.bolt.customer.mapper;

import java.util.List;

import com.data.bolt.customer.domain.CustomerProject;

/**
 * 客户项目Mapper接口
 * 
 * @author ruoyi
 * @date 2023-10-13
 */
public interface CustomerProjectMapper 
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
     * 删除客户项目
     * 
     * @param id 客户项目ID
     * @return 结果
     */
    public int deleteCustomerProjectById(Long id);

    /**
     * 批量删除客户项目
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteCustomerProjectByIds(String[] ids);

    /**
     * 查询所有项目列表
     * @return
     */
    public List<CustomerProject> selectAll();

    /**
     * 按照code查询
     * @param proCode
     * @return
     */
    public List<CustomerProject> selectByCode(String proCode);
}
