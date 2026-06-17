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

package team.syndicate.management.audit.cadf.manager.impl;

import io.maestro3.cadf.model.CadfAuditEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.management.audit.cadf.manager.ICadfEventManager;
import team.syndicate.management.audit.cadf.processor.ICadfEventProcessor;
import team.syndicate.management.multithreading.NamedThreadFactory;
import team.syndicate.utils.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CadfEventManager implements ICadfEventManager {

    private static final Logger LOG = LoggerFactory.getLogger(CadfEventManager.class);

    private final Map<String /*event group*/, Map<String /*target type*/, ICadfEventProcessor>> processorsByEventGroup;
    private final ExecutorService executor;

    @Autowired
    public CadfEventManager(@Value("${cadf.manager.max.concurrent.tasks.count}") int maxConcurrentTasks,
                            List<ICadfEventProcessor> processors) {
        this.processorsByEventGroup = processors.stream()
                .collect(Collectors.groupingBy(ICadfEventProcessor::getEventGroup,
                        Collectors.toMap(ICadfEventProcessor::getTargetType, Function.identity())));
        this.executor = new ThreadPoolExecutor(1, maxConcurrentTasks, 1, TimeUnit.MINUTES,
                new SynchronousQueue<>(), new NamedThreadFactory("cadf"), new ThreadPoolExecutor.CallerRunsPolicy());
    }

    @Override
    public void onCadfEvent(final CadfAuditEvent cadfEvent, final String qualifier) {
        LOG.info("New CADF event received. Event ID: {}", cadfEvent.getId());

        final List<Callable<Void>> processorTasks = new ArrayList<>();
        for (String eventGroup : qualifier.split(";")) {
            final Map<String, ICadfEventProcessor> processorsForEventGroup = processorsByEventGroup.get(eventGroup);
            if (CollectionUtils.isEmpty(processorsForEventGroup)) {
                LOG.debug("Received CADF events with unsupported event group: {}", eventGroup);
                continue;
            }

            final String targetTypeUri = cadfEvent.getTarget().getTypeURI();
            processorsForEventGroup.keySet().stream()
                    .filter(targetTypeUri::endsWith)
                    .map(processorsForEventGroup::get)
                    .map(processor -> createProcessorTask(cadfEvent, processor))
                    .forEach(processorTasks::add);
        }

        if (CollectionUtils.isEmpty(processorTasks)) {
            return;
        }

        try {
            executor.invokeAll(processorTasks);
        } catch (InterruptedException e) {
            LOG.error("Failed to react on CADF event. Event ID: {}", cadfEvent.getId(), e);
            Thread.currentThread().interrupt();
        }
    }

    private Callable<Void> createProcessorTask(CadfAuditEvent cadfEvent, ICadfEventProcessor processor) {
        return () -> {
            try {
                processor.processEvent(cadfEvent);
            } catch (Exception e) {
                LOG.error("Failed to process CADF event. Event ID: {}, reason: {}", cadfEvent.getId(), e.getMessage(), e);
            }
            return null;
        };
    }
}
