package com.jobhunter.controller;

import com.jobhunter.dto.ApplicationRequest;
import com.jobhunter.dto.ApplicationResponse;
import com.jobhunter.service.ApplicationService;
import com.jobhunter.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final FileStorageService fileStorageService;

    /**
     * Job seeker applies to a job and uploads resume to S3.
     */
    @PostMapping
    @PreAuthorize("hasRole('SEEKER')")
    public ResponseEntity<ApplicationResponse> applyToJob(
            @RequestParam("jobId") Long jobId,
            @RequestParam("resume") MultipartFile resume) throws IOException {

        // Upload resume to S3, get back the object key
        String resumeKey = fileStorageService.uploadFile(resume, "resumes");

        ApplicationResponse response = applicationService.apply(jobId, resumeKey);
        return ResponseEntity.ok(response);
    }

    /**
     * Seeker views their own applications.
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('SEEKER')")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications() {
        return ResponseEntity.ok(applicationService.getMyApplications());
    }

    /**
     * Recruiter views all applicants for a job.
     * Resume download URL is a pre-signed S3 URL (expires in 15 min).
     */
    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<List<ApplicationResponse>> getApplicantsForJob(@PathVariable Long jobId) {
        List<ApplicationResponse> applicants = applicationService.getApplicantsForJob(jobId);

        // Attach pre-signed S3 URLs for resume download
        applicants.forEach(app -> {
            if (app.getResumeKey() != null) {
                String presignedUrl = fileStorageService.generatePresignedUrl(app.getResumeKey());
                app.setResumeDownloadUrl(presignedUrl);
            }
        });

        return ResponseEntity.ok(applicants);
    }

    /**
     * Recruiter updates application status (APPLIED → REVIEWED → INTERVIEWED → HIRED/REJECTED).
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(applicationService.updateStatus(id, status));
    }
}
