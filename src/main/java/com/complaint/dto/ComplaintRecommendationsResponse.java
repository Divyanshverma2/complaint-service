package com.complaint.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintRecommendationsResponse {
    private Long complaintId;
    private List<String> recommendations;
}
