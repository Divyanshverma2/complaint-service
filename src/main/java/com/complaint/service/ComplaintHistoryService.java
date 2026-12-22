package com.complaint.service;

import com.complaint.entity.Complaint;
import com.complaint.entity.ComplaintHistory;
import com.complaint.enums.ComplaintStatus;

import java.util.List;

public interface ComplaintHistoryService {

    ComplaintHistory recordHistory(
            Complaint complaint,
            ComplaintStatus previousStatus,
            ComplaintStatus newStatus,
            String updatedBy,
            String remarks
    );

    List<ComplaintHistory> getHistoryByComplaintId(Long complaintId);
}