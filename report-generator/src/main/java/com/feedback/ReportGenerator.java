package com.feedback;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import com.feedback.model.FeedbackReport;
import com.feedback.service.DatabaseService;
import com.feedback.service.ReportEmailService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.time.LocalDate;
import java.util.Map;

@ApplicationScoped
public class ReportGenerator implements RequestHandler<Map<String, Object>, Void> {
    private static final Logger LOG = Logger.getLogger(ReportGenerator.class);
    @Inject
    DatabaseService databaseService;

    @Inject
    ReportEmailService emailService;

    @Override
    public Void handleRequest(Map<String, Object> input, Context context) {
        try {
            LOG.info("Starting weekly report generation");

            // Get date range for the past week
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(7);

            // Fetch report data
            FeedbackReport report = databaseService.generateWeeklyReport(startDate, endDate);

            // Send an email report
            String adminEmail = System.getenv("ADMIN_EMAIL");
            emailService.sendWeeklyReport(adminEmail, report);

            LOG.infof("Weekly report sent successfully to: %s", adminEmail);
            LOG.infof("Report summary - Total: %d, High: %d, Moderate: %d, Low: %d",
                    report.getTotalFeedback(),
                    report.getHighUrgencyCount(),
                    report.getModerateUrgencyCount(),
                    report.getLowUrgencyCount());

        } catch (Exception e) {
            LOG.error("Error generating weekly report", e);
            throw new RuntimeException("Failed to generate weekly report", e);
        }

        return null;
    }
}
