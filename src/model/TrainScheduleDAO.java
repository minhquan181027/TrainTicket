package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainScheduleDAO {

    public static int insert(TrainSchedule schedule) throws Exception {
        String sql = "INSERT INTO TrainSchedule (nameTrain,fromStation, toStation, travelDate, departureTime, price, totalSeats, availableSeats) " +
                "VALUES (?,?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,schedule.getNameTrain());
            ps.setString(2, schedule.getFromStation());
            ps.setString(3, schedule.getToStation());
            ps.setString(4, schedule.getTravelDate().toString());
            ps.setString(5, schedule.getDepartureTime());
            ps.setInt(6, schedule.getPrice());
            ps.setInt(7, schedule.getTotalSeats());
            ps.setInt(8, schedule.getAvailableSeats());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating schedule failed, no rows affected.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    schedule.setId(generatedKeys.getInt(1));
                    return schedule.getId();
                } else {
                    throw new SQLException("Creating schedule failed, no ID obtained.");
                }
            }
        }
    }

    // Lấy tất cả lịch tàu
    public static List<TrainSchedule> getAll() throws Exception {
        String sql = "SELECT * FROM TrainSchedule ORDER BY travelDate, departureTime";
        List<TrainSchedule> list = new ArrayList<>();
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToSchedule(rs));
            }
        }
        return list;
    }

    // Tìm lịch theo điều kiện
    public static List<TrainSchedule> searchSchedules(String from, String to, String date) throws Exception {
        String sql = "SELECT * FROM TrainSchedule WHERE fromStation=? AND toStation=? AND travelDate=? ORDER BY departureTime";
        List<TrainSchedule> list = new ArrayList<>();
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, from);
            ps.setString(2, to);
            ps.setString(3, date);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToSchedule(rs));
                }
            }
        }
        return list;
    }

    // Giảm số ghế còn lại
    public static boolean decreaseAvailableSeats(int scheduleId, int quantity,Connection conn) throws SQLException {
        String sql = "UPDATE TrainSchedule SET availableSeats = availableSeats - ? WHERE id = ? AND availableSeats >= ?";
        try (
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, scheduleId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        }
    }
    public  static boolean increaseAvbSeats(int scheduleId ,int quantity) throws  Exception{
        String sql = "UPDATE TrainSchedule SET availableSeats = availableSeats + ? WHERE id = ? ";
        try (Connection conn= JDBC.getConnection();
             PreparedStatement ps= conn.prepareStatement(sql)){
            ps.setInt(1,quantity);
            ps.setInt(2,scheduleId);
            return ps.executeUpdate()>0;
        }
    }



    // Lấy 1 lịch theo id
    public static TrainSchedule getById(int id, Connection conn) throws Exception {
        String sql = "SELECT * FROM TrainSchedule WITH (UPDLOCK) WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToSchedule(rs);
            }
        }
        return null;
    }
    // Sửa lịch tàu (admin)
    public static boolean editSchedule(TrainSchedule schedule) throws Exception {
        String sql = """
        UPDATE TrainSchedule
        SET nameTrain = ?,
            fromStation = ?,
            toStation = ?,
            travelDate = ?,
            departureTime = ?,
            price = ?,
            totalSeats = ?
        WHERE id = ?
    """;

        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, schedule.getNameTrain());
            ps.setString(2, schedule.getFromStation());
            ps.setString(3, schedule.getToStation());
            ps.setString(4, schedule.getTravelDate());
            ps.setString(5, schedule.getDepartureTime());
            ps.setInt(6, schedule.getPrice());
            ps.setInt(7, schedule.getTotalSeats());
            ps.setInt(8, schedule.getId());

            return ps.executeUpdate() > 0;
        }
    }
    // Hủy lịch tàu (admin) - an toàn
    public static boolean cancelScheduleSafe(int scheduleId) throws Exception {
        String deleteSql = "DELETE FROM TrainSchedule WHERE id = ?";

        try (Connection conn = JDBC.getConnection()) {
            conn.setAutoCommit(false);

            // 1. Kiểm tra có vé chưa
            if (TicketDAO.hasTickets(scheduleId, conn)) {
                conn.rollback();
                return false;
            }

            // 2. Xóa lịch tàu
            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                ps.setInt(1, scheduleId);
                int rows = ps.executeUpdate();

                conn.commit();
                return rows > 0;
            }
        }
    }

    // Map ResultSet sang TrainSchedule
    private static TrainSchedule mapResultSetToSchedule(ResultSet rs) throws SQLException {
        return new TrainSchedule(
                rs.getInt("id"),
                rs.getString("nameTrain"),
                rs.getString("fromStation"),
                rs.getString("toStation"),
                rs.getString("travelDate"),
                rs.getString("departureTime"),
                rs.getInt("price"),
                rs.getInt("totalSeats"),
                rs.getInt("availableSeats")
        );
    }
}
