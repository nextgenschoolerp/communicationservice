package com.kvs.erp.communication.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentSlotResponse {

    private UUID slotId;
    private String tenantId;
    private String hostUserId;
    private String hostName;
    private LocalDate slotDate;
    private String startTime;
    private String endTime;
    private Boolean isBooked;
    private String bookedByParentId;
    private String bookedByParentName;
}
