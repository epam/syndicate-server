module team.syndicate.redis {
    requires spring.context;
    requires spring.beans;
    requires redis.clients.jedis;
    requires spring.ai.redis.store;
    requires spring.ai.azure.openai;
    requires org.slf4j;
    requires spring.data.mongodb;
    requires team.syndicate.core;
    requires spring.ai.core;
    requires team.syndicate.utils;
    requires spring.data.redis;
}