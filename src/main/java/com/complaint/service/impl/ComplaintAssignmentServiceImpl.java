package com.complaint.service.impl;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.complaint.dto.ComplaintAssignmentRequest;
import com.complaint.dto.ComplaintAssignmentResponse;
import com.complaint.entity.Complaint;
import com.complaint.entity.ComplaintAssignment;
import com.complaint.repository.ComplaintAssignmentRepository;
import com.complaint.repository.ComplaintRepository;
import com.complaint.service.ComplaintAssignmentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComplaintAssignmentServiceImpl implements ComplaintAssignmentService {

    private final ComplaintAssignmentRepository assignmentRepository;
    private final ComplaintRepository complaintRepository;

    @Override
    @Transactional
    public ComplaintAssignmentResponse createOrUpdateAssignment(ComplaintAssignmentRequest request) {
        Complaint complaint = getComplaint(request.getComplaintId());
        ComplaintAssignment assignment = assignmentRepository.findByComplaint_Id(complaint.getId())
                .orElseGet(() -> ComplaintAssignment.builder().complaint(complaint).build());

        applyRequest(assignment, complaint, request);
        complaint.setAssignment(assignment);
        return toResponse(assignmentRepository.save(assignment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintAssignmentResponse> getAllAssignments() {
        return assignmentRepository.findAllByOrderByAssignedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintAssignmentResponse getAssignmentById(Long id) {
        return assignmentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Assignment not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintAssignmentResponse getAssignmentByComplaintId(Long complaintId) {
        return assignmentRepository.findByComplaint_Id(complaintId)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException(
                        "Assignment not found for complaint id: " + complaintId));
    }

    @Override
    @Transactional
    public ComplaintAssignmentResponse updateAssignment(Long id, ComplaintAssignmentRequest request) {
        ComplaintAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Assignment not found with id: " + id));
        Complaint complaint = assignment.getComplaint();
        if (!complaint.getId().equals(request.getComplaintId())) {
            throw new IllegalArgumentException("Complaint ID cannot be changed when updating an assignment");
        }
        applyRequest(assignment, complaint, request);
        return toResponse(assignmentRepository.save(assignment));
    }

    @Override
    @Transactional
    public void deleteAssignment(Long id) {
        ComplaintAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Assignment not found with id: " + id));
        assignmentRepository.delete(assignment);
    }

    private Complaint getComplaint(Long complaintId) {
        return complaintRepository.findById(complaintId)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found with id: " + complaintId));
    }

    private void applyRequest(
            ComplaintAssignment assignment,
            Complaint complaint,
            ComplaintAssignmentRequest request
    ) {
        String departmentName = request.getDepartmentName();
        if (departmentName == null || departmentName.isBlank()) {
            departmentName = complaint.getCategory() != null
                    ? complaint.getCategory().getDepartmentName()
                    : "General Administration";
        }
        assignment.setComplaint(complaint);
        assignment.setAssignedOfficerName(request.getAssignedOfficerName().trim());
        assignment.setOfficerId(request.getOfficerId());
        assignment.setDepartmentName(departmentName);
        assignment.setAssignmentRemarks(request.getAssignmentRemarks());
    }

    private ComplaintAssignmentResponse toResponse(ComplaintAssignment assignment) {
        return ComplaintAssignmentResponse.builder()
                .id(assignment.getId())
                .complaintId(assignment.getComplaint().getId())
                .assignedOfficerName(assignment.getAssignedOfficerName())
                .officerId(assignment.getOfficerId())
                .departmentName(assignment.getDepartmentName())
                .assignmentRemarks(assignment.getAssignmentRemarks())
                .build();
    }
}
