package com.jobhunter.config;

import com.amazonaws.auth.InstanceProfileCredentialsProvider;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AwsS3Config {

    @Value("${aws.region:ap-south-1}")
    private String region;

    /**
     * Uses EC2 Instance Profile credentials (IAM Role).
     * No hardcoded keys — credentials are injected via IAM Role attached to the EC2 instance.
     */
    @Bean
    public AmazonS3 amazonS3() {
        return AmazonS3ClientBuilder.standard()
                .withRegion(Regions.fromName(region))
                .withCredentials(InstanceProfileCredentialsProvider.getInstance())
                .build();
    }
}
