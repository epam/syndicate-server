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

package team.syndicate.integration.component.msteams;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

/**
 * @author Yevhen Nadin
 * Created on 5/27/24
 */
@Service
public class MsTeamsIncomingWebhookMessageSender {

    public String renderMessage(String messageType, Map<String, Object> params) {
        return MsTeamsUtils.composeMessage(messageType, params);
    }

    public String findTemplate(String fileName) {
        try (InputStream inputStream = this.getClass().getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new RuntimeException("Resource " + fileName + " is not found");
            }
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }
            return result.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error occurred while reading file " + fileName, e);
        }
    }
}
