# CampusHire — Campus Drive & Candidate Pipeline Platform

Full-stack campus recruitment platform built with **Java 17 (Spring Boot 3)**, **PostgreSQL**, **React + TypeScript + Tailwind CSS**, **JWT RBAC**, **Docker**, and **GitHub Actions CI**.

## Features
- **Role-Based Access Control (JWT):** Separate flows for `STUDENT`, `PLACEMENT_CELL`, and `RECRUITER`.
- **Relational PostgreSQL Schema:** `users`, `drive_roles`, and `candidate_applications` with unique constraints and filtered pipeline queries.
- **Automated Candidate Screening:** Evaluates candidate skills against role requirements using OpenAI structured JSON outputs (when `OPENAI_API_KEY` is set) with a deterministic scoring fallback.
- **Recruiter & Placement Dashboard:** Live pipeline counts by stage/university, candidate filtering, and 1-click stage transitions (`APPLIED` → `SCREENING` → `INTERVIEW` → `OFFERED` / `REJECTED`).

## Quick Start (Local Dev)

### 1. Backend (H2 PostgreSQL-compatibility mode, zero setup)
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Runs at `http://localhost:8080`.

### 2. Frontend
```bash
cd frontend
npm install
npm run dev
```
Runs at `http://localhost:5173`.

### 3. Full Stack with PostgreSQL (Docker Compose)
```bash
docker compose up --build
```
- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080`
- PostgreSQL: `localhost:5432`

## Demo Accounts (Password: `demo1234`)
- **Recruiter:** `recruiter@campushire.dev`
- **Placement Cell:** `placement@kiit.ac.in`
- **Student:** `shreyansh@kiit.ac.in`

## Running Tests
```bash
cd backend
mvn test
```
