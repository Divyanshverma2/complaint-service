package com.complaint.service;

import java.util.List;

import com.complaint.dto.ComplaintAssignmentRequest;
import com.complaint.dto.ComplaintAssignmentResponse;

public interface ComplaintAssignmentService {

    ComplaintAssignmentResponse createOrUpdateAssignment(ComplaintAssignmentRequest request);

    List<ComplaintAssignmentResponse> getAllAssignments();

    ComplaintAssignmentResponse getAssignmentById(Long id);

    ComplaintAssignmentResponse getAssignmentByComplaintId(Long complaintId);

    ComplaintAssignmentResponse updateAssignment(Long id, ComplaintAssignmentRequest request);

    void deleteAssignment(Long id);
}
