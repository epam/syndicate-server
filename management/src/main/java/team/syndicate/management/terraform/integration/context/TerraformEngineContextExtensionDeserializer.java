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

package team.syndicate.management.terraform.integration.context;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.springframework.stereotype.Component;
import team.syndicate.terraform.engine.management.interfaces.model.ContextExtensionDeserializer;
import team.syndicate.terraform.engine.terraform.integration.IContextExtension;

import java.io.IOException;

@Component
public class TerraformEngineContextExtensionDeserializer extends ContextExtensionDeserializer {

    @Override
    public IContextExtension deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        return jsonParser.getCodec().readValue(jsonParser, PaasTerraformPipeLineContextExtension.class);
    }
}
