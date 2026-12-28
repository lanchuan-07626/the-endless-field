package com.wujinyuanye.dao;

import com.wujinyuanye.bean.Journal;
import com.wujinyuanye.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * 原野手账数据访问层，全部使用 PreparedStatement。
 * 所有写操作都带 user_id 条件，保证只能操作自己的手账。
 */
public class JournalDao {

    private static final String SELECT_BASE =
            "SELECT j.id, j.user_id, j.spot_id, j.title, j.content, j.mood, j.duration, j.image_path,"
                    + " j.created_at, j.updated_at, s.name AS spot_name"
                    + " FROM journal j LEFT JOIN spot s ON s.id = j.spot_id";

    /** 查询某位用户的手账，可按站点与心情筛选（参数为 null 表示不筛选）。 */
    public List<Journal> search(int userId, Integer spotId, String mood) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE j.user_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(userId);
        if (spotId != null) {
            sql.append(" AND j.spot_id = ?");
            params.add(spotId);
        }
        if (mood != null && !mood.isEmpty()) {
            sql.append(" AND j.mood = ?");
            params.add(mood);
        }
        sql.append(" ORDER BY j.created_at DESC, j.id DESC");

        List<Journal> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询手账失败：" + e.getMessage(), e);
        }
        return list;
    }

    /** 按主键查询单篇手账，不存在返回 null。 */
    public Journal findById(int id) {
        String sql = SELECT_BASE + " WHERE j.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询手账失败：" + e.getMessage(), e);
        }
    }

    /** 新增手账，返回自增主键；失败返回 -1。 */
    public int insert(Journal journal) {
        String sql = "INSERT INTO journal (user_id, spot_id, title, content, mood, duration, image_path)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, journal.getUserId());
            ps.setInt(2, journal.getSpotId());
            ps.setString(3, journal.getTitle());
            ps.setString(4, journal.getContent());
            ps.setString(5, journal.getMood());
            ps.setInt(6, journal.getDuration());
            ps.setString(7, journal.getImagePath() == null ? "" : journal.getImagePath());
            if (ps.executeUpdate() == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("新增手账失败：" + e.getMessage(), e);
        }
    }

    /** 更新手账：只更新属于该用户的记录，返回受影响行数。 */
    public int update(Journal journal, int userId) {
        String sql = "UPDATE journal SET spot_id = ?, title = ?, content = ?, mood = ?, duration = ?, image_path = ?"
                + " WHERE id = ? AND user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, journal.getSpotId());
            ps.setString(2, journal.getTitle());
            ps.setString(3, journal.getContent());
            ps.setString(4, journal.getMood());
            ps.setInt(5, journal.getDuration());
            ps.setString(6, journal.getImagePath() == null ? "" : journal.getImagePath());
            ps.setInt(7, journal.getId());
            ps.setInt(8, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("更新手账失败：" + e.getMessage(), e);
        }
    }

    /** 删除手账：只删除属于该用户的记录，返回受影响行数。 */
    public int delete(int id, int userId) {
        String sql = "DELETE FROM journal WHERE id = ? AND user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("删除手账失败：" + e.getMessage(), e);
        }
    }

    /** 统计某位用户的手账篇数。 */
    public int countByUser(int userId) {
        String sql = "SELECT COUNT(*) FROM journal WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("统计手账失败：" + e.getMessage(), e);
        }
    }

    private Journal map(ResultSet rs) throws SQLException {
        Journal journal = new Journal();
        journal.setId(rs.getInt("id"));
        journal.setUserId(rs.getInt("user_id"));
        journal.setSpotId(rs.getInt("spot_id"));
        journal.setSpotName(rs.getString("spot_name"));
        journal.setTitle(rs.getString("title"));
        journal.setContent(rs.getString("content"));
        journal.setMood(rs.getString("mood"));
        journal.setDuration(rs.getInt("duration"));
        journal.setImagePath(rs.getString("image_path"));
        journal.setCreatedAt(format(rs.getTimestamp("created_at")));
        journal.setUpdatedAt(format(rs.getTimestamp("updated_at")));
        return journal;
    }

    private String format(Timestamp timestamp) {
        return timestamp == null ? "" : new SimpleDateFormat("yyyy-MM-dd HH:mm").format(timestamp);
    }
}
