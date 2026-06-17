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

package team.syndicate.entity.reporting;

import com.fasterxml.jackson.annotation.JsonIgnore;
import team.syndicate.utils.CollectionUtils;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Stream;

public class MailReceiverList {
    private Set<String> to;
    private Set<String> cc;
    private Set<String> bcc;

    public Set<String> getTo() {
        return to;
    }

    public MailReceiverList withTo(Set<String> to) {
        this.to = to;
        return this;
    }

    public Set<String> getCc() {
        return cc;
    }

    public MailReceiverList withCc(Set<String> cc) {
        this.cc = cc;
        return this;
    }

    public Set<String> getBcc() {
        return bcc;
    }

    public MailReceiverList withBcc(Set<String> bcc) {
        this.bcc = bcc;
        return this;
    }

    public int getTotalReceiverCount() {
        return Stream.of(to, cc, bcc)
                .filter(CollectionUtils::isNotEmpty)
                .mapToInt(Collection::size)
                .sum();
    }

    @JsonIgnore
    public String getToCsv() {
        return String.join(",", getTo());
    }

    @JsonIgnore
    public String getCcCsv() {
        return String.join(",", getCc());
    }

    @JsonIgnore
    public String getBccCsv() {
        return String.join(",", getBcc());
    }
}
