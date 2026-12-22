package com.complaint.service.impl;

import com.complaint.entity.Complaint;
import com.complaint.entity.ComplaintHistory;
import com.complaint.enums.ComplaintStatus;
import com.complaint.repository.ComplaintHistoryRepository;
import com.complaint.service.ComplaintHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintHistoryServiceImpl implements ComplaintHistoryService {

    private final ComplaintHistoryRepository complaintHistoryRepository;

    @Override
    @Transactional
    public ComplaintHistory recordHistory(
            Complaint complaint,
            ComplaintStatus previousStatus,
            ComplaintStatus newStatus,
            String updatedBy,
            String remarks
    ) {
        ComplaintHistory history = ComplaintHistory.builder()
                .complaint(complaint)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .updatedBy(updatedBy != null && !updatedBy.isBlank() ? updatedBy : "SYSTEM")
                .remarks(remarks)
                .build();
        return complaintHistoryRepository.save(history);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintHistory> getHistoryByComplaintId(Long complaintId) {
        return complaintHistoryRepository.findByComplaintIdOrderByChangedAtDesc(complaintId);
    }
}