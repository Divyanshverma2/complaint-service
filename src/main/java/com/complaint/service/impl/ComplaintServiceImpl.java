package com.complaint.service.impl;

import com.complaint.dto.ComplaintRequest;
import com.complaint.dto.ComplaintResponse;
import com.complaint.dto.ComplaintSearchRequest;
import com.complaint.dto.ComplaintStatusRequest;
import com.complaint.entity.Complaint;
import com.complaint.entity.ComplaintAssignment;
import com.complaint.entity.ComplaintCategory;
import com.complaint.enums.ComplaintCategoryType;
import com.complaint.enums.ComplaintPriority;
import com.complaint.enums.ComplaintStatus;
import com.complaint.repository.ComplaintCategoryRepository;
import com.complaint.repository.ComplaintRepository;
import com.complaint.service.ComplaintClassificationService;
import com.complaint.service.ComplaintHistoryService;
import com.complaint.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintCategoryRepository categoryRepository;
    private final ComplaintClassificationService classificationService;
    private final ComplaintHistoryService historyService;

    @PostConstruct
    void seedDefaultCategories() {
        saveCategoryIfMissing("Road and Infrastructure", ComplaintCategoryType.INFRASTRUCTURE,
                "Public Works Department", 72);
        saveCategoryIfMissing("Sanitation and Garbage", ComplaintCategoryType.SANITATION,
                "Municipal Sanitation Department", 48);
        saveCategoryIfMissing("Water Supply", ComplaintCategoryType.WATER_SUPPLY,
                "Water Supply Department", 48);
        saveCategoryIfMissing("Electricity", ComplaintCategoryType.ELECTRICITY,
                "Electricity Department", 24);
        saveCategoryIfMissing("Law and Order", ComplaintCategoryType.LAW_AND_ORDER,
                "Police Department", 24);
        saveCategoryIfMissing("Healthcare", ComplaintCategoryType.HEALTHCARE,
                "Health Department", 24);
        saveCategoryIfMissing("Education", ComplaintCategoryType.EDUCATION,
                "Education Department", 72);
        saveCategoryIfMissing("Revenue and Land", ComplaintCategoryType.REVENUE_AND_LAND,
                "Revenue Department", 72);
        saveCategoryIfMissing("Social Welfare", ComplaintCategoryType.SOCIAL_WELFARE,
                "Social Welfare Department", 72);
        saveCategoryIfMissing("Other", ComplaintCategoryType.OTHER,
                "General Administration", 72);
    }

    private void saveCategoryIfMissing(
            String name,
            ComplaintCategoryType type,
            String departmentName,
            int slaHours
    ) {
        if (categoryRepository.findByNameIgnoreCase(name).isPresent()) {
            return;
        }
        categoryRepository.save(ComplaintCategory.builder()
                .name(name)
                .categoryType(type)
                .departmentName(departmentName)
                .slaHours(slaHours)
                .active(true)
                .build());
    }

    @Override
    @Transactional
    public ComplaintCategory create(ComplaintCategory category) {
        if (categoryRepository.findByNameIgnoreCase(category.getName()).isPresent()) {
            throw new IllegalArgumentException("Category already exists: " + category.getName());
        }
        category.setId(null);
        return categoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintCategory> getAllActive() {
        return categoryRepository.findByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintCategory getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + id));
    }

    @Override
    @Transactional
    public ComplaintResponse createComplaint(ComplaintRequest request) {
        ComplaintCategory category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new NoSuchElementException("Category not found: " + request.getCategoryId()));
        }

        ComplaintPriority priority = request.getPriority() != null
                ? request.getPriority()
                : ComplaintPriority.MEDIUM;

        Complaint complaint = Complaint.builder()
                .trackingId(generateTrackingId())
                .subject(request.getSubject())
                .description(request.getDescription())
                .complainantName(request.getComplainantName())
                .complainantPhone(request.getComplainantPhone())
                .complainantEmail(request.getComplainantEmail())
                .district(request.getDistrict())
                .tehsilOrBlock(request.getTehsilOrBlock())
                .locationAddress(request.getLocationAddress())
                .status(ComplaintStatus.SUBMITTED)
                .priority(priority)
                .category(category)
                .build();

        if (category == null) {
            ComplaintCategory classified = classificationService.classifyCategory(complaint);
            if (classified != null) {
                complaint.setCategory(classified);
            }
        }

        Complaint saved = complaintRepository.save(complaint);
        historyService.recordHistory(
                saved,
                null,
                ComplaintStatus.SUBMITTED,
                request.getComplainantName(),
                "Complaint submitted"
        );
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found with id: " + id));
        return toResponse(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintByTrackingId(String trackingId) {
        Complaint complaint = complaintRepository.findByTrackingId(trackingId)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found with tracking ID: " + trackingId));
        return toResponse(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> searchComplaints(ComplaintSearchRequest searchRequest) {
        ComplaintSearchRequest req = searchRequest != null ? searchRequest : new ComplaintSearchRequest();
        return complaintRepository.searchComplaints(
                        blankToNull(req.getTrackingId()),
                        req.getStatus(),
                        req.getPriority(),
                        blankToNull(req.getDistrict()),
                        req.getCategoryId(),
                        blankToNull(req.getKeyword())
                ).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ComplaintResponse updateStatus(Long id, ComplaintStatusRequest request) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found with id: " + id));

        ComplaintStatus previousStatus = complaint.getStatus();
        ComplaintStatus newStatus = request.getStatus();

        if (request.getAssignedOfficerName() != null && !request.getAssignedOfficerName().isBlank()) {
            String dept = (request.getDepartmentName() != null && !request.getDepartmentName().isBlank())
                    ? request.getDepartmentName()
                    : (complaint.getCategory() != null ? complaint.getCategory().getDepartmentName() : "General Administration");

            ComplaintAssignment assignment = complaint.getAssignment();
            if (assignment == null) {
                assignment = ComplaintAssignment.builder()
                        .complaint(complaint)
                        .assignedOfficerName(request.getAssignedOfficerName())
                        .officerId(request.getOfficerId())
                        .departmentName(dept)
                        .assignmentRemarks(request.getRemarks())
                        .build();
                complaint.setAssignment(assignment);
            } else {
                assignment.setAssignedOfficerName(request.getAssignedOfficerName());
                assignment.setOfficerId(request.getOfficerId());
                assignment.setDepartmentName(dept);
                assignment.setAssignmentRemarks(request.getRemarks());
            }
        }

        complaint.setStatus(newStatus);
        if (newStatus == ComplaintStatus.RESOLVED || newStatus == ComplaintStatus.CLOSED) {
            complaint.setResolvedAt(LocalDateTime.now());
        }

        Complaint saved = complaintRepository.save(complaint);
        historyService.recordHistory(
                saved,
                previousStatus,
                newStatus,
                request.getUpdatedBy(),
                request.getRemarks()
        );
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteComplaint(Long id) {
        if (!complaintRepository.existsById(id)) {
            throw new NoSuchElementException("Complaint not found with id: " + id);
        }
        complaintRepository.deleteById(id);
    }

    private String generateTrackingId() {
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "UPGRV-" + Year.now().getValue() + "-" + suffix;
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private ComplaintResponse toResponse(Complaint c) {
        return ComplaintResponse.builder()
                .id(c.getId())
                .trackingId(c.getTrackingId())
                .subject(c.getSubject())
                .description(c.getDescription())
                .complainantName(c.getComplainantName())
                .complainantPhone(c.getComplainantPhone())
                .complainantEmail(c.getComplainantEmail())
                .district(c.getDistrict())
                .tehsilOrBlock(c.getTehsilOrBlock())
                .locationAddress(c.getLocationAddress())
                .status(c.getStatus())
                .priority(c.getPriority())
                .categoryId(c.getCategory() != null ? c.getCategory().getId() : null)
                .categoryName(c.getCategory() != null ? c.getCategory().getName() : null)
                .departmentName(c.getAssignment() != null
                        ? c.getAssignment().getDepartmentName()
                        : (c.getCategory() != null ? c.getCategory().getDepartmentName() : null))
                .assignedOfficerName(c.getAssignment() != null ? c.getAssignment().getAssignedOfficerName() : null)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .resolvedAt(c.getResolvedAt())
                .build();
    }
    @Override 
    @Transactional 
    public List<ComplaintResponse> getAllComplaints() {
        return complaintRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ComplaintResponse updateComplaint(Long id, ComplaintRequest request) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found with id: " + id));
        if (request.getSubject() != null) complaint.setSubject(request.getSubject());
        if (request.getDescription() != null) complaint.setDescription(request.getDescription());
        if (request.getComplainantName() != null) complaint.setComplainantName(request.getComplainantName());
        if (request.getComplainantPhone() != null) complaint.setComplainantPhone(request.getComplainantPhone());
        if (request.getComplainantEmail() != null) complaint.setComplainantEmail(request.getComplainantEmail());
        if (request.getDistrict() != null) complaint.setDistrict(request.getDistrict());
        if (request.getTehsilOrBlock() != null) complaint.setTehsilOrBlock(request.getTehsilOrBlock());
        if (request.getLocationAddress() != null) complaint.setLocationAddress(request.getLocationAddress());
        if (request.getPriority() != null) complaint.setPriority(request.getPriority());
        if (request.getCategoryId() == null) {
            complaint.setCategory(null);
        } else {
            ComplaintCategory category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new NoSuchElementException("Category not found: " + request.getCategoryId()));
            complaint.setCategory(category);
        }
        return toResponse(complaintRepository.save(complaint));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(String email) {
        return complaintRepository.findByComplainantEmailIgnoreCaseOrderByCreatedAtDesc(email).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getComplaintsByStatus(ComplaintStatus status) {
        return complaintRepository.findByStatus(status).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getComplaintsByCategory(String category) {
        return complaintRepository.findAll().stream()
                .filter(c -> c.getCategory() != null
                        && c.getCategory().getName().equalsIgnoreCase(category))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getComplaintsByDistrict(String district) {
        return complaintRepository.findByDistrictIgnoreCaseOrderByCreatedAtDesc(district).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ComplaintResponse updatePriority(Long id, ComplaintPriority priority) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found with id: " + id));
        complaint.setPriority(priority);
        return toResponse(complaintRepository.save(complaint));
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getDepartments() {
        return categoryRepository.findByActiveTrue().stream()
                .map(ComplaintCategory::getDepartmentName)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .sorted()
                .toList();
    }
}