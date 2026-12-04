package com.kvs.erp.communication.dto;

import com.kvs.erp.communication.enums.BroadcastPriority;
import com.kvs.erp.communication.enums.ChannelType;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BroadcastResponse {

    private UUID broadcastId;
    private String tenantId;
    private String senderUserId;
    private String senderName;
    private String title;
    private String messageBody;
    private String targetAudience;
    private ChannelType channel;
    private BroadcastPriority priority;
    private String status;
    private Boolean isPinned;
    private Instant pinnedUntil;
    private Boolean isArchived;
    private Instant archivedAt;
    private Instant createdAt;
    /** delivery rows by status: QUEUED, SENT, DELIVERED, READ, FAILED, SKIPPED (only those present) */
    private java.util.Map<String, Long> delivery;
}
