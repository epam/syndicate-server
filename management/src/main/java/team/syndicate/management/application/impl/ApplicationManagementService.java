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

package team.syndicate.management.application.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.entity.application.AddApplicationParams;
import team.syndicate.entity.application.SavedSecretData;
import team.syndicate.entity.application.ValidatedSecret;
import team.syndicate.entity.db.application.Application;
import team.syndicate.entity.db.application.ApplicationType;
import team.syndicate.entity.db.customer.Customer;
import team.syndicate.management.application.IApplicationManagementService;
import team.syndicate.management.application.IApplicationTypeStrategy;
import team.syndicate.management.exception.api.ResourceNotFoundException;
import team.syndicate.management.service.IApplicationService;
import team.syndicate.management.service.ICustomerService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ApplicationManagementService implements IApplicationManagementService {

    private final ICustomerService customerService;
    private final IApplicationService applicationService;
    private final DefaultApplicationStrategy defaultApplicationStrategy;
    private final Map<ApplicationType, IApplicationTypeStrategy> strategyMap;

    @Autowired
    public ApplicationManagementService(ICustomerService customerService,
                                        IApplicationService applicationService,
                                        DefaultApplicationStrategy defaultApplicationStrategy,
                                        List<IApplicationTypeStrategy> applicationTypeStrategies) {
        this.customerService = customerService;
        this.applicationService = applicationService;
        this.defaultApplicationStrategy = defaultApplicationStrategy;
        this.strategyMap = applicationTypeStrategies.stream()
                .filter(strategy -> strategy.supportedType() != null)
                .collect(Collectors.toMap(IApplicationTypeStrategy::supportedType, Function.identity()));
    }

    @Override
    public Application add(final AddApplicationParams params) {
        final Customer customer = customerService.findByName(params.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", params.getCustomerId()));
        final ApplicationType applicationType = params.getType();
        final IApplicationTypeStrategy applicationStrategy = getStrategy(applicationType);

        final ValidatedSecret validatedSecret = applicationStrategy.validate(params);

        final Application application = new Application()
                .withCustomerId(customer.getName())
                .withType(applicationType.name())
                .withDescription(params.getDescription());

        final SavedSecretData savedSecretData = applicationStrategy.saveSecret(application, params, validatedSecret);
        application.withSecretPath(savedSecretData.getSecretPath());
        application.withMeta(buildApplicationMeta(params, savedSecretData));

        applicationService.save(application);
        return application;
    }

    private IApplicationTypeStrategy getStrategy(ApplicationType applicationType) {
        return strategyMap.getOrDefault(applicationType, defaultApplicationStrategy);
    }

    private Map<String, Object> buildApplicationMeta(final AddApplicationParams params,
                                                     final SavedSecretData savedSecretData) {
        final Map<String, Object> applicationMeta = new HashMap<>(
                params.getMeta() != null ? params.getMeta() : Map.of());
        applicationMeta.putAll(savedSecretData.getSecretMeta());
        return applicationMeta;
    }
}
