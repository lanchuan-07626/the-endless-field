package com.wujinyuanye.service;

import com.wujinyuanye.bean.Footprint;
import com.wujinyuanye.bean.Stats;
import com.wujinyuanye.dao.FootprintDao;
import com.wujinyuanye.dao.JournalDao;
import com.wujinyuanye.dao.SpotDao;

import java.util.List;

/**
 * 个人统计服务：把足迹、手账、站点的统计口径集中在一处，
 * 供 StatsServlet（查询）与 FootprintServlet（标记后立即返回新统计）复用。
 */
public class StatsService {

    private final FootprintDao footprintDao = new FootprintDao();
    private final JournalDao journalDao = new JournalDao();
    private final SpotDao spotDao = new SpotDao();

    public Stats build(int userId) {
        List<Footprint> footprints = footprintDao.findByUser(userId);
        Stats stats = new Stats();
        stats.setFootprints(footprints);
        stats.setVisitedSpots(footprints.size());
        stats.setTotalSpots(spotDao.findAll().size());
        stats.setJournalCount(journalDao.countByUser(userId));
        stats.setDurationTotal(footprintDao.totalDuration(userId));
        return stats;
    }
}
