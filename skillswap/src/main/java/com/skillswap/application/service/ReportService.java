package com.skillswap.application.service;

import com.skillswap.domain.model.Report;
import com.skillswap.domain.model.User;
import com.skillswap.domain.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    public void createReport(User reporter, String reason, String description) {
        Report report = new Report();
        report.setReporter(reporter);
        report.setReason(reason);
        report.setDescription(description);
        reportRepository.save(report);
    }

    public List<Report> getOpenReports() {
        return reportRepository.findByResolvedFalseOrderByCreatedAtDesc();
    }

    @Transactional
    public void resolveReport(Long reportId) {
        Report report = reportRepository.findById(reportId).orElseThrow();
        report.setResolved(true);
        reportRepository.save(report);
    }
}