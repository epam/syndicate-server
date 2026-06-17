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

package team.syndicate.external.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author Serhii Akhmetshin
 * Created: 18/12/2024
 */
public class StudentResponse {
    private Item[] items;

    public Item[] getItems() {
        return items;
    }

    public void setItems(Item[] items) {
        this.items = items;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("StudentResponse{");
        for (Item item : items) {
            sb.append("\n  ").append(item);
        }
        sb.append("\n}");
        return sb.toString();
    }

    public static class Item {
        @JsonProperty("last_active_date")
        private String lastActiveDate;

        @JsonProperty("status")
        private String status;

        @JsonProperty("course_id")
        private String courseId;

        @JsonProperty("email")
        private String email;

        @JsonProperty("full_name")
        private String fullName;

        @JsonProperty("learn_student_id")
        private String learnStudentId;

        @JsonProperty("registration")
        private String registration;

        @JsonProperty("student_id")
        private String studentId;

        public String getLastActiveDate() {
            return lastActiveDate;
        }

        public void setLastActiveDate(String lastActiveDate) {
            this.lastActiveDate = lastActiveDate;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getCourseId() {
            return courseId;
        }

        public void setCourseId(String courseId) {
            this.courseId = courseId;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getLearnStudentId() {
            return learnStudentId;
        }

        public void setLearnStudentId(String learnStudentId) {
            this.learnStudentId = learnStudentId;
        }

        public String getRegistration() {
            return registration;
        }

        public void setRegistration(String registration) {
            this.registration = registration;
        }

        public String getStudentId() {
            return studentId;
        }

        public void setStudentId(String studentId) {
            this.studentId = studentId;
        }

        @Override
        public String toString() {
            return "Item{" +
                    "lastActiveDate='" + lastActiveDate + '\'' +
                    ", status='" + status + '\'' +
                    ", courseId='" + courseId + '\'' +
                    ", email='" + email + '\'' +
                    ", fullName='" + fullName + '\'' +
                    ", learnStudentId='" + learnStudentId + '\'' +
                    ", registration='" + registration + '\'' +
                    ", studentId='" + studentId + '\'' +
                    '}';
        }
    }
}