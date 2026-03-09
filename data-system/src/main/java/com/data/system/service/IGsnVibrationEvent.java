package com.data.system.service;

import com.data.system.domain.GsnVibrationEvent;

import java.util.LinkedHashMap;
import java.util.List;

public interface IGsnVibrationEvent {

    List<GsnVibrationEvent> selectGsnVibrationEvent(GsnVibrationEvent gsnVibrationEvent);

    boolean insertGsnVibrationEvent(GsnVibrationEvent gsnVibrationEvent);

    int updateHistoryFlg(List<Long> idList);

    List<LinkedHashMap<String, Object>> selectQiangzhenItemStatisticsList();

    List<LinkedHashMap<String, String>> getQiangzhentable();
}
