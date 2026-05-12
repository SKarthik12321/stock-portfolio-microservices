package com.portfolio.reportservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "report_metadata")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long portfolioId;

    @Column(nullable = false)
    private String reportType;   // PDF or EXCEL

    private String fileName;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] reportData;

    @CreatedDate
    private LocalDateTime generatedAt;
}
