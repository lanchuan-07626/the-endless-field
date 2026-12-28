package com.wujinyuanye.dao;

import com.wujinyuanye.bean.Footprint;
import com.wujinyuanye.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * 足迹数据访问层，全部使用 PreparedStatement。
 * footprint 表对 (user_id, spot_id) 唯一，重复标记只更新抵达时间与停留时长。
 */
public class FootprintDao {

    private static final String SELECT_BASE =
            "SELECT f.id, f.user_id, f.spot_id, f.visited_at, f.duration, s.name AS spot_name"
                    + " FROM footprint f LEFT JOIN spot s ON s.id = f.spot_id";

    /** 标记已抵达：首次插入，重复标记累加停留时长并刷新抵达时间。 */
    public int mark(int userId, int spotId, int duration) {
        String sql = "INSERT INTO footprint (user_id, spot_id, duration) VALUES (?, ?, ?)"
                + " ON DUPLICATE KEY UPDATE visited_at = CURRENT_TIMESTAMP, duration = footprint.duration + ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, spotId);
            ps.setInt(3, duration);
            ps.setInt(4, duration);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("标记足迹失败：" + e.getMessage(), e);
        }
    }

    /** 查询某位用户的全部足迹，最近抵达的排在前面。 */
    public List<Footprint> findByUser(int userId) {
        String sql = SELECT_BASE + " WHERE f.user_id = ? ORDER BY f.visited_at DESC, f.id DESC";
        List<Footprint> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询足迹失败：" + e.getMessage(), e);
        }
        return list;
    }

    /** 已抵达的站点数（去重后的足迹条数）。 */
    public int countSpots(int userId) {
        String sql = "SELECT COUNT(*) FROM footprint WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("统计足迹失败：" + e.getMessage(), e);
        }
    }

    /** 停留总时长（秒）。 */
    public int totalDuration(int userId) {
        String sql = "SELECT COALESCE(SUM(duration), 0) FROM footprint WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("统计停留时长失败：" + e.getMessage(), e);
        }
    }

    private Footprint map(ResultSet rs) throws SQLException {
        Footprint footprint = new Footprint();
        footprint.setId(rs.getInt("id"));
        footprint.setUserId(rs.getInt("user_id"));
        footprint.setSpotId(rs.getInt("spot_id"));
        footprint.setSpotName(rs.getString("spot_name"));
        Timestamp visitedAt = rs.getTimestamp("visited_at");
        footprint.setVisitedAt(visitedAt == null ? "" : new SimpleDateFormat("yyyy-MM-dd HH:mm").format(visitedAt));
        footprint.setDuration(rs.getInt("duration"));
        return footprint;
    }
}
