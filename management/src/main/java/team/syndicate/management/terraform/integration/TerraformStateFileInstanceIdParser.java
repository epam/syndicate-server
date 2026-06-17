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

package team.syndicate.management.terraform.integration;

import org.springframework.stereotype.Component;
import team.syndicate.terraform.engine.management.interfaces.service.ITerraformStateFileResourceParser;
import team.syndicate.terraform.engine.management.model.TerraformStateFileDto;

import java.util.Collection;
import java.util.Objects;

@Component
public class TerraformStateFileInstanceIdParser implements ITerraformStateFileResourceParser<Collection<String>> {

    private static final String INSTANCE_TYPE = "m3_instance";

    @Override
    public Collection<String> parse(final TerraformStateFileDto terraformStateFileDto) {
        return terraformStateFileDto.getResources().stream()
                .filter(resourceDto -> INSTANCE_TYPE.equals(resourceDto.getType()))
                .map(TerraformStateFileDto.TerraformStateFileResourceDto::getInstances)
                .flatMap(Collection::stream)
                .map(TerraformStateFileDto.TerraformStateFileResourceInstance::getAttributes)
                .map(attributes -> attributes.get("id"))
                .filter(Objects::nonNull)
                .map(String.class::cast)
                .toList();
    }
}
