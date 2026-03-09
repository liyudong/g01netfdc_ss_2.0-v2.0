package com.data.system.mapper;

import com.data.system.domain.GsnVibrationEvent;

import java.util.LinkedHashMap;
import java.util.List;

public interface GsnVibrationEventMapper {

    List<GsnVibrationEvent> selectGsnVibrationEvent(GsnVibrationEvent gsnVibrationEvent);

    List<GsnVibrationEvent> selectGsnVibrationEventById(GsnVibrationEvent gsnVibrationEvent);

    int updateHistoryFlg(List<Long> idList);

    int insertGsnVibrationEvent(GsnVibrationEvent gsnVibrationEvent);

    List<LinkedHashMap<String, Object>> selectQiangzhenItemStatisticsList();

    List<LinkedHashMap<String, String>> getQiangzhentable();
}
