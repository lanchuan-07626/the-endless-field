package com.wujinyuanye.dao;

import com.wujinyuanye.bean.Spot;
import com.wujinyuanye.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 站点数据访问层，全部使用 PreparedStatement。
 */
public class SpotDao {

    private static final String COLUMNS =
            "id, name, subtitle, description, tags, sketch_path, bg_path, audio_path, sort_order";

    /** 按推进顺序查询全部站点。 */
    public List<Spot> findAll() {
        List<Spot> list = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM spot ORDER BY sort_order, id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询站点失败：" + e.getMessage(), e);
        }
        return list;
    }

    /** 按主键查询单个站点，不存在返回 null。 */
    public Spot findById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM spot WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询站点失败：" + e.getMessage(), e);
        }
    }

    /** 新增站点，返回自增主键；失败返回 -1。 */
    public int insert(Spot spot) {
        String sql = "INSERT INTO spot (name, subtitle, description, tags, sketch_path, bg_path, audio_path, sort_order)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, spot);
            if (ps.executeUpdate() == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("新增站点失败：" + e.getMessage(), e);
        }
    }

    /** 更新站点，返回受影响行数。 */
    public int update(Spot spot) {
        String sql = "UPDATE spot SET name = ?, subtitle = ?, description = ?, tags = ?,"
                + " sketch_path = ?, bg_path = ?, audio_path = ?, sort_order = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, spot);
            ps.setInt(9, spot.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("更新站点失败：" + e.getMessage(), e);
        }
    }

    /** 删除站点，返回受影响行数；关联的手账与足迹由外键级联删除。 */
    public int delete(int id) {
        String sql = "DELETE FROM spot WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("删除站点失败：" + e.getMessage(), e);
        }
    }

    private void bind(PreparedStatement ps, Spot spot) throws SQLException {
        ps.setString(1, spot.getName());
        ps.setString(2, spot.getSubtitle());
        ps.setString(3, spot.getDescription());
        ps.setString(4, spot.getTags());
        ps.setString(5, spot.getSketchPath());
        ps.setString(6, spot.getBgPath());
        ps.setString(7, spot.getAudioPath());
        ps.setInt(8, spot.getSortOrder());
    }

    private Spot map(ResultSet rs) throws SQLException {
        Spot spot = new Spot();
        spot.setId(rs.getInt("id"));
        spot.setName(rs.getString("name"));
        spot.setSubtitle(rs.getString("subtitle"));
        spot.setDescription(rs.getString("description"));
        spot.setTags(rs.getString("tags"));
        spot.setSketchPath(rs.getString("sketch_path"));
        spot.setBgPath(rs.getString("bg_path"));
        spot.setAudioPath(rs.getString("audio_path"));
        spot.setSortOrder(rs.getInt("sort_order"));
        return spot;
    }
}
