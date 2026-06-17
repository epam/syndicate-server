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

package team.syndicate.management.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.ICustomerDao;
import team.syndicate.entity.db.customer.Customer;
import team.syndicate.entity.db.customer.SystemCustomer;
import team.syndicate.management.service.ICustomerService;
import team.syndicate.utils.Asserts;

import java.util.Optional;

@Service
public class CustomerService implements ICustomerService {

    private final ICustomerDao customerDao;

    @Autowired
    public CustomerService(ICustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    @Override
    public boolean isCustomerExist(String name) {
        Asserts.notBlank(name, "name");
        return findByName(name).isPresent();
    }

    @Override
    public Optional<Customer> findByName(final String name) {
        Asserts.notBlank(name, "name");
        if (name.equalsIgnoreCase(SystemCustomer.SYSTEM_CUSTOMER.getName())) {
            return Optional.of(SystemCustomer.SYSTEM_CUSTOMER);
        }

        return customerDao.findByName(name, false);
    }
}
