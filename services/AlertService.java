package services;

import db.DatabaseHelper;

import java.sql.*;
import java.util.concurrent.*;

public class AlertService {
    private static final long CHECK_INTERVAL = 30; // minutes

    public static void start() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            try (Connection conn = DatabaseHelper.getConnection()) {
                String sql = """ 
                    SELECT Title, DueDate 
                    FROM Tasks 
                    WHERE Status <> 2 
                    AND DATEDIFF(HOUR, SYSUTCDATETIME(), DueDate) BETWEEN 0 AND 48
                """;
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    System.out.println("Reminder: " + rs.getString("Title") + 
                                       " is due on " + rs.getTimestamp("DueDate"));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }, 0, CHECK_INTERVAL, TimeUnit.MINUTES);
    }
}
