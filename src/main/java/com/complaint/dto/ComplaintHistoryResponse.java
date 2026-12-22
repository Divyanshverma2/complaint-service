package com.complaint.dto;

import com.complaint.enums.ComplaintStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ComplaintHistoryResponse {

    private Long id;
    private Long complaintId;
    private ComplaintStatus previousStatus;
    private ComplaintStatus newStatus;
    private String updatedBy;
    private String remarks;
    private LocalDateTime changedAt;
}
