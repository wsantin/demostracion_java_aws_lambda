package com.postular.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;

public class AuditHandler implements RequestHandler<SQSEvent, String> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String handleRequest(SQSEvent event, Context context) {
        
        try {
            String stage = System.getenv("STAGE");
            context.getLogger().log("Processing SQS audit messages in stage: " + stage);

            int processedMessages = 0;
            
            for (SQSEvent.SQSMessage message : event.getRecords()) {
                processAuditMessage(message, context);
                processedMessages++;
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("timestamp", System.currentTimeMillis());
            response.put("stage", stage);
            response.put("processedMessages", processedMessages);
            response.put("message", "Audit messages processed successfully");

            String jsonResponse = objectMapper.writeValueAsString(response);
            context.getLogger().log("Audit processing completed: " + jsonResponse);
            
            return jsonResponse;

        } catch (Exception e) {
            context.getLogger().log("Error processing audit messages: " + e.getMessage());
            
            try {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("timestamp", System.currentTimeMillis());
                errorResponse.put("error", "Failed to process audit messages");
                errorResponse.put("message", e.getMessage());
                
                return objectMapper.writeValueAsString(errorResponse);
            } catch (Exception jsonError) {
                return "{\"success\":false,\"error\":\"Failed to process and serialize error\"}";
            }
        }
    }

    private void processAuditMessage(SQSEvent.SQSMessage message, Context context) {
        try {
            String messageBody = message.getBody();
            String messageId = message.getMessageId();
            
            context.getLogger().log("Processing audit message ID: " + messageId);
            context.getLogger().log("Message body: " + messageBody);

            Map<String, Object> auditLog = new HashMap<>();
            auditLog.put("messageId", messageId);
            auditLog.put("receivedTimestamp", System.currentTimeMillis());
            auditLog.put("sourceQueue", message.getEventSourceArn());
            auditLog.put("body", messageBody);
            auditLog.put("processingStatus", "completed");

            context.getLogger().log("Audit log created: " + objectMapper.writeValueAsString(auditLog));

        } catch (Exception e) {
            context.getLogger().log("Error processing individual message: " + e.getMessage());
            throw new RuntimeException("Failed to process audit message", e);
        }
    }
}