package com.softnexis.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Properties;

public class DBUtil {
    private static volatile DataSource dataSource;

    public static DataSource getDataSource() {
        if (dataSource == null) {
            synchronized (DBUtil.class) {
                if (dataSource == null) {
                    HikariConfig cfg = new HikariConfig();
                    Properties p = new Properties();
                    try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
                        if (in != null) p.load(in);
                    } catch (IOException ignored) {}

                    String jdbcUrl = p.getProperty("jdbcUrl", "jdbc:h2:mem:contactdb;DB_CLOSE_DELAY=-1");
                    cfg.setJdbcUrl(jdbcUrl);
                    cfg.setUsername(p.getProperty("username", "sa"));
                    cfg.setPassword(p.getProperty("password", ""));
                    cfg.setMaximumPoolSize(Integer.parseInt(p.getProperty("maximumPoolSize", "10")));
                    cfg.setConnectionTestQuery(p.getProperty("connectionTestQuery", "SELECT 1"));
                    cfg.setPoolName("ContactHikariPool");
                    HikariDataSource ds = new HikariDataSource(cfg);
                    dataSource = ds;

                    // If using H2 in-memory, initialize schema automatically
                    if (jdbcUrl.startsWith("jdbc:h2:")) {
                        try (Connection conn = ds.getConnection();
                             InputStream sqlIn = DBUtil.class.getClassLoader().getResourceAsStream("sql/schema.sql")) {
                            if (sqlIn != null) {
                                try (BufferedReader reader = new BufferedReader(new InputStreamReader(sqlIn))) {
                                    StringBuilder sb = new StringBuilder();
                                    String line;
                                    while ((line = reader.readLine()) != null) {
                                        sb.append(line).append('\n');
                                    }
                                    String[] stmts = sb.toString().split(";");
                                    try (Statement stmt = conn.createStatement()) {
                                        for (String s : stmts) {
                                            String t = s.trim();
                                            if (!t.isEmpty()) stmt.execute(t);
                                        }
                                    }
                                }
                            }
                        } catch (Exception e) {
                            // log to stderr but don't fail hard
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
        return dataSource;
    }
}
