package com.complaint.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import com.complaint.dto.ComplaintAnalysisRequest;
import com.complaint.dto.ComplaintAnalysisResponse;
import com.complaint.service.ComplaintAnalysisService;
import com.complaint.util.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/complaints/{complaintId}")
@RequiredArgsConstructor
public class ComplaintAnalysisController {

    private final ComplaintAnalysisService analysisService;

    @PostMapping
    public ResponseEntity<ApiResponse<ComplaintAnalysisResponse>> analyze(
            @PathVariable Long complaintId,
            @RequestBody(required = false) ComplaintAnalysisRequest request
    ) {
        ComplaintAnalysisRequest req = request != null ? request : new ComplaintAnalysisRequest();
        req.setComplaintId(complaintId);
        return ResponseEntity.ok(ApiResponse.ok("Complaint analysis completed", analysisService.analyzeComplaint(req)));
    }

    @GetMapping("/analysis")
    public ResponseEntity<ApiResponse<ComplaintAnalysisResponse>> getAnalysis(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint analysis fetched", analysisService.getAnalysisByComplaintId(complaintId)));
    }

    @PutMapping("/analysis")
    public ResponseEntity<ApiResponse<ComplaintAnalysisResponse>> updateAnalysis(
            @PathVariable Long complaintId,
            @RequestBody ComplaintAnalysisRequest request) {
        request.setComplaintId(complaintId);
        return ResponseEntity.ok(ApiResponse.ok("Complaint analysis updated",
                analysisService.updateAnalysis(complaintId, request)));
    }

    @PostMapping("/classify")
    public ResponseEntity<ApiResponse<ComplaintAnalysisResponse>> classify(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint classified",
                analysisService.classifyComplaint(complaintId)));
    }

    @PostMapping("/recommendations")
    public ResponseEntity<ApiResponse<com.complaint.dto.ComplaintRecommendationsResponse>> recommendations(
            @PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Action recommendations generated",
                analysisService.generateRecommendations(complaintId)));
    }
}