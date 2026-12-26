package com.complaint.controller;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.complaint.dto.ComplaintCommentRequest;
import com.complaint.entity.ComplaintHistory;
import com.complaint.repository.ComplaintRepository;
import com.complaint.service.ComplaintHistoryService;
import com.complaint.util.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/complaints/{complaintId}/history")
@RequiredArgsConstructor
public class ComplaintHistoryController {

    private final ComplaintHistoryService complaintHistoryService;
    private final ComplaintRepository complaintRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ComplaintHistory>>> getHistory(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint audit history", complaintHistoryService.getHistoryByComplaintId(complaintId)));
    }

    @PostMapping("/comment")
    public ResponseEntity<ApiResponse<ComplaintHistory>> addComment(
            @PathVariable Long complaintId,
            @Valid @RequestBody ComplaintCommentRequest request,
            HttpServletRequest httpRequest
    ) {
        if ("Complainant".equalsIgnoreCase(httpRequest.getHeader("X-Authenticated-Role"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.ok("Complainants cannot add staff comments", null));
        }
        com.complaint.entity.Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found with id: " + complaintId));
        ComplaintHistory history = complaintHistoryService.recordHistory(
                complaint,
                complaint.getStatus(),
                complaint.getStatus(),
                request.getUpdatedBy(),
                request.getComment()
        );
        return ResponseEntity.ok(ApiResponse.ok("Comment added", history));
    }
}