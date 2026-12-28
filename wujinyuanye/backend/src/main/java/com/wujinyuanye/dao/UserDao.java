package com.wujinyuanye.dao;

import com.wujinyuanye.bean.User;
import com.wujinyuanye.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 用户数据访问层，全部使用 PreparedStatement。
 */
public class UserDao {

    /** 按登录名查询，不存在返回 null（含密码字段，用于登录校验）。 */
    public User findByUsername(String username) {
        String sql = "SELECT id, username, password, nickname, role FROM `user` WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setNickname(rs.getString("nickname"));
                user.setRole(rs.getString("role"));
                return user;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询用户失败：" + e.getMessage(), e);
        }
    }

    public boolean exists(String username) {
        String sql = "SELECT 1 FROM `user` WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询用户失败：" + e.getMessage(), e);
        }
    }

    /** 新增用户，返回自增主键；失败返回 -1。 */
    public int insert(User user) {
        String sql = "INSERT INTO `user` (username, password, nickname, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getNickname());
            ps.setString(4, user.getRole() == null ? "user" : user.getRole());
            if (ps.executeUpdate() == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("新增用户失败：" + e.getMessage(), e);
        }
    }
}
