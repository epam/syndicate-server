/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package team.syndicate.file.manager.s3.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.LegacyMd5Plugin;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.transfer.s3.S3TransferManager;

import java.net.URI;

@Configuration
@ComponentScan("team.syndicate.file.manager.s3")
@PropertySource("classpath:s3.properties")
public class S3Configuration {

    @Bean
    public S3Client amazonS3(AwsCredentialsProvider credentialsProvider,
                             @Value("${aws.url}") String url,
                             @Value("${aws.region}") String region) {
        return S3Client.builder()
                .region(Region.of(region))
                .endpointOverride(URI.create(url))
                .forcePathStyle(true)
                .credentialsProvider(credentialsProvider)
                .addPlugin(LegacyMd5Plugin.create())
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .build();
    }

    @Bean
    public S3TransferManager transferManager(AwsCredentialsProvider credentialsProvider,
                                             @Value("${aws.url}") String url,
                                             @Value("${aws.region}") String region) {
        S3AsyncClient asyncClient = S3AsyncClient.builder()
                .region(Region.of(region))
                .endpointOverride(URI.create(url))
                .forcePathStyle(true)
                .credentialsProvider(credentialsProvider)
                .build();
        return S3TransferManager.builder()
                .s3Client(asyncClient)
                .build();
    }

    @Bean
    public AwsCredentialsProvider credentialsProvider(@Value("${aws.accessKey}") String accessKey,
                                                      @Value("${aws.secretKey}") String secretKey) {
        return StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));
    }
}
