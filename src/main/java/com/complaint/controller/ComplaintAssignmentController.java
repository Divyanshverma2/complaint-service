package com.complaint.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.complaint.dto.ComplaintAssignmentRequest;
import com.complaint.dto.ComplaintAssignmentResponse;
import com.complaint.service.ComplaintAssignmentService;
import com.complaint.util.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class ComplaintAssignmentController {

    private final ComplaintAssignmentService assignmentService;

    // CREATE OR UPDATE ASSIGNMENT
    @PostMapping
    public ResponseEntity<ApiResponse<ComplaintAssignmentResponse>> createAssignment(
            @Valid @RequestBody ComplaintAssignmentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Assignment saved", assignmentService.createOrUpdateAssignment(request)));
    }

    // GET ALL ASSIGNMENTS
    @GetMapping
    public ResponseEntity<ApiResponse<List<ComplaintAssignmentResponse>>> getAllAssignments() {

        return ResponseEntity.ok(ApiResponse.ok("Assignments fetched", assignmentService.getAllAssignments()));
    }

    // GET ASSIGNMENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ComplaintAssignmentResponse>> getAssignmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.ok("Assignment fetched",
                assignmentService.getAssignmentById(id)));
    }

    // GET ASSIGNMENT BY COMPLAINT ID
    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<ApiResponse<ComplaintAssignmentResponse>> getByComplaintId(
            @PathVariable Long complaintId) {

        return ResponseEntity.ok(ApiResponse.ok("Assignment fetched",
                assignmentService.getAssignmentByComplaintId(complaintId)));
    }

    // UPDATE ASSIGNMENT
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ComplaintAssignmentResponse>> updateAssignment(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintAssignmentRequest request) {

        return ResponseEntity.ok(ApiResponse.ok("Assignment updated",
                assignmentService.updateAssignment(id, request)));
    }

    // DELETE ASSIGNMENT
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAssignment(
            @PathVariable Long id) {

        assignmentService.deleteAssignment(id);

        return ResponseEntity.ok(ApiResponse.ok("Assignment deleted", null));
    }
}