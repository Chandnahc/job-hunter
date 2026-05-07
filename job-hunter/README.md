# 🚀 Job Hunter — Full Stack Recruitment Platform

A full-stack recruitment portal with role-based access for **job seekers** and **recruiters**, deployed on **AWS**.

---

## 🏗️ Architecture Overview

```
                          ┌─────────────────────────────────────┐
                          │            AWS Cloud                 │
                          │                                      │
  User  ──►  CloudFront ──►  ELB (Load Balancer)                │
                          │       │                              │
                          │  ┌────▼────────────┐                │
                          │  │   EC2 Instance  │                │
                          │  │  (Spring Boot)  │                │
                          │  │  t3.micro       │                │
                          │  └────┬────────────┘                │
                          │       │                              │
                          │  ┌────▼──────┐  ┌─────────────┐    │
                          │  │ AWS RDS   │  │  Amazon S3  │    │
                          │  │PostgreSQL │  │(File Storage│    │
                          │  └───────────┘  └─────────────┘    │
                          │                                      │
                          │  ┌──────────────────────────────┐   │
                          │  │  CloudWatch (Monitoring)     │   │
                          │  └──────────────────────────────┘   │
                          └─────────────────────────────────────┘
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | Angular 16, TailwindCSS |
| Backend | Java 17, Spring Boot 3.x |
| Database | PostgreSQL (AWS RDS) |
| File Storage | Amazon S3 |
| Hosting | AWS EC2 (t3.micro) |
| CDN | AWS CloudFront |
| Load Balancer | AWS Elastic Load Balancer |
| Monitoring | AWS CloudWatch |
| Auth | Spring Security + JWT |

---

## ☁️ AWS Infrastructure Setup

### EC2 — Application Server

- **Instance:** t3.micro (Free Tier)
- **OS:** Ubuntu 22.04 LTS
- **Security Group:** Inbound 8080 (app), 22 (SSH)
- Spring Boot packaged as JAR and run as a systemd service

```bash
# Run app as background service on EC2
sudo systemctl start job-hunter
sudo systemctl enable job-hunter
```

### RDS — Managed PostgreSQL

- **Engine:** PostgreSQL 15
- **Instance:** db.t3.micro
- **Storage:** 20 GB gp2
- **Backups:** Automated daily, 7-day retention
- **Multi-AZ:** Disabled (personal project / cost saving)

```properties
# application.properties (RDS connection)
spring.datasource.url=jdbc:postgresql://<RDS_ENDPOINT>:5432/jobhunterdb
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

### S3 — File Storage

- Stores resumes (PDF) and profile images
- Pre-signed URLs used for secure, time-limited access
- Bucket policy restricts public access

```java
// Generate pre-signed URL (15 min expiry)
GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucketName, key)
    .withMethod(HttpMethod.GET)
    .withExpiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000));
URL url = s3Client.generatePresignedUrl(request);
```

### IAM — Access Control

- EC2 instance assigned an **IAM Role** (no hardcoded credentials)
- Role has scoped policies: `AmazonS3FullAccess` (bucket-scoped), `AmazonRDSFullAccess`
- Environment variables used for sensitive configs

### CloudWatch — Monitoring

- Custom metric: API response time > 2s → alert
- Log group: `/job-hunter/application`
- Dashboard tracking: CPU utilization, memory, active connections

---

## 📦 Project Structure

```
job-hunter/
├── src/
│   └── main/
│       ├── java/com/jobhunter/
│       │   ├── controller/       # REST API controllers
│       │   ├── service/          # Business logic
│       │   ├── repository/       # JPA repositories
│       │   ├── model/            # Entity classes
│       │   ├── config/           # AWS, Security, CORS config
│       │   └── dto/              # Request/Response DTOs
│       └── resources/
│           └── application.properties
├── frontend/                     # Angular 16 app
├── docs/                         # Architecture diagrams
└── README.md
```

---

## 🔐 Features

### Job Seeker
- Register/Login with JWT auth
- Browse & search job listings (filter by role, location, salary)
- Apply to jobs, upload resume to S3
- Track application status dashboard

### Recruiter
- Post and manage job listings
- View applicants, download resumes via S3 pre-signed URLs
- Analytics dashboard — hiring trends, application funnel

---

## 🗄️ Database Schema (Key Tables)

```sql
-- Users (job seekers + recruiters)
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255) UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(50) NOT NULL,  -- SEEKER / RECRUITER
    created_at  TIMESTAMP DEFAULT NOW()
);

-- Job listings
CREATE TABLE jobs (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(255) NOT NULL,
    company      VARCHAR(255),
    location     VARCHAR(255),
    description  TEXT,
    salary_range VARCHAR(100),
    recruiter_id BIGINT REFERENCES users(id),
    created_at   TIMESTAMP DEFAULT NOW()
);

-- Applications
CREATE TABLE applications (
    id          BIGSERIAL PRIMARY KEY,
    job_id      BIGINT REFERENCES jobs(id),
    seeker_id   BIGINT REFERENCES users(id),
    status      VARCHAR(50) DEFAULT 'APPLIED',
    resume_url  VARCHAR(500),   -- S3 pre-signed URL key
    applied_at  TIMESTAMP DEFAULT NOW()
);
```

---

## 🚀 Running Locally

```bash
# Clone repo
git clone https://github.com/chandnahc/job-hunter.git
cd job-hunter

# Set environment variables
export DB_USERNAME=postgres
export DB_PASSWORD=yourpassword
export AWS_BUCKET_NAME=job-hunter-files
export JWT_SECRET=your-jwt-secret

# Run backend
./mvnw spring-boot:run

# Run frontend (separate terminal)
cd frontend
npm install
ng serve
```

> **Note:** AWS services (S3, RDS) are currently not active to avoid charges.  
> For local dev, replace RDS with a local PostgreSQL instance and disable S3 upload.

---

## 📊 Analytics Dashboard

Tracks and visualizes:
- Total applications per job listing
- Application status funnel (Applied → Reviewed → Interviewed → Hired)
- Weekly hiring activity trend
- Top skills in demand (based on job descriptions)

---

## 📝 API Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Register user | Public |
| POST | `/api/auth/login` | Login, get JWT | Public |
| GET | `/api/jobs` | List all jobs | Public |
| POST | `/api/jobs` | Create job listing | Recruiter |
| POST | `/api/applications` | Apply to job | Seeker |
| GET | `/api/applications/my` | My applications | Seeker |
| GET | `/api/analytics/dashboard` | Hiring analytics | Recruiter |
| GET | `/api/files/upload-url` | Get S3 pre-signed URL | Auth |

---

## 👨‍💻 Author

**Chandresh Carpenter** — [LinkedIn](https://linkedin.com/in/chandresh-carpenter) | [GitHub](https://github.com/chandnahc)
