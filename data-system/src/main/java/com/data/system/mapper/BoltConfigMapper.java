package com.data.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户表 数据层
 *
 * @author liuhaochen
 */

@Mapper
public interface BoltConfigMapper {

    @Select("${sqlStr}")
    List<LinkedHashMap<String, Object>> executeQuery(@Param(value = "sqlStr") String sqlStr);


    List<LinkedHashMap<String, Object>> queryOneByWindName(@Param(value = "windName") String windName);

    int save(@Param(value = "boltConfig")Map<String, Object> boltConfigMap);

    int update(@Param(value = "boltConfig")Map<String, Object> boltConfigMap);

}
