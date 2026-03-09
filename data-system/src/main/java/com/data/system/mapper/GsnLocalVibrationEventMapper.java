package com.data.system.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Liu Haochen
 * @date 2022/5/23 12:25
 */
public interface GsnLocalVibrationEventMapper {
    // @SelectKey(value="selectPublicItemMap")

    /***
     * 根据sql查询有序的map list结果集
     * @param sqlStr
     * @return List<LinkedHashMap < String, Object>>
     */
    @Select("${sqlLinkedHashMapStr}")
    List<LinkedHashMap<String, Object>> getPublicItemsMapByStr(@Param(value = "sqlLinkedHashMapStr") String sqlStr);

    /***
     * 根据sql查询 字符串集合list结果集
     * @param sqlStr
     * @return List<String>
     */
    @Select("${sqlListStr}")
    List<String> getPublicListByStr(@Param(value = "sqlListStr") String sqlStr);

    /***
     *根据sql查询 单个字符串的结果集
     * @param sqlStr
     * @return String
     */
    @Select("${sqlStringStr}")
    String getPublicStringByStr(@Param(value = "sqlStringStr") String sqlStr);

    List<LinkedHashMap<String, String>> getQiangzhentable(Map name);
}
