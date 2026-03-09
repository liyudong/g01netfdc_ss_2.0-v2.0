package com.data.bolt.fan.service.impl;

import com.data.bolt.fan.domain.CustomerFan;
import com.data.bolt.fan.mapper.CustomerFanMapper;
import com.data.bolt.fan.service.ICustomerFanService;
import com.data.common.core.text.Convert;
import com.data.common.utils.DateUtils;
import com.data.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 风机Service业务层处理
 * 
 * @author ruoyi
 * @date 2023-10-13
 */
@Service
public class CustomerFanServiceImpl implements ICustomerFanService
{
    @Autowired
    private CustomerFanMapper customerFanMapper;


    /**
     * 查询风机
     * 
     * @param id 风机ID
     * @return 风机
     */
    @Override
    public CustomerFan selectCustomerFanById(Long id)
    {
        return customerFanMapper.selectCustomerFanById(id);
    }

    /**
     * 查询风机列表
     * 
     * @param customerFan 风机
     * @return 风机
     */
    @Override
    public List<CustomerFan> selectCustomerFanList(CustomerFan customerFan)
    {
        return customerFanMapper.selectCustomerFanList(customerFan);
    }

    /**
     * 新增风机
     * 
     * @param customerFan 风机
     * @return 结果
     */
    @Override
    public int insertCustomerFan(CustomerFan customerFan)
    {
        customerFanMapper.insertCustomerFan(customerFan);
        customerFan.setId(customerFan.getId());
        return customerFan.getId().intValue();
    }

    /**
     * 修改风机
     * 
     * @param customerFan 风机
     * @return 结果
     */
    @Override
    public int updateCustomerFan(CustomerFan customerFan)
    {
        customerFan.setUpdateTime(DateUtils.getNowDate());
        return customerFanMapper.updateCustomerFan(customerFan);
    }

    /**
     * 删除风机对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteCustomerFanByIds(String ids)
    {
        return customerFanMapper.deleteCustomerFanByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除风机信息
     * 
     * @param id 风机ID
     * @return 结果
     */
    @Override
    public int deleteCustomerFanById(Long id)
    {
        return customerFanMapper.deleteCustomerFanById(id);
    }

    @Override
    public List<CustomerFan> selectByProIds(String[] ids) {
        return customerFanMapper.selectByProIds(ids);
    }

    @Override
    public String validateFan(CustomerFan customerFan) {
        List<CustomerFan> customList = this.selectCustomerFanList(new CustomerFan());
        Map<String,CustomerFan> nameMap = new HashMap<>();
        Map<String,CustomerFan> codeMap = new HashMap<>();
        for(CustomerFan fan:customList){
            nameMap.put(fan.getFanName(),fan);
            codeMap.put(fan.getFanCode(),fan);
        }
        StringBuilder build = new StringBuilder();
        if(nameMap.get(customerFan.getFanName())!=null){



            if(nameMap.get(customerFan.getFanName()).getId().compareTo((customerFan.getId()==null?0:customerFan.getId()))!=0){
                build.append("名称不能重复(").append(customerFan.getFanName()).append(";");
            }

        }

        if(codeMap.get(customerFan.getFanCode())!=null){

            if(codeMap.get(customerFan.getFanCode()).getId().compareTo((customerFan.getId()==null?0:customerFan.getId()))!=0){
                build.append("编码不能重复(").append(customerFan.getFanCode()).append(";");
            }

        }
        //验证是否有特殊字符
        if(!StringUtils.validateSpecialChar(customerFan.getFanName())){
            build.append("只能为大小写字母,数字和汉字;");
        }
        return build.toString();
    }


}
