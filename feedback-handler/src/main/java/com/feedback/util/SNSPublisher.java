package com.feedback.util;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;


import org.jboss.logging.Logger;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

@ApplicationScoped
public class SNSPublisher {

    private static final Logger LOG = Logger.getLogger(SNSPublisher.class);

    @ConfigProperty(name = "SNS_TOPIC_ARN")
    String snsTopicArn;

    @Inject
    SnsClient snsClient;

    public void publish(String message) {
        try {
            PublishRequest publishRequest = PublishRequest.builder()
                    .topicArn(snsTopicArn)
                    .message(message)
                    .build();

            PublishResponse response = snsClient.publish(publishRequest);
            LOG.infof("Message published to SNS: MessageId=%s", response.messageId());
        } catch (Exception e) {
            LOG.error("Error publishing to SNS", e);
            throw new RuntimeException("Failed to publish message to SNS", e);
        }
    }
}
