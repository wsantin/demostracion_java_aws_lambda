package com.app.employee.service.audit;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditEvent {
    
    private String eventId;
    private String eventType;
    private String entityType;
    private String entityId;
    private String action;
    private String userId;
    private String userName;
    private LocalDateTime timestamp;
    private String ipAddress;
    private String userAgent;
    private Map<String, Object> oldValues;
    private Map<String, Object> newValues;
    private Map<String, Object> metadata;
    private String status;
    private String errorMessage;
    
    public enum EventType {
        CREATE, UPDATE, DELETE, READ, LOGIN, LOGOUT, EXPORT, IMPORT, ERROR
    }
    
    public enum Status {
        SUCCESS, FAILURE, PARTIAL
    }
}