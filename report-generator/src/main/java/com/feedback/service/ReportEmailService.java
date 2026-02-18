package com.feedback.service;

import com.feedback.model.DailyStats;
import com.feedback.model.FeedbackReport;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@ApplicationScoped
public class ReportEmailService {

    private static final Logger LOG = Logger.getLogger(ReportEmailService.class);

    @Inject
    SesClient sesClient;

    private boolean ownsClient;

    @PostConstruct
    void initClient() {
        ensureClient();
    }

    @PreDestroy
    void shutdownClient() {
        if (ownsClient && sesClient != null) {
            sesClient.close();
        }
    }

    public void sendWeeklyReport(String toAddress, FeedbackReport report) {
        ensureClient();
        String subject = String.format("Weekly Course Feedback Report (%s to %s)",
                report.getStartDate().format(DateTimeFormatter.ISO_LOCAL_DATE),
                report.getEndDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
        );

        String htmlBody = buildReportHtml(report);

        try {
            Content subjectContent = Content.builder().data(subject).build();
            Content htmlContent = Content.builder().data(htmlBody).build();
            Body body = Body.builder().html(htmlContent).build();
            Message message = Message.builder().subject(subjectContent).body(body).build();
            Destination destination = Destination.builder().toAddresses(toAddress).build();

            SendEmailRequest emailRequest = SendEmailRequest.builder()
                    .destination(destination)
                    .message(message)
                    .source(toAddress)
                    .build();

            SendEmailResponse response = sesClient.sendEmail(emailRequest);
            LOG.infof("Weekly report email sent successfully. MessageId: %s", response.messageId());

        } catch (Exception e) {
            LOG.error("Error sending weekly report email", e);
            throw new RuntimeException("Failed to send weekly report email", e);
        }
    }

    private String buildReportHtml(FeedbackReport report) {
        StringBuilder html = new StringBuilder();

        html.append("""
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 800px; margin: 0 auto; padding: 20px; }
                    .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); 
                             color: white; padding: 30px; border-radius: 5px; text-align: center; }
                    .summary { display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; margin: 20px 0; }
                    .stat-card { background-color: #f8f9fa; padding: 20px; border-radius: 5px; 
                                border-left: 4px solid #667eea; }
                    .stat-value { font-size: 32px; font-weight: bold; color: #667eea; }
                    .stat-label { color: #6c757d; font-size: 14px; margin-top: 5px; }
                    .section { margin: 30px 0; }
                    .section-title { font-size: 20px; font-weight: bold; color: #495057; 
                                    border-bottom: 2px solid #667eea; padding-bottom: 10px; margin-bottom: 20px; }
                    table { width: 100%%; border-collapse: collapse; margin: 20px 0; }
                    th { background-color: #667eea; color: white; padding: 12px; text-align: left; }
                    td { padding: 12px; border-bottom: 1px solid #dee2e6; }
                    tr:hover { background-color: #f8f9fa; }
                    .urgency-high { color: #dc3545; font-weight: bold; }
                    .urgency-moderate { color: #ffc107; font-weight: bold; }
                    .urgency-low { color: #28a745; font-weight: bold; }
                    .footer { margin-top: 40px; padding: 20px; background-color: #f8f9fa; 
                             border-radius: 5px; text-align: center; font-size: 12px; color: #6c757d; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>📊 Weekly Course Feedback Report</h1>
                        <p>%s to %s</p>
                    </div>
            """.formatted(
                report.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
                report.getEndDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
        ));

        // Summary section
        html.append("""
                    <div class="summary">
                        <div class="stat-card">
                            <div class="stat-value">%d</div>
                            <div class="stat-label">Total Feedback</div>
                        </div>
                        <div class="stat-card">
                            <div class="stat-value" style="color: #dc3545;">%d</div>
                            <div class="stat-label">High Urgency</div>
                        </div>
                        <div class="stat-card">
                            <div class="stat-value" style="color: #ffc107;">%d</div>
                            <div class="stat-label">Moderate Urgency</div>
                        </div>
                        <div class="stat-card">
                            <div class="stat-value" style="color: #28a745;">%d</div>
                            <div class="stat-label">Low Urgency</div>
                        </div>
                    </div>
            """.formatted(
                report.getTotalFeedback(),
                report.getHighUrgencyCount(),
                report.getModerateUrgencyCount(),
                report.getLowUrgencyCount()
        ));

        // Daily breakdown section
        html.append("""
                    <div class="section">
                        <div class="section-title">📅 Daily Breakdown</div>
                        <table>
                            <thead>
                                <tr>
                                    <th>Date</th>
                                    <th>Total</th>
                                    <th>High</th>
                                    <th>Moderate</th>
                                    <th>Low</th>
                                </tr>
                            </thead>
                            <tbody>
            """);

        for (Map.Entry<LocalDate, DailyStats> entry : report.getDailyBreakdown().entrySet()) {
            LocalDate date = entry.getKey();
            DailyStats stats = entry.getValue();
            html.append("""
                                <tr>
                                    <td>%s</td>
                                    <td><strong>%d</strong></td>
                                    <td class="urgency-high">%d</td>
                                    <td class="urgency-moderate">%d</td>
                                    <td class="urgency-low">%d</td>
                                </tr>
                """.formatted(
                    date.format(DateTimeFormatter.ofPattern("MMM dd")),
                    stats.getTotalCount(),
                    stats.getHighCount(),
                    stats.getModerateCount(),
                    stats.getLowCount()
            ));
        }

        html.append("""
                            </tbody>
                        </table>
                    </div>
            """);

        // Detailed feedback section
        html.append("""
                    <div class="section">
                        <div class="section-title">📝 Detailed Feedback</div>
                        <table>
                            <thead>
                                <tr>
                                    <th>Date</th>
                                    <th>Description</th>
                                    <th>Grade</th>
                                    <th>Urgency</th>
                                </tr>
                            </thead>
                            <tbody>
            """);

        for (FeedbackReport.FeedbackDetail detail : report.getFeedbackDetails()) {
            String urgencyClass = switch (detail.getUrgencyStatus()) {
                case "HIGH" -> "urgency-high";
                case "MODERATE" -> "urgency-moderate";
                case "LOW" -> "urgency-low";
                default -> "";
            };

            html.append("""
                                <tr>
                                    <td>%s</td>
                                    <td>%s</td>
                                    <td>%d / 10</td>
                                    <td class="%s">%s</td>
                                </tr>
                """.formatted(
                    detail.getTimestamp().substring(0, 10),
                    detail.getDescription(),
                    detail.getGrade(),
                    urgencyClass,
                    detail.getUrgencyStatus()
            ));
        }

        html.append("""
                            </tbody>
                        </table>
                    </div>
                    <div class="footer">
                        <p>This is an automated weekly report from the Course Feedback System.</p>
                        <p>Generated on %s</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"))));

        return html.toString();
    }

    private void ensureClient() {
        if (sesClient == null) {
            sesClient = SesClient.builder()
                    .region(resolveRegion())
                    .credentialsProvider(DefaultCredentialsProvider.create())
                    .build();
            ownsClient = true;
            LOG.warn("SesClient was not injected. Using a default SDK client.");
        }
    }

    private Region resolveRegion() {
        String region = System.getenv("AWS_REGION");
        if (region == null || region.isBlank()) {
            region = System.getenv("AWS_DEFAULT_REGION");
        }
        if (region == null || region.isBlank()) {
            LOG.warn("AWS region not set. Falling back to us-east-1.");
            region = "us-east-1";
        }
        return Region.of(region);
    }
}
