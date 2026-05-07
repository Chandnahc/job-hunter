package com.jobhunter.service;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final AmazonS3 amazonS3;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    private static final long PRESIGNED_URL_EXPIRY_MS = 15 * 60 * 1000; // 15 minutes

    /**
     * Upload a file (resume/profile image) to S3.
     * Returns the S3 object key for later retrieval.
     */
    public String uploadFile(MultipartFile file, String folder) throws IOException {
        String key = folder + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(file.getContentType());
        metadata.setContentLength(file.getSize());

        amazonS3.putObject(bucketName, key, file.getInputStream(), metadata);
        log.info("Uploaded file to S3: {}", key);
        return key;
    }

    /**
     * Generate a pre-signed URL for secure, time-limited access to a file.
     * URL expires in 15 minutes.
     */
    public String generatePresignedUrl(String objectKey) {
        Date expiry = new Date(System.currentTimeMillis() + PRESIGNED_URL_EXPIRY_MS);

        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucketName, objectKey)
                .withMethod(HttpMethod.GET)
                .withExpiration(expiry);

        URL url = amazonS3.generatePresignedUrl(request);
        log.info("Generated pre-signed URL for key: {}", objectKey);
        return url.toString();
    }

    /**
     * Delete a file from S3.
     */
    public void deleteFile(String objectKey) {
        amazonS3.deleteObject(bucketName, objectKey);
        log.info("Deleted file from S3: {}", objectKey);
    }
}
