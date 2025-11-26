package com.om.utility;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.om.beans.TrainException;
import com.om.constant.ResponseCode;

public class DBUtil {
    private static Connection con;

    static {
        try {
            // Load the PostgreSQL JDBC driver
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        try {
            // Directly provide the connection details here
            String connectionString = "jdbc:postgresql://localhost:5432/reservation_db";
            String username = "postgres";
            String password = "2403";

            System.out.println("Connecting to the database...");
            con = DriverManager.getConnection(connectionString, username, password);
            System.out.println("Connection Success!!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to get the database connection
    public static Connection getConnection() throws TrainException {
        if (con == null) {
            throw new TrainException(ResponseCode.DATABASE_CONNECTION_FAILURE);
        }
        return con;
    }
}
