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

import java.util.Objects;

/**
 * @author Serhii Akhmetshin
 * Created: 06/06/2024
 */
public class AadEntry {
    private String id;
    private String name;
    private String email;
    private String aadId;
    private String role;

    public AadEntry(String id, String name, String aadId, String role, String email) {
        this.id = id;
        this.name = name;
        this.aadId = aadId;
        this.email = email;
        this.role = role;
    }

    public AadEntry() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAadId() {
        return aadId;
    }

    public void setAadId(String aadId) {
        this.aadId = aadId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AadEntry aadEntry = (AadEntry) o;
        return Objects.equals(id, aadEntry.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
