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

package team.syndicate.core.service.impl;

import io.maestro3.sdk.v3.model.SdkCloud;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.service.IChatContextProvider;
import team.syndicate.core.utils.RegionModel;
import team.syndicate.core.utils.TenantModel;
import team.syndicate.core.utils.UserContext;
import team.syndicate.entity.db.customer.Customer;
import team.syndicate.entity.db.region.Region;
import team.syndicate.entity.db.tenant.Tenant;
import team.syndicate.entity.db.user.User;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ICustomerService;
import team.syndicate.management.service.ISettingService;
import team.syndicate.management.service.ITenantService;
import team.syndicate.management.service.IUserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author Serhii Akhmetshin
 * Created: 08/07/2024
 */
@Service
public class ChatContextProvider implements IChatContextProvider {
    @Autowired
    private IUserService userService;
    @Autowired
    ICustomerService customerService;
    @Autowired
    ITenantService tenantService;
    @Autowired
    ISettingService settingService;

    @Override
    public UserContext getContext(String email) {
        Optional<Boolean> supportMode = settingService.getValue(SettingConstants.SUPPORT_MODE);
        boolean supportModeEnable = supportMode.isPresent() && supportMode.get();
        UserContext userContext = new UserContext();
        if (supportModeEnable){
            return userContext;
        }
        Optional<User> userOptional = userService.findByEmail(email);
        User user = userOptional.orElseThrow(() -> new RuntimeException("Failed to find user with email " + email));
        Optional<Customer> customerOptional = customerService.findByName(user.getCustomerName());
        Customer customer = customerOptional.orElseThrow(() -> new RuntimeException("Failed to find customer with name "
                + user.getCustomerName()));
        String displayName = customer.getDisplayName();
        userContext.setCustomerId(customer.getName());
        userContext.setCustomerName(displayName);
        userContext.setEmail(email);
        userContext.setAvailableTenants(listAvailableTenants(email));
        return userContext;
    }

    private List<TenantModel> listAvailableTenants(String email) {
        int skip = 0;
        final List<TenantModel> result = new CopyOnWriteArrayList<>();
        for (SdkCloud cloud : SdkCloud.values()) {
            long totalCount = tenantService.count(cloud.name(), null);
            while (skip < totalCount) {
                final List<TenantModel> tenantsInCloud = tenantService.list(cloud.name(), null, skip, 15)
                        .stream()
                        .map(this::convert)
                        .toList();
                result.addAll(tenantsInCloud);
                skip += 15;
            }
        }
        return result;
    }

    private TenantModel convert(Tenant tenant) {
        TenantModel tenantModel = new TenantModel();
        tenantModel.setCloud(tenant.getCloud());
        tenantModel.setTenantName(tenant.getName());
        tenantModel.setTenantDisplayName(tenant.getDisplayName());
        List<RegionModel> regions = new ArrayList<>();
        for (Region region : tenant.getRegions()) {
            RegionModel model = new RegionModel();
            model.setRegionName(region.getName());
            model.setRegionNativeName(region.getNativeName());
            regions.add(model);
        }
        tenantModel.setNestedRegions(regions);
        return tenantModel;
    }
}


