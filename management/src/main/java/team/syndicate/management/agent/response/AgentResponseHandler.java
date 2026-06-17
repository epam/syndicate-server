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

package team.syndicate.management.agent.response;

import io.maestro3.sdk.v3.core.M3Result;
import io.maestro3.sdk.v3.core.ResultStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import team.syndicate.management.exception.api.ServerException;

import java.util.Optional;

public final class AgentResponseHandler {

    private static final Logger LOG = LoggerFactory.getLogger(AgentResponseHandler.class);

    private AgentResponseHandler() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static <T> T handleAgentResponse(final M3Result<T> agentResponse) {
        final ResultStatus status = agentResponse.getStatus();
        if (status == ResultStatus.FAILED) {
            throw new ServerException(agentResponse.getError());
        }

        return agentResponse.getModel();
    }

    public static <T> Optional<T> handleAgentResponse(final M3Result<T> agentResponse, final String errorMessage) {
        try {
            return Optional.ofNullable(handleAgentResponse(agentResponse));
        } catch (Exception e) {
            LOG.error("{}. Reason: {}", errorMessage, agentResponse.getError());
            return Optional.empty();
        }
    }

    public static <T> Optional<T> handleAgentResponseSilently(final M3Result<T> agentResponse) {
        try {
            return Optional.ofNullable(handleAgentResponse(agentResponse));
        } catch (Exception e) {
            LOG.error("Failed to execute agent request. Reason: {}", agentResponse.getError());
            return Optional.empty();
        }
    }

    public static void handleAgentResponseSilently(final M3Result<?> agentResponse, final String errorMessage) {
        final ResultStatus status = agentResponse.getStatus();
        if (status == ResultStatus.FAILED) {
            LOG.error(errorMessage);
        }
    }
}
