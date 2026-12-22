package com.complaint.exception;

import java.util.UUID;

public class ComplaintAnalysisNotFoundException extends RuntimeException {

    public ComplaintAnalysisNotFoundException(UUID complaintId) {
        super("Analysis not found for complaint: " + complaintId);
    }
}
