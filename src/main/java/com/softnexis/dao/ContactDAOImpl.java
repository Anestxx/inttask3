package com.softnexis.dao;

import com.softnexis.model.Contact;
import com.softnexis.util.DBUtil;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ContactDAOImpl implements ContactDAO {
    private final DataSource dataSource;

    public ContactDAOImpl() {
        this.dataSource = DBUtil.getDataSource();
    }

    @Override
    public void addContact(Contact contact) throws SQLException {
        String sql = "INSERT INTO contacts (name, email, phone) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, contact.getName());
            stmt.setString(2, contact.getEmail());
            stmt.setString(3, contact.getPhone());
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Contact> getAllContacts() throws SQLException {
        String sql = "SELECT id, name, email, phone, created_at FROM contacts ORDER BY created_at DESC";
        List<Contact> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Contact c = mapRow(rs);
                list.add(c);
            }
        }
        return list;
    }

    @Override
    public List<Contact> searchContacts(String keyword) throws SQLException {
        String sql = "SELECT id, name, email, phone, created_at FROM contacts WHERE LOWER(name) LIKE ? OR LOWER(email) LIKE ? ORDER BY created_at DESC";
        String q = "%" + keyword.toLowerCase() + "%";
        List<Contact> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, q);
            stmt.setString(2, q);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Contact mapRow(ResultSet rs) throws SQLException {
        Contact c = new Contact();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) c.setCreatedAt(ts.toLocalDateTime());
        return c;
    }
}
