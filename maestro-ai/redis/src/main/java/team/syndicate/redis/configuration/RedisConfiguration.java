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

package team.syndicate.redis.configuration;

import org.springframework.ai.azure.openai.AzureOpenAiEmbeddingModel;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import redis.clients.jedis.JedisPooled;
import team.syndicate.core.annotation.SyndiEnabled;

import java.util.List;

/**
 * @author Serhii Akhmetshin
 * Created: 12/02/2025
 */
@Configuration
@ComponentScan(basePackages = {
        "team.syndicate.redis.service"
})
@PropertySource("classpath:redis.properties")
@SyndiEnabled
public class RedisConfiguration {

    @Bean
    public JedisPooled jedisPooled(
            @Value("${redis.user}") String user,
            @Value("${redis.user.password}") String password,
            @Value("${redis.host}") String host,
            @Value("${redis.port}") int port) {
        return new JedisPooled(host, port, user, password);
    }

    @Bean
    public RedisVectorStore vectorStoreService(
            @Value("${spring.ai.vectorstore.redis.index}") String index,
            @Value("${spring.ai.vectorstore.redis.prefix}") String prefix,
            JedisPooled jedisPooled,
            AzureOpenAiEmbeddingModel embeddingModel) {
        return RedisVectorStore.builder(jedisPooled, embeddingModel)
                .indexName(index)
                .metadataFields(List.of(
                        RedisVectorStore.MetadataField.tag("name"),
                        RedisVectorStore.MetadataField.tag("parent")))
                .initializeSchema(true)
                .prefix(prefix)
                .build();
    }

    @Bean
    public StringRedisTemplate redisTemplate(
            @Value("${redis.host}") String host,
            @Value("${redis.port}") int port,
            @Value("${redis.user}") String user,
            @Value("${redis.user.password}") String password) {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(host, port);
        config.setUsername(user);
        config.setPassword(password);
        JedisConnectionFactory connectionFactory = new JedisConnectionFactory(config);
        connectionFactory.afterPropertiesSet();
        return new StringRedisTemplate(connectionFactory);
    }
}
