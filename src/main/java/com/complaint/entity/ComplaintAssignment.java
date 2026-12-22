package com.complaint.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "complaint_assignments")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false, unique = true)
    private Complaint complaint;

    @Column(nullable = false, length = 120)
    private String assignedOfficerName;

    @Column(length = 60)
    private String officerId;

    @Column(nullable = false, length = 120)
    private String departmentName;

    @Column(length = 500)
    private String assignmentRemarks;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime assignedAt;
}