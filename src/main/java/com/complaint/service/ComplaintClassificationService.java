package com.complaint.service;

import com.complaint.entity.Complaint;
import com.complaint.entity.ComplaintCategory;
import com.complaint.enums.ComplaintPriority;

public interface ComplaintClassificationService {

    ComplaintCategory classifyCategory(Complaint complaint);

    ComplaintPriority determinePriority(String text, double urgencyScore);

    double computeUrgencyScore(String text);

    String detectSentiment(String text);
}