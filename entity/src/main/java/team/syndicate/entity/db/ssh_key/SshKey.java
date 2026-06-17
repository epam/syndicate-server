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

package team.syndicate.entity.db.ssh_key;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import team.syndicate.entity.db.DbEntity;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Document(collection = "SshKeys")
public class SshKey implements DbEntity {

    @Id
    private String id;
    @Field(Fields.OWNER)
    @JsonProperty(Fields.OWNER)
    private String owner;
    @Field(Fields.NAME)
    @JsonProperty(Fields.NAME)
    private String name;
    @Field(Fields.PUBLIC_PART)
    @JsonProperty(Fields.PUBLIC_PART)
    private String publicPart;
    @Field(Fields.SPREADS)
    @JsonProperty(Fields.SPREADS)
    private List<SshKeySpread> spreads = new CopyOnWriteArrayList<>();

    public SshKey() {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public SshKey withOwner(String owner) {
        this.owner = owner;
        return this;
    }

    public String getName() {
        return name;
    }

    public SshKey withName(String name) {
        this.name = name;
        return this;
    }

    public String getPublicPart() {
        return publicPart;
    }

    public SshKey withPublicPart(String publicPart) {
        this.publicPart = publicPart;
        return this;
    }

    public List<SshKeySpread> getSpreads() {
        return spreads;
    }

    public SshKey withSpreads(List<SshKeySpread> spreads) {
        this.spreads = spreads;
        return this;
    }

    public static final class Fields {
        public static final String ID = "id";
        public static final String OWNER = "owner";
        public static final String NAME = "name";
        public static final String PUBLIC_PART = "publicPart";
        public static final String SPREADS = "spreads";

        private Fields() {
            throw new UnsupportedOperationException("Class is not designed for an instantiation");
        }
    }
}
