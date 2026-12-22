package com.complaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ComplaintAssignmentRequest {

    @NotNull(message = "Complaint ID is required")
    private Long complaintId;

    @NotBlank(message = "Assigned officer name is required")
    @Size(max = 120, message = "Officer name must not exceed 120 characters")
    private String assignedOfficerName;

    @Size(max = 60, message = "Officer ID must not exceed 60 characters")
    private String officerId;

    @Size(max = 120, message = "Department name must not exceed 120 characters")
    private String departmentName;

    @Size(max = 500, message = "Assignment remarks must not exceed 500 characters")
    private String assignmentRemarks;
}