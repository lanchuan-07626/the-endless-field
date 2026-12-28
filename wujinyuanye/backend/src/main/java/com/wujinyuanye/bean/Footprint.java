package com.wujinyuanye.bean;

/**
 * 抵达足迹：用户标记自己到过某处站点。
 * 对应数据库表 footprint；spotName 为联表查询出的展示字段，不落库。
 */
public class Footprint {

    private int id;
    private int userId;
    private int spotId;
    private String spotName;
    private String visitedAt;
    private int duration;

    public Footprint() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getSpotId() {
        return spotId;
    }

    public void setSpotId(int spotId) {
        this.spotId = spotId;
    }

    public String getSpotName() {
        return spotName;
    }

    public void setSpotName(String spotName) {
        this.spotName = spotName;
    }

    public String getVisitedAt() {
        return visitedAt;
    }

    public void setVisitedAt(String visitedAt) {
        this.visitedAt = visitedAt;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }
}
