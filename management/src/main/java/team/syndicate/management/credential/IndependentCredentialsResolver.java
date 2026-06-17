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

package team.syndicate.management.credential;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.InstanceProfileCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import team.syndicate.entity.db.application.Application;
import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IApplicationService;
import team.syndicate.secret.credential.ICredentialsResolver;
import team.syndicate.secret.manager.IApplicationSecretManager;

@Component
@Qualifier("independentCredentialsProvider")
public class IndependentCredentialsResolver implements ICredentialsResolver<AwsCredentialsProvider> {

    protected final IApplicationService applicationService;
    private final IApplicationSecretManager secretManager;

    @Autowired
    public IndependentCredentialsResolver(IApplicationService applicationService,
                                          IApplicationSecretManager secretManager) {
        this.applicationService = applicationService;
        this.secretManager = secretManager;
    }

    @Override
    public AwsCredentialsProvider getCredentials(final Parent parent) {
        final Application application = applicationService.find(parent.getApplicationId())
                .orElseThrow();
        return getCredentials(application);
    }

    protected AwsCredentialsProvider getCredentials(final Application application) {
        return switch (ApplicationType.fromString(application.getType())) {
            case AWS_CREDENTIALS -> getStaticCredentialsProvider(application);
            case AWS_INSTANCE_PROFILE -> InstanceProfileCredentialsProvider.create();
            default -> throw new IllegalArgumentException("Unsupported application type: " + application.getType());
        };
    }

    private StaticCredentialsProvider getStaticCredentialsProvider(final Application application) {
        final AwsBasicCredentialsSecret credentialsSecret = secretManager.getSecret(application, AwsBasicCredentialsSecret.class)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Secret for application with ID %s not found", application.getApplicationId())));
        final AwsBasicCredentials awsBasicCredentials = AwsBasicCredentials.create(
                credentialsSecret.getAccessKeyId(), credentialsSecret.getSecretAccessKey());
        return StaticCredentialsProvider.create(awsBasicCredentials);
    }

    private static class AwsBasicCredentialsSecret {
        private String accessKeyId;
        private String secretAccessKey;

        public String getAccessKeyId() {
            return accessKeyId;
        }

        public String getSecretAccessKey() {
            return secretAccessKey;
        }
    }
}