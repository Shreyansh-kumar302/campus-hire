package com.campushire;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class CampusHireIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullStackFlow_authDrivesAndPipelineRbac() throws Exception {
        // 1. Health check
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ok"));

        // 2. Register a new student
        String registerBody = """
            {
              "name": "Test Student",
              "email": "test.student@kiit.ac.in",
              "password": "password123",
              "role": "STUDENT",
              "universityName": "KIIT University"
            }
            """;

        String studentRes = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andReturn().getResponse().getContentAsString();

        String studentToken = objectMapper.readTree(studentRes).get("token").asText();

        // 3. Student cannot create a drive (RBAC check)
        mockMvc.perform(post("/api/drives")
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Unauthorized Drive",
                      "companyName": "Acme",
                      "universityName": "KIIT",
                      "location": "Remote",
                      "stipend": "10k",
                      "requiredSkills": "Java"
                    }
                    """))
            .andExpect(status().isForbidden());

        // 4. Fetch seeded drives and apply
        String drivesJson = mockMvc.perform(get("/api/drives"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();

        JsonNode drives = objectMapper.readTree(drivesJson);
        long driveId = drives.get(0).get("id").asLong();

        String applyRes = mockMvc.perform(post("/api/applications")
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "driveRoleId": %d,
                      "resumeUrl": "https://github.com/test-student",
                      "videoResumeUrl": "https://loom.com/share/test",
                      "skillsSummary": "React, TypeScript, Java, Spring Boot, PostgreSQL, Docker"
                    }
                    """.formatted(driveId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.fitScore").isNumber())
            .andExpect(jsonPath("$.stage").value("APPLIED"))
            .andReturn().getResponse().getContentAsString();

        long appId = objectMapper.readTree(applyRes).get("id").asLong();

        // 5. Login as seeded recruiter and move stage to INTERVIEW
        String recruiterRes = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email": "recruiter@campushire.dev", "password": "demo1234"}
                    """))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();

        String recruiterToken = objectMapper.readTree(recruiterRes).get("token").asText();

        mockMvc.perform(patch("/api/applications/" + appId + "/stage")
                .header("Authorization", "Bearer " + recruiterToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"stage": "INTERVIEW", "reviewerNotes": "Strong Java + React fit"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.stage").value("INTERVIEW"))
            .andExpect(jsonPath("$.reviewerNotes").value("Strong Java + React fit"));
    }
}
