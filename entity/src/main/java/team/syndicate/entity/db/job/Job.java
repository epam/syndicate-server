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

package team.syndicate.entity.db.job;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.maestro3.job.engine.model.IJob;
import io.maestro3.job.engine.model.JobStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.Date;
import java.util.UUID;

@Document(collection = "Jobs")
public class Job implements IJob<Object>, DbEntity {

    @Id
    private String id;
    @Field(Fields.TYPE)
    @JsonProperty(Fields.TYPE)
    private String type;
    @Field(Fields.DATA)
    @JsonProperty(Fields.DATA)
    private String data;
    @Field(Fields.STATUS)
    @JsonProperty(Fields.STATUS)
    private JobStatus status;
    @Field(Fields.DATE)
    @JsonProperty(Fields.DATE)
    private Date date;
    @Field(Fields.LAST_ERROR_MESSAGE)
    @JsonProperty(Fields.LAST_ERROR_MESSAGE)
    private String lastErrorMessage;
    @Field(Fields.CREATED_DATE)
    @JsonProperty(Fields.CREATED_DATE)
    private Date createdDate;
    @Field(Fields.STARTED_DATE)
    @JsonProperty(Fields.STARTED_DATE)
    private Date startedDate;
    @Field(Fields.PROCESSED_DATE)
    @JsonProperty(Fields.PROCESSED_DATE)
    private Date processedDate;
    @Field(Fields.LAST_ERROR_DATE)
    @JsonProperty(Fields.LAST_ERROR_DATE)
    private Date lastErrorDate;
    @Field(Fields.POSTPONE_COUNT)
    @JsonProperty(Fields.POSTPONE_COUNT)
    private int postponeCount;
    @Field(Fields.PRIORITY)
    @JsonProperty(Fields.PRIORITY)
    private int priority;
    @Field(Fields.OPERATION_ID)
    @JsonProperty(Fields.OPERATION_ID)
    private String operationId;
    @Field(Fields.RESULT)
    @JsonProperty(Fields.RESULT)
    private String result;


    public Job() {
        this.id = UUID.randomUUID().toString();
        this.createdDate = new Date();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String getData() {
        return data;
    }

    @Override
    public void setData(String data) {
        this.data = data;
    }

    @Override
    public JobStatus getStatus() {
        return status;
    }

    @Override
    public void setStatus(JobStatus status) {
        this.status = status;
    }

    @Override
    public Date getDate() {
        return date;
    }

    @Override
    public void setDate(Date date) {
        this.date = date;
    }

    @Override
    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    @Override
    public void setLastErrorMessage(String lastErrorMessage) {
        this.lastErrorMessage = lastErrorMessage;
    }

    @Override
    public Date getCreatedDate() {
        return createdDate;
    }

    @Override
    public void setCreatedDate(Date createdDate) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Date getStartedDate() {
        return startedDate;
    }

    @Override
    public void setStartedDate(Date startedDate) {
        this.startedDate = startedDate;
    }

    @Override
    public Date getProcessedDate() {
        return processedDate;
    }

    @Override
    public void setProcessedDate(Date processedDate) {
        this.processedDate = processedDate;
    }

    @Override
    public Date getLastErrorDate() {
        return lastErrorDate;
    }

    @Override
    public void setLastErrorDate(Date lastErrorDate) {
        this.lastErrorDate = lastErrorDate;
    }

    @Override
    public int getPostponeCount() {
        return postponeCount;
    }

    @Override
    public void setPostponeCount(int postponeCount) {
        this.postponeCount = postponeCount;
    }

    @Override
    public void incPostponeCount() {
        this.postponeCount++;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public void setPriority(int priority) {
        this.priority = priority;
    }

    @Override
    public String getOperationId() {
        return operationId;
    }

    @Override
    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    @Override
    public String getResult() {
        return result;
    }

    @Override
    public void setResult(String result) {
        this.result = result;
    }

    @Override
    public Object getOperation() {
        return null;
    }

    public static final class Fields {

        public static final String ID = "id";
        public static final String TYPE = "type";
        public static final String DATA = "data";
        public static final String STATUS = "status";
        public static final String DATE = "date";
        public static final String LAST_ERROR_MESSAGE = "lastErrorMessage";
        public static final String CREATED_DATE = "createdDate";
        public static final String STARTED_DATE = "startedDate";
        public static final String PROCESSED_DATE = "processedDate";
        public static final String LAST_ERROR_DATE = "lastErrorDate";
        public static final String POSTPONE_COUNT = "postponeCount";
        public static final String PRIORITY = "priority";
        public static final String OPERATION_ID = "operationId";
        public static final String RESULT = "result";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
