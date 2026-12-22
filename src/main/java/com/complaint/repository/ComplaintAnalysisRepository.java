package com.complaint.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.complaint.entity.ComplaintAnalysis;


public interface ComplaintAnalysisRepository
        extends JpaRepository<ComplaintAnalysis, Long> {

    Optional<ComplaintAnalysis> findByComplaint_Id(Long complaintId);

    boolean existsByComplaint_Id(Long complaintId);
}