package utility;

import java.sql.Connection;
import java.sql.DriverManager;

public class BDUtility {
    public static Connection getCon() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Sirf niche wali line dhyan se dekhein:
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/attendance_db", "root", "Priyanshu2006pwd");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}