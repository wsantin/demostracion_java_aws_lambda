package com.app.employee.config.aws;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

import java.net.URI;

@Configuration
@Slf4j
public class AwsConfig {
    
    @Value("${aws.region}")
    private String awsRegion;
    
    @Value("${aws.endpoint:}")
    private String awsEndpoint;
    
    @Value("${aws.credentials.access-key}")
    private String accessKey;
    
    @Value("${aws.credentials.secret-key}")
    private String secretKey;
    
    @Bean
    public SqsClient sqsClient() {
        log.info("Configuring SQS client for region: {}", awsRegion);
        
        var builder = SqsClient.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)));
        
        if (awsEndpoint != null && !awsEndpoint.isEmpty()) {
            log.info("Using custom endpoint for SQS: {}", awsEndpoint);
            builder.endpointOverride(URI.create(awsEndpoint));
        }
        
        return builder.build();
    }
    
    @Bean
    public SsmClient ssmClient() {
        log.info("Configuring SSM client for region: {}", awsRegion);
        
        var builder = SsmClient.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)));
        
        if (awsEndpoint != null && !awsEndpoint.isEmpty()) {
            log.info("Using custom endpoint for SSM: {}", awsEndpoint);
            builder.endpointOverride(URI.create(awsEndpoint));
        }
        
        return builder.build();
    }
    
    @Bean
    public SecretsManagerClient secretsManagerClient() {
        log.info("Configuring Secrets Manager client for region: {}", awsRegion);
        
        var builder = SecretsManagerClient.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)));
        
        if (awsEndpoint != null && !awsEndpoint.isEmpty()) {
            log.info("Using custom endpoint for Secrets Manager: {}", awsEndpoint);
            builder.endpointOverride(URI.create(awsEndpoint));
        }
        
        return builder.build();
    }
}