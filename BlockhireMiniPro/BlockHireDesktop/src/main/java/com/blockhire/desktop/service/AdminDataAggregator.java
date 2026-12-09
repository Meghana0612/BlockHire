package com.blockhire.desktop.service;

import com.blockhire.desktop.model.*;
import com.blockhire.desktop.ui.admin.model.AdminAuditRow;
import com.blockhire.desktop.ui.admin.model.CompanyRow;
import com.blockhire.desktop.ui.admin.model.CompanyWiseStatsRow;

import java.util.*;

/**
 * Combines existing per-entity backend endpoints into the composite
 * views the Admin screens need, mirroring the pattern used by
 * CompanyDataAggregator in Phase 10. Every method here is blocking —
 * always call from inside UiUtils.runAsync's background supplier.
 */
public class AdminDataAggregator {

    private final AdminService adminService = new AdminService();
    private final ApplicationService applicationService = new ApplicationService();
    private final StudentService studentService = new StudentService();
    private final BlockchainService blockchainService = new BlockchainService();

    public List<CompanyRow> getCompanyRows() {
        List<CompanyDTO> companies = adminService.getAllCompanies();
        List<JobDriveDTO> allDrives = adminService.getAllJobDrives();

        List<CompanyRow> rows = new ArrayList<>();
        for (CompanyDTO company : companies) {
            List<JobDriveDTO> mine = allDrives.stream()
                    .filter(d -> company.getId().equals(d.getCompanyId()))
                    .toList();

            String packageRange;
            if (mine.isEmpty()) {
                packageRange = "No drives yet";
            } else {
                double min = mine.stream().mapToDouble(JobDriveDTO::getPackageLpa).min().orElse(0);
                double max = mine.stream().mapToDouble(JobDriveDTO::getPackageLpa).max().orElse(0);
                packageRange = min == max ? (min + " LPA") : (min + "–" + max + " LPA");
            }

            rows.add(new CompanyRow(company, packageRange));
        }
        return rows;
    }

    public List<CompanyWiseStatsRow> getCompanyWiseStats() {
        List<JobApplicationDTO> apps = applicationService.getAll();

        Map<String, long[]> counters = new LinkedHashMap<>(); // [total, selected, hired]
        for (JobApplicationDTO app : apps) {
            String company = app.getCompanyName() != null ? app.getCompanyName() : "Unknown";
            long[] counts = counters.computeIfAbsent(company, k -> new long[3]);
            counts[0]++;
            String status = app.getStatus();
            if ("SELECTED".equals(status) || "OFFERED".equals(status) || "HIRED".equals(status)) {
                counts[1]++;
            }
            if ("HIRED".equals(status)) {
                counts[2]++;
            }
        }

        List<CompanyWiseStatsRow> rows = new ArrayList<>();
        for (Map.Entry<String, long[]> entry : counters.entrySet()) {
            long[] c = entry.getValue();
            rows.add(new CompanyWiseStatsRow(entry.getKey(), c[0], c[1], c[2]));
        }
        rows.sort(Comparator.comparing(CompanyWiseStatsRow::getCompanyName));
        return rows;
    }

    public List<AdminAuditRow> getAuditRows() {
        List<AdminAuditRow> rows = new ArrayList<>();

        for (StudentDTO student : studentService.getAll()) {
            addDocumentRow(rows, student, "RESUME");
            addDocumentRow(rows, student, "CERTIFICATE");
        }

        for (JobApplicationDTO app : applicationService.getAll()) {
            List<RecruitmentEventDTO> events;
            try {
                events = blockchainService.getEvents(app.getId());
            } catch (Exception e) {
                events = List.of();
            }
            for (RecruitmentEventDTO event : events) {
                String subject = app.getStudentName() + " — " + app.getCompanyName() + " (" + app.getJobRole() + ")";
                rows.add(new AdminAuditRow(
                        event.getTransactionHash(),
                        event.getEventType(),
                        subject,
                        event.getRecordedAt() != null ? event.getRecordedAt().toString() : null,
                        event.getTransactionHash() != null,
                        false, // no on-demand verify call exists for events
                        null, null, null
                ));
            }
        }

        return rows;
    }

    private void addDocumentRow(List<AdminAuditRow> rows, StudentDTO student, String documentType) {
        try {
            DocumentDTO doc = documentType.equals("RESUME")
                    ? studentService.getResume(student.getId())
                    : studentService.getCertificate(student.getId());

            String subject = student.getFullName() + " (" + student.getRollNumber() + ")";
            rows.add(new AdminAuditRow(
                    doc.getBlockchainTxHash(),
                    documentType + "_UPLOAD",
                    subject,
                    doc.getUploadedAt() != null ? doc.getUploadedAt().toString() : null,
                    doc.getBlockchainTxHash() != null,
                    doc.getFileHash() != null,
                    student.getId(),
                    documentType,
                    doc.getFileHash()
            ));
        } catch (Exception ignored) {
            // Student hasn't uploaded this document type — nothing to audit.
        }
    }
}