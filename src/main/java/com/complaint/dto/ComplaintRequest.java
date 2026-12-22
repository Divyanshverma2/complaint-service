package com.complaint.dto;

import com.complaint.enums.ComplaintPriority;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ComplaintRequest {

    @NotBlank(message = "Subject is required")
    @Size(max = 200)
    private String subject;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Complainant name is required")
    @Size(max = 120)
    private String complainantName;

    @NotBlank(message = "Complainant phone is required")
    @Size(max = 20)
    private String complainantPhone;

    @Email(message = "Invalid email format")
    @Size(max = 120)
    private String complainantEmail;

    @NotBlank(message = "District is required")
    @Size(max = 80)
    private String district;

    @Size(max = 100)
    private String tehsilOrBlock;

    @Size(max = 255)
    private String locationAddress;

    private ComplaintPriority priority;

    private Long categoryId;
}