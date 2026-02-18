package com.feedback;

import com.feedback.model.FeedbackRequest;
import com.feedback.model.FeedbackResponse;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import com.feedback.util.SNSPublisher;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.time.Instant;
import java.util.UUID;

@Path("/feedback")
public class FeedbackHandler {

    private static final Logger LOG = Logger.getLogger(FeedbackHandler.class);

    @Inject
    SNSPublisher snsPublisher;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response handleFeedback(FeedbackRequest request) {
        try {
            // Validate input
            if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new FeedbackResponse("Description is required", null, null))
                        .build();
            }

            if (request.getGrade() < 0 || request.getGrade() > 10) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new FeedbackResponse("Grade must be between 0 and 10", null, null))
                        .build();
            }

            // Determine urgency status
            String urgencyStatus = determineUrgencyStatus(request.getGrade());

            // Generate feedback ID
            String feedbackId = UUID.randomUUID().toString();

            // Create a message for SNS
            String message = String.format(
                    "{\"id\":\"%s\",\"description\":\"%s\",\"grade\":%d,\"urgencyStatus\":\"%s\",\"timestamp\":\"%s\"}",
                    feedbackId,
                    request.getDescription().replace("\"", "\\\""),
                    request.getGrade(),
                    urgencyStatus,
                    Instant.now().toString()
            );

            // Publish to SNS
            snsPublisher.publish(message);

            LOG.infof("Feedback received: ID=%s, Grade=%d, Urgency=%s",
                    feedbackId, request.getGrade(), urgencyStatus);

            return Response.ok(new FeedbackResponse(
                    "Feedback received successfully",
                    feedbackId,
                    urgencyStatus
            )).build();

        } catch (Exception e) {
            LOG.error("Error processing feedback", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new FeedbackResponse("Error processing feedback: " + e.getMessage(), null, null))
                    .build();
        }
    }

    private String determineUrgencyStatus(int grade) {
        if (grade <= 3) {
            return "HIGH";
        } else if (grade <= 6) {
            return "MODERATE";
        } else {
            return "LOW";
        }
    }
}
