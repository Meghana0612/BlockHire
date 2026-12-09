package com.blockhire.backend.config;

import com.blockhire.backend.entity.*;
import com.blockhire.backend.entity.enums.*;
import com.blockhire.backend.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Creates the 3 demo accounts (admin/student/company) plus a realistic
 * university-placement demo dataset on application startup.
 *
 * WHY THIS EXISTS RATHER THAN A SQL INSERT:
 * BCrypt hashes are randomly salted per call — the same password
 * produces a different hash every time it's encoded. A static SQL file
 * cannot contain a trustworthy hash without that hash having come from
 * an actual run of BCryptPasswordEncoder; a hand-typed or copy-pasted
 * hash string is unverifiable and functionally indistinguishable from
 * a leaked/fake credential. This runner calls the REAL
 * BCryptPasswordEncoder bean (the same one AuthService uses for every
 * real registration) and saves through the REAL JPA repositories, so
 * every account and every relationship here is created exactly the way
 * the running application would create it — nothing is faked.
 *
 * Gated by app.demo-data.enabled so it never runs against a real
 * deployment by accident, and is idempotent (checks for the demo admin
 * account first) so restarting the app doesn't duplicate the dataset.
 */
@Component
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private static final String ADMIN_EMAIL = "admin@blockhire.com";
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final String STUDENT_EMAIL = "student@blockhire.com";
    private static final String STUDENT_PASSWORD = "Student@123";
    private static final String COMPANY_EMAIL = "recruiter@blockhire.com";
    private static final String COMPANY_PASSWORD = "Recruiter@123";

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobDriveRepository jobDriveRepository;
    private final JobApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final EvaluationRepository evaluationRepository;
    private final OfferRepository offerRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository,
                          StudentRepository studentRepository,
                          CompanyRepository companyRepository,
                          JobDriveRepository jobDriveRepository,
                          JobApplicationRepository applicationRepository,
                          InterviewRepository interviewRepository,
                          EvaluationRepository evaluationRepository,
                          OfferRepository offerRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobDriveRepository = jobDriveRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.evaluationRepository = evaluationRepository;
        this.offerRepository = offerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmail(ADMIN_EMAIL)) {
            log.info("Demo data already present (admin@blockhire.com exists) — skipping seeding.");
            return;
        }

        log.info("Seeding demo data: 3 demo accounts, 5 students, 5 companies, 8 job drives, "
                + "15 applications, plus sample interviews/evaluations/offers...");

        createDemoAccounts();
        List<Student> students = createStudents();
        List<Company> companies = createCompanies();
        List<JobDrive> drives = createJobDrives(companies);
        List<JobApplication> applications = createApplications(students, drives);
        createInterviews(applications);
        createEvaluations(applications);
        createOffers(applications);

        log.info("Demo data seeding complete.");
    }

    // ---------- The 3 documented demo accounts ----------

    private void createDemoAccounts() {
        User admin = new User();
        admin.setFullName("Placement Officer Admin");
        admin.setEmail(ADMIN_EMAIL);
        admin.setPasswordHash(passwordEncoder.encode(ADMIN_PASSWORD));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        User studentUser = new User();
        studentUser.setFullName("Ananya Sharma");
        studentUser.setEmail(STUDENT_EMAIL);
        studentUser.setPasswordHash(passwordEncoder.encode(STUDENT_PASSWORD));
        studentUser.setRole(Role.STUDENT);
        User savedStudentUser = userRepository.save(studentUser);

        Student demoStudent = new Student();
        demoStudent.setUser(savedStudentUser);
        demoStudent.setRollNumber("21CSE001");
        demoStudent.setBranch("CSE");
        demoStudent.setCgpa(8.7);
        demoStudent.setBacklogs(0);
        demoStudent.setPhone("9876500001");
        studentRepository.save(demoStudent);

        User companyUser = new User();
        companyUser.setFullName("Rahul Verma");
        companyUser.setEmail(COMPANY_EMAIL);
        companyUser.setPasswordHash(passwordEncoder.encode(COMPANY_PASSWORD));
        companyUser.setRole(Role.COMPANY);
        User savedCompanyUser = userRepository.save(companyUser);

        Company demoCompany = new Company();
        demoCompany.setUser(savedCompanyUser);
        demoCompany.setCompanyName("TechNova Solutions");
        demoCompany.setIndustry("Software Services");
        demoCompany.setLocation("Hyderabad, India");
        demoCompany.setWebsite("https://technova.example.com");
        demoCompany.setDescription("A mid-sized software services company hiring for full-stack and backend roles.");
        companyRepository.save(demoCompany);

        log.info("Created demo accounts: {} / {} / {} (passwords documented in Phase 14 spec, BCrypt-hashed)",
                ADMIN_EMAIL, STUDENT_EMAIL, COMPANY_EMAIL);
    }

    // ---------- 5 students (including the 1 demo student above = 5 total additional) ----------

    private List<Student> createStudents() {
        Object[][] data = {
                {"Priya Nair", "priya.nair@blockhire.com", "21CSE002", "CSE", 9.1, 0, "9876500002"},
                {"Arjun Reddy", "arjun.reddy@blockhire.com", "21ECE010", "ECE", 7.8, 1, "9876500003"},
                {"Sneha Kulkarni", "sneha.kulkarni@blockhire.com", "21IT015", "IT", 8.3, 0, "9876500004"},
                {"Vikram Singh", "vikram.singh@blockhire.com", "21MECH007", "MECH", 6.9, 2, "9876500005"},
                {"Divya Menon", "divya.menon@blockhire.com", "21CSE022", "CSE", 8.9, 0, "9876500006"}
        };

        return java.util.Arrays.stream(data).map(row -> {
            User user = new User();
            user.setFullName((String) row[0]);
            user.setEmail((String) row[1]);
            user.setPasswordHash(passwordEncoder.encode("Student@123"));
            user.setRole(Role.STUDENT);
            User savedUser = userRepository.save(user);

            Student student = new Student();
            student.setUser(savedUser);
            student.setRollNumber((String) row[2]);
            student.setBranch((String) row[3]);
            student.setCgpa((Double) row[4]);
            student.setBacklogs((Integer) row[5]);
            student.setPhone((String) row[6]);
            return studentRepository.save(student);
        }).toList();
    }

    // ---------- 5 companies (including the 1 demo company above = 5 total additional) ----------

    private List<Company> createCompanies() {
        Object[][] data = {
                {"Rajesh Kumar", "hr@innoware.example.com", "InnoWare Systems", "IT Consulting", "Bengaluru, India"},
                {"Meera Iyer", "recruit@finedge.example.com", "FinEdge Technologies", "FinTech", "Mumbai, India"},
                {"Karthik Rao", "talent@cloudpeak.example.com", "CloudPeak Analytics", "Cloud & Data", "Hyderabad, India"},
                {"Sanjana Gupta", "careers@greenbyte.example.com", "GreenByte Robotics", "Robotics & Embedded", "Pune, India"},
                {"Amit Joshi", "jobs@quantumsoft.example.com", "QuantumSoft Labs", "Software Products", "Chennai, India"}
        };

        return java.util.Arrays.stream(data).map(row -> {
            User user = new User();
            user.setFullName((String) row[0]);
            user.setEmail((String) row[1]);
            user.setPasswordHash(passwordEncoder.encode("Recruiter@123"));
            user.setRole(Role.COMPANY);
            User savedUser = userRepository.save(user);

            Company company = new Company();
            company.setUser(savedUser);
            company.setCompanyName((String) row[2]);
            company.setIndustry((String) row[3]);
            company.setLocation((String) row[4]);
            company.setDescription("A demo company profile created for placement-drive demonstration purposes.");
            return companyRepository.save(company);
        }).toList();
    }

    // ---------- 8 job drives across the 5 additional + 1 demo company (6 companies, 8 drives) ----------

    private List<JobDrive> createJobDrives(List<Company> companies) {
        // companies.get(0..4) are the 5 additional companies created above.
        // The demo company (TechNova) is fetched separately since it isn't
        // in this list — it was saved directly in createDemoAccounts().
        Company techNova = companyRepository.findAll().stream()
                .filter(c -> "TechNova Solutions".equals(c.getCompanyName()))
                .findFirst().orElseThrow();

        LocalDate future = LocalDate.now().plusDays(30);
        LocalDate soon = LocalDate.now().plusDays(10);
        LocalDate past = LocalDate.now().minusDays(5);

        Object[][] data = {
                {techNova, "Software Development Engineer", "Full-stack development using Java, Spring Boot and React.",
                        7.5, "CSE,IT", 0, 8.0, "Hyderabad", future, DriveStatus.ACTIVE},
                {companies.get(0), "Systems Consultant", "IT consulting for enterprise clients.",
                        7.0, "CSE,IT,ECE", 1, 6.5, "Bengaluru", future, DriveStatus.ACTIVE},
                {companies.get(0), "Junior Business Analyst", "Requirements gathering and process analysis.",
                        6.5, "CSE,IT,MECH", 2, 5.5, "Bengaluru", soon, DriveStatus.ACTIVE},
                {companies.get(1), "Backend Developer - FinTech", "Building secure payment processing systems.",
                        8.0, "CSE,IT", 0, 12.0, "Mumbai", future, DriveStatus.ACTIVE},
                {companies.get(2), "Data Engineer", "ETL pipelines and cloud data warehousing.",
                        7.8, "CSE,IT", 1, 10.5, "Hyderabad", future, DriveStatus.ACTIVE},
                {companies.get(2), "Cloud Support Associate", "AWS/Azure infrastructure support.",
                        6.8, "CSE,IT,ECE", 2, 6.0, "Hyderabad", soon, DriveStatus.UPCOMING},
                {companies.get(3), "Embedded Systems Engineer", "Firmware development for robotics platforms.",
                        7.2, "ECE,MECH", 1, 9.0, "Pune", future, DriveStatus.ACTIVE},
                {companies.get(4), "Product Engineer - Legacy Drive", "Closed drive kept for historical records.",
                        7.0, "CSE,IT", 1, 7.5, "Chennai", past, DriveStatus.CLOSED}
        };

        return java.util.Arrays.stream(data).map(row -> {
            JobDrive drive = new JobDrive();
            drive.setCompany((Company) row[0]);
            drive.setJobRole((String) row[1]);
            drive.setJobDescription((String) row[2]);
            drive.setMinCgpa((Double) row[3]);
            drive.setEligibleBranches((String) row[4]);
            drive.setMaxBacklogs((Integer) row[5]);
            drive.setPackageLpa((Double) row[6]);
            drive.setLocation((String) row[7]);
            drive.setDeadline((LocalDate) row[8]);
            drive.setDriveStatus((DriveStatus) row[9]);
            return jobDriveRepository.save(drive);
        }).toList();
    }

    // ---------- 15 applications across students/drives, at varied pipeline stages ----------

    private List<JobApplication> createApplications(List<Student> extraStudents, List<JobDrive> drives) {
        // Include the demo student (Ananya) alongside the 5 additional ones, for 6 total.
        Student demoStudent = studentRepository.findAll().stream()
                .filter(s -> "21CSE001".equals(s.getRollNumber()))
                .findFirst().orElseThrow();

        List<Student> allStudents = new java.util.ArrayList<>(extraStudents);
        allStudents.add(0, demoStudent);

        // (studentIndex, driveIndex, status) — 15 rows spanning every ApplicationStatus
        // value so every downstream screen (interviews/evaluations/offers/placements)
        // has something realistic to display.
        Object[][] data = {
                {0, 0, ApplicationStatus.HIRED},        // demo student -> TechNova SDE, fully placed
                {0, 3, ApplicationStatus.APPLIED},
                {1, 0, ApplicationStatus.OFFERED},
                {1, 4, ApplicationStatus.SHORTLISTED},
                {2, 1, ApplicationStatus.INTERVIEW},
                {2, 2, ApplicationStatus.APPLIED},
                {3, 3, ApplicationStatus.SELECTED},
                {3, 6, ApplicationStatus.REJECTED},
                {4, 4, ApplicationStatus.HIRED},
                {4, 1, ApplicationStatus.APPLIED},
                {5, 0, ApplicationStatus.SHORTLISTED},
                {5, 2, ApplicationStatus.INTERVIEW},
                {1, 2, ApplicationStatus.APPLIED},
                {2, 4, ApplicationStatus.OFFERED},
                {3, 1, ApplicationStatus.REJECTED}
        };

        return java.util.Arrays.stream(data).map(row -> {
            Student student = allStudents.get((Integer) row[0]);
            JobDrive drive = drives.get((Integer) row[1]);
            ApplicationStatus status = (ApplicationStatus) row[2];

            JobApplication application = new JobApplication();
            application.setStudent(student);
            application.setJobDrive(drive);
            application.setStatus(status);
            return applicationRepository.save(application);
        }).toList();
    }

    // ---------- Sample interviews for applications that have progressed that far ----------

    private void createInterviews(List<JobApplication> applications) {
        int[] interviewApplicationIndexes = {2, 4, 10, 11, 6, 8};
        InterviewType[] types = {InterviewType.ONLINE, InterviewType.OFFLINE, InterviewType.ONLINE,
                InterviewType.TELEPHONIC, InterviewType.ONLINE, InterviewType.OFFLINE};
        String[] interviewers = {"Rahul Verma", "Rajesh Kumar", "Rajesh Kumar",
                "Karthik Rao", "Meera Iyer", "Meera Iyer"};

        for (int i = 0; i < interviewApplicationIndexes.length; i++) {
            JobApplication application = applications.get(interviewApplicationIndexes[i]);

            Interview interview = new Interview();
            interview.setApplication(application);
            interview.setInterviewDate(LocalDateTime.now().plusDays(3 + i));
            interview.setInterviewType(types[i]);
            interview.setInterviewer(interviewers[i]);
            interview.setLocation(types[i] == InterviewType.ONLINE
                    ? "https://meet.example.com/interview-" + (i + 1)
                    : "Company office, Meeting Room " + (i + 1));
            interview.setStatus(InterviewStatus.SCHEDULED);
            interviewRepository.save(interview);
        }
    }

    // ---------- Sample evaluations for applications at SELECTED/OFFERED/HIRED ----------

    private void createEvaluations(List<JobApplication> applications) {
        int[] evaluatedApplicationIndexes = {0, 2, 6, 8, 13};
        double[] technical = {88, 82, 76, 91, 79};
        double[] communication = {85, 78, 80, 89, 74};
        Recommendation[] recommendations = {Recommendation.STRONG_HIRE, Recommendation.HIRE,
                Recommendation.HIRE, Recommendation.STRONG_HIRE, Recommendation.HIRE};

        for (int i = 0; i < evaluatedApplicationIndexes.length; i++) {
            JobApplication application = applications.get(evaluatedApplicationIndexes[i]);
            double overall = Math.round(((technical[i] + communication[i]) / 2.0) * 10) / 10.0;

            Evaluation evaluation = new Evaluation();
            evaluation.setApplication(application);
            evaluation.setTechnicalScore(technical[i]);
            evaluation.setCommunicationScore(communication[i]);
            evaluation.setOverallScore(overall);
            evaluation.setRemarks("Solid performance in technical round; "
                    + (overall >= 85 ? "strongly recommended for the role." : "recommended with minor reservations."));
            evaluation.setRecommendation(recommendations[i]);
            evaluationRepository.save(evaluation);
        }
    }

    // ---------- Sample offers for OFFERED and HIRED applications ----------

    private void createOffers(List<JobApplication> applications) {
        int[] offeredApplicationIndexes = {0, 2, 8, 13};
        String[] positions = {"Software Development Engineer", "Systems Consultant",
                "Data Engineer", "Cloud Support Associate"};
        double[] packages = {8.0, 6.5, 10.5, 6.0};

        for (int i = 0; i < offeredApplicationIndexes.length; i++) {
            JobApplication application = applications.get(offeredApplicationIndexes[i]);

            Offer offer = new Offer();
            offer.setApplication(application);
            offer.setOfferDate(LocalDate.now().minusDays(2));
            offer.setPosition(positions[i]);
            offer.setPackageOffered(packages[i]);
            offer.setOfferStatus(application.getStatus() == ApplicationStatus.HIRED
                    ? OfferStatus.ACCEPTED : OfferStatus.GENERATED);
            offerRepository.save(offer);
        }
    }
}