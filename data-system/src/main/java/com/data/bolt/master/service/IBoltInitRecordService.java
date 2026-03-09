package com.data.bolt.master.service;

import com.data.bolt.master.domain.BoltChanelInitRecord;

import java.util.List;

/**
 * 记录Service接口
 * 
 * @author ruoyi
 * @date 2023-10-20
 */
public interface IBoltInitRecordService 
{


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


    public int insertOrUpdateRecord(BoltChanelInitRecord boltInitRecord);
    public int updateBatch(List<BoltChanelInitRecord> list);

}
