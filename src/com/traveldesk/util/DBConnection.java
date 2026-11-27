package com.traveldesk.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/travel_desk_db";
    private static final String USER = "root";
    private static final String PASSWORD = "parry@2467!1";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

// Good morning Ma'am. Mera project hai JAVA-P032:
//Employee Travel Approval Desk. 
//Normally companies mein travel approvals email 
//ya Excel par track hote hain, jisse budget cross 
//hone aur ek hi employee ke do trips ki dates clash
//hone ka risk rehta hai.