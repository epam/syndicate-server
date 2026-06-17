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

package team.syndicate.reporting.model;

/**
 * @author Serhii Akhmetshin
 * Created: 10/07/2025
 */
public record InvalidMailDto(IncomingMail mail, String reason, String details) {

    public InvalidMailDto(IncomingMail mail, String reason) {
        this(mail, reason, null);
    }

    public InvalidMailDto(IncomingMail mail, String reason, String details) {
        this.mail = mail;
        this.reason = reason;
        this.details = details;
    }
}
