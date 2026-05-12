package com.portfolio.reportservice.repository;

import com.portfolio.reportservice.entity.ReportMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportMetadataRepository extends JpaRepository<ReportMetadata, Long> {
    List<ReportMetadata> findByUserIdOrderByGeneratedAtDesc(Long userId);
}
