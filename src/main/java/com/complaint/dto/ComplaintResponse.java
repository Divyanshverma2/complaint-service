package com.complaint.dto;

import com.complaint.enums.ComplaintPriority;
import com.complaint.enums.ComplaintStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ComplaintResponse {

    private Long id;
    private String trackingId;
    private String subject;
    private String description;
    private String complainantName;
    private String complainantPhone;
    private String complainantEmail;
    private String district;
    private String tehsilOrBlock;
    private String locationAddress;
    private ComplaintStatus status;
    private ComplaintPriority priority;
    private Long categoryId;
    private String categoryName;
    private String departmentName;
    private String assignedOfficerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
}