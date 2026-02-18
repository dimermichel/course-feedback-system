package com.feedback;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feedback.model.FeedbackMessage;
import com.feedback.service.EmailService;
import org.jboss.logging.Logger;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@ApplicationScoped
public class CriticalAlertHandler implements RequestHandler<SQSEvent, Void> {

    private static final Logger LOG = Logger.getLogger(CriticalAlertHandler.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Inject
    EmailService emailService;

    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        for (SQSEvent.SQSMessage message : event.getRecords()) {
            try {
                // Parse the message body
                String messageBody = message.getBody();
                LOG.infof("Processing message: %s", messageBody);

                // Extract the actual message from SNS wrapper
                JsonNode snsMessage = objectMapper.readTree(messageBody);
                String actualMessage = snsMessage.get("Message").asText();

                FeedbackMessage feedback = objectMapper.readValue(actualMessage, FeedbackMessage.class);

                // Store in a database
                boolean stored = storeFeedback(feedback);

                // Send critical alert if urgency is HIGH
                if (stored && "HIGH".equals(feedback.getUrgencyStatus())) {
                    sendCriticalAlert(feedback);
                }

                LOG.infof("Successfully processed feedback: %s", feedback.getId());

            } catch (Exception e) {
                LOG.error("Error processing message", e);
                throw new RuntimeException("Failed to process message", e);
            }
        }
        return null;
    }

    protected boolean storeFeedback(FeedbackMessage feedback) throws Exception {
        String dbSecretArn = System.getenv("DB_SECRET_ARN");
        SecretsManagerClient secretsClient =
                SecretsManagerClient.create();

        String secretString = secretsClient.getSecretValue(
                r -> r.secretId(dbSecretArn)
        ).secretString();

        com.fasterxml.jackson.databind.JsonNode dbConfig = objectMapper.readTree(secretString);

        String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s",
                dbConfig.get("host").asText(),
                dbConfig.get("port").asText(),
                dbConfig.get("database").asText()
        );

        try (Connection conn = DriverManager.getConnection(
                jdbcUrl,
                dbConfig.get("username").asText(),
                dbConfig.get("password").asText()
        )) {
            String sql = "INSERT INTO feedback (id, description, grade, urgency_status, created_at, processed, email_sent) " +
                    "VALUES (CAST(? AS UUID), ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (id) DO NOTHING";

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, feedback.getId());
                stmt.setString(2, feedback.getDescription());
                stmt.setInt(3, feedback.getGrade());
                stmt.setString(4, feedback.getUrgencyStatus());
                stmt.setTimestamp(5, java.sql.Timestamp.from(Instant.parse(feedback.getTimestamp())));
                stmt.setBoolean(6, true);
                stmt.setBoolean(7, "HIGH".equals(feedback.getUrgencyStatus()));

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    LOG.infof("Feedback stored in database: %s", feedback.getId());
                    return true;
                }
                LOG.infof("Feedback already exists, skipping insert: %s", feedback.getId());
                return false;
            }
        }
    }

    protected void sendCriticalAlert(FeedbackMessage feedback) {
        String adminEmail = System.getenv("ADMIN_EMAIL");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z")
                .withZone(ZoneId.systemDefault());
        String formattedDate = formatter.format(Instant.parse(feedback.getTimestamp()));

        String subject = "[CRITICAL] Course Feedback Alert";

        String body = String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #dc3545; color: white; padding: 20px; border-radius: 5px; }
                    .content { background-color: #f8f9fa; padding: 20px; border-radius: 5px; margin-top: 20px; }
                    .field { margin-bottom: 15px; }
                    .label { font-weight: bold; color: #495057; }
                    .value { color: #212529; margin-top: 5px; }
                    .footer { margin-top: 20px; font-size: 12px; color: #6c757d; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h2>🚨 Critical Feedback Alert</h2>
                        <p>A student has submitted critical feedback that requires immediate attention.</p>
                    </div>
                    <div class="content">
                        <div class="field">
                            <div class="label">Description:</div>
                            <div class="value">%s</div>
                        </div>
                        <div class="field">
                            <div class="label">Grade:</div>
                            <div class="value">%d / 10</div>
                        </div>
                        <div class="field">
                            <div class="label">Urgency Status:</div>
                            <div class="value"><strong>%s</strong></div>
                        </div>
                        <div class="field">
                            <div class="label">Date Sent:</div>
                            <div class="value">%s</div>
                        </div>
                        <div class="field">
                            <div class="label">Feedback ID:</div>
                            <div class="value">%s</div>
                        </div>
                    </div>
                    <div class="footer">
                        <p>This is an automated message from the Course Feedback System.</p>
                        <p>Please review and take appropriate action.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
                feedback.getDescription(),
                feedback.getGrade(),
                feedback.getUrgencyStatus(),
                formattedDate,
                feedback.getId()
        );

        emailService.sendEmail(adminEmail, subject, body);
        LOG.infof("Critical alert sent to: %s", adminEmail);
    }
}
