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

package team.syndicate.entity.db.customer;

import java.util.List;
import java.util.Map;

public class CustomerMailConfig {

    private String subjectTemplate;
    private String headerTemplate;
    private String footerTemplate;
    private String iconLink;
    private String consultingAddress;
    private String viewType;
    private String orchestratorUrl;
    private Map<String, String> dictionary;
    private CliSectionMode cliSectionMode;
    private String language;
    private List<String> enabledNotifications;
    private List<String> disabledNotifications;
    private String senderId;
    private String applicationLabel;

    public String getSubjectTemplate() {
        return subjectTemplate;
    }

    public String getHeaderTemplate() {
        return headerTemplate;
    }

    public String getFooterTemplate() {
        return footerTemplate;
    }

    public String getIconLink() {
        return iconLink;
    }

    public String getConsultingAddress() {
        return consultingAddress;
    }

    public String getViewType() {
        return viewType;
    }

    public String getOrchestratorUrl() {
        return orchestratorUrl;
    }

    public Map<String, String> getDictionary() {
        return dictionary;
    }

    public CliSectionMode getCliSectionMode() {
        return cliSectionMode;
    }

    public String getLanguage() {
        return language;
    }

    public List<String> getEnabledNotifications() {
        return enabledNotifications;
    }

    public List<String> getDisabledNotifications() {
        return disabledNotifications;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getApplicationLabel() {
        return applicationLabel;
    }

    public enum CliSectionMode {
        DEFAULT,
        SKIP,
        DYNAMIC
    }
}
