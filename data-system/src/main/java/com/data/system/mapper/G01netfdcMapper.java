package com.data.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 用户表 数据层
 *
 * @author liuhaochen
 */

@Mapper
public interface G01netfdcMapper {
    @Select("${sqlStr}")
    List<LinkedHashMap<String, Object>> getPublicItems(@Param(value = "sqlStr") String sqlStr);
}
