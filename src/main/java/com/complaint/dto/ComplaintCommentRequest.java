package com.complaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ComplaintCommentRequest {

    @NotBlank(message = "Comment is required")
    @Size(max = 1000)
    private String comment;

    private String updatedBy;
}
