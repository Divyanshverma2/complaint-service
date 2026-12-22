package com.complaint.dto;

import com.complaint.enums.ComplaintPriority;
import com.complaint.enums.ComplaintStatus;
import lombok.Data;

@Data
public class ComplaintSearchRequest {

    private String trackingId;
    private ComplaintStatus status;
    private ComplaintPriority priority;
    private String district;
    private Long categoryId;
    private String keyword;
}