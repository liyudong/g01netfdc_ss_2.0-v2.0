package com.data.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 测试maper
 *
 * @author liuhaochen
 */

@Mapper
public interface SysTestMapper {
    @Select("${sqlStr}")
    List<LinkedHashMap<String, Object>> getPublicItems(@Param(value = "sqlStr") String sqlStr);
}
