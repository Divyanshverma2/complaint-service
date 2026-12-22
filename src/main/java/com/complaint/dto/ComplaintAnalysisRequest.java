package com.complaint.dto;

import com.complaint.enums.ComplaintPriority;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComplaintAnalysisRequest {

    @NotNull(message = "Complaint ID is required")
    private Long complaintId;

    private boolean autoApplyPriority = true;
    private boolean autoAssignCategory = true;
    private String sentiment;
    private Double urgencyScore;
    private ComplaintPriority suggestedPriority;
    private String suggestedDepartment;
    private String summary;
    private String extractedKeywords;
}