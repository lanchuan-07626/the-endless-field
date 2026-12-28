package com.wujinyuanye.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * 个人原野统计：已抵达站点数、手账数、停留时长、足迹明细。
 * 由 StatsService 组装后直接以 JSON 返回给前端。
 */
public class Stats {

    private int visitedSpots;
    private int totalSpots;
    private int journalCount;
    private int durationTotal;
    private List<Footprint> footprints = new ArrayList<>();

    public int getVisitedSpots() {
        return visitedSpots;
    }

    public void setVisitedSpots(int visitedSpots) {
        this.visitedSpots = visitedSpots;
    }

    public int getTotalSpots() {
        return totalSpots;
    }

    public void setTotalSpots(int totalSpots) {
        this.totalSpots = totalSpots;
    }

    public int getJournalCount() {
        return journalCount;
    }

    public void setJournalCount(int journalCount) {
        this.journalCount = journalCount;
    }

    public int getDurationTotal() {
        return durationTotal;
    }

    public void setDurationTotal(int durationTotal) {
        this.durationTotal = durationTotal;
    }

    public List<Footprint> getFootprints() {
        return footprints;
    }

    public void setFootprints(List<Footprint> footprints) {
        this.footprints = footprints;
    }
}
