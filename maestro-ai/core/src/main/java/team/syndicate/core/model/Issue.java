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

package team.syndicate.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import team.syndicate.entity.db.DbEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
@Document("Issues")
public class Issue implements DbEntity {
    @Id
    private String id;
    private String teamId;
    private String channelName;
    private String initialChannelName;
    private String originMessageLink;
    private String requestTreadId;
    private String supportTreadId;
    private String unformattedMsg;
    private String subject;
    private String extendedDescription;
    private String remoteTicketId;
    private String remoteTicketUrl;
    private String priority;
    private String taskType;
    private String runAlias;
    private String courseAlias;
    private String wizardId;
    private SupportedLanguage langCode;
    private boolean chatMode;
    private boolean smartReplyProcess;
    private boolean processing;
    private long creationTime;
    private long modificationTime;
    private long autocloseReminderTime;
    private Integer taskId;
    private IssueStatus status = IssueStatus.WAITING;
    private ChatType issueSource = ChatType.BOT_MESSAGE;
    private AadEntry creator;
    private AadEntry modificator;
    private AadEntry assigned;
    private List<HistoryMark> historyMarks = new ArrayList<>();
    private List<String> relatedMessages;
    private Map<String, Object> meta;

    public Issue(String id, long creationTime, long modificationTime, AadEntry creator, AadEntry modificator, AadEntry assigned, String teamId, IssueStatus status,
                 List<HistoryMark> historyMarks, String originMessageLink, String unformattedMsg, Map<String, Object> meta, String channelName, String initialChannelName,
                 String requestTreadId, long autocloseReminderTime, String subject, String wizardId, SupportedLanguage langCode) {
        this.requestTreadId = requestTreadId;
        this.autocloseReminderTime = autocloseReminderTime;
        this.id = id;
        this.modificator = modificator;
        this.assigned = assigned;
        this.subject = subject;
        this.channelName = channelName;
        this.unformattedMsg = unformattedMsg;
        this.initialChannelName = initialChannelName;
        this.creationTime = creationTime;
        this.modificationTime = modificationTime;
        this.creator = creator;
        this.teamId = teamId;
        this.status = status;
        this.historyMarks = historyMarks;
        this.originMessageLink = originMessageLink;
        this.meta = meta;
        this.wizardId = wizardId;
        this.langCode = langCode;
    }

    public Issue() {
    }

    public String getWizardId() {
        return wizardId;
    }

    public void setWizardId(String wizardId) {
        this.wizardId = wizardId;
    }

    public SupportedLanguage getLangCode() {
        return langCode;
    }

    public void setLangCode(SupportedLanguage langCode) {
        this.langCode = langCode;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public List<String> getRelatedMessages() {
        return relatedMessages;
    }

    public void setRelatedMessages(List<String> relatedMessages) {
        this.relatedMessages = relatedMessages;
    }

    public boolean isProcessing() {
        return processing;
    }

    public void setProcessing(boolean processing) {
        this.processing = processing;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getCourseAlias() {
        return courseAlias;
    }

    public void setCourseAlias(String courseAlias) {
        this.courseAlias = courseAlias;
    }

    public boolean isSmartReplyProcess() {
        return smartReplyProcess;
    }

    public void setSmartReplyProcess(boolean smartReplyProcess) {
        this.smartReplyProcess = smartReplyProcess;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getRunAlias() {
        return runAlias;
    }

    public void setRunAlias(String runAlias) {
        this.runAlias = runAlias;
    }

    public String getExtendedDescription() {
        return extendedDescription;
    }

    public void setExtendedDescription(String extendedDescription) {
        this.extendedDescription = extendedDescription;
    }

    public long getAutocloseReminderTime() {
        return autocloseReminderTime;
    }

    public void setAutocloseReminderTime(long autocloseReminderTime) {
        this.autocloseReminderTime = autocloseReminderTime;
    }

    public String getRemoteTicketUrl() {
        return remoteTicketUrl;
    }

    public void setRemoteTicketUrl(String remoteTicketUrl) {
        this.remoteTicketUrl = remoteTicketUrl;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getRemoteTicketId() {
        return remoteTicketId;
    }

    public void setRemoteTicketId(String remoteTicketId) {
        this.remoteTicketId = remoteTicketId;
    }

    public boolean isChatMode() {
        return chatMode;
    }

    public void setChatMode(boolean chatMode) {
        this.chatMode = chatMode;
    }

    public String getRequestTreadId() {
        return requestTreadId;
    }

    public void setRequestTreadId(String requestTreadId) {
        this.requestTreadId = requestTreadId;
    }

    public String getSupportTreadId() {
        return supportTreadId;
    }

    public void setSupportTreadId(String supportTreadId) {
        this.supportTreadId = supportTreadId;
    }

    public String getInitialChannelName() {
        return initialChannelName;
    }

    public void setInitialChannelName(String initialChannelName) {
        this.initialChannelName = initialChannelName;
    }

    public AadEntry getModificator() {
        return modificator;
    }

    public void setModificator(AadEntry modificator) {
        this.modificator = modificator;
    }

    public String getUnformattedMsg() {
        return unformattedMsg;
    }

    public void setUnformattedMsg(String unformattedMsg) {
        this.unformattedMsg = unformattedMsg;
    }

    public AadEntry getAssigned() {
        return assigned;
    }

    public void setAssigned(AadEntry assigned) {
        this.assigned = assigned;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(long creationTime) {
        this.creationTime = creationTime;
    }

    public long getModificationTime() {
        return modificationTime;
    }

    public void setModificationTime(long modificationTime) {
        this.modificationTime = modificationTime;
    }

    public AadEntry getCreator() {
        return creator;
    }

    public void setCreator(AadEntry creator) {
        this.creator = creator;
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public IssueStatus getStatus() {
        return status;
    }

    public void setStatus(IssueStatus status) {
        this.status = status;
    }

    public List<HistoryMark> getHistoryMarks() {
        return historyMarks;
    }

    public void setHistoryMarks(List<HistoryMark> historyMarks) {
        this.historyMarks = historyMarks;
    }

    public String getOriginMessageLink() {
        return originMessageLink;
    }

    public void setOriginMessageLink(String originMessageLink) {
        this.originMessageLink = originMessageLink;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public void setMeta(Map<String, Object> meta) {
        this.meta = meta;
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    @JsonIgnore
    public HistoryMark getLastMark() {
        Optional<HistoryMark> max = this.historyMarks.stream().max(Comparator.comparingLong(HistoryMark::getDate));
        return max.orElse(null);
    }

    public ChatType getIssueSource() {
        return issueSource;
    }

    public void setIssueSource(ChatType issueSource) {
        this.issueSource = issueSource;
    }
}
