package com.complaint.entity;

import com.complaint.enums.ComplaintPriority;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "complaint_analyses")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false, unique = true)
    private Complaint complaint;

    @Column(length = 30)
    private String sentiment;

    @Column(nullable = false)
    private Double urgencyScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ComplaintPriority suggestedPriority;

    @Column(length = 120)
    private String suggestedDepartment;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(length = 500)
    private String extractedKeywords;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime analyzedAt;
}