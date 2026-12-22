package com.complaint.dto;

import com.complaint.enums.ComplaintPriority;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ComplaintAnalysisResponse {

    private Long id;
    private Long complaintId;
    private String trackingId;
    private String sentiment;
    private Double urgencyScore;
    private ComplaintPriority suggestedPriority;
    private String suggestedDepartment;
    private String summary;
    private String extractedKeywords;
    private LocalDateTime analyzedAt;
}