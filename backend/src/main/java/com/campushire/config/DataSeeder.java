package com.campushire.config;

import com.campushire.model.*;
import com.campushire.repository.*;
import com.campushire.service.ResumeScreeningService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(
        UserRepository users,
        DriveRoleRepository drives,
        CandidateApplicationRepository applications,
        PasswordEncoder passwordEncoder,
        ResumeScreeningService screeningService
    ) {
        return args -> {
            if (users.count() > 0) return;

            User recruiter = users.save(new User(
                "Aarav Mehta (AntBox Recruiter)",
                "recruiter@campushire.dev",
                passwordEncoder.encode("demo1234"),
                Role.RECRUITER,
                "All Universities"
            ));

            users.save(new User(
                "KIIT Placement Cell",
                "placement@kiit.ac.in",
                passwordEncoder.encode("demo1234"),
                Role.PLACEMENT_CELL,
                "KIIT University"
            ));

            User student1 = users.save(new User(
                "Shreyansh Kumar",
                "shreyansh@kiit.ac.in",
                passwordEncoder.encode("demo1234"),
                Role.STUDENT,
                "KIIT University"
            ));

            User student2 = users.save(new User(
                "Ananya Verma",
                "ananya@kiit.ac.in",
                passwordEncoder.encode("demo1234"),
                Role.STUDENT,
                "KIIT University"
            ));

            DriveRole fullStackDrive = drives.save(new DriveRole(
                "Full Stack Developer Intern",
                "AntBox",
                "KIIT University",
                "Bhubaneswar (On-site)",
                "₹15,000 - ₹25,000/mo + 10.5 LPA PPO",
                "React, TypeScript, Java, Spring Boot, PostgreSQL, SQL, Git, Docker"
            ));

            DriveRole aiBackendDrive = drives.save(new DriveRole(
                "AI & Backend Engineering Intern",
                "AntBox",
                "All Partner Campuses",
                "Bhubaneswar / Hybrid",
                "₹20,000/mo",
                "Python, FastAPI, PostgreSQL, LLM, LangChain, REST, Docker"
            ));

            createSampleApp(applications, screeningService, student1, fullStackDrive,
                "https://github.com/Shreyansh-kumar302",
                "https://loom.com/share/demo-video-resume",
                "React, TypeScript, Next.js, Java, Spring Boot, PostgreSQL, SQL, Docker, Git, LangChain",
                ApplicationStage.SCREENING);

            createSampleApp(applications, screeningService, student2, aiBackendDrive,
                "https://github.com/ananya-demo",
                null,
                "Python, FastAPI, PostgreSQL, Docker, REST",
                ApplicationStage.APPLIED);
        };
    }

    private void createSampleApp(
        CandidateApplicationRepository repo,
        ResumeScreeningService screeningService,
        User student,
        DriveRole drive,
        String resumeUrl,
        String videoUrl,
        String skills,
        ApplicationStage stage
    ) {
        var result = screeningService.screenCandidate(drive.getRequiredSkills(), skills, drive.getTitle());
        CandidateApplication app = new CandidateApplication();
        app.setStudent(student);
        app.setDriveRole(drive);
        app.setResumeUrl(resumeUrl);
        app.setVideoResumeUrl(videoUrl);
        app.setSkillsSummary(skills);
        app.setFitScore(result.fitScore());
        app.setAiSummary(result.summary());
        app.setStage(stage);
        repo.save(app);
    }
}
