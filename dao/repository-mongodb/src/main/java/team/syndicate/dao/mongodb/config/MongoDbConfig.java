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

package team.syndicate.dao.mongodb.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import team.syndicate.dao.mongodb.CustomMongoDbConverter;

import java.util.List;

@Configuration
@PropertySource("mongo.properties")
@ComponentScan("team.syndicate.dao.mongodb.impl")
@Import(CustomConverters.class)
public class MongoDbConfig {

    private final ConnectionString connectionString;
    private final List<CustomMongoDbConverter<?, ?>> customConverters;

    @Autowired
    public MongoDbConfig(@Value("${spring.data.mongodb.syndicate.uri}") String mongoDbUrl,
                         List<CustomMongoDbConverter<?, ?>> customConverters) {
        this.connectionString = new ConnectionString(mongoDbUrl);
        this.customConverters = customConverters;
    }

    @Bean("syndicateMongoClient")
    public MongoClient mongoClient() {
        MongoClientSettings mongoClientSettings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build();
        return MongoClients.create(mongoClientSettings);
    }

    @Bean("syndicateDbFactory")
    public MongoDatabaseFactory syndicateDbFactory() {
        return new SimpleMongoClientDatabaseFactory(mongoClient(), connectionString.getDatabase());
    }

    @Bean("syndicateMongoTemplate")
    @Primary
    public MongoTemplate mongoTemplate(@Qualifier("syndicateDbFactory") MongoDatabaseFactory syndicateDbFactory) {
        DbRefResolver dbRefResolver = new DefaultDbRefResolver(syndicateDbFactory);
        MappingMongoConverter converter = new MappingMongoConverter(dbRefResolver, new MongoMappingContext());
        converter.setCustomConversions(new MongoCustomConversions(customConverters));
        converter.afterPropertiesSet();
        converter.setMapKeyDotReplacement("#");
        return new MongoTemplate(syndicateDbFactory, converter);
    }
}

