package com.data.bolt.master.service.impl;

import com.data.bolt.master.domain.BoltChanelInitRecord;
import com.data.bolt.master.mapper.BoltInitRecordMapper;
import com.data.bolt.master.service.IBoltInitRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * 记录Service业务层处理
 * 
 * @author ruoyi
 * @date 2023-10-20
 */
@Service
public class BoltInitRecordServiceImpl implements IBoltInitRecordService 
{
    @Autowired
    private BoltInitRecordMapper boltInitRecordMapper;


    /**
     * 查询记录列表
     * 
     * @param boltInitRecord 记录
     * @return 记录
     */
    @Override
    public List<BoltChanelInitRecord> selectBoltInitRecordList(BoltChanelInitRecord boltInitRecord)
    {
        return boltInitRecordMapper.selectBoltInitRecordList(boltInitRecord);
    }

    /**
     * 新增记录
     * 
     * @param boltInitRecord 记录
     * @return 结果
     */
    @Override
    public int insertBoltInitRecord(BoltChanelInitRecord boltInitRecord)
    {
        return boltInitRecordMapper.insertBoltInitRecord(boltInitRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized int insertOrUpdateRecord(BoltChanelInitRecord boltInitRecord) {
        BoltChanelInitRecord searchRecord = new BoltChanelInitRecord();
        //业务主键
        searchRecord.setDeviceCode(boltInitRecord.getDeviceCode());
        searchRecord.setChannelAddress(boltInitRecord.getChannelAddress());
        boltInitRecordMapper.deleteChannelDataByDeviceCodeAndBatchIdAndAddress(boltInitRecord.getDeviceCode(),boltInitRecord.getChannelAddress().intValue());

        return insertBoltInitRecord(boltInitRecord);
    }
    @Override
    public int updateBatch(List<BoltChanelInitRecord> list){
        return boltInitRecordMapper.updateBatchByDeviceCodeAndAddress(list);
    }
}
