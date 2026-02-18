package com.feedback;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feedback.model.FeedbackMessage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CriticalAlertHandlerTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void highUrgencyTriggersCriticalAlert() throws Exception {
        TestHandler handler = new TestHandler();
        SQSEvent event = buildSnsWrappedSqsEvent(buildFeedback("HIGH"));

        handler.handleRequest(event, null);

        assertTrue(handler.storeCalled);
        assertTrue(handler.alertCalled);
        assertNotNull(handler.alertedFeedback);
        assertEquals("HIGH", handler.alertedFeedback.getUrgencyStatus());
    }

    @Test
    void duplicateHighUrgencyDoesNotTriggerCriticalAlert() throws Exception {
        TestHandler handler = new TestHandler(false);
        SQSEvent event = buildSnsWrappedSqsEvent(buildFeedback("HIGH"));

        handler.handleRequest(event, null);

        assertTrue(handler.storeCalled);
        assertFalse(handler.alertCalled);
    }

    @Test
    void lowUrgencyDoesNotTriggerCriticalAlert() throws Exception {
        TestHandler handler = new TestHandler();
        SQSEvent event = buildSnsWrappedSqsEvent(buildFeedback("LOW"));

        handler.handleRequest(event, null);

        assertTrue(handler.storeCalled);
        assertFalse(handler.alertCalled);
    }

    private static FeedbackMessage buildFeedback(String urgency) {
        FeedbackMessage feedback = new FeedbackMessage();
        feedback.setId("2f3c8a3c-2e8d-4f9b-9db8-8a4e7e5c1234");
        feedback.setDescription("Test feedback");
        feedback.setGrade(2);
        feedback.setUrgencyStatus(urgency);
        feedback.setTimestamp(Instant.parse("2026-02-17T15:30:00Z").toString());
        return feedback;
    }

    private static SQSEvent buildSnsWrappedSqsEvent(FeedbackMessage feedback) throws Exception {
        String messageJson = MAPPER.writeValueAsString(feedback);
        String snsWrapper = MAPPER.writeValueAsString(Map.of(
                "Type", "Notification",
                "Message", messageJson
        ));

        SQSEvent.SQSMessage sqsMessage = new SQSEvent.SQSMessage();
        sqsMessage.setBody(snsWrapper);

        SQSEvent event = new SQSEvent();
        event.setRecords(List.of(sqsMessage));
        return event;
    }

    private static class TestHandler extends CriticalAlertHandler {
        boolean storeCalled;
        boolean alertCalled;
        FeedbackMessage alertedFeedback;
        boolean storeResult = true;

        TestHandler() {
        }

        TestHandler(boolean storeResult) {
            this.storeResult = storeResult;
        }

        @Override
        protected boolean storeFeedback(FeedbackMessage feedback) {
            storeCalled = true;
            return storeResult;
        }

        @Override
        protected void sendCriticalAlert(FeedbackMessage feedback) {
            alertCalled = true;
            alertedFeedback = feedback;
        }
    }
}
