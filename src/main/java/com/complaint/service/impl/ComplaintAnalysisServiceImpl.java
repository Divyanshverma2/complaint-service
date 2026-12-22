package com.complaint.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.complaint.dto.ComplaintAnalysisRequest;
import com.complaint.dto.ComplaintAnalysisResponse;
import com.complaint.entity.Complaint;
import com.complaint.entity.ComplaintAnalysis;
import com.complaint.entity.ComplaintCategory;
import com.complaint.enums.ComplaintCategoryType;
import com.complaint.enums.ComplaintPriority;
import com.complaint.repository.ComplaintAnalysisRepository;
import com.complaint.repository.ComplaintCategoryRepository;
import com.complaint.repository.ComplaintRepository;
import com.complaint.service.ComplaintAnalysisService;
import com.complaint.service.ComplaintClassificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComplaintAnalysisServiceImpl implements ComplaintAnalysisService, ComplaintClassificationService {

    private static final List<String> HIGH_URGENCY_KEYWORDS = List.of(
            "emergency", "urgent", "hospital", "fire", "collapse", "flood", "danger", "life", "critical",
            "electrocution");

    private static final List<String> NEGATIVE_KEYWORDS = List.of(
            "broken", "corrupt", "delay", "ignored", "no water", "power cut", "worst", "harassment", "damage", "dirty");

    private static final Map<ComplaintCategoryType, List<String>> CATEGORY_KEYWORDS = Map.of(
            ComplaintCategoryType.WATER_SUPPLY, List.of("water", "pipeline", "tap", "supply", "leakage", "drinking"),
            ComplaintCategoryType.ELECTRICITY,
            List.of("electricity", "power", "transformer", "voltage", "pole", "outage"),
            ComplaintCategoryType.INFRASTRUCTURE,
            List.of("road", "bridge", "pothole", "highway", "street", "construction"),
            ComplaintCategoryType.SANITATION, List.of("garbage", "drain", "sewage", "waste", "sanitation", "cleaning"),
            ComplaintCategoryType.HEALTHCARE,
            List.of("hospital", "doctor", "medicine", "ambulance", "clinic", "health"),
            ComplaintCategoryType.LAW_AND_ORDER, List.of("police", "theft", "assault", "safety", "law", "crime"));

    private final ComplaintRepository complaintRepository;
    private final ComplaintAnalysisRepository analysisRepository;
    private final ComplaintCategoryRepository categoryRepository;

    @Override
    @Transactional
    public ComplaintAnalysisResponse analyzeComplaint(ComplaintAnalysisRequest request) {
        Complaint complaint = complaintRepository.findById(request.getComplaintId())
                .orElseThrow(() -> new NoSuchElementException("Complaint not found: " + request.getComplaintId()));

        String combinedText = (complaint.getSubject() + " " + complaint.getDescription()).toLowerCase(Locale.ROOT);
        double urgencyScore = computeUrgencyScore(combinedText);
        ComplaintPriority suggestedPriority = determinePriority(combinedText, urgencyScore);
        String sentiment = detectSentiment(combinedText);
        String keywords = extractKeywords(combinedText);
        String summary = buildSummary(complaint.getSubject(), complaint.getDescription());

        ComplaintCategory matchedCategory = classifyCategory(complaint);
        if (request.isAutoAssignCategory() && matchedCategory != null && complaint.getCategory() == null) {
            complaint.setCategory(matchedCategory);
        }
        if (request.isAutoApplyPriority()) {
            complaint.setPriority(suggestedPriority);
        }

        String suggestedDepartment = matchedCategory != null
                ? matchedCategory.getDepartmentName()
                : (complaint.getCategory() != null ? complaint.getCategory().getDepartmentName()
                        : "General Grievance Cell");

        ComplaintAnalysis analysis = analysisRepository.findByComplaint_Id(complaint.getId())
                .orElseGet(() -> ComplaintAnalysis.builder().complaint(complaint).build());

        analysis.setSentiment(sentiment);
        analysis.setUrgencyScore(urgencyScore);
        analysis.setSuggestedPriority(suggestedPriority);
        analysis.setSuggestedDepartment(suggestedDepartment);
        analysis.setSummary(summary);
        analysis.setExtractedKeywords(keywords);

        complaint.setAnalysis(analysis);
        ComplaintAnalysis saved = analysisRepository.save(analysis);

        return toResponse(saved, complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintAnalysisResponse getAnalysisByComplaintId(Long complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found: " + complaintId));
        ComplaintAnalysis analysis = analysisRepository.findByComplaint_Id(complaintId)
                .orElseThrow(() -> new NoSuchElementException("Analysis not found for complaint: " + complaintId));
        return toResponse(analysis, complaint);
    }

    @Override
    @Transactional
    public ComplaintAnalysisResponse updateAnalysis(Long complaintId, ComplaintAnalysisRequest request) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found: " + complaintId));
        ComplaintAnalysis analysis = analysisRepository.findByComplaint_Id(complaintId)
                .orElseGet(() -> ComplaintAnalysis.builder().complaint(complaint).build());
        if (request.getSentiment() != null) analysis.setSentiment(request.getSentiment());
        if (request.getUrgencyScore() != null) analysis.setUrgencyScore(request.getUrgencyScore());
        if (request.getSuggestedPriority() != null) analysis.setSuggestedPriority(request.getSuggestedPriority());
        if (request.getSuggestedDepartment() != null) analysis.setSuggestedDepartment(request.getSuggestedDepartment());
        if (request.getSummary() != null) analysis.setSummary(request.getSummary());
        if (request.getExtractedKeywords() != null) analysis.setExtractedKeywords(request.getExtractedKeywords());
        complaint.setAnalysis(analysis);
        return toResponse(analysisRepository.save(analysis), complaint);
    }

    @Override
    @Transactional
    public ComplaintAnalysisResponse classifyComplaint(Long complaintId) {
        ComplaintAnalysisRequest request = new ComplaintAnalysisRequest();
        request.setComplaintId(complaintId);
        request.setAutoApplyPriority(true);
        request.setAutoAssignCategory(true);
        return analyzeComplaint(request);
    }

    @Override
    @Transactional(readOnly = true)
    public com.complaint.dto.ComplaintRecommendationsResponse generateRecommendations(Long complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found: " + complaintId));
        List<String> recommendations = new ArrayList<>();
        recommendations.add("Acknowledge the complaint and verify the citizen's contact details.");
        if (complaint.getCategory() != null) {
            recommendations.add("Assign the complaint to " + complaint.getCategory().getDepartmentName() + ".");
        }
        if (complaint.getPriority() == ComplaintPriority.HIGH || complaint.getPriority() == ComplaintPriority.CRITICAL) {
            recommendations.add("Escalate for priority review and provide a rapid response.");
        } else {
            recommendations.add("Review the complaint and assign a responsible officer.");
        }
        recommendations.add("Record every resolution action in the complaint history.");
        return new com.complaint.dto.ComplaintRecommendationsResponse(complaintId, recommendations);
    }

    @Override
    public ComplaintCategory classifyCategory(Complaint complaint) {
        String text = (complaint.getSubject() + " " + complaint.getDescription()).toLowerCase(Locale.ROOT);
        ComplaintCategoryType bestType = null;
        int maxHits = 0;

        for (Map.Entry<ComplaintCategoryType, List<String>> entry : CATEGORY_KEYWORDS.entrySet()) {
            int hits = 0;
            for (String kw : entry.getValue()) {
                if (text.contains(kw)) {
                    hits++;
                }
            }
            if (hits > maxHits) {
                maxHits = hits;
                bestType = entry.getKey();
            }
        }

        if (bestType != null) {
            List<ComplaintCategory> byType = categoryRepository.findByCategoryType(bestType);
            if (!byType.isEmpty()) {
                return byType.get(0);
            }
        }
        List<ComplaintCategory> active = categoryRepository.findByActiveTrue();
        return active.isEmpty() ? null : active.get(0);
    }

    @Override
    public ComplaintPriority determinePriority(String text, double urgencyScore) {
        if (urgencyScore >= 0.80) {
            return ComplaintPriority.CRITICAL;
        }
        if (urgencyScore >= 0.55) {
            return ComplaintPriority.HIGH;
        }
        if (urgencyScore >= 0.30) {
            return ComplaintPriority.MEDIUM;
        }
        return ComplaintPriority.LOW;
    }

    @Override
    public double computeUrgencyScore(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        double score = 0.25;
        for (String kw : HIGH_URGENCY_KEYWORDS) {
            if (lower.contains(kw)) {
                score += 0.20;
            }
        }
        for (String kw : NEGATIVE_KEYWORDS) {
            if (lower.contains(kw)) {
                score += 0.08;
            }
        }
        return Math.min(1.0, Math.round(score * 100.0) / 100.0);
    }

    @Override
    public String detectSentiment(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        int negCount = 0;
        for (String kw : NEGATIVE_KEYWORDS) {
            if (lower.contains(kw)) {
                negCount++;
            }
        }
        for (String kw : HIGH_URGENCY_KEYWORDS) {
            if (lower.contains(kw)) {
                negCount++;
            }
        }
        if (negCount >= 2) {
            return "URGENT_NEGATIVE";
        }
        if (negCount == 1) {
            return "NEGATIVE";
        }
        return "NEUTRAL";
    }

    private String extractKeywords(String text) {
        Set<String> found = new LinkedHashSet<>();
        List<String> pool = new ArrayList<>();
        pool.addAll(HIGH_URGENCY_KEYWORDS);
        pool.addAll(NEGATIVE_KEYWORDS);
        CATEGORY_KEYWORDS.values().forEach(pool::addAll);

        for (String kw : pool) {
            if (text.contains(kw)) {
                found.add(kw);
            }
        }
        return found.stream().limit(8).collect(Collectors.joining(", "));
    }

    private String buildSummary(String subject, String description) {
        String trimmed = description.trim().replaceAll("\\s+", " ");
        String excerpt = trimmed.length() > 160 ? trimmed.substring(0, 157) + "..." : trimmed;
        return subject.trim() + " — " + excerpt;
    }

    private ComplaintAnalysisResponse toResponse(ComplaintAnalysis analysis, Complaint complaint) {
        return ComplaintAnalysisResponse.builder()
                .id(analysis.getId())
                .complaintId(complaint.getId())
                .trackingId(complaint.getTrackingId())
                .sentiment(analysis.getSentiment())
                .urgencyScore(analysis.getUrgencyScore())
                .suggestedPriority(analysis.getSuggestedPriority())
                .suggestedDepartment(analysis.getSuggestedDepartment())
                .summary(analysis.getSummary())
                .extractedKeywords(analysis.getExtractedKeywords())
                .analyzedAt(analysis.getAnalyzedAt())
                .build();
    }
}