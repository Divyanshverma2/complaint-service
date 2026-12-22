package com.complaint.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ComplaintAssignmentResponse {

    private Long id;

    private Long complaintId;

    private String assignedOfficerName;

    private String officerId;

    private String departmentName;

    private String assignmentRemarks;
}