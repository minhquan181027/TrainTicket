package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BankAccountDAO {
    public static List<BankAccount> findByUserId(int userId) throws  Exception{
        List<BankAccount> list = new ArrayList<>();
        String sql = "SELECT * FROM BankAccount WHERE UserId = ?";

        try (Connection conn= JDBC.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()){
                    list.add(mapRow(rs));
                }
            }
            }
        return list;
    }

    public static boolean updateBalance(String accountNumber, String bankName, double fee) throws  SQLException{
        String sql = """
        UPDATE BankAccount
        SET Balance = Balance - ?
        WHERE AccountNumber = ?
        AND BankName = ?
        AND Balance >= ?
                       """;

        try(Connection conn=JDBC.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1,fee);
            ps.setString(2,accountNumber);
            ps.setString(3,bankName);
            ps.setDouble(4,fee);
            return ps.executeUpdate()>0;
        }
    }

    public static BankAccount mapRow(ResultSet rs) throws SQLException {
        return new BankAccount(
                rs.getString("AccountNumber"),
                rs.getString("BankName"),
                rs.getInt("UserId"),
                rs.getString("Password"),
                rs.getString("OTPCode"),
                rs.getFloat("Balance")
        );
    }

}
