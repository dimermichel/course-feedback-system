package com.feedback.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.jboss.logging.Logger;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.*;

@ApplicationScoped
public class EmailService {

    private static final Logger LOG = Logger.getLogger(EmailService.class);

    @Inject
    SesClient sesClient;

    private boolean ownsClient;

    @PostConstruct
    void initClient() {
        if (sesClient == null) {
            sesClient = SesClient.builder()
                    .region(resolveRegion())
                    .credentialsProvider(DefaultCredentialsProvider.create())
                    .build();
            ownsClient = true;
            LOG.warn("SesClient was not injected. Using a default SDK client.");
        }
    }

    @PreDestroy
    void shutdownClient() {
        if (ownsClient && sesClient != null) {
            sesClient.close();
        }
    }

    public void sendEmail(String toAddress, String subject, String htmlBody) {
        try {
            Content subjectContent = Content.builder()
                    .data(subject)
                    .build();

            Content htmlContent = Content.builder()
                    .data(htmlBody)
                    .build();

            Body body = Body.builder()
                    .html(htmlContent)
                    .build();

            Message message = Message.builder()
                    .subject(subjectContent)
                    .body(body)
                    .build();

            Destination destination = Destination.builder()
                    .toAddresses(toAddress)
                    .build();

            SendEmailRequest emailRequest = SendEmailRequest.builder()
                    .destination(destination)
                    .message(message)
                    .source(toAddress) // Using the same email as both from and to (must be verified in SES)
                    .build();

            SendEmailResponse response = sesClient.sendEmail(emailRequest);
            LOG.infof("Email sent successfully. MessageId: %s", response.messageId());

        } catch (Exception e) {
            LOG.error("Error sending email", e);
            throw new RuntimeException("Failed to send email", e);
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
