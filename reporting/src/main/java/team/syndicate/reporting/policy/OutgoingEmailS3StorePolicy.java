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

package team.syndicate.reporting.policy;

/**
 * Policy that decides whether an outgoing email should be persisted (raw MimeMessage) to S3.
 */
public interface OutgoingEmailS3StorePolicy {
    /**
     * Returns true if the given sender email address is allowed to be stored.
     * @param senderEmail normalized or raw sender email address
     * @return boolean flag
     */
    boolean allow(String senderEmail);
}

