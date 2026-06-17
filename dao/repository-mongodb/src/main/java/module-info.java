module team.syndicate.repository.mongodb {
    exports team.syndicate.dao.mongodb;
    requires team.syndicate.dao.repository;
    requires team.syndicate.utils;
    requires team.syndicate.terraform.engine;
    // Spring
    requires spring.data.commons;
    requires spring.context;
    requires spring.beans;
    requires spring.core;
    requires spring.data.mongodb;
    // MongoDB Driver
    requires org.mongodb.driver.core;
    requires org.mongodb.driver.sync.client;
    requires org.mongodb.bson;
    requires jakarta.annotation;
}