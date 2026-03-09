package com.data.system.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * 地震台网震动信息 gsn_vibration_event
 */
public class GsnVibrationEvent implements Serializable {

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Double getEventLevel() {
        return eventLevel;
    }

    public void setEventLevel(Double eventLevel) {
        this.eventLevel = eventLevel;
    }

    public Date getEventTime() {
        return eventTime;
    }

    public void setEventTime(Date eventTime) {
        this.eventTime = eventTime;
    }

    public String getEventLatitude() {
        return eventLatitude;
    }

    public void setEventLatitude(String eventLatitude) {
        this.eventLatitude = eventLatitude;
    }

    public String getEventLongitude() {
        return eventLongitude;
    }

    public void setEventLongitude(String eventLongitude) {
        this.eventLongitude = eventLongitude;
    }

    public String getEventDepth() {
        return eventDepth;
    }

    public void setEventDepth(String eventDepth) {
        this.eventDepth = eventDepth;
    }

    public String getEventLocation() {
        return eventLocation;
    }

    public void setEventLocation(String eventLocation) {
        this.eventLocation = eventLocation;
    }

    public Double[] getEventLevelRange() {
        return eventLevelRange;
    }

    public void setEventLevelRange(Double[] eventLevelRange) {
        this.eventLevelRange = eventLevelRange;
    }

    public void setEventLevelRange(Double eventLevelRange, int index) {
        if (this.eventLevelRange == null) {
            this.eventLevelRange = new Double[2];
        }
        this.eventLevelRange[index] = eventLevelRange;
    }

    public int getHistoryFlg() {
        return historyFlg;
    }

    public void setHistoryFlg(int historyFlg) {
        this.historyFlg = historyFlg;
    }

    private static final long serialVersionUID = 1L;

    private Long eventId;

    private Double eventLevel;

    private Date eventTime;

    private String eventLatitude;

    private String eventLongitude;

    private String eventDepth;

    private String eventLocation;

    private Double[] eventLevelRange;

    private int historyFlg = 0;

}
