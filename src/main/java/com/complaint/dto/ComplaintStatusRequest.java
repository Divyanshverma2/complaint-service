package com.complaint.dto;

import com.complaint.enums.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComplaintStatusRequest {

    @NotNull(message = "Status is required")
    private ComplaintStatus status;

    private String updatedBy;

    private String remarks;

    private String assignedOfficerName;

    private String officerId;

    private String departmentName;
}