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

package team.syndicate.integration.component.controller.reporting;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.syndicate.entity.reporting.MailReceiverList;
import team.syndicate.entity.reporting.params.SendMailParams;
import team.syndicate.integration.component.controller.ApiResponse;
import team.syndicate.integration.component.controller.reporting.request.SendMailRequest;
import team.syndicate.integration.util.ApiUtils;
import team.syndicate.management.constant.ApiConstants;
import team.syndicate.management.reporting.IReportingManager;

@RestController
@RequestMapping(ApiConstants.REPORTING_MAIL_SENDING_PATH)
public class MailSendingController {

    private final IReportingManager reportingManager;

    @Autowired
    public MailSendingController(IReportingManager reportingManager) {
        this.reportingManager = reportingManager;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> send(@RequestBody final SendMailRequest request) {
        final String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        final SendMailRequest.ReceiverList receiverList = request.getReceiverList();
        final SendMailParams params = new SendMailParams()
                .withReceiverList(new MailReceiverList()
                        .withTo(receiverList.getTo())
                        .withCc(receiverList.getCc())
                        .withBcc(receiverList.getBcc()))
                .withSubject(request.getSubject())
                .withOwner(userId)
                .withNotificationId(request.getNotificationId())
                .withDataModel(request.getDataModel())
                .withTimestamp(request.getTimestamp());
        reportingManager.sendMail(params);
        return ApiUtils.convert(ApiResponse.voidResponse(HttpStatus.ACCEPTED.value(), "Message sending was scheduled"));
    }
}
