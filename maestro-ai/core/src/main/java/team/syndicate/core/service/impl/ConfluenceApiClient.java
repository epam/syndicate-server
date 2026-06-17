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

package team.syndicate.core.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.core.command.model.conf.Content;
import team.syndicate.core.command.model.conf.SearchContentResponse;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Service
public class ConfluenceApiClient {

    private final String baseUrl;           // e.g. "https://confluence-site"
    private final String basicAuthHeader;   // "Basic base64(user:pass)"
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    /**
     * Constructs a ConfluenceApiClient.
     *
     * @param protocol http or https
     * @param host     your Confluence hostname (e.g., "confluence.company.com")
     * @param username Confluence user’s username
     * @param password Confluence user’s password or API token
     */
    @Autowired
    public ConfluenceApiClient(@Value("${confluence.protocol}") String protocol,
                               @Value("${confluence.host}")String host,
                               @Value("${confluence.username}")String username,
                               @Value("${confluence.password}")String password) {
        // Build the base URL, e.g. "https://confluence.mycompany.com"
        this.baseUrl = protocol + "://" + host;
        String auth = username + ":" + password;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        this.basicAuthHeader = "Basic " + encodedAuth;

        this.httpClient = HttpClient.newBuilder().build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 1. Gets a Confluence page ID by title and space key.
     *    Calls: GET /rest/api/content?title={pageTitle}&spaceKey={spaceKey}
     *
     * @return the page ID if found, otherwise null (or throws an exception).
     */
    public String getPageId(String pageTitle, String spaceKey) throws IOException, InterruptedException {
        // URL-encode the title and spaceKey
        String encodedTitle = URLEncoder.encode(pageTitle, StandardCharsets.UTF_8);
        String encodedSpaceKey = URLEncoder.encode(spaceKey, StandardCharsets.UTF_8);

        // Build the URI: e.g. https://host/rest/api/content?title=My+Page&spaceKey=SPACE
        String uri = String.format(
                "%s/rest/api/content?title=%s&spaceKey=%s",
                baseUrl, encodedTitle, encodedSpaceKey
        );

        // Create an HTTP GET request with basic auth
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", basicAuthHeader)
                .GET()
                .build();

        // Execute request
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Check status
        if (response.statusCode() != 200) {
            throw new IOException("Failed to get page ID. HTTP status: " + response.statusCode()
                    + " Body: " + response.body());
        }

        SearchContentResponse searchResponse =
                objectMapper.readValue(response.body(), SearchContentResponse.class);

        if (searchResponse.getResults() != null && !searchResponse.getResults().isEmpty()) {
            return searchResponse.getResults().get(0).getId();
        }
        return null;
    }

    /**
     * 2. Gets the full content (including body.storage) for a page ID.
     *    Calls: GET /rest/api/content/{pageId}?expand=body.storage
     */
    public Content getPageContent(String pageId) throws IOException, InterruptedException {
        String uri = String.format("%s/rest/api/content/%s?expand=body.storage", baseUrl, pageId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", basicAuthHeader)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to get page content. HTTP status: " + response.statusCode()
                    + " Body: " + response.body());
        }

        return objectMapper.readValue(response.body(), Content.class);
    }

    /**
     * 3. Gets the list of attachments for a given page ID.
     *    Calls: GET /rest/api/content/{pageId}/child/attachment
     *
     * @return a list of attachments (which are Content objects with type="attachment").
     */
    public List<Content> getAttachments(String pageId) throws IOException, InterruptedException {
        String uri = String.format("%s/rest/api/content/%s/child/attachment", baseUrl, pageId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", basicAuthHeader)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to get attachments. HTTP status: " + response.statusCode()
                    + " Body: " + response.body());
        }

        SearchContentResponse searchResponse =
                objectMapper.readValue(response.body(), SearchContentResponse.class);

        return searchResponse.getResults();
    }

    /**
     * 4. Gets a single attachment content object by its ID.
     *    Calls: GET /rest/api/content/{attachmentId}
     *    Note: attachmentId is different from pageId.
     *    You can get this from the list returned by getAttachments(pageId).getId()
     */
    public Content getAttachmentById(String attachmentId) throws IOException, InterruptedException {
        String uri = String.format("%s/rest/api/content/%s", baseUrl, attachmentId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", basicAuthHeader)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to get attachment. HTTP status: " + response.statusCode()
                    + " Body: " + response.body());
        }

        return objectMapper.readValue(response.body(), Content.class);
    }

    public byte[] downloadAttachment(Content attachment) throws IOException, InterruptedException {
        String downloadPath = attachment.getLinks().getDownload();
        String fileUrl = baseUrl + downloadPath;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fileUrl))
                .header("Authorization", basicAuthHeader)
                        .GET()
                        .build();

        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to download attachment. HTTP status: " + response.statusCode());
        }

        return response.body();
    }
}
