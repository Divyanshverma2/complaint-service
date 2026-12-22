package com.complaint.service;

import java.util.List;

import com.complaint.dto.ComplaintRequest;
import com.complaint.dto.ComplaintResponse;
import com.complaint.dto.ComplaintSearchRequest;
import com.complaint.dto.ComplaintStatusRequest;
import com.complaint.entity.ComplaintCategory;

public interface ComplaintService {

    ComplaintCategory create(ComplaintCategory category);

    List<ComplaintCategory> getAllActive();

    ComplaintCategory getById(Long id);

    ComplaintResponse createComplaint(ComplaintRequest request);

    ComplaintResponse getComplaintById(Long id);

    ComplaintResponse getComplaintByTrackingId(String trackingId);

    List<ComplaintResponse> searchComplaints(ComplaintSearchRequest searchRequest);

    ComplaintResponse updateStatus(Long id, ComplaintStatusRequest request);

    void deleteComplaint(Long id);

    List<ComplaintResponse> getAllComplaints();

    ComplaintResponse updateComplaint(Long id, ComplaintRequest request);

    List<ComplaintResponse> getMyComplaints(String email);

    List<ComplaintResponse> getComplaintsByStatus(com.complaint.enums.ComplaintStatus status);

    List<ComplaintResponse> getComplaintsByCategory(String category);

    List<ComplaintResponse> getComplaintsByDistrict(String district);

    ComplaintResponse updatePriority(Long id, com.complaint.enums.ComplaintPriority priority);

    List<String> getDepartments();
}