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

package team.syndicate.management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import team.syndicate.entity.db.parent.ParentType;
import team.syndicate.management.constant.ExecutorConstants;
import team.syndicate.management.service.IParentService;
import team.syndicate.reporting.client.IReportingParentProvider;
import team.syndicate.terraform.engine.config.TerraformEngineSpringConfiguration;

import java.util.concurrent.Executor;

@Configuration
@ComponentScan("team.syndicate.management")
@Import(TerraformEngineSpringConfiguration.class)
@PropertySource("classpath:management.properties")
@PropertySource("classpath:terraform-engine.properties")
@EnableAsync
public class ManagementConfig {

    @Bean(name = ExecutorConstants.SSH_KEY_THREAD_TASK_EXECUTOR)
    public Executor sshKeyThreadTaskExecutor(@Value("${management.ssh.key.thread.core.pool.size:2}") int corePoolSize,
                                             @Value("${management.ssh.key.thread.max.pool.size:50}") int maxPoolSize) {
        final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setThreadNamePrefix("SshKeyAsync-");
        executor.initialize();
        return executor;
    }

    @Bean
    public IReportingParentProvider reportingParentProvider(IParentService parentService) {
        return () -> parentService.find(ParentType.REPORTING).orElseThrow();
    }
}
