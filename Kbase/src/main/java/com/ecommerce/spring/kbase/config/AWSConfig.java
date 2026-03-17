package com.ecommerce.spring.kbase.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class AWSConfig {

    // Injecting access key from application.properties
    @Value("${s3.access.key}")
    private String accessKey;

    // Injecting secret key from application.properties
    @Value("${s3.secret.key}")
    private String accessSecret;

    // Injecting region from application.properties
    @Value("${s3.region}")
    private String region;

    // Creating a bean for S3 client (AWS SDK v2)
    @Bean
    public S3Client s3Client() {
        // Creating AWS credentials using access key and secret key
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, accessSecret);

        // Building S3 client with specified credentials and region
        return S3Client.builder()
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .region(Region.of(region))
                .build();
    }
}
