package model;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {

    public static int insert(Ticket ticket, Connection conn) throws Exception {
        String sql = "INSERT INTO Tickets(userId,scheduleId,quantity,totalPrice,timeBooked) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ticket.getUserId());
            ps.setInt(2, ticket.getScheduleId());
            ps.setInt(3, ticket.getQuantity());
            ps.setInt(4, ticket.getTotalPrice());
            ps.setTimestamp(5, Timestamp.valueOf(ticket.getTimeBooked()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public static List<Ticket> getAllByUser(int userId) throws Exception {
        List<Ticket> list = new ArrayList<>();
        String sql = "SELECT t.* ,s.nameTrain, s.fromStation,s.toStation,s.travelDate,s.departureTime FROM Tickets t " +
                "JOIN TrainSchedule s ON t.scheduleId=s.id WHERE t.userId=? ORDER BY t.timeBooked DESC";
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Ticket(
                        rs.getInt("id"),
                        rs.getInt("userId"),
                        rs.getInt("scheduleId"),
                        rs.getInt("quantity"),
                        rs.getInt("totalPrice"),
                        rs.getTimestamp("timeBooked").toLocalDateTime(),
                        rs.getString("nameTrain"),
                        rs.getString("fromStation"),
                        rs.getString("toStation"),
                        rs.getString("travelDate"),
                        rs.getString("departureTime")
                ));
            }
        }
        return list;
    }
    public static List<Ticket> getAllUser() throws Exception {
        List<Ticket> list = new ArrayList<>();
        String sql = "SELECT t.* ,s.nameTrain, s.fromStation,s.toStation,s.travelDate,s.departureTime FROM Tickets t " +
                "JOIN TrainSchedule s ON t.scheduleId=s.id  ORDER BY t.timeBooked DESC";
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Ticket(
                        rs.getInt("id"),
                        rs.getInt("userId"),
                        rs.getInt("scheduleId"),
                        rs.getInt("quantity"),
                        rs.getInt("totalPrice"),
                        rs.getTimestamp("timeBooked").toLocalDateTime(),
                        rs.getString("nameTrain"),
                        rs.getString("fromStation"),
                        rs.getString("toStation"),
                        rs.getString("travelDate"),
                        rs.getString("departureTime")
                ));
            }
        }
        return list;
    }

    public static boolean delete(int ticketId) throws Exception {
        String sql = "DELETE FROM Tickets WHERE id=?";
        try (Connection conn = JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            return ps.executeUpdate() > 0;
        }
    }
    public static boolean hasTickets(int scheduleId, Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Tickets WHERE scheduleId = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

}
