package com.data.bolt.master.mapper;

import com.data.bolt.master.domain.BoltChanelInitRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 记录Mapper接口
 * 
 * @author ruoyi
 * @date 2023-10-20
 */
public interface BoltInitRecordMapper 
{
    /**
     * 查询记录
     * 
     * @param id 记录ID
     * @return 记录
     */
    public BoltChanelInitRecord selectBoltInitRecordById(Long id);

    /**
     * 查询记录列表
     * 
     * @param boltInitRecord 记录
     * @return 记录集合
     */
    public List<BoltChanelInitRecord> selectBoltInitRecordList(BoltChanelInitRecord boltInitRecord);

    /**
     * 新增记录
     * 
     * @param boltInitRecord 记录
     * @return 结果
     */
    public int insertBoltInitRecord(BoltChanelInitRecord boltInitRecord);

    /**
     * 修改记录
     * 
     * @param boltInitRecord 记录
     * @return 结果
     */
    public int updateBoltInitRecord(BoltChanelInitRecord boltInitRecord);

    /**
     * 删除记录
     * 
     * @param id 记录ID
     * @return 结果
     */
    public int deleteBoltInitRecordById(Long id);

    /**
     * 批量删除记录
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteBoltInitRecordByIds(String[] ids);
    public int deleteChannelDataByDeviceCodeAndBatchIdAndAddress(@Param("deviceCode") String deviceCode, @Param("channelAddress")int channelAddress);

    public int updateByDeviceCodeAndAddress(BoltChanelInitRecord boltInitRecord);
    public int updateBatchByDeviceCodeAndAddress(List<BoltChanelInitRecord> list);
}
