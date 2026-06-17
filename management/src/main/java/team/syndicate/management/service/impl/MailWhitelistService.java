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
import team.syndicate.dao.repository.IMailReceiverWhitelistDao;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.IMailWhitelistService;
import team.syndicate.management.service.ISettingService;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class MailWhitelistService implements IMailWhitelistService {

    private final IMailReceiverWhitelistDao whitelistDao;
    private final ISettingService service;

    @Autowired
    public MailWhitelistService(IMailReceiverWhitelistDao whitelistDao, ISettingService service) {
        this.whitelistDao = whitelistDao;
        this.service = service;
    }

    @Override
    public void validateReceivers(final MailReceiverList receiverList) {
        final Set<String> uniqueReceivers = Stream.of(receiverList.getTo(), receiverList.getCc(), receiverList.getBcc())
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        final long count = whitelistDao.count(uniqueReceivers);
        if (uniqueReceivers.size() != count) {
            throw new IllegalStateException("Unauthorized receiver specified");
        }
    }

    @Override
    public void validateSender(String senderEmail) {
        final long count = whitelistDao.count(Set.of(senderEmail.toLowerCase()));
        if (count != 1){
            Optional<List<String>> value = service.getValue("WHITELIST_SENDER_EMAILS");
            if (value.isEmpty() || !value.get().contains(senderEmail)) {
                throw new IllegalStateException("Unauthorized sender specified: " + senderEmail);
            }
        }
    }
}
