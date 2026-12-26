package com.complaint.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RestController;

import com.complaint.dto.ComplaintRequest;
import com.complaint.dto.ComplaintResponse;
import com.complaint.dto.ComplaintSearchRequest;
import com.complaint.dto.ComplaintStatusRequest;
import com.complaint.dto.ComplaintPriorityRequest;
import com.complaint.dto.ComplaintAssignmentRequest;
import com.complaint.dto.ComplaintAssignmentResponse;
import com.complaint.enums.ComplaintStatus;
import com.complaint.enums.ComplaintPriority;
import com.complaint.service.ComplaintService;
import com.complaint.service.ComplaintAssignmentService;
import com.complaint.util.ApiResponse;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping({"/api/complaints"})
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;
    private final ComplaintAssignmentService assignmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<ComplaintResponse>> create(@Valid @RequestBody ComplaintRequest request) {
        ComplaintResponse created = complaintService.createComplaint(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Complaint registered successfully", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ComplaintResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint fetched", complaintService.getComplaintById(id)));
    }

    @GetMapping({"", "/", "/all"})
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getAll() {

        List<ComplaintResponse> complaints = complaintService.getAllComplaints();
        System.out.println("Fetched complaints: " +  complaints.size());
        return ResponseEntity.ok(ApiResponse.ok("All complaints fetched", complaints));
    }

    @PutMapping("/{complaintId}")
    public ResponseEntity<ApiResponse<ComplaintResponse>> update(
            @PathVariable Long complaintId,
            @Valid @RequestBody ComplaintRequest request,
            HttpServletRequest httpRequest) {
        if (isComplainant(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.ok("Complainants cannot edit complaints", null));
        }
        return ResponseEntity.ok(ApiResponse.ok("Complaint updated",
                complaintService.updateComplaint(complaintId, request)));
    }

    @GetMapping("/my-complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getMyComplaints(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok("Citizen complaints fetched",
                complaintService.getMyComplaints(authentication.getName())));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> searchGet(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "trackingId", required = false) String trackingId,
            @RequestParam(value = "status", required = false) ComplaintStatus status,
            @RequestParam(value = "priority", required = false) ComplaintPriority priority,
            @RequestParam(value = "district", required = false) String district,
            @RequestParam(value = "categoryId", required = false) Long categoryId) {
        ComplaintSearchRequest request = new ComplaintSearchRequest();
        request.setKeyword(keyword);
        request.setTrackingId(trackingId);
        request.setStatus(status);
        request.setPriority(priority);
        request.setDistrict(district);
        request.setCategoryId(categoryId);
        return ResponseEntity.ok(ApiResponse.ok("Complaints search results",
                complaintService.searchComplaints(request)));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getByStatus(@PathVariable ComplaintStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Complaints fetched",
                complaintService.getComplaintsByStatus(status)));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(ApiResponse.ok("Complaints fetched",
                complaintService.getComplaintsByCategory(category)));
    }

    @GetMapping("/district/{district}")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getByDistrict(@PathVariable String district) {
        return ResponseEntity.ok(ApiResponse.ok("Complaints fetched",
                complaintService.getComplaintsByDistrict(district)));
    }

    @PatchMapping("/{complaintId}/priority")
    public ResponseEntity<ApiResponse<ComplaintResponse>> updatePriority(
            @PathVariable Long complaintId,
            @Valid @RequestBody ComplaintPriorityRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint priority updated",
                complaintService.updatePriority(complaintId, request.getPriority())));
    }

    @PostMapping("/{complaintId}/assign")
    public ResponseEntity<ApiResponse<ComplaintAssignmentResponse>> assign(
            @PathVariable Long complaintId,
            @Valid @RequestBody ComplaintAssignmentRequest request) {
        request.setComplaintId(complaintId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Complaint assigned",
                assignmentService.createOrUpdateAssignment(request)));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<com.complaint.entity.ComplaintCategory>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.ok("Complaint categories", complaintService.getAllActive()));
    }

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<String>>> getDepartments() {
        return ResponseEntity.ok(ApiResponse.ok("Concerned departments", complaintService.getDepartments()));
    }

    @GetMapping({"/tracking/{trackingId}"})
    public ResponseEntity<ApiResponse<ComplaintResponse>> getByTrackingId(@PathVariable String trackingId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint fetched", complaintService.getComplaintByTrackingId(trackingId)));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> search(@RequestBody(required = false) ComplaintSearchRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Complaints search results", complaintService.searchComplaints(request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ComplaintResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintStatusRequest request,
            HttpServletRequest httpRequest
    ) {
        if (isComplainant(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.ok("Complainants cannot change complaint status", null));
        }
        return ResponseEntity.ok(ApiResponse.ok("Complaint status updated", complaintService.updateStatus(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComplaint(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        if (isComplainant(httpRequest)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.ok("Complainants cannot delete complaints", null));
        }
        complaintService.deleteComplaint(id);
        return ResponseEntity.ok(ApiResponse.ok("Complaint deleted successfully", null));
    }

    

    private boolean isComplainant(HttpServletRequest request) {
        return "Complainant".equalsIgnoreCase(request.getHeader("X-Authenticated-Role"));
    }
}