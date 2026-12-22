package com.complaint.service;

import com.complaint.dto.ComplaintAnalysisRequest;
import com.complaint.dto.ComplaintAnalysisResponse;

public interface ComplaintAnalysisService {

    ComplaintAnalysisResponse analyzeComplaint(ComplaintAnalysisRequest request);

    ComplaintAnalysisResponse getAnalysisByComplaintId(Long complaintId);

    ComplaintAnalysisResponse updateAnalysis(Long complaintId, ComplaintAnalysisRequest request);

    ComplaintAnalysisResponse classifyComplaint(Long complaintId);

    com.complaint.dto.ComplaintRecommendationsResponse generateRecommendations(Long complaintId);
}