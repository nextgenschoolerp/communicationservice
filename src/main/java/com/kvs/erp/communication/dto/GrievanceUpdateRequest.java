package com.kvs.erp.communication.dto;

import com.kvs.erp.communication.enums.TicketStatus;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrievanceUpdateRequest {

    private TicketStatus status;
    private String assignedToUserId;
    private String resolutionNotes;
}
