package com.data.bolt.fan.service;

import java.util.List;
import com.data.bolt.fan.domain.CustomerFan;

/**
 * 风机Service接口
 * 
 * @author ruoyi
 * @date 2023-10-13
 */
public interface ICustomerFanService 
{
    /**
     * 查询风机
     * 
     * @param id 风机ID
     * @return 风机
     */
    public CustomerFan selectCustomerFanById(Long id);

    /**
     * 查询风机列表
     * 
     * @param customerFan 风机
     * @return 风机集合
     */
    public List<CustomerFan> selectCustomerFanList(CustomerFan customerFan);

    /**
     * 新增风机
     * 
     * @param customerFan 风机
     * @return 结果
     */
    public int insertCustomerFan(CustomerFan customerFan);

    /**
     * 修改风机
     * 
     * @param customerFan 风机
     * @return 结果
     */
    public int updateCustomerFan(CustomerFan customerFan);

    /**
     * 批量删除风机
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteCustomerFanByIds(String ids);

    /**
     * 删除风机信息
     * 
     * @param id 风机ID
     * @return 结果
     */
    public int deleteCustomerFanById(Long id);
    public List<CustomerFan> selectByProIds(String[] ids);
    public String validateFan(CustomerFan customerFan);

}
