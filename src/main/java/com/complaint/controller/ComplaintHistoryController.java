package com.complaint.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.complaint.entity.ComplaintHistory;
import com.complaint.service.ComplaintHistoryService;
import com.complaint.util.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/complaints/{complaintId}/history")
@RequiredArgsConstructor
public class ComplaintHistoryController {

    private final ComplaintHistoryService complaintHistoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ComplaintHistory>>> getHistory(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint audit history", complaintHistoryService.getHistoryByComplaintId(complaintId)));
    }
}