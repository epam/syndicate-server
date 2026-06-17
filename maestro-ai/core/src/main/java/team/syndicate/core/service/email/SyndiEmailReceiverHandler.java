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

package team.syndicate.core.service.email;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.model.EmailEvent;
import team.syndicate.core.model.ImageAttachment;
import team.syndicate.core.service.IChatController;
import team.syndicate.core.utils.ChatUtils;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.management.constant.SettingConstants;
import team.syndicate.management.service.ISettingService;
import team.syndicate.reporting.handler.IInboundMailHandler;
import team.syndicate.reporting.model.IncomingMail;
import team.syndicate.utils.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class SyndiEmailReceiverHandler implements IInboundMailHandler {
    private final IChatController chatController;
    private final String syndiEmail;
    private final ISettingService settingService;

    @Autowired
    public SyndiEmailReceiverHandler(
            IChatController chatController, @Value("${reporting.inbound.support.syndi.email}") String syndiEmail, ISettingService settingService) {
        this.chatController = chatController;
        this.syndiEmail = syndiEmail;
        this.settingService = settingService;
    }

    @Override
    public boolean canHandle(IncomingMail mail) {
        Optional<Boolean> value = settingService.getValue(SettingConstants.SYNDI_EMAIL_PROCESSING_ENABLED);
        if (!value.orElse(false)) {
            return false; // Syndi email processing is disabled
        }
        MailReceiverList receiverList = mail.getReceiverList();
        return receiverList != null &&
                Stream.of(receiverList.getTo(), receiverList.getCc(), receiverList.getBcc())
                        .anyMatch(this::containsSyndiEmail);
    }

    @Override
    public boolean canProcessUnauthorizedEmails() {
        return false; // handle emails only from users and form setting
    }

    @Override
    public void handle(IncomingMail mail) throws Exception {
        EmailEvent event = new EmailEvent(mail.getId() != null ? mail.getId() : UUID.randomUUID().toString());
        // Sender
        event.setSenderEmail(mail.getFrom());
        event.setSenderName(null); // No personal name in IncomingMail

        // Receivers and Recipients
        Map<String, Set<String>> receivers = new HashMap<>();
        receivers.put("to", mail.getReceiverList().getTo() != null ? new HashSet<>(mail.getReceiverList().getTo()) : new HashSet<>());
        receivers.put("cc", mail.getReceiverList().getCc() != null ? new HashSet<>(mail.getReceiverList().getCc()) : new HashSet<>());
        receivers.put("bcc", mail.getReceiverList().getBcc() != null ? new HashSet<>(mail.getReceiverList().getBcc()) : new HashSet<>());
        event.setReceivers(receivers);
        HashSet<String> allRecipients = new HashSet<>();
        allRecipients.addAll(receivers.get("to"));
        allRecipients.addAll(receivers.get("cc"));
        allRecipients.addAll(receivers.get("bcc"));
        event.setRecipients(allRecipients);

        event.setSubject(mail.getSubject());
        String body = mail.getHtmlLatestBody() != null ? mail.getHtmlLatestBody() :
                mail.getHtmlBody() != null ? mail.getHtmlBody() :
                        mail.getTextBody();
        event.setBody(body);

        // Attachments/images
        event.setImages(new ArrayList<>(mail.getAttachments().stream()
                .filter(att -> body.contains(att.getContentId()))
                .map(att -> new ImageAttachment(att.getFileName(), att.getMimeType(),
                        null, att.getContentId(), att.getData()))
                .collect(Collectors.toList())));

        // Message ID, Thread ID, Metadata
        event.setMessageId(mail.getId());
        event.setId(mail.getId());
        event.setMetadata(mail.getMetadata() != null ? mail.getMetadata() : new HashMap<>());
        event.setMessageId(mail.getMetadata().get("Message-ID") != null ? mail.getMetadata().get("Message-ID") : null);
        event.setReplyToId(mail.getMetadata().get("In-Reply-To") != null ? mail.getMetadata().get("In-Reply-To") : null);

        chatController.processActivity(event);
    }

    private boolean containsSyndiEmail(Set<String> addresses) {
        if (!CollectionUtils.isEmpty(addresses)) {
            for (String address : addresses) {
                if (ChatUtils.normalizeEmail(address).equalsIgnoreCase(ChatUtils.normalizeEmail(syndiEmail))) {
                    return true;
                }
            }
        }
        return false;
    }
}
