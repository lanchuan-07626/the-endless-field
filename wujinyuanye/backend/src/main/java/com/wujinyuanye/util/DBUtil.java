package com.wujinyuanye.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * JDBC 工具类：读取 db.properties，统一获取 / 关闭连接。
 * 密码优先级：JVM 参数 wujinyuanye.db.password > 环境变量 WUJINYUANYE_DB_PASSWORD > db.properties。
 */
public final class DBUtil {

    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            if (in != null) {
                props.load(in);
            }
            Class.forName(props.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver"));
            url = props.getProperty("jdbc.url");
            username = props.getProperty("jdbc.username", "root");
            password = firstNonEmpty(
                    System.getProperty("wujinyuanye.db.password"),
                    System.getenv("WUJINYUANYE_DB_PASSWORD"),
                    props.getProperty("jdbc.password"));
        } catch (Exception e) {
            throw new ExceptionInInitializerError("数据库配置加载失败：" + e.getMessage());
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public static void close(ResultSet rs, Statement st, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException ignored) {
            }
        }
        if (st != null) {
            try {
                st.close();
            } catch (SQLException ignored) {
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private static String firstNonEmpty(String... values) {
        for (String value : values) {
            if (value != null && !value.isEmpty()) {
                return value;
            }
        }
        return "";
    }
}
