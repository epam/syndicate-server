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
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.services.sts.auth.StsAssumeRoleCredentialsProvider;
import software.amazon.awssdk.services.sts.model.AssumeRoleRequest;
import team.syndicate.entity.db.application.Application;
import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.entity.db.parent.Parent;
import team.syndicate.management.service.IApplicationService;
import team.syndicate.management.service.IParentService;
import team.syndicate.secret.manager.IApplicationSecretManager;

@Component
@Primary
@Qualifier("dependentCredentialsProvider")
public class DependentCredentialsResolver extends IndependentCredentialsResolver {

    private static final String AWS_ROLE_ARN_PATTERN = "arn:aws:iam::%s:role/%s";

    private final IParentService parentService;
    private final AwsStsService stsService;

    @Autowired
    public DependentCredentialsResolver(IApplicationService applicationService,
                                        IApplicationSecretManager secretManager,
                                        IParentService parentService,
                                        AwsStsService stsService) {
        super(applicationService, secretManager);
        this.parentService = parentService;
        this.stsService = stsService;
    }

    @Override
    public AwsCredentialsProvider getCredentials(final Parent parent) {
        final Application application = applicationService.find(parent.getApplicationId())
                .orElseThrow();
        if (ApplicationType.AWS_ROLE.name().equals(application.getType())) {
            return getAssumeRoleCredentialsProvider(parent, application);
        }
        return super.getCredentials(application);
    }

    private StsAssumeRoleCredentialsProvider getAssumeRoleCredentialsProvider(final Parent parent,
                                                                              final Application application) {
        final Parent primaryParent = parentService.find(String.valueOf(parent.getMeta().get(Parent.Fields.PRIMARY_PARENT_ID)))
                .orElseThrow();
        final AssumeRoleRequest assumeRoleRequest = AssumeRoleRequest.builder()
                .roleSessionName("SyndicateServer")
                .roleArn(getAssumeRoleArn(application))
                .build();
        return StsAssumeRoleCredentialsProvider.builder()
                .refreshRequest(assumeRoleRequest)
                .stsClient(stsService.getClient(primaryParent))
                .build();
    }

    private String getAssumeRoleArn(final Application application) {
        final String roleName = (String) application.getMeta().get(Application.Fields.Meta.ROLE_NAME);
        final String accountId = (String) application.getMeta().get(Application.Fields.Meta.ACCOUNT_NUMBER);
        return String.format(AWS_ROLE_ARN_PATTERN, accountId, roleName);
    }
}