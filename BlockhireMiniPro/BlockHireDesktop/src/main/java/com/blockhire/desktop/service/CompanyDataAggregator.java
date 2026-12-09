package com.blockhire.desktop.service;

import com.blockhire.desktop.model.*;
import com.blockhire.desktop.ui.company.model.ApplicantRow;
import com.blockhire.desktop.ui.company.model.EvaluationRow;
import com.blockhire.desktop.ui.company.model.InterviewRow;
import com.blockhire.desktop.ui.company.model.OfferRow;

import java.util.ArrayList;
import java.util.List;

/**
 * The backend has no single "everything for company X" endpoint, so this
 * class stitches together the per-drive and per-application endpoints
 * that already exist (Phases 5/6/7) into the flattened views the Company
 * dashboard's screens need. Every method here is blocking — call it from
 * inside UiUtils.runAsync's background supplier, never on the FX thread.
 */
public class CompanyDataAggregator {

    private final JobDriveService jobDriveService = new JobDriveService();
    private final ApplicationService applicationService = new ApplicationService();
    private final StudentService studentService = new StudentService();
    private final InterviewService interviewService = new InterviewService();
    private final EvaluationService evaluationService = new EvaluationService();
    private final OfferService offerService = new OfferService();

    public List<JobDriveDTO> getMyDrives(Long companyId) {
        List<JobDriveDTO> mine = new ArrayList<>();
        for (JobDriveDTO d : jobDriveService.getAll()) {
            if (companyId.equals(d.getCompanyId())) {
                mine.add(d);
            }
        }
        return mine;
    }

    public List<JobApplicationDTO> getAllApplications(Long companyId) {
        List<JobApplicationDTO> result = new ArrayList<>();
        for (JobDriveDTO drive : getMyDrives(companyId)) {
            result.addAll(applicationService.getByDrive(drive.getId()));
        }
        return result;
    }

    public List<ApplicantRow> getAllApplicants(Long companyId) {
        List<ApplicantRow> rows = new ArrayList<>();
        for (JobApplicationDTO app : getAllApplications(companyId)) {
            StudentDTO student = null;
            try {
                student = studentService.getById(app.getStudentId());
            } catch (Exception ignored) {
                // Profile may be missing/incomplete; the row still shows
                // application-level fields with "Unknown" for the rest.
            }
            rows.add(new ApplicantRow(app, student));
        }
        return rows;
    }

    public List<InterviewRow> getAllInterviews(Long companyId) {
        List<InterviewRow> rows = new ArrayList<>();
        for (JobApplicationDTO app : getAllApplications(companyId)) {
            for (InterviewDTO interview : interviewService.getByApplication(app.getId())) {
                rows.add(new InterviewRow(interview, app));
            }
        }
        return rows;
    }

    public List<EvaluationRow> getAllEvaluations(Long companyId) {
        List<EvaluationRow> rows = new ArrayList<>();
        for (JobApplicationDTO app : getAllApplications(companyId)) {
            for (EvaluationDTO evaluation : evaluationService.getByApplication(app.getId())) {
                rows.add(new EvaluationRow(evaluation, app));
            }
        }
        return rows;
    }

    public List<OfferRow> getAllOffers(Long companyId) {
        List<OfferRow> rows = new ArrayList<>();
        for (JobApplicationDTO app : getAllApplications(companyId)) {
            for (OfferDTO offer : offerService.getByApplication(app.getId())) {
                rows.add(new OfferRow(offer, app));
            }
        }
        return rows;
    }

    public CompanyDashboardStats getDashboardStats(Long companyId) {
        List<JobDriveDTO> drives = getMyDrives(companyId);
        List<JobApplicationDTO> applications = new ArrayList<>();
        for (JobDriveDTO drive : drives) {
            applications.addAll(applicationService.getByDrive(drive.getId()));
        }

        long activeDrives = drives.stream().filter(d -> "ACTIVE".equals(d.getDriveStatus())).count();
        long selected = applications.stream().filter(a -> "SELECTED".equals(a.getStatus())).count();

        long interviewCount = 0;
        long offerCount = 0;
        for (JobApplicationDTO app : applications) {
            interviewCount += interviewService.getByApplication(app.getId()).size();
            offerCount += offerService.getByApplication(app.getId()).size();
        }

        return new CompanyDashboardStats(activeDrives, applications.size(), interviewCount, selected, offerCount);
    }

    public static class CompanyDashboardStats {
        private final long activeDrives;
        private final long totalApplications;
        private final long totalInterviews;
        private final long selected;
        private final long totalOffers;

        public CompanyDashboardStats(long activeDrives, long totalApplications, long totalInterviews,
                                     long selected, long totalOffers) {
            this.activeDrives = activeDrives;
            this.totalApplications = totalApplications;
            this.totalInterviews = totalInterviews;
            this.selected = selected;
            this.totalOffers = totalOffers;
        }

        public long getActiveDrives() { return activeDrives; }
        public long getTotalApplications() { return totalApplications; }
        public long getTotalInterviews() { return totalInterviews; }
        public long getSelected() { return selected; }
        public long getTotalOffers() { return totalOffers; }
    }
}