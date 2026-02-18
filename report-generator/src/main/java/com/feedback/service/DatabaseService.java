package com.feedback.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feedback.model.DailyStats;
import com.feedback.model.FeedbackReport;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@ApplicationScoped
public class DatabaseService {
    private static final Logger LOG = Logger.getLogger(DatabaseService.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public FeedbackReport generateWeeklyReport(LocalDate startDate, LocalDate endDate) throws Exception {
        String dbSecretArn = System.getenv("DB_SECRET_ARN");
        SecretsManagerClient secretsClient = SecretsManagerClient.create();

        String secretString = secretsClient.getSecretValue(r -> r.secretId(dbSecretArn)).secretString();
        JsonNode dbConfig = objectMapper.readTree(secretString);

        String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s",
                dbConfig.get("host").asText(),
                dbConfig.get("port").asText(),
                dbConfig.get("database").asText()
        );

        FeedbackReport report = new FeedbackReport();
        report.setStartDate(startDate);
        report.setEndDate(endDate);

        try (Connection conn = DriverManager.getConnection(
                jdbcUrl,
                dbConfig.get("username").asText(),
                dbConfig.get("password").asText()
        )) {
            LOG.infof("Connected to database: %s", jdbcUrl);
            LOG.infof("Generating weekly report between %s and %s", startDate, endDate);
            // Get overall statistics
            fetchOverallStats(conn, startDate, endDate, report);

            // Get a daily breakdown
            Map<LocalDate, DailyStats> dailyBreakdown = fetchDailyBreakdown(conn, startDate, endDate);
            report.setDailyBreakdown(dailyBreakdown);

            // Get detailed feedback
            List<FeedbackReport.FeedbackDetail> details = fetchFeedbackDetails(conn, startDate, endDate);
            report.setFeedbackDetails(details);
        }

        return report;
    }

    private void fetchOverallStats(Connection conn, LocalDate startDate, LocalDate endDate, FeedbackReport report)
            throws SQLException {
        String sql = """
            SELECT 
                COUNT(*) as total,
                SUM(CASE WHEN urgency_status = 'HIGH' THEN 1 ELSE 0 END) as high_count,
                SUM(CASE WHEN urgency_status = 'MODERATE' THEN 1 ELSE 0 END) as moderate_count,
                SUM(CASE WHEN urgency_status = 'LOW' THEN 1 ELSE 0 END) as low_count
            FROM feedback
            WHERE DATE(created_at) BETWEEN ? AND ?
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = stmt.executeQuery()) {
                LOG.info("Fetched overall statistics");
                if (rs.next()) {
                    report.setTotalFeedback(rs.getInt("total"));
                    report.setHighUrgencyCount(rs.getInt("high_count"));
                    report.setModerateUrgencyCount(rs.getInt("moderate_count"));
                    report.setLowUrgencyCount(rs.getInt("low_count"));
                }
            }
        }
    }

    private Map<LocalDate, DailyStats> fetchDailyBreakdown(Connection conn, LocalDate startDate, LocalDate endDate)
            throws SQLException {
        Map<LocalDate, DailyStats> dailyBreakdown = new TreeMap<>();

        String sql = """
            SELECT 
                DATE(created_at) as feedback_date,
                COUNT(*) as total_count,
                SUM(CASE WHEN urgency_status = 'HIGH' THEN 1 ELSE 0 END) as high_count,
                SUM(CASE WHEN urgency_status = 'MODERATE' THEN 1 ELSE 0 END) as moderate_count,
                SUM(CASE WHEN urgency_status = 'LOW' THEN 1 ELSE 0 END) as low_count
            FROM feedback
            WHERE DATE(created_at) BETWEEN ? AND ?
            GROUP BY DATE(created_at)
            ORDER BY feedback_date
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LocalDate date = rs.getDate("feedback_date").toLocalDate();
                    DailyStats stats = new DailyStats(
                            rs.getInt("total_count"),
                            rs.getInt("high_count"),
                            rs.getInt("moderate_count"),
                            rs.getInt("low_count")
                    );
                    dailyBreakdown.put(date, stats);
                }
                LOG.infof("Fetched daily breakdown for %d days", dailyBreakdown.size());
            }
        }

        return dailyBreakdown;
    }

    private List<FeedbackReport.FeedbackDetail> fetchFeedbackDetails(Connection conn, LocalDate startDate, LocalDate endDate)
            throws SQLException {
        List<FeedbackReport.FeedbackDetail> details = new ArrayList<>();

        String sql = """
            SELECT id, description, grade, urgency_status, created_at
            FROM feedback
            WHERE DATE(created_at) BETWEEN ? AND ?
            ORDER BY created_at DESC
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    FeedbackReport.FeedbackDetail detail = new FeedbackReport.FeedbackDetail(
                            rs.getString("id"),
                            rs.getString("description"),
                            rs.getInt("grade"),
                            rs.getString("urgency_status"),
                            rs.getTimestamp("created_at").toString()
                    );
                    details.add(detail);
                }
                LOG.infof("Fetched %d feedback details", details.size());
            }
        }

        return details;
    }
}
