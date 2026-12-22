package com.complaint.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.complaint.entity.ComplaintAssignment;

public interface ComplaintAssignmentRepository extends JpaRepository<ComplaintAssignment, Long> {

    Optional<ComplaintAssignment> findByComplaint_Id(Long complaintId);

    List<ComplaintAssignment> findAllByOrderByAssignedAtDesc();
}