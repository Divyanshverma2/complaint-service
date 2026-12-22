package com.complaint.repository;

import com.complaint.entity.ComplaintCategory;
import com.complaint.enums.ComplaintCategoryType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComplaintCategoryRepository extends JpaRepository<ComplaintCategory, Long> {

    Optional<ComplaintCategory> findByNameIgnoreCase(String name);

    List<ComplaintCategory> findByCategoryType(ComplaintCategoryType categoryType);

    List<ComplaintCategory> findByActiveTrue();
}