
package com.interview;

import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionTest {

    public static void main(String[] args) {

        try (Connection con = DBConnection.getConnection()) {

            System.out.println(
                "MySQL connected successfully!"
            );

            System.out.println(
                "Database: " +
                con.getCatalog()
            );

        } catch (SQLException e) {
            System.out.println(
                "Connection failed: " + e.getMessage()
            );
        }
    }
}
