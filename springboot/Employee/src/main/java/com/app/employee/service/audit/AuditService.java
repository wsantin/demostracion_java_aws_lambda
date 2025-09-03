package com.app.employee.service.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {
    
    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    
    @Value("${aws.sqs.audit-queue-url}")
    private String auditQueueUrl;
    
    @Value("${app.audit.enabled:true}")
    private boolean auditEnabled;
    
    @Value("${app.audit.async:true}")
    private boolean asyncMode;
    
    @Async
    public CompletableFuture<Void> auditAsync(AuditEvent event) {
        if (!auditEnabled) {
            return CompletableFuture.completedFuture(null);
        }
        
        try {
            sendAuditEvent(event);
        } catch (Exception e) {
            log.error("Failed to send audit event asynchronously", e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    public void audit(AuditEvent event) {
        if (!auditEnabled) {
            return;
        }
        
        if (asyncMode) {
            auditAsync(event);
        } else {
            try {
                sendAuditEvent(event);
            } catch (Exception e) {
                log.error("Failed to send audit event", e);
            }
        }
    }
    
    public void auditEmployeeCreate(String userId, String userName, Long employeeId, 
                                   Map<String, Object> employeeData, String ipAddress) {
        AuditEvent event = AuditEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(AuditEvent.EventType.CREATE.name())
                .entityType("EMPLOYEE")
                .entityId(String.valueOf(employeeId))
                .action("CREATE_EMPLOYEE")
                .userId(userId)
                .userName(userName)
                .timestamp(LocalDateTime.now())
                .ipAddress(ipAddress)
                .newValues(employeeData)
                .status(AuditEvent.Status.SUCCESS.name())
                .build();
        
        audit(event);
    }
    
    public void auditEmployeeUpdate(String userId, String userName, Long employeeId,
                                   Map<String, Object> oldValues, Map<String, Object> newValues,
                                   String ipAddress) {
        AuditEvent event = AuditEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(AuditEvent.EventType.UPDATE.name())
                .entityType("EMPLOYEE")
                .entityId(String.valueOf(employeeId))
                .action("UPDATE_EMPLOYEE")
                .userId(userId)
                .userName(userName)
                .timestamp(LocalDateTime.now())
                .ipAddress(ipAddress)
                .oldValues(oldValues)
                .newValues(newValues)
                .status(AuditEvent.Status.SUCCESS.name())
                .build();
        
        audit(event);
    }
    
    public void auditEmployeeDelete(String userId, String userName, Long employeeId,
                                   Map<String, Object> employeeData, String ipAddress) {
        AuditEvent event = AuditEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(AuditEvent.EventType.DELETE.name())
                .entityType("EMPLOYEE")
                .entityId(String.valueOf(employeeId))
                .action("DELETE_EMPLOYEE")
                .userId(userId)
                .userName(userName)
                .timestamp(LocalDateTime.now())
                .ipAddress(ipAddress)
                .oldValues(employeeData)
                .status(AuditEvent.Status.SUCCESS.name())
                .build();
        
        audit(event);
    }
    
    public void auditEmployeeRead(String userId, String userName, Long employeeId, String ipAddress) {
        AuditEvent event = AuditEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(AuditEvent.EventType.READ.name())
                .entityType("EMPLOYEE")
                .entityId(String.valueOf(employeeId))
                .action("GET_EMPLOYEE")
                .userId(userId)
                .userName(userName)
                .timestamp(LocalDateTime.now())
                .ipAddress(ipAddress)
                .status(AuditEvent.Status.SUCCESS.name())
                .build();
        
        audit(event);
    }
    
    public void auditEmployeeList(String userId, String userName, Map<String, Object> searchParams, String ipAddress) {
        AuditEvent event = AuditEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(AuditEvent.EventType.READ.name())
                .entityType("EMPLOYEE")
                .action("LIST_EMPLOYEES")
                .userId(userId)
                .userName(userName)
                .timestamp(LocalDateTime.now())
                .ipAddress(ipAddress)
                .newValues(searchParams)
                .status(AuditEvent.Status.SUCCESS.name())
                .build();
        
        audit(event);
    }
    
    public void auditError(String userId, String action, String errorMessage, 
                          Map<String, Object> metadata, String ipAddress) {
        AuditEvent event = AuditEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(AuditEvent.EventType.ERROR.name())
                .action(action)
                .userId(userId)
                .timestamp(LocalDateTime.now())
                .ipAddress(ipAddress)
                .metadata(metadata)
                .status(AuditEvent.Status.FAILURE.name())
                .errorMessage(errorMessage)
                .build();
        
        audit(event);
    }
    
    private void sendAuditEvent(AuditEvent event) {
        try {
            // Convert to Lambda-compatible format
            var auditMessage = createLambdaCompatibleMessage(event);
            String messageBody = objectMapper.writeValueAsString(auditMessage);
            
            SendMessageRequest sendMsgRequest = SendMessageRequest.builder()
                    .queueUrl(auditQueueUrl)
                    .messageBody(messageBody)
                    .build();
            
            SendMessageResponse response = sqsClient.sendMessage(sendMsgRequest);
            log.info("Audit event sent to SQS. MessageId: {}, EventId: {}, Action: {}", 
                     response.messageId(), event.getEventId(), event.getAction());
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize audit event for eventId: {}", event.getEventId(), e);
        } catch (Exception e) {
            log.error("Failed to send audit event to SQS for eventId: {}", event.getEventId(), e);
        }
    }
    
    /**
     * Convert AuditEvent to format expected by Lambda function
     */
    private Map<String, Object> createLambdaCompatibleMessage(AuditEvent event) {
        Map<String, Object> message = new HashMap<>();
        message.put("userId", event.getUserId() != null ? event.getUserId() : "system");
        message.put("action", event.getAction());
        message.put("resource", event.getEntityType() != null ? event.getEntityType().toLowerCase() : "employee");
        message.put("resourceId", event.getEntityId());
        message.put("ipAddress", event.getIpAddress() != null ? event.getIpAddress() : "unknown");
        message.put("userAgent", event.getUserAgent() != null ? event.getUserAgent() : "Spring Boot Microservice");
        message.put("status", event.getStatus());
        message.put("timestamp", java.time.Instant.now().toString());
        message.put("requestData", event.getNewValues() != null ? event.getNewValues() : Map.of());
        message.put("responseData", Map.of());
        message.put("sessionId", event.getEventId());
        message.put("correlationId", event.getEventId());
        message.put("errorMessage", event.getErrorMessage());
        
        return message;
    }
}