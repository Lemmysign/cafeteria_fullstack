package Evercare_CafeteriaApp.SessionsCleanUp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SessionCleanupJob {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Scheduled(cron = "0 0 0 * * *") // runs at 00:00 midnight daily
    public void cleanUpExpiredSessions() {
        int deleted = jdbcTemplate.update(
                "DELETE FROM spring_session WHERE expiry_time < EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000"
        );
        System.out.println("🧹 Deleted " + deleted + " expired sessions from DB");
    }
}
