package com.complaint.dto;

import com.complaint.enums.ComplaintPriority;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComplaintPriorityRequest {
    @NotNull(message = "Priority is required")
    private ComplaintPriority priority;
}
