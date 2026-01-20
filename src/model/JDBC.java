package model;

import java.sql.Connection;
import java.sql.DriverManager;

public class JDBC {

    public static Connection getConnection() {
        Connection connection = null;
        try {
            String serverName = "127.0.0.1";
            String login = "sa";
            String password = "123";
            String databaseName = "TrainTicket";

            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            String url = "jdbc:sqlserver://" + serverName
                    + ":1433;databaseName=" + databaseName
                    + ";encrypt=false;trustServerCertificate=true";

            connection = DriverManager.getConnection(url, login, password);

            System.out.println("Kết nối thành công với database: " + databaseName);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return connection;
    }

    public static void closeConnection(Connection connection) {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (Exception e) {
        }
    }
}
