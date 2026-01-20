package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    // Kiểm tra số điện thoại tồn tại chưa
    public static boolean phoneExists(String phone) throws Exception {
        String sql = "SELECT 1 FROM Users WHERE phone = ?";
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    // Chỉ insert user bình thường (isAdmin luôn false)
    public static void insert(User user) throws Exception {
        String sql = "INSERT INTO Users(name, phone, password, isAdmin) VALUES (?, ?, ?,0)";
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getPhone());
            ps.setString(3, user.getPassword());
            ps.executeUpdate();
        }
    }

    // Tìm user/admin theo phone + password
    public static User findByPhoneAndPassword(String phone, String password) throws Exception {
        String sql = "SELECT id, name, phone, password, isAdmin FROM Users WHERE phone = ? AND password = ?";
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("password"),
                        rs.getBoolean("isAdmin")
                );
            }
        }
        return null;
    }
}
