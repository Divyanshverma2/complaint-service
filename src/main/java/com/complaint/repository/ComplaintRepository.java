package com.complaint.repository;

import com.complaint.entity.Complaint;
import com.complaint.enums.ComplaintPriority;
import com.complaint.enums.ComplaintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Optional<Complaint> findByTrackingId(String trackingId);

    boolean existsByTrackingId(String trackingId);

    List<Complaint> findByComplainantEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    List<Complaint> findByStatus(com.complaint.enums.ComplaintStatus status);

    List<Complaint> findByDistrictIgnoreCaseOrderByCreatedAtDesc(String district);

    @Query("""
            SELECT c FROM Complaint c
            LEFT JOIN c.category cat
            WHERE (:trackingId IS NULL OR c.trackingId = :trackingId)
              AND (:status IS NULL OR c.status = :status)
              AND (:priority IS NULL OR c.priority = :priority)
              AND (:district IS NULL OR LOWER(c.district) = LOWER(:district))
              AND (:categoryId IS NULL OR cat.id = :categoryId)
              AND (:keyword IS NULL OR LOWER(c.subject) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY c.createdAt DESC
            """)
    List<Complaint> searchComplaints(
            @Param("trackingId") String trackingId,
            @Param("status") ComplaintStatus status,
            @Param("priority") ComplaintPriority priority,
            @Param("district") String district,
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword
    );
}